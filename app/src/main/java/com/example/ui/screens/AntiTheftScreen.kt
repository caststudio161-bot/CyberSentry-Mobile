package com.example.ui.screens

import android.Manifest
import android.hardware.biometrics.BiometricPrompt
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.data.model.IntruderAuthMethod
import com.example.data.model.IntruderLog
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.PermissionWidgetState
import com.example.data.model.ProtectedDevice
import com.example.ui.components.CyberCard
import com.example.ui.components.FindMyRadarMap
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.launch
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AntiTheftScreen(
    failedAttempts: Int,
    alertEmail: String,
    emergencyPin: String,
    standardPin: String,
    standardPassword: String,
    standardPattern: String,
    lastPhotoUri: Uri?,
    intruderLogs: List<IntruderLog>,
    devices: List<ProtectedDevice>,
    selectedFindMyDeviceId: String?,
    liveLocation: LiveLocationSnapshot,
    permissionState: PermissionWidgetState,
    findMySoundActive: Boolean,
    lastFindMyPhotoUri: Uri?,
    lastFindMyVideoUri: Uri?,
    onSelectFindMyDevice: (String) -> Unit,
    onToggleLiveTrack: (ProtectedDevice?, Boolean) -> Unit,
    onToggleRemoteLock: (ProtectedDevice?, Boolean) -> Unit,
    onTriggerWipe: (ProtectedDevice) -> Unit,
    onToggleSoundAlarm: (ProtectedDevice?, Boolean) -> Unit,
    onCaptureCameraPhoto: (ProtectedDevice?, LifecycleOwner?) -> Unit,
    onPrepareVideoUri: suspend (ProtectedDevice?) -> Uri?,
    onVideoSaved: (ProtectedDevice?, Uri?, Boolean) -> Unit,
    onRefreshPermissions: () -> Unit,
    onVerifyAttempt: (IntruderAuthMethod, String, LifecycleOwner?, Boolean) -> Unit,
    onSaveCredentials: (String, String, String, String, String, Boolean) -> Unit,
    onDeleteIntruderLog: (IntruderLog) -> Unit = {},
    onClearAllIntruderLogs: (List<IntruderLog>) -> Unit = {},
    audioAlertsEnabled: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var selectedMethod by remember { mutableStateOf(IntruderAuthMethod.PIN) }
    var attemptInput by remember { mutableStateOf("") }

    var editEmail by remember(alertEmail) { mutableStateOf(alertEmail) }
    var editEmergencyPin by remember(emergencyPin) { mutableStateOf(emergencyPin) }
    var editStandardPin by remember(standardPin) { mutableStateOf(standardPin) }
    var editStandardPassword by remember(standardPassword) { mutableStateOf(standardPassword) }
    var editStandardPattern by remember(standardPattern) { mutableStateOf(standardPattern) }
    var editAudioAlerts by remember(audioAlertsEnabled) { mutableStateOf(audioAlertsEnabled) }

    var wipeConfirmDevice by remember { mutableStateOf<ProtectedDevice?>(null) }
    var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }

    val activeDevice = remember(devices, selectedFindMyDeviceId) {
        devices.firstOrNull { it.id == selectedFindMyDeviceId }
            ?: devices.firstOrNull()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val videoCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { saved ->
        onVideoSaved(activeDevice, pendingVideoUri, saved)
        pendingVideoUri = null
    }

    if (wipeConfirmDevice != null) {
        val dev = wipeConfirmDevice!!
        AlertDialog(
            onDismissRequest = { wipeConfirmDevice = null },
            title = { Text("${strings.remoteWipeConfirmTitle}: ${dev.name}", color = CyberCrimson) },
            text = {
                Text(
                    if (isPl) {
                        "Czy na pewno zdalnie wyczyścić dane urządzenia ${dev.name} (${dev.ownerName})?"
                    } else {
                        "Send remote wipe command to ${dev.name} (${dev.ownerName})?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        wipeConfirmDevice = null
                        onTriggerWipe(dev)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary)
                ) {
                    Text(strings.remoteWipeBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { wipeConfirmDevice = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.findMyHeader,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = "${strings.attemptsLabel}: $failedAttempts / 5",
                    color = when {
                        failedAttempts >= 5 -> CyberCrimson
                        failedAttempts >= 3 -> CyberAmber
                        else -> CyberCyan
                    }
                )
            }
        }

        // Find My Phone & Mama Live Track Hub Card
        item {
            val isLiveOn = activeDevice?.liveTrackEnabled == true || liveLocation.trackingActive
            val isLocked = activeDevice?.remoteLockActive == true
            val isSoundOn = activeDevice?.soundAlarmActive == true || findMySoundActive
            val hasGpsPermission = permissionState.fineLocationGranted || permissionState.coarseLocationGranted

            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isLocked) CyberCrimson else if (isLiveOn) CyberEmerald else CyberCyan
            ) {
                if (devices.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(devices, key = { it.id }) { dev ->
                            val isLocalThis = dev.id == "dev_primary_mobile" ||
                                (dev.platformEnum() == com.example.data.model.DevicePlatform.MOBILE &&
                                    dev.name.contains(android.os.Build.MODEL, ignoreCase = true))
                            val roleTag = if (isLocalThis) {
                                if (isPl) "[TO URZĄDZENIE]" else "[THIS DEVICE]"
                            } else {
                                if (isPl) "[ZDALNE]" else "[REMOTE]"
                            }
                            val label = "$roleTag ${dev.name}"
                            FilterChip(
                                selected = dev.id == activeDevice?.id,
                                onClick = { onSelectFindMyDevice(dev.id) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("findmy_device_chip_${dev.id}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isLocalThis) CyberCyan.copy(alpha = 0.22f) else CyberEmerald.copy(alpha = 0.22f),
                                    selectedLabelColor = if (isLocalThis) CyberCyan else CyberEmerald
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                FindMyRadarMap(
                    selectedDevice = activeDevice,
                    allDevices = devices,
                    liveLocation = liveLocation
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.GpsFixed, contentDescription = null, tint = if (isLiveOn) CyberEmerald else CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.findMyLiveTrackSwitch,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = activeDevice?.let { "${it.ownerName} • ${it.name}" } ?: "Phone",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isLiveOn,
                        onCheckedChange = { enabled ->
                            if (enabled && !hasGpsPermission) {
                                locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                            onToggleLiveTrack(activeDevice, enabled)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("findmy_live_track_switch"),
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                    )
                }

                if (!hasGpsPermission) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("findmy_grant_gps_button")
                    ) {
                        Icon(Icons.Filled.GpsFixed, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.findMyGrantLocationBtn, color = CyberAmber)
                    }
                }

                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onToggleRemoteLock(activeDevice, !isLocked) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("findmy_live_lock_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLocked) CyberEmerald else CyberCrimson,
                            contentColor = if (isLocked) CyberObsidian else CyberTextPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isLocked) strings.findMyUnlockBtn else strings.findMyLockBtn, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onToggleSoundAlarm(activeDevice, !isSoundOn) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("findmy_sound_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSoundOn) CyberAmber else CyberCyan,
                            contentColor = CyberObsidian
                        )
                    ) {
                        Icon(
                            imageVector = if (isSoundOn) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSoundOn) strings.findMyStopSoundBtn else strings.findMySoundBtn, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (!permissionState.cameraGranted) {
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            } else {
                                onCaptureCameraPhoto(activeDevice, lifecycleOwner)
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("findmy_camera_photo_button")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.findMyCameraPhotoBtn, color = CyberCyan)
                    }

                    OutlinedButton(
                        onClick = {
                            if (!permissionState.cameraGranted) {
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            } else {
                                scope.launch {
                                    val uri = onPrepareVideoUri(activeDevice)
                                    if (uri != null) {
                                        pendingVideoUri = uri
                                        videoCaptureLauncher.launch(uri)
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("findmy_camera_video_button")
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.findMyCameraVideoBtn, color = CyberViolet)
                    }

                    if (activeDevice != null) {
                        OutlinedButton(
                            onClick = { wipeConfirmDevice = activeDevice },
                            enabled = !activeDevice.wiped,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("findmy_wipe_button")
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.findMyWipeBtn, color = CyberCrimson)
                        }
                    }
                }

                if (lastFindMyPhotoUri != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${if (isPl) "Zdjęcie Find My zapisane" else "Find My Photo saved"}: $lastFindMyPhotoUri",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald
                    )
                }
                if (lastFindMyVideoUri != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${if (isPl) "Wideo Find My zapisane" else "Find My Video saved"}: $lastFindMyVideoUri",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }

        // Security Rules Summary + Camera Permission Request
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberAmber
            ) {
                Text(
                    text = strings.intruderRulesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.intruderRulesBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.testTag("grant_camera_intruder_button")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.grantCameraBtn, color = CyberCyan)
                }
                if (lastPhotoUri != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${strings.lastPhotoSavedLabel}: $lastPhotoUri",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald
                    )
                }
            }
        }

        // Interactive Lock Guard Console (PIN, Password, Pattern, Biometric/Face)
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.lockConsoleTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = CyberTextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IntruderAuthMethod.entries.forEach { method ->
                        val icon = when (method) {
                            IntruderAuthMethod.PIN -> Icons.Filled.Pin
                            IntruderAuthMethod.PASSWORD -> Icons.Filled.Password
                            IntruderAuthMethod.PATTERN -> Icons.Filled.Pattern
                            IntruderAuthMethod.BIOMETRIC -> Icons.Filled.Fingerprint
                        }
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = {
                                selectedMethod = method
                                attemptInput = ""
                            },
                            label = { Text(method.name, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                when (selectedMethod) {
                    IntruderAuthMethod.PIN, IntruderAuthMethod.PASSWORD -> {
                        OutlinedTextField(
                            value = attemptInput,
                            onValueChange = { attemptInput = it },
                            label = {
                                Text(
                                    if (selectedMethod == IntruderAuthMethod.PIN) strings.enterPinLabel else strings.enterPasswordLabel
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (selectedMethod == IntruderAuthMethod.PIN) KeyboardType.NumberPassword else KeyboardType.Password
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lock_guard_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onVerifyAttempt(selectedMethod, attemptInput, lifecycleOwner, false)
                                attemptInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verify_lock_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.verifyAccessBtn, fontWeight = FontWeight.Bold)
                        }
                    }

                    IntruderAuthMethod.PATTERN -> {
                        Text(
                            text = strings.patternHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        PatternLockPad(
                            onPatternCompleted = { drawn ->
                                onVerifyAttempt(IntruderAuthMethod.PATTERN, drawn, lifecycleOwner, false)
                            }
                        )
                    }

                    IntruderAuthMethod.BIOMETRIC -> {
                        Text(
                            text = strings.biometricHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        try {
                                            val prompt = BiometricPrompt.Builder(context)
                                                .setTitle(if (isPl) "CyberSentry Biometria / Face" else "CyberSentry Biometric / Face")
                                                .setSubtitle(if (isPl) "Potwierdź tożsamość" else "Confirm identity")
                                                .setNegativeButton(
                                                    strings.cancelBtn,
                                                    ContextCompat.getMainExecutor(context)
                                                ) { _, _ ->
                                                    onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "", lifecycleOwner, false)
                                                }
                                                .build()
                                            prompt.authenticate(
                                                CancellationSignal(),
                                                ContextCompat.getMainExecutor(context),
                                                object : BiometricPrompt.AuthenticationCallback() {
                                                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                                                        onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "OK", lifecycleOwner, true)
                                                    }

                                                    override fun onAuthenticationFailed() {
                                                        onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "", lifecycleOwner, false)
                                                    }

                                                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                                                        onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "", lifecycleOwner, false)
                                                    }
                                                }
                                            )
                                        } catch (_: Exception) {
                                            onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "", lifecycleOwner, false)
                                        }
                                    } else {
                                        onVerifyAttempt(IntruderAuthMethod.BIOMETRIC, "", lifecycleOwner, false)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                            ) {
                                Icon(Icons.Filled.Fingerprint, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.scanBiometricBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Emergency PIN & Anti-Theft Settings
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.emergencySettingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = CyberTextPrimary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = editEmergencyPin,
                    onValueChange = { editEmergencyPin = it },
                    label = { Text(strings.emergencyPinFieldLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberEmerald,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_emergency_pin_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editEmail,
                    onValueChange = { editEmail = it },
                    label = { Text(strings.alertEmailFieldLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editStandardPin,
                        onValueChange = { editStandardPin = it },
                        label = { Text(strings.standardPinFieldLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = editStandardPassword,
                        onValueChange = { editStandardPassword = it },
                        label = { Text(strings.standardPasswordFieldLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editStandardPattern,
                    onValueChange = { editStandardPattern = it },
                    label = { Text(strings.standardPatternFieldLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSurface.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPl) "Dźwiękowe efekty alarmowe (Audio Alerts)" else "Audio Alert Sound Effects (Malware/Intrusion)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPl) "Odtwarzaj sygnał dźwiękowy przy wykryciu zagrożenia" else "Play alert sound when malware threat or intrusion is intercepted",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                    Switch(
                        checked = editAudioAlerts,
                        onCheckedChange = { editAudioAlerts = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberEmerald, checkedTrackColor = CyberEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("audio_alerts_switch")
                    )
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveCredentials(
                            editEmail,
                            editEmergencyPin,
                            editStandardPin,
                            editStandardPassword,
                            editStandardPattern,
                            editAudioAlerts
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_antitheft_settings_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.saveSettingsBtn, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Intruder Incident Logs from Firestore
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.intruderLogTitle} (${intruderLogs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (intruderLogs.isNotEmpty()) {
                    TextButton(
                        onClick = { onClearAllIntruderLogs(intruderLogs) },
                        modifier = Modifier.testTag("clear_all_intruder_logs_btn")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPl) "Wyczyść historię" else "Clear History", color = CyberCrimson, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        items(intruderLogs, key = { it.id }) { log ->
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (log.flashAlarmTriggered) CyberCrimson else CyberAmber
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = if (log.flashAlarmTriggered) CyberCrimson else CyberAmber
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${if (isPl) "Próba" else "Attempt"} #${log.attemptCount} (${log.authMethod})",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "${if (isPl) "Galeria" else "Gallery"}: ${
                                    if (log.photoSavedToGallery) {
                                        if (isPl) "ZAPISANO" else "SAVED"
                                    } else {
                                        if (isPl) "BRAK" else "NONE"
                                    }
                                } • Email: ${log.emailDispatchedTo.ifBlank { "-" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = when {
                                log.disarmedWithEmergencyPin -> if (isPl) "ROZBROJONY" else "DISARMED"
                                log.flashAlarmTriggered -> "FLASH ALARM"
                                else -> if (isPl) "FOTO + MAIL" else "PHOTO + MAIL"
                            },
                            color = if (log.disarmedWithEmergencyPin) CyberEmerald else CyberCrimson
                        )
                        IconButton(
                            onClick = { onDeleteIntruderLog(log) },
                            modifier = Modifier.testTag("delete_intruder_log_${log.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = if (isPl) "Usuń wpis alarmu" else "Delete alarm history entry",
                                tint = CyberCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternLockPad(
    onPatternCompleted: (String) -> Unit
) {
    val selectedNodes = remember { mutableStateListOf<Int>() }
    var currentPointer by remember { mutableStateOf<Offset?>(null) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { start ->
                        selectedNodes.clear()
                        currentPointer = start
                        findHitNode(start, size.width.toFloat(), size.height.toFloat())?.let {
                            selectedNodes.add(it)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPointer = change.position
                        findHitNode(change.position, size.width.toFloat(), size.height.toFloat())?.let { node ->
                            if (node !in selectedNodes) selectedNodes.add(node)
                        }
                    },
                    onDragEnd = {
                        currentPointer = null
                        if (selectedNodes.isNotEmpty()) {
                            onPatternCompleted(selectedNodes.joinToString("-"))
                        }
                        selectedNodes.clear()
                    },
                    onDragCancel = {
                        currentPointer = null
                        selectedNodes.clear()
                    }
                )
            }
    ) {
        val centers = computeGridCenters(size.width, size.height)

        for (i in 0 until selectedNodes.size - 1) {
            val a = centers[selectedNodes[i]]
            val b = centers[selectedNodes[i + 1]]
            drawLine(
                color = CyberCyan,
                start = a,
                end = b,
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        val ptr = currentPointer
        if (ptr != null && selectedNodes.isNotEmpty()) {
            drawLine(
                color = CyberCyan.copy(alpha = 0.5f),
                start = centers[selectedNodes.last()],
                end = ptr,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        centers.forEachIndexed { idx, center ->
            val active = idx in selectedNodes
            drawCircle(
                color = if (active) CyberCyan.copy(alpha = 0.25f) else CyberBorder.copy(alpha = 0.35f),
                radius = 22.dp.toPx(),
                center = center
            )
            drawCircle(
                color = if (active) CyberCyan else CyberTextSecondary,
                radius = if (active) 9.dp.toPx() else 6.dp.toPx(),
                center = center
            )
        }
    }
}

private fun computeGridCenters(width: Float, height: Float): List<Offset> {
    val cols = 3
    val rows = 3
    val padX = width * 0.2f
    val padY = height * 0.18f
    val stepX = (width - 2 * padX) / (cols - 1)
    val stepY = (height - 2 * padY) / (rows - 1)
    return buildList {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                add(Offset(padX + c * stepX, padY + r * stepY))
            }
        }
    }
}

private fun findHitNode(point: Offset, width: Float, height: Float): Int? {
    val centers = computeGridCenters(width, height)
    val threshold = (minOf(width, height) * 0.14f)
    centers.forEachIndexed { idx, center ->
        if (hypot(point.x - center.x, point.y - center.y) <= threshold) {
            return idx
        }
    }
    return null
}
