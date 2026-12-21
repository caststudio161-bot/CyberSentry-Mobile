package com.example.security

import android.Manifest
import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.bluetooth.BluetoothManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import java.security.KeyStore

data class AdvancedSecuritySnapshot(
    // 1. Clipboard Guard
    val clipboardHasContent: Boolean = false,
    val clipboardSensitiveType: String? = null,
    val clipboardCharCount: Int = 0,
    // 2. USB / ADB Intrusion Shield
    val adbEnabled: Boolean = false,
    val developerOptionsEnabled: Boolean = false,
    val usbConnected: Boolean = false,
    // 3. Network Private DNS, Proxy & User CA MITM Audit
    val privateDnsActive: Boolean = false,
    val privateDnsServer: String = "",
    val httpProxyHost: String? = null,
    val userInstalledCaCount: Int = 0,
    // 4. Camera & Microphone Sensor Permission Monitor
    val cameraGrantedUserApps: Int = 0,
    val micGrantedUserApps: Int = 0,
    val sensorRiskAppNames: List<String> = emptyList(),
    // 5. Accessibility Spyware & Tapjacking Overlay Auditor
    val activeAccessibilityCount: Int = 0,
    val activeAccessibilityNames: List<String> = emptyList(),
    val overlayCapableUserApps: Int = 0,
    // 6. Sideloaded / Unknown-Source App Integrity Audit
    val sideloadedUserAppsCount: Int = 0,
    val sideloadedAppNames: List<String> = emptyList(),
    // 7. Bluetooth & NFC Wireless Radio Exposure Audit
    val bluetoothEnabled: Boolean = false,
    val nfcEnabled: Boolean = false,
    val wirelessCheckRestricted: Boolean = false,
    // 8. Device Encryption, Lock-Screen & Verified Boot Integrity
    val deviceLockSecure: Boolean = false,
    val storageEncrypted: Boolean = false,
    val releaseKeysSigned: Boolean = true,
    // Aggregate Shield Score
    val overallRiskCount: Int = 0,
    val totalShields: Int = 8,
    val scannedAtMillis: Long = System.currentTimeMillis()
)

class AdvancedDeviceSecurityEngine(private val context: Context) {

    fun runAudit(): AdvancedSecuritySnapshot {
        // 1. Clipboard Guard
        var clipHasContent = false
        var clipSensitive: String? = null
        var clipChars = 0
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            if (cm != null && cm.hasPrimaryClip()) {
                val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                if (text.isNotBlank()) {
                    clipHasContent = true
                    clipChars = text.length
                    clipSensitive = detectSensitiveClipboard(text)
                }
            }
        }

        // 2. USB / ADB & Developer Mode Shield
        val adbEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        val devEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        }.getOrDefault(false)
        val usbConnected = runCatching {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
            plugged == BatteryManager.BATTERY_PLUGGED_USB
        }.getOrDefault(false)

        // 3. Network Private DNS / Proxy / User CA MITM Audit
        var privateDnsActive = false
        var privateDnsHost = ""
        var httpProxyHost: String? = null
        runCatching {
            val connMgr = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNet = connMgr?.activeNetwork
            val props = if (activeNet != null) connMgr.getLinkProperties(activeNet) else null
            if (props != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    privateDnsActive = props.isPrivateDnsActive
                    privateDnsHost = props.privateDnsServerName.orEmpty()
                }
                val proxy = props.httpProxy
                if (proxy != null && !proxy.host.isNullOrBlank()) {
                    httpProxyHost = "${proxy.host}:${proxy.port}"
                }
            }
        }
        val userCaCount = runCatching {
            val ks = KeyStore.getInstance("AndroidCAStore")
            ks.load(null)
            var count = 0
            val aliases = ks.aliases()
            while (aliases.hasMoreElements()) {
                val alias = aliases.nextElement()
                if (alias.startsWith("user:", ignoreCase = true)) {
                    count++
                }
            }
            count
        }.getOrDefault(0)

        // 4 & 5. Camera / Mic / Overlay User Apps Audit
        var camApps = 0
        var micApps = 0
        var overlayApps = 0
        val sensorNames = mutableListOf<String>()
        runCatching {
            val pm = context.packageManager
            val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            for (pkg in packages) {
                val appInfo = pkg.applicationInfo ?: continue
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (isSystem || pkg.packageName == context.packageName) continue
                val perms = pkg.requestedPermissions ?: continue
                val flags = pkg.requestedPermissionsFlags ?: IntArray(perms.size)
                var hasCam = false
                var hasMic = false
                var hasOverlay = false
                for (i in perms.indices) {
                    val granted = i < flags.size &&
                        (flags[i] and android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                    when (perms[i]) {
                        Manifest.permission.CAMERA -> if (granted) hasCam = true
                        Manifest.permission.RECORD_AUDIO -> if (granted) hasMic = true
                        Manifest.permission.SYSTEM_ALERT_WINDOW -> hasOverlay = true
                    }
                }
                if (hasCam) camApps++
                if (hasMic) micApps++
                if (hasOverlay) overlayApps++
                if ((hasCam || hasMic) && sensorNames.size < 6) {
                    val label = runCatching { pm.getApplicationLabel(appInfo).toString() }
                        .getOrDefault(pkg.packageName)
                    sensorNames.add(label)
                }
            }
        }

        // 5b. Active Accessibility Services
        val accNames = runCatching {
            val raw = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
            raw.split(":")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { it.substringAfterLast("/").substringBefore("$") }
        }.getOrDefault(emptyList())

        // 6. Sideloaded / Unknown-Source App Integrity Audit
        val trustedStores = setOf(
            "com.android.vending",
            "com.google.android.feedback",
            "com.sec.android.app.samsungapps",
            "com.amazon.venezuela",
            "com.amazon.venezia",
            "com.huawei.appmarket"
        )
        var sideloadedCount = 0
        val sideloadedNames = mutableListOf<String>()
        runCatching {
            val pm = context.packageManager
            val packages = pm.getInstalledPackages(0)
            for (pkg in packages) {
                val appInfo = pkg.applicationInfo ?: continue
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (isSystem || pkg.packageName == context.packageName) continue
                val installer = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        pm.getInstallSourceInfo(pkg.packageName).installingPackageName
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getInstallerPackageName(pkg.packageName)
                    }
                }.getOrNull()
                if (installer.isNullOrBlank() || installer !in trustedStores) {
                    sideloadedCount++
                    if (sideloadedNames.size < 5) {
                        val label = runCatching { pm.getApplicationLabel(appInfo).toString() }
                            .getOrDefault(pkg.packageName)
                        sideloadedNames.add(label)
                    }
                }
            }
        }

        // 7. Bluetooth & NFC Wireless Radio Exposure Audit
        var bluetoothEnabled = false
        var wirelessRestricted = false
        runCatching {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = btManager?.adapter
            if (adapter != null) {
                bluetoothEnabled = adapter.isEnabled
            }
        }.onFailure {
            wirelessRestricted = true
        }
        val nfcEnabled = runCatching {
            NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
        }.getOrDefault(false)

        // 8. Device Encryption, Lock-Screen & Verified Boot Integrity
        val deviceLockSecure = runCatching {
            val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.isDeviceSecure == true
        }.getOrDefault(false)
        val storageEncrypted = runCatching {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val status = dpm?.storageEncryptionStatus ?: DevicePolicyManager.ENCRYPTION_STATUS_UNSUPPORTED
            status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE ||
                status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER ||
                status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY
        }.getOrDefault(false)
        val releaseKeysSigned = Build.TAGS?.contains("release-keys") == true

        var risks = 0
        if (clipSensitive != null) risks++
        if (adbEnabled) risks++
        if (!httpProxyHost.isNullOrBlank()) risks++
        if (userCaCount > 0) risks++
        if (accNames.isNotEmpty()) risks++
        if (sideloadedCount > 0) risks++
        if (!deviceLockSecure) risks++
        if (!releaseKeysSigned) risks++

        return AdvancedSecuritySnapshot(
            clipboardHasContent = clipHasContent,
            clipboardSensitiveType = clipSensitive,
            clipboardCharCount = clipChars,
            adbEnabled = adbEnabled,
            developerOptionsEnabled = devEnabled,
            usbConnected = usbConnected,
            privateDnsActive = privateDnsActive,
            privateDnsServer = privateDnsHost,
            httpProxyHost = httpProxyHost,
            userInstalledCaCount = userCaCount,
            cameraGrantedUserApps = camApps,
            micGrantedUserApps = micApps,
            sensorRiskAppNames = sensorNames,
            activeAccessibilityCount = accNames.size,
            activeAccessibilityNames = accNames,
            overlayCapableUserApps = overlayApps,
            sideloadedUserAppsCount = sideloadedCount,
            sideloadedAppNames = sideloadedNames,
            bluetoothEnabled = bluetoothEnabled,
            nfcEnabled = nfcEnabled,
            wirelessCheckRestricted = wirelessRestricted,
            deviceLockSecure = deviceLockSecure,
            storageEncrypted = storageEncrypted,
            releaseKeysSigned = releaseKeysSigned,
            overallRiskCount = risks,
            totalShields = 8,
            scannedAtMillis = System.currentTimeMillis()
        )
    }

    fun wipeClipboardNow(): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                cm.clearPrimaryClip()
            } else {
                cm.setPrimaryClip(ClipData.newPlainText("", ""))
            }
            true
        }.getOrDefault(false)
    }

    private fun detectSensitiveClipboard(text: String): String? {
        val compact = text.replace(" ", "").replace("-", "")
        val cardRegex = Regex("^\\d{13,19}$")
        val ibanRegex = Regex("^[A-Z]{2}\\d{2}[A-Z0-9]{11,30}$", RegexOption.IGNORE_CASE)
        val btcOrEthRegex = Regex("^(0x[a-fA-F0-9]{40}|bc1[a-zA-Z0-9]{25,62}|[13][a-km-zA-HJ-NP-Z1-9]{25,34})$")
        val jwtOrSecretRegex = Regex("(eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}|sk-[A-Za-z0-9]{20,}|ghp_[A-Za-z0-9]{20,})")
        return when {
            cardRegex.matches(compact) -> "PAYMENT_CARD"
            ibanRegex.matches(compact) -> "BANK_IBAN"
            btcOrEthRegex.matches(compact) -> "CRYPTO_WALLET"
            jwtOrSecretRegex.containsMatchIn(text) -> "API_TOKEN_OR_JWT"
            text.length in 10..48 && text.any { it.isDigit() } && text.any { it.isUpperCase() } &&
                text.any { !it.isLetterOrDigit() } && !text.contains(" ") -> "PASSWORD_CREDENTIAL"
            else -> null
        }
    }

    fun openDeveloperSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openNetworkPrivacySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSystemPrivacySettings() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.ACTION_PRIVACY_SETTINGS
        } else {
            Settings.ACTION_APPLICATION_SETTINGS
        }
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openAccessibilitySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSecuritySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openUnknownSourcesSettings() {
        runCatching {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS)
            }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            openSecuritySettings()
        }
    }

    fun openBluetoothSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
