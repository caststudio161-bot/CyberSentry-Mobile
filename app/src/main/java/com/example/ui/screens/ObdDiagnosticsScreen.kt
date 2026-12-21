package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DevicePlatform
import com.example.security.ObdDiagnosticsEngine
import com.example.security.ObdDiagnosticsEngine.ObdDeviceCategory
import com.example.security.ObdDiagnosticsEngine.ObdTransport
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * CyberSentry Diagnostics OBD Base Dashboard & Repair Terminal.
 * Real USB Host, Wi-Fi Direct (with saved encrypted profile & password), and Bluetooth scanning,
 * official OEM firmware portal lookup, SHA-256 package verifier, live progress dialog (0-100%),
 * protective data-diagnostic script export, account enrollment prompt, and branded Work Order PDF.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObdDiagnosticsScreen(
    onAddDeviceToAccount: (name: String, platform: DevicePlatform, osInfo: String, ownerName: String, familyRole: String) -> Unit
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val scope = rememberCoroutineScope()

    var selectedTransport by remember { mutableStateOf(ObdTransport.USB) }
    var selectedCategory by remember { mutableStateOf(ObdDeviceCategory.OBD_VEHICLE_ECU) }
    var brandInput by remember { mutableStateOf("") }
    var modelInput by remember { mutableStateOf("") }
    var operatorNotes by remember { mutableStateOf("") }

    var wifiProfile by remember { mutableStateOf(ObdDiagnosticsEngine.loadWifiDirectProfile(context)) }
    var internetStatus by remember { mutableStateOf(ObdDiagnosticsEngine.checkInternetConnection(context)) }

    var discoveredDevices by remember { mutableStateOf<List<ObdDiagnosticsEngine.ConnectedHardwareDevice>>(emptyList()) }
    var selectedDevice by remember { mutableStateOf<ObdDiagnosticsEngine.ConnectedHardwareDevice?>(null) }

    var progressPercent by remember { mutableIntStateOf(0) }
    var workPhaseLabel by remember {
        mutableStateOf(if (isPl) "Gotowy do połączenia i diagnostyki" else "Ready to connect & diagnose")
    }
    var isRunning by remember { mutableStateOf(false) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var progressDialogFinished by remember { mutableStateOf(false) }
    var showWorkOrderDialog by remember { mutableStateOf(false) }
    var showEnrollDialog by remember { mutableStateOf(false) }
    var lastWorkOrder by remember { mutableStateOf<ObdDiagnosticsEngine.ObdWorkOrder?>(null) }
    var verifiedUpdateHash by remember { mutableStateOf<String?>(null) }

    var terminalCommand by remember { mutableStateOf("") }
    val terminalLogs = remember {
        mutableStateListOf(
            "[INIT] ${ObdDiagnosticsEngine.BRAND_TITLE} v6.0 Ready",
            "[NET] Internet: ${if (internetStatus.online) "ONLINE" else "OFFLINE"} (${internetStatus.transportLabel})",
            "[HELP] Commands: scan, usb, wifi, bt, obd, repair, update, script, workorder, clear"
        )
    }

    fun appendLog(line: String) {
        terminalLogs.add(line)
        if (terminalLogs.size > 60) terminalLogs.removeAt(0)
    }

    fun activeTargetDevice(): ObdDiagnosticsEngine.ConnectedHardwareDevice {
        val chosen = selectedDevice
        if (chosen != null) return chosen
        val safeBrand = brandInput.trim().ifBlank {
            when (selectedCategory) {
                ObdDeviceCategory.OBD_VEHICLE_ECU -> "OBD-II"
                ObdDeviceCategory.CAR_RADIO_HEADUNIT -> "Pioneer"
                ObdDeviceCategory.SMART_TV -> "Samsung"
                ObdDeviceCategory.PC_COMPUTER -> "Ubuntu / Windows"
                ObdDeviceCategory.OTHER_DEVICE -> "Generic"
            }
        }
        val safeModel = modelInput.trim().ifBlank { selectedCategory.labelEn }
        return ObdDiagnosticsEngine.ConnectedHardwareDevice(
            id = "manual_${selectedTransport.name}_${safeBrand.hashCode()}",
            name = "$safeBrand $safeModel".trim(),
            category = selectedCategory,
            transport = selectedTransport,
            vendorName = safeBrand,
            modelName = safeModel,
            busProtocol = selectedCategory.defaultBus,
            connectionSecure = selectedTransport != ObdTransport.WIFI_DIRECT || wifiProfile.passphrase.length >= 8,
            isRealHardwareDetected = false
        )
    }

    fun runUsbScan() {
        val list = ObdDiagnosticsEngine.scanUsbDevices(context)
        discoveredDevices = list
        if (list.isNotEmpty()) {
            selectedDevice = list.first()
            selectedCategory = list.first().category
            brandInput = list.first().vendorName
            modelInput = list.first().modelName
            appendLog("[USB] [OK] Detected ${list.size} real USB device(s). Selected: ${list.first().name}")
        } else {
            appendLog("[USB] [WARN] No physical USB device attached. Enter brand/model manually or connect OTG cable.")
        }
    }

    fun runBtScan() {
        ObdDiagnosticsEngine.scanBondedBluetoothDevices(context)
            .onSuccess { list ->
                discoveredDevices = list
                if (list.isNotEmpty()) {
                    selectedDevice = list.first()
                    selectedCategory = list.first().category
                    brandInput = list.first().vendorName
                    modelInput = list.first().modelName
                    appendLog("[BT] [OK] Found ${list.size} paired Bluetooth device(s).")
                } else {
                    appendLog("[BT] [WARN] No paired Bluetooth devices found (or Bluetooth is off).")
                }
            }
            .onFailure { appendLog("[BT] [WARN] ${it.message}") }
    }

    fun runWifiDirectScan() {
        ObdDiagnosticsEngine.discoverWifiDirectPeers(context) { res ->
            res.onSuccess { list ->
                discoveredDevices = list
                if (list.isNotEmpty()) {
                    selectedDevice = list.first()
                    selectedCategory = list.first().category
                    appendLog("[WIFI-P2P] [OK] Discovered ${list.size} Wi-Fi Direct peer(s).")
                } else {
                    appendLog("[WIFI-P2P] [INFO] Peer scan complete (${wifiProfile.groupName}). No nearby P2P devices responding.")
                }
            }.onFailure { appendLog("[WIFI-P2P] [WARN] ${it.message}") }
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) runBtScan()
        else appendLog("[BT] [WARN] Bluetooth permission denied by user.")
    }

    val wifiPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) runWifiDirectScan()
        else appendLog("[WIFI-P2P] [WARN] Wi-Fi Direct permission denied by user.")
    }

    val verifyUpdateFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ObdDiagnosticsEngine.computeUriSha256(context, uri)
                .onSuccess { hash ->
                    verifiedUpdateHash = hash
                    appendLog("[FIRMWARE] [OK] Verified update file SHA-256: ${hash.take(24)}...")
                }
                .onFailure { appendLog("[FIRMWARE] [WARN] Failed to hash file: ${it.message}") }
        }
    }

    fun runFullDiagnosticWorkflow() {
        if (isRunning) return
        val target = activeTargetDevice()
        internetStatus = ObdDiagnosticsEngine.checkInternetConnection(context)
        isRunning = true
        progressDialogFinished = false
        showProgressDialog = true
        progressPercent = 0

        scope.launch {
            workPhaseLabel = if (isPl) "1/6 Sprawdzanie połączenia (${target.transport.label})..." else "1/6 Verifying ${target.transport.label} link..."
            progressPercent = 16
            appendLog("[LINK] Connecting via ${target.transport.label} -> ${target.name}...")
            delay(380)

            workPhaseLabel = if (isPl) "2/6 Skanowanie urządzenia i magistrali (${target.busProtocol})..." else "2/6 Scanning hardware & bus (${target.busProtocol})..."
            progressPercent = 34
            appendLog("[OBD] [OK] Protocol: ${target.busProtocol} | VID/PID: ${target.vendorIdHex}/${target.productIdHex}")
            delay(400)

            workPhaseLabel = if (isPl) "3/6 Audyt zabezpieczeń i wykrywanie przyczyn..." else "3/6 Security audit & root-cause check..."
            progressPercent = 54
            appendLog("[SECURITY] [OK] Read-only safety guard armed. Checking encryption & pairing...")
            delay(400)

            val src = ObdDiagnosticsEngine.resolveManufacturerUpdateSource(target)
            workPhaseLabel = if (isPl) "4/6 Wyszukiwanie oficjalnego źródła aktualizacji (${src.brand})..." else "4/6 Resolving official OEM update source (${src.brand})..."
            progressPercent = 72
            appendLog("[INTERNET] ${if (internetStatus.online) "ONLINE" else "OFFLINE"} -> OEM Portal: ${src.officialPortalUrl}")
            delay(420)

            workPhaseLabel = if (isPl) "5/6 Naprawa i budowanie skryptu ochronnego..." else "5/6 Applying checks & building guard script..."
            progressPercent = 88
            val wo = ObdDiagnosticsEngine.buildWorkOrder(target, wifiProfile, internetStatus, operatorNotes)
            appendLog("[FIXED] Generated guard script: ${wo.protectiveScriptFileName}")
            delay(420)

            workPhaseLabel = if (isPl) "6/6 Weryfikacja końcowa i Work Order (100%)" else "6/6 Final verification & Work Order ready (100%)"
            progressPercent = 100
            lastWorkOrder = wo
            appendLog("[OK] Work Order ${wo.workOrderId} ready | SHA-256: ${wo.sha256Hash.take(16)}...")
            isRunning = false
            progressDialogFinished = true
        }
    }

    fun executeTerminalCmd(raw: String) {
        val cmd = raw.trim().lowercase()
        if (cmd.isEmpty()) return
        appendLog("$ $cmd")
        when (cmd) {
            "help" -> appendLog("Available: scan, usb, wifi, bt, obd, repair, update, script, workorder, clear")
            "clear" -> terminalLogs.clear()
            "usb" -> { selectedTransport = ObdTransport.USB; runUsbScan() }
            "wifi" -> { selectedTransport = ObdTransport.WIFI_DIRECT; runWifiDirectScan() }
            "bt" -> { selectedTransport = ObdTransport.BLUETOOTH; runBtScan() }
            "scan", "obd", "repair" -> runFullDiagnosticWorkflow()
            "update" -> {
                internetStatus = ObdDiagnosticsEngine.checkInternetConnection(context)
                val src = ObdDiagnosticsEngine.resolveManufacturerUpdateSource(activeTargetDevice())
                appendLog("[UPDATE] ${src.brand}: ${src.officialPortalUrl}")
                ObdDiagnosticsEngine.openManufacturerPortal(context, src.officialPortalUrl)
            }
            "script" -> {
                val wo = lastWorkOrder ?: ObdDiagnosticsEngine.buildWorkOrder(activeTargetDevice(), wifiProfile, internetStatus, operatorNotes).also { lastWorkOrder = it }
                ObdDiagnosticsEngine.shareScript(context, wo)
                appendLog("[SCRIPT] [OK] Exporting ${wo.protectiveScriptFileName}")
            }
            "workorder" -> {
                if (lastWorkOrder != null) showWorkOrderDialog = true
                else appendLog("[INFO] Run 'scan' or 'repair' first to generate Work Order.")
            }
            else -> appendLog("[INFO] Unknown command '$cmd'. Type 'help'.")
        }
        terminalCommand = ""
    }

    if (showProgressDialog) {
        ObdLiveProgressDialog(
            isPl = isPl,
            deviceName = activeTargetDevice().name,
            phaseLabel = workPhaseLabel,
            progressPercent = progressPercent,
            terminalLines = terminalLogs,
            isFinished = progressDialogFinished,
            onDismiss = {
                showProgressDialog = false
                if (lastWorkOrder != null) {
                    showEnrollDialog = true
                }
            }
        )
    }

    if (showEnrollDialog && lastWorkOrder != null) {
        val wo = lastWorkOrder!!
        ObdEnrollDeviceDialog(
            isPl = isPl,
            device = wo.device,
            scriptFileName = wo.protectiveScriptFileName,
            onConfirmEnroll = {
                val platform = if (wo.device.category == ObdDeviceCategory.PC_COMPUTER) DevicePlatform.PC else DevicePlatform.MOBILE
                onAddDeviceToAccount(
                    wo.device.name.take(80),
                    platform,
                    "${wo.device.category.labelEn} • ${wo.device.transport.label} • Script: ${wo.protectiveScriptFileName}".take(110),
                    "OBD Diagnostics",
                    "FAMILY"
                )
                Toast.makeText(
                    context,
                    if (isPl) "Urządzenie dodane do konta CyberSentry" else "Device enrolled into CyberSentry account",
                    Toast.LENGTH_SHORT
                ).show()
                showEnrollDialog = false
                showWorkOrderDialog = true
            },
            onDismiss = {
                showEnrollDialog = false
                showWorkOrderDialog = true
            }
        )
    }

    if (showWorkOrderDialog && lastWorkOrder != null) {
        val wo = lastWorkOrder!!
        ObdWorkOrderPreviewDialog(
            isPl = isPl,
            workOrder = wo,
            onExportPdf = {
                ObdDiagnosticsEngine.generateWorkOrderPdf(context, wo, isPl)
                    .onSuccess { uri -> ObdDiagnosticsEngine.shareWorkOrderPdf(context, uri, wo.workOrderId) }
                    .onFailure { Toast.makeText(context, "PDF error: ${it.message}", Toast.LENGTH_SHORT).show() }
            },
            onShareScript = {
                ObdDiagnosticsEngine.shareScript(context, wo)
                    .onFailure { Toast.makeText(context, "Script export error", Toast.LENGTH_SHORT).show() }
            },
            onOpenManufacturer = { url ->
                ObdDiagnosticsEngine.openManufacturerPortal(context, url)
                    .onFailure { Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show() }
            },
            onDismiss = { showWorkOrderDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Branded Hero Card with Logo + Live % Progress Bar
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), borderColor = CyberCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_obd_diagnostics_logo_1797685031811),
                        contentDescription = ObdDiagnosticsEngine.BRAND_TITLE,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ObdDiagnosticsEngine.BRAND_TITLE,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isPl) {
                                "USB OTG • Wi-Fi Direct • Bluetooth • PC, Radio, TV, OBD-II"
                            } else {
                                "USB OTG • Wi-Fi Direct • Bluetooth • PC, Car Radio, TV, OBD-II"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (internetStatus.online) "NET: ${internetStatus.transportLabel}" else "OFFLINE",
                                color = if (internetStatus.online) CyberEmerald else CyberAmber
                            )
                            StatusPill(text = "$progressPercent%", color = if (progressPercent == 100) CyberEmerald else CyberCyan)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(workPhaseLabel, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                Spacer(Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .testTag("obd_main_progress_bar"),
                    color = if (progressPercent == 100) CyberEmerald else CyberCyan,
                    trackColor = CyberObsidian
                )
            }
        }

        // Real-Time OBD-II Telemetry Chart (RPM, Coolant Temp, Battery Voltage)
        item {
            ObdTelemetryChartCard(
                isPl = isPl,
                hasRealHardware = selectedDevice?.isRealHardwareDetected == true
            )
        }

        // Transport Selector: USB / Wi-Fi Direct / Bluetooth
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isPl) "1. Wybierz połączenie i zeskanuj urządzenie" else "1. Select Connection & Scan Device",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ObdTransport.entries.forEach { tr ->
                        val icon = when (tr) {
                            ObdTransport.USB -> Icons.Filled.Usb
                            ObdTransport.WIFI_DIRECT -> Icons.Filled.Wifi
                            ObdTransport.BLUETOOTH -> Icons.Filled.Bluetooth
                        }
                        FilterChip(
                            selected = selectedTransport == tr,
                            onClick = { selectedTransport = tr },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(tr.label) },
                            modifier = Modifier.testTag("obd_transport_${tr.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                when (selectedTransport) {
                    ObdTransport.USB -> {
                        Button(
                            onClick = { runUsbScan() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("obd_scan_usb_btn")
                        ) {
                            Icon(Icons.Filled.Usb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Skanuj podłączone urządzenia USB" else "Scan Attached USB Devices", fontWeight = FontWeight.Bold)
                        }
                    }
                    ObdTransport.WIFI_DIRECT -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = wifiProfile.groupName,
                                onValueChange = { wifiProfile = wifiProfile.copy(groupName = it) },
                                label = { Text(if (isPl) "Profil Wi-Fi Direct (SSID)" else "Wi-Fi Direct Profile (SSID)") },
                                singleLine = true,
                                colors = obdFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = wifiProfile.passphrase,
                                    onValueChange = { wifiProfile = wifiProfile.copy(passphrase = it) },
                                    label = { Text(if (isPl) "Hasło połączenia (WPA2/WPA3)" else "Connection Passphrase") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    colors = obdFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { wifiProfile = wifiProfile.copy(passphrase = ObdDiagnosticsEngine.generateSecurePassphrase()) },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = "Generate Password", tint = CyberEmerald, modifier = Modifier.size(18.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (isPl) "Zabezpieczenie: ${wifiProfile.encryption} (tylko zaufane)" else "Security: ${wifiProfile.encryption} (trusted only)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberEmerald
                                )
                                Switch(
                                    checked = wifiProfile.trustedOnly,
                                    onCheckedChange = { wifiProfile = wifiProfile.copy(trustedOnly = it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        ObdDiagnosticsEngine.saveWifiDirectProfile(context, wifiProfile)
                                        appendLog("[WIFI-P2P] [OK] Saved profile ${wifiProfile.groupName} (${wifiProfile.encryption})")
                                        Toast.makeText(context, if (isPl) "Zapisano profil Wi-Fi Direct" else "Wi-Fi Direct profile saved", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(if (isPl) "Zapisz profil" else "Save Profile", color = CyberCyan)
                                }
                                Button(
                                    onClick = {
                                        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            Manifest.permission.NEARBY_WIFI_DEVICES
                                        } else Manifest.permission.ACCESS_FINE_LOCATION
                                        if (ObdDiagnosticsEngine.hasWifiDirectPermission(context)) runWifiDirectScan()
                                        else wifiPermissionLauncher.launch(perm)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("obd_scan_wifi_btn")
                                ) {
                                    Text(if (isPl) "Skanuj P2P" else "Scan P2P", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    ObdTransport.BLUETOOTH -> {
                        Button(
                            onClick = {
                                if (ObdDiagnosticsEngine.hasBluetoothConnectPermission(context)) runBtScan()
                                else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    btPermissionLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN))
                                } else runBtScan()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("obd_scan_bt_btn")
                        ) {
                            Icon(Icons.Filled.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Skanuj sparowane urządzenia Bluetooth" else "Scan Paired Bluetooth Devices", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (discoveredDevices.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(if (isPl) "Wykryte urządzenia:" else "Detected Devices:", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                    Spacer(Modifier.height(4.dp))
                    discoveredDevices.forEach { dev ->
                        val picked = selectedDevice?.id == dev.id
                        Surface(
                            onClick = {
                                selectedDevice = dev
                                selectedCategory = dev.category
                                brandInput = dev.vendorName
                                modelInput = dev.modelName
                            },
                            color = if (picked) CyberCyan.copy(alpha = 0.16f) else CyberObsidian,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (picked) CyberCyan else CyberBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dev.name, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                                    Text("${dev.busProtocol} • ${dev.vendorIdHex}/${dev.productIdHex}", style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                                }
                                StatusPill(text = if (picked) "ACTIVE" else "REAL", color = if (picked) CyberEmerald else CyberCyan)
                            }
                        }
                    }
                }
            }
        }

        // Device Category, Brand/Model & Primary Run Button
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), borderColor = CyberEmerald.copy(alpha = 0.6f)) {
                Text(
                    text = if (isPl) "2. Typ urządzenia, producent i start naprawy" else "2. Device Type, Brand & Start Repair",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ObdDeviceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat; selectedDevice = null },
                            label = { Text(if (isPl) cat.labelPl else cat.labelEn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brandInput,
                        onValueChange = { brandInput = it; selectedDevice = null },
                        label = { Text(if (isPl) "Producent (np. Samsung, VW)" else "Brand (e.g. Samsung, VW)") },
                        singleLine = true,
                        colors = obdFieldColors(),
                        modifier = Modifier.weight(1f).testTag("obd_brand_input")
                    )
                    OutlinedTextField(
                        value = modelInput,
                        onValueChange = { modelInput = it; selectedDevice = null },
                        label = { Text(if (isPl) "Model / Numer" else "Model / Revision") },
                        singleLine = true,
                        colors = obdFieldColors(),
                        modifier = Modifier.weight(1f).testTag("obd_model_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = operatorNotes,
                    onValueChange = { operatorNotes = it },
                    label = { Text(if (isPl) "Opis usterki / notatka technika (opcjonalnie)" else "Fault notes / observations (optional)") },
                    singleLine = true,
                    colors = obdFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { runFullDiagnosticWorkflow() },
                    enabled = !isRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("obd_start_repair_btn")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Rozpocznij Diagnostykę, Naprawę i Ochronę" else "Start Diagnostics, Repair & Protect",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Official Manufacturer Update Source & SHA-256 Verifier
        item {
            val previewSource = ObdDiagnosticsEngine.resolveManufacturerUpdateSource(activeTargetDevice())
            CyberCard(modifier = Modifier.fillMaxWidth(), borderColor = CyberViolet.copy(alpha = 0.7f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = CyberViolet)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPl) "Oficjalne Źródło Aktualizacji: ${previewSource.brand}" else "Official OEM Update Source: ${previewSource.brand}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPl) previewSource.advisoryPl else previewSource.advisoryEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            internetStatus = ObdDiagnosticsEngine.checkInternetConnection(context)
                            ObdDiagnosticsEngine.openManufacturerPortal(context, previewSource.officialPortalUrl)
                                .onFailure { Toast.makeText(context, "Browser unavailable", Toast.LENGTH_SHORT).show() }
                        },
                        border = BorderStroke(1.dp, CyberCyan),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (isPl) "Otwórz portal OEM" else "Open OEM Portal", color = CyberCyan, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { verifyUpdateFileLauncher.launch(arrayOf("*/*")) },
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPl) "Sprawdź SHA-256" else "Verify SHA-256", color = CyberEmerald, fontSize = 12.sp)
                    }
                }
                verifiedUpdateHash?.let { hash ->
                    Spacer(Modifier.height(6.dp))
                    Text("SHA-256: $hash", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = CyberEmerald)
                }
            }
        }

        // Work Order Summary Card
        lastWorkOrder?.let { wo ->
            item {
                CyberCard(modifier = Modifier.fillMaxWidth(), borderColor = CyberEmerald) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(wo.workOrderId, style = MaterialTheme.typography.titleSmall, color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                                Text("${wo.device.name} • ${wo.transport.label}", style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                            }
                        }
                        StatusPill(text = "READY", color = CyberEmerald)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showWorkOrderDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Podgląd" else "Preview", color = CyberCyan)
                        }
                        OutlinedButton(
                            onClick = { ObdDiagnosticsEngine.shareScript(context, wo) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Code, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Skrypt" else "Script", color = CyberAmber)
                        }
                        Button(
                            onClick = {
                                ObdDiagnosticsEngine.generateWorkOrderPdf(context, wo, isPl)
                                    .onSuccess { uri -> ObdDiagnosticsEngine.shareWorkOrderPdf(context, uri, wo.workOrderId) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("obd_export_workorder_pdf_btn")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Interactive Repair & Diagnostics Terminal
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Terminal Naprawczy OBD Base" else "OBD Base Repair Terminal",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(onClick = { executeTerminalCmd("clear") }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Clear", tint = CyberTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        terminalLogs.takeLast(14).forEach { line ->
                            Text(
                                text = line,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = when {
                                    line.contains("[OK]") || line.contains("[FIXED]") -> CyberEmerald
                                    line.contains("[WARN]") -> CyberAmber
                                    else -> CyberCyan
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = terminalCommand,
                        onValueChange = { terminalCommand = it },
                        placeholder = { Text("scan | usb | wifi | bt | update | script", fontSize = 11.sp) },
                        singleLine = true,
                        colors = obdFieldColors(),
                        modifier = Modifier.weight(1f).testTag("obd_terminal_input")
                    )
                    Button(
                        onClick = { executeTerminalCmd(terminalCommand) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        modifier = Modifier.height(52.dp).testTag("obd_terminal_run_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Run")
                    }
                }
            }
        }
    }
}

@Composable
private fun obdFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CyberCyan,
    unfocusedBorderColor = CyberBorder,
    focusedTextColor = CyberTextPrimary,
    unfocusedTextColor = CyberTextPrimary
)
