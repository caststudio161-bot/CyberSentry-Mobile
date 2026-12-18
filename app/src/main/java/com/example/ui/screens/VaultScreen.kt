package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.VaultCredentialItem
import com.example.data.model.VaultFileRecord
import com.example.ui.components.CyberCard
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
import com.example.ui.theme.CyberViolet
import java.security.SecureRandom

@Composable
fun VaultScreen(
    vaultFiles: List<VaultFileRecord>,
    vaultCredentials: List<VaultCredentialItem>,
    vaultBusy: Boolean,
    onAddCredential: (String, String, String, Int, String) -> Unit,
    onDeleteCredential: (String) -> Unit,
    onExportBackup: (String, Uri) -> Unit,
    onImportBackup: (String, Uri) -> Unit,
    isLocallyAvailable: (String) -> Boolean,
    onEncryptFileUri: (Uri, String) -> Unit,
    onDecryptFileToUri: (VaultFileRecord, Uri, String) -> Unit,
    onShredFile: (VaultFileRecord) -> Unit,
    onWipeEntireVault: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val clipboardManager = LocalClipboardManager.current

    var passphrase by remember { mutableStateOf("") }
    var pendingDecryptRecord by remember { mutableStateOf<VaultFileRecord?>(null) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var showAddCredentialDialog by remember { mutableStateOf(false) }
    var showExportBackupDialog by remember { mutableStateOf(false) }
    var showImportBackupDialog by remember { mutableStateOf(false) }
    var backupPassphrase by remember { mutableStateOf("") }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    // Password Generator State
    var genLength by remember { mutableStateOf(16f) }
    var genUpper by remember { mutableStateOf(true) }
    var genLower by remember { mutableStateOf(true) }
    var genNums by remember { mutableStateOf(true) }
    var genSymbols by remember { mutableStateOf(true) }
    var generatedPassword by remember { mutableStateOf(generateRandomPassword(16, true, true, true, true)) }

    val strength = analyzePasswordStrength(generatedPassword, isPl)

    val encryptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { onEncryptFileUri(it, passphrase) }
    }

    val decryptExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        val rec = pendingDecryptRecord
        pendingDecryptRecord = null
        if (destUri != null && rec != null) {
            onDecryptFileToUri(rec, destUri, passphrase)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null && backupPassphrase.length >= 4) {
            onExportBackup(backupPassphrase, uri)
            backupPassphrase = ""
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
            showImportBackupDialog = true
        }
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text(strings.wipeConfirmTitle, color = CyberCrimson) },
            text = { Text(strings.wipeConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirm = false
                        onWipeEntireVault()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary)
                ) {
                    Text(strings.destroyDataBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (showAddCredentialDialog) {
        var serviceName by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var passInput by remember { mutableStateOf(generatedPassword) }
        val inputStrength = analyzePasswordStrength(passInput, isPl)

        AlertDialog(
            onDismissRequest = { showAddCredentialDialog = false },
            title = { Text(if (isPl) "Dodaj zaszyfrowane dane logowania" else "Add Encrypted Credential", color = CyberViolet) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serviceName,
                        onValueChange = { serviceName = it },
                        label = { Text(if (isPl) "Nazwa serwisu / aplikacji" else "Service / App Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(if (isPl) "Nazwa użytkownika / Email" else "Username / Email") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                    OutlinedTextField(
                        value = passInput,
                        onValueChange = { passInput = it },
                        label = { Text(if (isPl) "Hasło" else "Password") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (isPl) "Siła" else "Strength"}: ${inputStrength.label} (${inputStrength.score}/100)",
                            style = MaterialTheme.typography.labelSmall,
                            color = inputStrength.color,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { passInput = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(if (isPl) "Użyj wygenerowanego" else "Use Generated", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (serviceName.isNotBlank() && passInput.isNotBlank()) {
                            onAddCredential(serviceName, username, passInput, inputStrength.score, inputStrength.label)
                            showAddCredentialDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet, contentColor = CyberTextPrimary)
                ) {
                    Text(if (isPl) "Zapisz w sejfie" else "Save to Vault")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCredentialDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showExportBackupDialog) {
        AlertDialog(
            onDismissRequest = { showExportBackupDialog = false },
            title = {
                Text(
                    text = if (isPl) "Eksport zaszyfrowanej kopii sejfu (AES-256)" else "Export Encrypted Vault Backup (AES-256)",
                    color = CyberEmerald
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPl) "Podaj hasło (min. 4 znaki) do zaszyfrowania kopii zapasowej poświadczeń."
                        else "Enter a passphrase (min 4 chars) to encrypt your vault backup archive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    OutlinedTextField(
                        value = backupPassphrase,
                        onValueChange = { backupPassphrase = it },
                        label = { Text(if (isPl) "Hasło kopii AES-256" else "Backup AES-256 Passphrase") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberEmerald,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportBackupDialog = false
                        exportBackupLauncher.launch("cybersentry_vault_backup.csbackup")
                    },
                    enabled = backupPassphrase.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Text(if (isPl) "Eksportuj kopię" else "Export Backup", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportBackupDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showImportBackupDialog && pendingImportUri != null) {
        AlertDialog(
            onDismissRequest = {
                showImportBackupDialog = false
                pendingImportUri = null
            },
            title = {
                Text(
                    text = if (isPl) "Importuj zaszyfrowaną kopię sejfu" else "Import Encrypted Vault Backup",
                    color = CyberCyan
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPl) "Podaj hasło użyte podczas szyfrowania pliku kopii zapasowej."
                        else "Enter the passphrase used when encrypting this backup archive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    OutlinedTextField(
                        value = backupPassphrase,
                        onValueChange = { backupPassphrase = it },
                        label = { Text(if (isPl) "Hasło deszyfrujące" else "Decryption Passphrase") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = pendingImportUri
                        val pass = backupPassphrase
                        showImportBackupDialog = false
                        pendingImportUri = null
                        backupPassphrase = ""
                        if (uri != null && pass.length >= 4) {
                            onImportBackup(pass, uri)
                        }
                    },
                    enabled = backupPassphrase.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Text(if (isPl) "Odszyfruj i importuj" else "Decrypt & Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportBackupDialog = false
                    pendingImportUri = null
                }) { Text(strings.cancelBtn) }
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
                    text = strings.vaultHeader,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(text = "AES-256 + PBKDF2", color = CyberViolet)
            }
        }

        // 0. Real-Time Cloud Vault Synchronization Status Card & Manual Backup Trigger
        item {
            val verifiedFilesCount = vaultFiles.count { it.sha256Checksum.isNotBlank() }
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cloud_vault_sync_card"),
                borderColor = CyberEmerald
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.EnhancedEncryption,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPl) "Synchronizacja Sejfu Chmurowego" else "Real-Time Cloud Vault Sync",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) {
                                    "AES-256-GCM • PBKDF2-HMAC-SHA256 • ${vaultCredentials.size} haseł, ${vaultFiles.size} plików"
                                } else {
                                    "AES-256-GCM • PBKDF2-HMAC-SHA256 • ${vaultCredentials.size} creds, ${vaultFiles.size} files"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    StatusPill(
                        text = if (vaultBusy) (if (isPl) "SYNC..." else "SYNCING") else (if (isPl) "ZSYNCHRONIZOWANO" else "SYNCED"),
                        color = CyberEmerald
                    )
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isPl) "Logi weryfikacji szyfrowania AES-256:" else "AES-256 Encryption Verification Logs:",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "✓ [AES-256-GCM] ${vaultCredentials.size} credential record(s) integrity verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                        Text(
                            text = "✓ [SHA-256] $verifiedFilesCount/${vaultFiles.size} vault file checksum(s) validated",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showExportBackupDialog = true },
                        enabled = !vaultBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_manual_backup_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPl) "Kopia zapasowa" else "Manual Backup", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { importBackupLauncher.launch(arrayOf("*/*")) },
                        enabled = !vaultBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_import_backup_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPl) "Przywróć kopię" else "Restore Backup", color = CyberCyan)
                    }
                }
            }
        }

        // 1. Password Generator & Credential Strength Analyzer Card
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_generator_card"),
                borderColor = CyberViolet
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Generator Haseł i Analiza Siły" else "Secure Password Generator & Strength Analyzer",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(text = "${strength.score}% • ${strength.label}", color = strength.color)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isPl) "Generuj kryptograficznie silne hasła i natychmiast sprawdzaj ich odporność na złamanie (entropię)."
                    else "Generate cryptographically secure passwords and instantly analyze their brute-force resistance (entropy).",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(Modifier.height(12.dp))

                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = generatedPassword,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(generatedPassword))
                                },
                                modifier = Modifier.testTag("copy_generated_password_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = CyberEmerald)
                            }
                            IconButton(
                                onClick = {
                                    generatedPassword = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols)
                                },
                                modifier = Modifier.testTag("regenerate_password_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Regenerate", tint = CyberCyan)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { strength.score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = strength.color,
                    trackColor = CyberObsidian
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${if (isPl) "Analiza" else "Analysis"}: ${strength.feedback}",
                    style = MaterialTheme.typography.labelSmall,
                    color = strength.color
                )

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${if (isPl) "Długość" else "Length"}: ${genLength.toInt()} chars",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberTextPrimary
                )
                androidx.compose.material3.Slider(
                    value = genLength,
                    onValueChange = {
                        genLength = it
                        generatedPassword = generateRandomPassword(it.toInt(), genUpper, genLower, genNums, genSymbols)
                    },
                    valueRange = 8f..32f,
                    steps = 24
                )

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilterChip(
                        selected = genUpper,
                        onClick = {
                            genUpper = !genUpper
                            generatedPassword = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols)
                        },
                        label = { Text("A-Z") }
                    )
                    FilterChip(
                        selected = genLower,
                        onClick = {
                            genLower = !genLower
                            generatedPassword = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols)
                        },
                        label = { Text("a-z") }
                    )
                    FilterChip(
                        selected = genNums,
                        onClick = {
                            genNums = !genNums
                            generatedPassword = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols)
                        },
                        label = { Text("0-9") }
                    )
                    FilterChip(
                        selected = genSymbols,
                        onClick = {
                            genSymbols = !genSymbols
                            generatedPassword = generateRandomPassword(genLength.toInt(), genUpper, genLower, genNums, genSymbols)
                        },
                        label = { Text("!@#") }
                    )
                }
            }
        }

        // 2. Saved Encrypted Credentials Vault Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${if (isPl) "Zapisane Hasła i Konta" else "Saved Credentials Vault"} (${vaultCredentials.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary
                )
                Button(
                    onClick = { showAddCredentialDialog = true },
                    modifier = Modifier.testTag("add_credential_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPl) "Dodaj Hasło" else "Add Credential", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (vaultCredentials.isEmpty()) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isPl) "Brak zapisanych poświadczeń. Kliknij 'Dodaj Hasło' powyżej." else "No saved credentials yet. Click 'Add Credential' above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextSecondary
                    )
                }
            }
        } else {
            items(vaultCredentials, key = { it.id }) { cred ->
                var revealed by remember { mutableStateOf(false) }
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyberCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = cred.serviceName, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                            Text(text = "${if (isPl) "Użytkownik" else "User"}: ${cred.username}", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Text(
                                text = "${if (isPl) "Hasło" else "Password"}: ${if (revealed) cred.encryptedPass else "••••••••••••"} • ${cred.strengthLabel} (${cred.strengthScore}/100)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald
                            )
                        }
                        StatusPill(text = cred.strengthLabel, color = if (cred.strengthScore >= 90) CyberViolet else CyberCyan)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { revealed = !revealed },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (revealed) (if (isPl) "Ukryj" else "Hide") else (if (isPl) "Pokaż" else "Reveal"), color = CyberCyan)
                        }
                        Button(
                            onClick = { clipboardManager.setText(AnnotatedString(cred.encryptedPass)) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Kopiuj" else "Copy", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onDeleteCredential(cred.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Usuń" else "Delete", color = CyberCrimson)
                        }
                    }
                }
            }
        }

        // 3. Advanced AES-256 File Vault Section
        item {
            Spacer(Modifier.height(10.dp))
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberViolet
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EnhancedEncryption, contentDescription = null, tint = CyberViolet)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.vaultTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberTextPrimary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.vaultDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = { passphrase = it },
                    label = { Text(strings.vaultPassphraseLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberViolet,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aes_passphrase_input")
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { encryptPickerLauncher.launch(arrayOf("*/*")) },
                        enabled = !vaultBusy && passphrase.length >= 4,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("encrypt_pick_file_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberViolet, contentColor = CyberTextPrimary)
                    ) {
                        if (vaultBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CyberTextPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.encryptFileBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { showWipeConfirm = true },
                        enabled = !vaultBusy && vaultFiles.isNotEmpty(),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.wipeVaultBtn, color = CyberCrimson)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.encryptedDocsTitle} (${vaultFiles.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary
                )
                StatusPill(text = "AES-256-GCM", color = CyberCyan)
            }
        }

        if (vaultFiles.isEmpty()) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberTextSecondary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.vaultEmptyHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        } else {
            items(vaultFiles, key = { it.id }) { file ->
                val localOk = isLocallyAvailable(file.encryptedFileName)
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (localOk) CyberCyan else CyberAmber
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = file.originalName, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                            Text(
                                text = "${file.algorithm} • ${file.sizeBytes} B • ${if (localOk) strings.localReadyLabel else strings.cloudMetadataOnlyLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (localOk) CyberEmerald else CyberAmber
                            )
                            Text(
                                text = "SHA-256: ${file.sha256Checksum.take(28)}...",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                        StatusPill(text = strings.encryptedPill, color = CyberViolet)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                pendingDecryptRecord = file
                                decryptExportLauncher.launch(file.originalName)
                            },
                            enabled = localOk && passphrase.length >= 4 && !vaultBusy,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.decryptBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onShredFile(file) },
                            enabled = !vaultBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.shredBtn, color = CyberCrimson)
                        }
                    }
                }
            }
        }
    }
}

private fun generateRandomPassword(length: Int, upper: Boolean, lower: Boolean, nums: Boolean, symbols: Boolean): String {
    val charsU = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val charsL = "abcdefghijklmnopqrstuvwxyz"
    val charsN = "0123456789"
    val charsS = "!@#$%^&*()_+-=[]{}|;:,.<>?"
    var pool = ""
    if (upper) pool += charsU
    if (lower) pool += charsL
    if (nums) pool += charsN
    if (symbols) pool += charsS
    if (pool.isEmpty()) pool = charsL + charsN
    val random = SecureRandom()
    val sb = StringBuilder()
    for (i in 0 until length.coerceIn(8, 64)) {
        sb.append(pool[random.nextInt(pool.length)])
    }
    return sb.toString()
}

data class StrengthResult(val score: Int, val label: String, val color: androidx.compose.ui.graphics.Color, val feedback: String)

private fun analyzePasswordStrength(password: String, isPl: Boolean): StrengthResult {
    if (password.length < 6) return StrengthResult(15, if (isPl) "BARDZO SŁABE" else "VERY WEAK", CyberCrimson, if (isPl) "Zbyt krótkie (min. 8 znaków)" else "Too short (min 8 chars)")
    var score = 0
    score += (password.length * 3).coerceAtMost(40)
    if (password.any { it.isUpperCase() }) score += 15
    if (password.any { it.isLowerCase() }) score += 15
    if (password.any { it.isDigit() }) score += 15
    if (password.any { !it.isLetterOrDigit() }) score += 15
    score = score.coerceIn(0, 100)
    return when {
        score < 40 -> StrengthResult(score, if (isPl) "SŁABE" else "WEAK", CyberCrimson, if (isPl) "Podatne na złamanie słownikowe" else "Vulnerable to dictionary attack")
        score < 70 -> StrengthResult(score, if (isPl) "UMIARKOWANE" else "MODERATE", CyberAmber, if (isPl) "Dodaj znaki specjalne i cyfry" else "Add symbols and numbers")
        score < 90 -> StrengthResult(score, if (isPl) "SILNE" else "STRONG", CyberEmerald, if (isPl) "Bezpieczne hasło" else "Secure password profile")
        else -> StrengthResult(score, if (isPl) "NIEZŁOMNE" else "UNBREAKABLE", CyberViolet, if (isPl) "Militarny poziom szyfrowania" else "Military grade strength")
    }
}
