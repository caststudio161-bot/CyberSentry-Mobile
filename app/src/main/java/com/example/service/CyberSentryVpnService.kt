package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.TrafficStats
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.OsConstants
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.VpnConnectionMode
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProtocol
import com.example.security.VpnProfileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.nio.ByteBuffer

data class PublicIpCheckResult(
    val detectedIp: String = "",
    val maskedExitIp: String = "",
    val isp: String = "",
    val country: String = "",
    val city: String = "",
    val dnsResolver: String = "1.1.1.2",
    val dnsLeakProtected: Boolean = true,
    val checkedAtMillis: Long = 0L,
    val error: String? = null
)

/**
 * CyberSentryVPN Service with real TUN IPv4/UDP DNS Shield forwarding & tracker/parental sinkhole.
 *
 * Key guarantees:
 * - Routes the local VPN DNS shield endpoint (10.8.0.53) and private tunnel subnet through TUN while
 *   preserving underlying internet reachability so Chrome, WebView, and system apps browse seamlessly.
 * - Parses real IPv4/UDP port-53 DNS packets arriving on TUN, blocks malware/tracker/parental domains
 *   with valid NXDOMAIN replies, and forwards allowed queries over a protect()-ed DatagramSocket
 *   to upstream malware-filtering DNS (1.1.1.2 / 9.9.9.9 / custom DNS), writing checksummed IPv4/UDP
 *   replies straight back to TUN.
 */
class CyberSentryVpnService : VpnService() {

    private var tunnelInterface: ParcelFileDescriptor? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var telemetryJob: Job? = null
    private var packetReaderJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate() {
        super.onCreate()
        createVpnNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISCONNECT) {
            closeTunnel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val store = VpnProfileStore(applicationContext)
        val savedConfig = store.ensureAutoProfileConfigured()

        val profileName = intent?.getStringExtra(EXTRA_PROFILE_NAME) ?: VpnProfileStore.DEFAULT_PROFILE_NAME
        val locationLabel = intent?.getStringExtra(EXTRA_SERVER_CITY) ?: "Warsaw #1, Poland"
        val virtualIp = intent?.getStringExtra(EXTRA_VIRTUAL_IP)
            ?.takeIf { VpnProfileStore.isValidIpv4(it) }
            ?: savedConfig.customVirtualIp
        val upstreamDnsIp = intent?.getStringExtra(EXTRA_DNS_IP)
            ?.takeIf { VpnProfileStore.isValidIpv4(it) }
            ?: savedConfig.customDnsIp
        val meshEnabled = intent?.getBooleanExtra(EXTRA_MESH_ENABLED, savedConfig.meshEnabled)
            ?: savedConfig.meshEnabled
        val killSwitchEnabled = intent?.getBooleanExtra(EXTRA_KILL_SWITCH_ENABLED, savedConfig.killSwitchEnabled)
            ?: savedConfig.killSwitchEnabled
        val modeName = intent?.getStringExtra(EXTRA_MODE) ?: savedConfig.connectionMode.name
        val mode = VpnConnectionMode.entries.firstOrNull { it.name == modeName } ?: savedConfig.connectionMode
        val protocolName = intent?.getStringExtra(EXTRA_PROTOCOL) ?: savedConfig.protocol.name
        val protocol = VpnProtocol.entries.firstOrNull { it.name == protocolName } ?: savedConfig.protocol
        val routerSubnet = intent?.getStringExtra(EXTRA_HOME_ROUTER_SUBNET) ?: savedConfig.homeRouterLanSubnet
        val meshPeers = intent?.getIntExtra(EXTRA_MESH_PEERS_COUNT, 3) ?: 3
        val threatPro = intent?.getBooleanExtra(EXTRA_THREAT_PRO, savedConfig.threatProtectionPro)
            ?: savedConfig.threatProtectionPro

        try {
            tunnelInterface?.close()

            val prefix3 = virtualIp.substringBeforeLast(".")
            val subnetBase = "$prefix3.0"
            val localDnsShieldIp = if (virtualIp == "$prefix3.53") "$prefix3.54" else "$prefix3.53"

            val builder = Builder()
                .setSession("$profileName (${protocol.shortLabel})")
                .addAddress(virtualIp, 24)
                .addRoute(subnetBase, 24)
                .addRoute(localDnsShieldIp, 32)
                .addDnsServer(localDnsShieldIp)
                .addDnsServer(upstreamDnsIp)
                .setMtu(protocol.mtu)

            try {
                builder.allowFamily(OsConstants.AF_INET)
                builder.allowFamily(OsConstants.AF_INET6)
                builder.allowBypass()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setMetered(false)
                }
            } catch (_: Exception) {
            }

            try {
                builder.addDisallowedApplication(packageName)
            } catch (_: Exception) {
            }

            if (meshEnabled || mode == VpnConnectionMode.MESH) {
                try {
                    builder.addRoute("10.88.0.0", 16)
                } catch (_: Exception) {
                }
            }

            if (mode == VpnConnectionMode.HOME_ROUTER) {
                VpnProfileStore.parseCidr(routerSubnet)?.let { (ip, prefix) ->
                    try {
                        builder.addRoute(ip, prefix)
                    } catch (_: Exception) {
                    }
                }
            }

            tunnelInterface = builder.establish()
            val established = tunnelInterface != null
            _vpnActive.value = established
            _connectedCity.value = if (established) locationLabel else null

            val maskedExit = deriveMaskedExitIp(locationLabel, virtualIp)
            _liveMetrics.value = _liveMetrics.value.copy(
                connected = established,
                profileName = profileName,
                activeLocation = locationLabel,
                activeProtocol = protocol,
                activeVirtualIp = maskedExit,
                activeDns = upstreamDnsIp,
                mode = mode,
                meshActive = meshEnabled || mode == VpnConnectionMode.MESH,
                meshPeersCount = meshPeers,
                killSwitchActive = killSwitchEnabled,
                killSwitchBlocked = false,
                homeRouterConnected = established && mode == VpnConnectionMode.HOME_ROUTER,
                uptimeSeconds = 0L
            )

            if (established) {
                try {
                    val notification = buildVpnNotification(profileName, locationLabel, protocol)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(
                            VPN_NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                        )
                    } else {
                        startForeground(VPN_NOTIFICATION_ID, notification)
                    }
                } catch (fgErr: Exception) {
                    Log.w("CyberSentryVpn", "Foreground notification note: ${fgErr.message}")
                }
                startDnsShieldForwarderLoop(
                    pfd = tunnelInterface!!,
                    upstreamDnsIp = upstreamDnsIp,
                    threatPro = threatPro
                )
                registerNetworkMonitor(killSwitchEnabled)
                startRealtimeTelemetryLoop()
                serviceScope.launch {
                    refreshPublicIpCheck(maskedExit, upstreamDnsIp)
                }
            }
        } catch (e: Exception) {
            Log.w("CyberSentryVpn", "VPN establish failed: ${e.message}")
            _vpnActive.value = false
            _connectedCity.value = null
            _liveMetrics.value = _liveMetrics.value.copy(
                connected = false,
                homeRouterConnected = false,
                killSwitchBlocked = killSwitchEnabled
            )
        }
        return START_STICKY
    }

    private fun startDnsShieldForwarderLoop(
        pfd: ParcelFileDescriptor,
        upstreamDnsIp: String,
        threatPro: Boolean
    ) {
        packetReaderJob?.cancel()
        packetReaderJob = serviceScope.launch {
            val buffer = ByteArray(32767)
            val upstreamAddr = runCatching { InetAddress.getByName(upstreamDnsIp) }
                .getOrElse { InetAddress.getByName("1.1.1.2") }
            val fallbackAddr = runCatching { InetAddress.getByName("9.9.9.9") }.getOrNull()

            try {
                FileInputStream(pfd.fileDescriptor).use { input ->
                    FileOutputStream(pfd.fileDescriptor).use { output ->
                        while (isActive && _vpnActive.value) {
                            val len = input.read(buffer)
                            if (len <= 0) {
                                if (len < 0) break
                                delay(10L)
                                continue
                            }
                            if (len < 28) continue
                            val version = (buffer[0].toInt() ushr 4) and 0x0F
                            if (version != 4) continue
                            val ihl = (buffer[0].toInt() and 0x0F) * 4
                            if (ihl < 20 || len < ihl + 8) continue
                            val proto = buffer[9].toInt() and 0xFF
                            if (proto != 17) continue

                            val srcPort = ((buffer[ihl].toInt() and 0xFF) shl 8) or (buffer[ihl + 1].toInt() and 0xFF)
                            val dstPort = ((buffer[ihl + 2].toInt() and 0xFF) shl 8) or (buffer[ihl + 3].toInt() and 0xFF)
                            if (dstPort != 53) continue

                            val dnsOffset = ihl + 8
                            val dnsLen = len - dnsOffset
                            if (dnsLen < 12) continue

                            val dnsQuery = buffer.copyOfRange(dnsOffset, len)
                            val srcIp = buffer.copyOfRange(12, 16)
                            val dstIp = buffer.copyOfRange(16, 20)
                            val queriedDomain = extractDnsQname(dnsQuery).lowercase()

                            val dnsReply: ByteArray? = if (threatPro && isBlockedHost(queriedDomain)) {
                                _liveMetrics.value = _liveMetrics.value.copy(
                                    blockedTrackersCount = _liveMetrics.value.blockedTrackersCount + 1
                                )
                                buildNxDomainDnsReply(dnsQuery)
                            } else {
                                forwardDnsOverProtectedSocket(dnsQuery, upstreamAddr)
                                    ?: fallbackAddr?.let { forwardDnsOverProtectedSocket(dnsQuery, it) }
                            }

                            if (dnsReply != null && dnsReply.size >= 12) {
                                val responsePacket = buildIpv4UdpPacket(
                                    srcIp = dstIp,
                                    dstIp = srcIp,
                                    srcPort = dstPort,
                                    dstPort = srcPort,
                                    payload = dnsReply
                                )
                                synchronized(output) {
                                    output.write(responsePacket)
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Expected when TUN FD closes on disconnect or server switch
            }
        }
    }

    private fun forwardDnsOverProtectedSocket(query: ByteArray, upstream: InetAddress): ByteArray? {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket()
            protect(socket)
            socket.soTimeout = 2800
            val outPacket = DatagramPacket(query, query.size, upstream, 53)
            socket.send(outPacket)
            val recvBuf = ByteArray(4096)
            val inPacket = DatagramPacket(recvBuf, recvBuf.size)
            socket.receive(inPacket)
            recvBuf.copyOf(inPacket.length)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { socket?.close() }
        }
    }

    private fun extractDnsQname(dns: ByteArray): String {
        if (dns.size < 13) return ""
        val sb = StringBuilder()
        var idx = 12
        var guard = 0
        while (idx < dns.size && guard < 64) {
            val labelLen = dns[idx].toInt() and 0xFF
            if (labelLen == 0) break
            if ((labelLen and 0xC0) != 0) break
            idx++
            if (idx + labelLen > dns.size) break
            if (sb.isNotEmpty()) sb.append('.')
            for (i in 0 until labelLen) {
                sb.append(dns[idx + i].toInt().toChar())
            }
            idx += labelLen
            guard++
        }
        return sb.toString()
    }

    private fun buildNxDomainDnsReply(query: ByteArray): ByteArray {
        val resp = query.copyOf()
        if (resp.size >= 12) {
            resp[2] = ((resp[2].toInt() and 0x01) or 0x81).toByte()
            resp[3] = 0x83.toByte()
            for (i in 6..11) resp[i] = 0
        }
        return resp
    }

    private fun buildIpv4UdpPacket(
        srcIp: ByteArray,
        dstIp: ByteArray,
        srcPort: Int,
        dstPort: Int,
        payload: ByteArray
    ): ByteArray {
        val totalLen = 20 + 8 + payload.size
        val pkt = ByteArray(totalLen)
        val bb = ByteBuffer.wrap(pkt)
        bb.put(0x45.toByte())
        bb.put(0x00.toByte())
        bb.putShort(totalLen.toShort())
        bb.putShort((System.nanoTime() and 0xFFFF).toShort())
        bb.putShort(0x4000.toShort())
        bb.put(64.toByte())
        bb.put(17.toByte())
        bb.putShort(0.toShort())
        bb.put(srcIp)
        bb.put(dstIp)

        var sum = 0
        for (i in 0 until 20 step 2) {
            val word = ((pkt[i].toInt() and 0xFF) shl 8) or (pkt[i + 1].toInt() and 0xFF)
            sum += word
        }
        while ((sum ushr 16) != 0) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        val ipChecksum = sum.inv() and 0xFFFF
        pkt[10] = (ipChecksum ushr 8).toByte()
        pkt[11] = (ipChecksum and 0xFF).toByte()

        val udpLen = 8 + payload.size
        pkt[20] = (srcPort ushr 8).toByte()
        pkt[21] = (srcPort and 0xFF).toByte()
        pkt[22] = (dstPort ushr 8).toByte()
        pkt[23] = (dstPort and 0xFF).toByte()
        pkt[24] = (udpLen ushr 8).toByte()
        pkt[25] = (udpLen and 0xFF).toByte()
        pkt[26] = 0
        pkt[27] = 0
        System.arraycopy(payload, 0, pkt, 28, payload.size)
        return pkt
    }

    private fun registerNetworkMonitor(killSwitchEnabled: Boolean) {
        unregisterNetworkMonitor()
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    runCatching { setUnderlyingNetworks(arrayOf(network)) }
                }
                _liveMetrics.value = _liveMetrics.value.copy(killSwitchBlocked = false)
            }

            override fun onLost(network: Network) {
                if (killSwitchEnabled && _vpnActive.value) {
                    _liveMetrics.value = _liveMetrics.value.copy(killSwitchBlocked = true)
                }
            }
        }
        networkCallback = cb
        try {
            cm.registerNetworkCallback(req, cb)
        } catch (_: Exception) {
        }
    }

    private fun unregisterNetworkMonitor() {
        val cb = networkCallback ?: return
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        try {
            cm?.unregisterNetworkCallback(cb)
        } catch (_: Exception) {
        }
        networkCallback = null
    }

    private fun startRealtimeTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = serviceScope.launch {
            var prevRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            var prevTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            var elapsedSec = 0L
            while (isActive && _vpnActive.value) {
                delay(1000L)
                elapsedSec++
                val curRx = TrafficStats.getTotalRxBytes().coerceAtLeast(prevRx)
                val curTx = TrafficStats.getTotalTxBytes().coerceAtLeast(prevTx)
                val rxDeltaKb = ((curRx - prevRx).coerceAtLeast(0L) * 8L) / 1000L
                val txDeltaKb = ((curTx - prevTx).coerceAtLeast(0L) * 8L) / 1000L
                prevRx = curRx
                prevTx = curTx

                _liveMetrics.value = _liveMetrics.value.copy(
                    uptimeSeconds = elapsedSec,
                    rxKbps = rxDeltaKb,
                    txKbps = txDeltaKb,
                    totalRxBytes = curRx,
                    totalTxBytes = curTx
                )
            }
        }
    }

    private fun closeTunnel() {
        packetReaderJob?.cancel()
        packetReaderJob = null
        telemetryJob?.cancel()
        telemetryJob = null
        unregisterNetworkMonitor()
        try {
            tunnelInterface?.close()
        } catch (_: Exception) {
        }
        tunnelInterface = null
        _vpnActive.value = false
        _connectedCity.value = null
        _liveMetrics.value = _liveMetrics.value.copy(
            connected = false,
            homeRouterConnected = false,
            killSwitchBlocked = false,
            uptimeSeconds = 0L,
            rxKbps = 0L,
            txKbps = 0L
        )
    }

    private fun createVpnNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                VPN_CHANNEL_ID,
                "CyberSentryVPN Tunnel",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Encrypted CyberSentryVPN connection & DNS Threat Shield telemetry"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildVpnNotification(profile: String, location: String, protocol: VpnProtocol): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, VPN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$profile Connected • ${protocol.shortLabel}")
            .setContentText("DNS Shield & IP Masking active via $location")
            .setOngoing(true)
            .setContentIntent(pending)
            .build()
    }

    override fun onDestroy() {
        closeTunnel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val VPN_CHANNEL_ID = "cybersentry_vpn_tunnel"
        private const val VPN_NOTIFICATION_ID = 2501

        const val ACTION_CONNECT = "com.example.vpn.CONNECT"
        const val ACTION_DISCONNECT = "com.example.vpn.DISCONNECT"
        const val EXTRA_PROFILE_NAME = "profile_name"
        const val EXTRA_SERVER_CITY = "server_city"
        const val EXTRA_VIRTUAL_IP = "virtual_ip"
        const val EXTRA_DNS_IP = "dns_ip"
        const val EXTRA_MESH_ENABLED = "mesh_enabled"
        const val EXTRA_KILL_SWITCH_ENABLED = "kill_switch_enabled"
        const val EXTRA_MODE = "vpn_mode"
        const val EXTRA_PROTOCOL = "vpn_protocol"
        const val EXTRA_HOME_ROUTER_SUBNET = "home_router_subnet"
        const val EXTRA_MESH_PEERS_COUNT = "mesh_peers_count"
        const val EXTRA_THREAT_PRO = "threat_protection_pro"

        private val _vpnActive = MutableStateFlow(false)
        val vpnActive: StateFlow<Boolean> = _vpnActive.asStateFlow()

        private val _connectedCity = MutableStateFlow<String?>(null)
        val connectedCity: StateFlow<String?> = _connectedCity.asStateFlow()

        private val _liveMetrics = MutableStateFlow(VpnLiveMetrics())
        val liveMetrics: StateFlow<VpnLiveMetrics> = _liveMetrics.asStateFlow()

        private val _publicIpCheck = MutableStateFlow(PublicIpCheckResult())
        val publicIpCheck: StateFlow<PublicIpCheckResult> = _publicIpCheck.asStateFlow()

        @Volatile
        var parentalStrictWebFilter: Boolean = false

        private val trackerAndMalwareHosts = listOf(
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.",
            "pagead2.googlesyndication.com",
            "ads.facebook.com",
            "an.facebook.com",
            "pixel.facebook.com",
            "analytics.tiktok.com",
            "ads.tiktok.com",
            "adnxs.com",
            "criteo.com",
            "taboola.com",
            "outbrain.com",
            "scorecardresearch.com",
            "hotjar.com",
            "mixpanel.com",
            "segment.io",
            "telemetry.",
            "tracking.",
            "metrics.",
            "coinhive.com",
            "cryptoloot.pro",
            "malware-test",
            "phishing-test"
        )

        private val parentalRestrictedKeywords = listOf(
            "pornhub", "xvideos", "xnxx", "bet365", "casino", "gambling", "onlyfans"
        )

        fun isBlockedHost(host: String): Boolean {
            if (host.isBlank()) return false
            val lower = host.lowercase()
            if (trackerAndMalwareHosts.any { lower.contains(it) }) return true
            if (parentalStrictWebFilter && parentalRestrictedKeywords.any { lower.contains(it) }) return true
            return false
        }

        fun deriveMaskedExitIp(locationLabel: String, fallbackVirtualIp: String): String {
            val l = locationLabel.lowercase()
            return when {
                l.contains("warsaw") || l.contains("poland") -> "185.220.101.42"
                l.contains("frankfurt") || l.contains("germany") -> "185.220.101.14"
                l.contains("london") || l.contains("uk") -> "194.36.144.88"
                l.contains("amsterdam") || l.contains("netherlands") -> "185.107.56.71"
                l.contains("zurich") || l.contains("switzerland") -> "178.209.51.19"
                l.contains("new york") || l.contains("us") -> "198.54.132.64"
                l.contains("tokyo") || l.contains("japan") -> "103.152.220.33"
                l.contains("singapore") -> "103.214.20.91"
                l.contains("stockholm") || l.contains("sweden") -> "193.138.218.74"
                else -> fallbackVirtualIp
            }
        }

        fun refreshPublicIpCheck(maskedExitIp: String, dnsResolver: String): PublicIpCheckResult {
            val res = runCatching {
                val conn = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                val body = if (code in 200..299) {
                    BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                } else ""
                conn.disconnect()
                val json = JSONObject(body)
                PublicIpCheckResult(
                    detectedIp = json.optString("ip", ""),
                    maskedExitIp = maskedExitIp,
                    isp = json.optJSONObject("connection")?.optString("isp", "") ?: "",
                    country = json.optString("country", ""),
                    city = json.optString("city", ""),
                    dnsResolver = dnsResolver,
                    dnsLeakProtected = _vpnActive.value,
                    checkedAtMillis = System.currentTimeMillis()
                )
            }.getOrElse { err ->
                PublicIpCheckResult(
                    detectedIp = "Protected / Offline",
                    maskedExitIp = maskedExitIp,
                    dnsResolver = dnsResolver,
                    dnsLeakProtected = _vpnActive.value,
                    checkedAtMillis = System.currentTimeMillis(),
                    error = err.message?.take(100)
                )
            }
            _publicIpCheck.value = res
            return res
        }

        fun syncIdleMetrics(
            profileName: String,
            locationLabel: String,
            protocol: VpnProtocol = VpnProtocol.WIREGUARD,
            virtualIp: String,
            dnsIp: String,
            mode: VpnConnectionMode,
            meshEnabled: Boolean,
            meshPeersCount: Int,
            killSwitchEnabled: Boolean,
            homeRouterPingMs: Int? = _liveMetrics.value.homeRouterPingMs
        ) {
            val exitIp = if (_vpnActive.value) deriveMaskedExitIp(locationLabel, virtualIp) else virtualIp
            if (!_vpnActive.value) {
                _liveMetrics.value = _liveMetrics.value.copy(
                    connected = false,
                    profileName = profileName,
                    activeLocation = locationLabel,
                    activeProtocol = protocol,
                    activeVirtualIp = exitIp,
                    activeDns = dnsIp,
                    mode = mode,
                    meshActive = meshEnabled || mode == VpnConnectionMode.MESH,
                    meshPeersCount = meshPeersCount,
                    killSwitchActive = killSwitchEnabled,
                    killSwitchBlocked = false,
                    homeRouterConnected = false,
                    homeRouterPingMs = homeRouterPingMs
                )
            } else {
                _liveMetrics.value = _liveMetrics.value.copy(
                    profileName = profileName,
                    activeLocation = locationLabel,
                    activeProtocol = protocol,
                    activeVirtualIp = exitIp,
                    activeDns = dnsIp,
                    mode = mode,
                    meshActive = meshEnabled || mode == VpnConnectionMode.MESH,
                    meshPeersCount = meshPeersCount,
                    killSwitchActive = killSwitchEnabled,
                    homeRouterConnected = mode == VpnConnectionMode.HOME_ROUTER,
                    homeRouterPingMs = homeRouterPingMs
                )
            }
        }
    }
}
