package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.security.ObdDiagnosticsEngine
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet

@Composable
fun ObdLiveProgressDialog(
    isPl: Boolean,
    deviceName: String,
    phaseLabel: String,
    progressPercent: Int,
    terminalLines: List<String>,
    isFinished: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (isFinished) onDismiss() },
        containerColor = CyberMidnight,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_obd_diagnostics_logo_1797685031811),
                    contentDescription = ObdDiagnosticsEngine.BRAND_TITLE,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ObdDiagnosticsEngine.BRAND_TITLE,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan
                    )
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
                StatusPill(
                    text = "$progressPercent%",
                    color = if (isFinished) CyberEmerald else CyberCyan
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isFinished) CyberEmerald else CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .testTag("obd_dialog_progress_bar"),
                    color = if (isFinished) CyberEmerald else CyberCyan,
                    trackColor = CyberObsidian
                )
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 220.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        terminalLines.takeLast(14).forEach { line ->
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
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                enabled = isFinished,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberEmerald,
                    contentColor = CyberObsidian
                ),
                modifier = Modifier.testTag("obd_dialog_close_btn")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPl) "Zobacz Work Order" else "View Work Order", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ObdEnrollDeviceDialog(
    isPl: Boolean,
    device: ObdDiagnosticsEngine.ConnectedHardwareDevice,
    scriptFileName: String,
    onConfirmEnroll: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberMidnight,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, tint = CyberEmerald)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) "Dodać urządzenie do konta?" else "Add Device to Your Account?",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPl) {
                        "Czy chcesz zarejestrować urządzenie \"${device.name}\" (${device.category.labelPl}) w swoim koncie CyberSentry, aby stale śledzić jego zabezpieczenia i skrypt diagnostyczny ($scriptFileName)?"
                    } else {
                        "Would you like to enroll \"${device.name}\" (${device.category.labelEn}) into your CyberSentry account to track its security status and diagnostic script ($scriptFileName)?"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Model: ${device.vendorName} ${device.modelName}", fontSize = 11.sp, color = CyberCyan)
                        Text("Transport: ${device.transport.label} • ${device.busProtocol}", fontSize = 11.sp, color = CyberTextSecondary)
                        Text("Script: $scriptFileName", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = CyberEmerald)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmEnroll,
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                modifier = Modifier.testTag("obd_confirm_enroll_btn")
            ) {
                Text(if (isPl) "Dodaj do konta" else "Add to Account", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPl) "Nie teraz" else "Not Now", color = CyberTextSecondary)
            }
        }
    )
}

@Composable
fun ObdWorkOrderPreviewDialog(
    isPl: Boolean,
    workOrder: ObdDiagnosticsEngine.ObdWorkOrder,
    onExportPdf: () -> Unit,
    onShareScript: () -> Unit,
    onOpenManufacturer: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberMidnight,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Description, contentDescription = null, tint = CyberCyan)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPl) "Work Order — Zakończenie Naprawy" else "Work Order Completion Report",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = workOrder.workOrderId,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) workOrder.securityVerificationStatusPl else workOrder.securityVerificationStatusEn,
                            fontSize = 11.sp,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(if (isPl) "Schemat połączenia" else "Connection Schematic", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                Text(
                    text = workOrder.schematicAscii,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = CyberTextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberObsidian, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                )

                Text(if (isPl) "Diagnoza, naprawa i zalecenia" else "Findings, Repairs & Tips", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                workOrder.findings.forEach { f ->
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${f.code} • ${f.component}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberTextPrimary, modifier = Modifier.weight(1f))
                                StatusPill(text = f.severity, color = if (f.severity == "WARN") CyberAmber else CyberEmerald)
                            }
                            Text(if (isPl) "Przyczyna: ${f.rootCausePl}" else "Cause: ${f.rootCauseEn}", fontSize = 10.sp, color = CyberTextSecondary)
                            Text(if (isPl) "Wykonano: ${f.actionTakenPl}" else "Repaired: ${f.actionTakenEn}", fontSize = 10.sp, color = CyberEmerald)
                            Text(if (isPl) "Do zrobienia: ${f.stillNeededPl}" else "Needed: ${f.stillNeededEn}", fontSize = 10.sp, color = CyberAmber)
                            Text(if (isPl) "Porada: ${f.recommendationPl}" else "Tip: ${f.recommendationEn}", fontSize = 10.sp, color = CyberCyan)
                        }
                    }
                }

                HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                Text(if (isPl) "Parametry techniczne" else "Technical Parameters", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                workOrder.parameters.forEach { (k, v) ->
                    Text("$k: $v", fontSize = 10.sp, color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                }

                HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                Text(if (isPl) "Informacje prawne i firmware" else "Legal & Firmware Notice", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberViolet)
                Text(if (isPl) workOrder.legalNoticePl else workOrder.legalNoticeEn, fontSize = 10.sp, color = CyberTextSecondary)
                Text("SHA-256: ${workOrder.sha256Hash}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = CyberEmerald)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onShareScript) {
                    Icon(Icons.Filled.Code, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPl) "Skrypt" else "Script", color = CyberCyan, fontSize = 12.sp)
                }
                OutlinedButton(onClick = { onOpenManufacturer(workOrder.manufacturerSource.officialPortalUrl) }) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                }
                Button(
                    onClick = onExportPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPl) "Zamknij" else "Close", color = CyberTextSecondary)
            }
        }
    )
}
