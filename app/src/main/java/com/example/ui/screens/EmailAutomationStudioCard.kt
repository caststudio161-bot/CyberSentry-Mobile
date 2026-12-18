package com.example.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.EmailAuditLog
import com.example.data.model.EmailDeliveryStatus
import com.example.data.model.EmailTemplateType
import com.example.data.model.GraphHealthCheckResult
import com.example.data.model.RenderedEmailPayload
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmailAutomationStudioCard(
    userEmail: String,
    graphHealth: GraphHealthCheckResult?,
    emailLogs: List<EmailAuditLog>,
    isBusy: Boolean,
    onCheckGraphHealth: () -> Unit,
    onPreviewTemplate: (EmailTemplateType, String, String) -> RenderedEmailPayload,
    onTriggerTemplate: (EmailTemplateType, String, String) -> Unit,
    onResendLog: (EmailAuditLog) -> Unit,
    lastSentVerificationCode: String? = null,
    emailVerificationConfirmed: Boolean = false,
    onVerifyEmailCode: (String) -> Boolean = { false }
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var selectedTemplate by remember { mutableStateOf(EmailTemplateType.VERIFICATION) }
    var templateLang by remember(isPl) { mutableStateOf(if (isPl) "pl" else "en") }
    var recipientInput by remember(userEmail) { mutableStateOf(userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL }) }
    var activePreview by remember { mutableStateOf<RenderedEmailPayload?>(null) }
    var verifyCodeInput by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.85f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CloudDone, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isPl) "Automatyzacja E-mail • Microsoft Graph & Cloud Work" else "Email Automation • Microsoft Graph & Cloud Work",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Sender: $CYBERSENTRY_SUPPORT_EMAIL • Mail.Send OAuth2 + SMTP 587",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = CyberCyan)
                }
            }

            // Connection Health-Check Status Strip
            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        graphHealth == null -> CyberBorder
                        graphHealth.healthy -> CyberEmerald
                        else -> CyberAmber
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                graphHealth == null -> if (isPl) "Status połączenia Microsoft Graph API" else "Microsoft Graph API Connection Status"
                                isPl -> graphHealth.statusTitlePl
                                else -> graphHealth.statusTitleEn
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                graphHealth == null -> CyberTextPrimary
                                graphHealth.healthy -> CyberEmerald
                                else -> CyberAmber
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onCheckGraphHealth,
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.testTag("graph_health_check_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isPl) "Sprawdź" else "Health Check",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = when {
                            graphHealth == null -> if (isPl) {
                                "Automatycznie wysyła szablony HTML po weryfikacji, skanie, diagnozie, fakturze, umowie i subskrypcji. Sekrety konfiguruje się wyłącznie w panelu Secrets."
                            } else {
                                "Automatically dispatches responsive HTML templates on verification, scan, diagnostics, invoice, contract & subscription events. Secrets are managed via AI Studio Secrets."
                            }
                            isPl -> "${graphHealth.detailsPl} (${graphHealth.checkedAtLabel})"
                            else -> "${graphHealth.detailsEn} (${graphHealth.checkedAtLabel})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }

            // Template Selector Chips
            Text(
                text = if (isPl) "Wybierz szablon HTML / Plain-Text do podglądu lub wysyłki:" else "Select HTML / Plain-Text template to preview or trigger:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = CyberTextPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EmailTemplateType.entries.forEach { tpl ->
                    FilterChip(
                        selected = selectedTemplate == tpl,
                        onClick = { selectedTemplate = tpl },
                        label = { Text(if (isPl) tpl.labelPl else tpl.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan,
                            selectedLabelColor = CyberObsidian
                        ),
                        modifier = Modifier.testTag("email_tpl_${tpl.code}")
                    )
                }
            }

            // Language selector + Recipient Email
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = templateLang == "en",
                    onClick = { templateLang = "en" },
                    label = { Text("English (EN)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberViolet, selectedLabelColor = CyberTextPrimary)
                )
                FilterChip(
                    selected = templateLang == "pl",
                    onClick = { templateLang = "pl" },
                    label = { Text("Polski (PL)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberViolet, selectedLabelColor = CyberTextPrimary)
                )
            }

            OutlinedTextField(
                value = recipientInput,
                onValueChange = { recipientInput = it },
                label = { Text(if (isPl) "Docelowy e-mail klienta (powiązany z danymi konta)" else "Target Customer Email (bound with live account context)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_recipient_override_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                )
            )

            // Preview + Trigger Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        activePreview = onPreviewTemplate(selectedTemplate, templateLang, recipientInput.trim())
                    },
                    border = BorderStroke(1.dp, CyberEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("email_template_preview_btn")
                ) {
                    Icon(Icons.Filled.Preview, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "Podgląd HTML" else "Preview HTML",
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Button(
                    onClick = {
                        onTriggerTemplate(selectedTemplate, templateLang, recipientInput.trim())
                    },
                    enabled = !isBusy && recipientInput.contains("@"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("email_template_dispatch_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "Wyślij Outlook" else "Send Outlook",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (lastSentVerificationCode != null || emailVerificationConfirmed) {
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (emailVerificationConfirmed) CyberEmerald else CyberViolet)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (emailVerificationConfirmed) {
                                    if (isPl) "Adres e-mail zweryfikowany" else "Email Address Verified"
                                } else {
                                    if (isPl) "Potwierdź kod weryfikacyjny z wiadomości e-mail" else "Confirm Verification Code from Email"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (emailVerificationConfirmed) CyberEmerald else CyberViolet
                            )
                            if (emailVerificationConfirmed) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!emailVerificationConfirmed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = verifyCodeInput,
                                    onValueChange = { verifyCodeInput = it },
                                    label = { Text(if (isPl) "Kod (np. CS-123456)" else "Code (e.g. CS-123456)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("verify_email_code_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberViolet,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )
                                Button(
                                    onClick = { onVerifyEmailCode(verifyCodeInput) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("verify_email_code_submit_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                                ) {
                                    Text(if (isPl) "Weryfikuj" else "Verify", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Email Delivery Audit Log (Firestore /users/{uid}/emailLogs)
            if (emailLogs.isNotEmpty()) {
                HorizontalDivider(color = CyberBorder)
                Text(
                    text = if (isPl) "Dziennik wysyłek e-mail (Audit Log • ${emailLogs.size})" else "Email Delivery Audit Log (${emailLogs.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyberTextPrimary
                )
                emailLogs.take(5).forEach { log ->
                    val statusEnum = log.statusEnum()
                    val statusColor = when (statusEnum) {
                        EmailDeliveryStatus.SENT_GRAPH,
                        EmailDeliveryStatus.SENT_SMTP,
                        EmailDeliveryStatus.SENT_RELAY -> CyberEmerald
                        EmailDeliveryStatus.CONFIG_REQUIRED, EmailDeliveryStatus.QUEUED_RETRY -> CyberAmber
                        EmailDeliveryStatus.FAILED -> CyberCrimson
                    }
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${log.templateType.uppercase()} (${log.language.uppercase()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                                StatusPill(text = statusEnum.name, color = statusColor)
                            }
                            Text(
                                text = log.subject,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "${log.senderEmail} -> ${log.recipientEmail} • ${log.transport}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                            if (log.messageId.isNotBlank() || log.errorMessage.isNotBlank()) {
                                Text(
                                    text = if (log.errorMessage.isNotBlank()) {
                                        log.errorMessage
                                    } else {
                                        "Message ID: ${log.messageId} (Retries: ${log.retryCount})"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (log.errorMessage.isNotBlank()) CyberAmber else CyberEmerald
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { onResendLog(log) },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("email_resend_${log.id}")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isPl) "Wyślij ponownie" else "Resend", color = CyberCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Live HTML + Plain-Text Preview Dialog
    activePreview?.let { payload ->
        EmailHtmlPreviewDialog(
            payload = payload,
            isPl = isPl,
            onDismiss = { activePreview = null },
            onSendNow = {
                activePreview = null
                onTriggerTemplate(payload.templateType, payload.language, payload.recipientEmail)
            }
        )
    }
}

@Composable
private fun EmailHtmlPreviewDialog(
    payload: RenderedEmailPayload,
    isPl: Boolean,
    onDismiss: () -> Unit,
    onSendNow: () -> Unit
) {
    var showPlainText by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            colors = CardDefaults.cardColors(containerColor = CyberMidnight),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyberCyan)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPl) "Podgląd szablonu e-mail" else "Email Template Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "${payload.senderEmail} -> ${payload.recipientEmail}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                    StatusPill(
                        text = if (payload.isValid) {
                            if (isPl) "WALIDACJA OK" else "VALIDATED"
                        } else {
                            "MISSING ${payload.missingRequiredFields.size}"
                        },
                        color = if (payload.isValid) CyberEmerald else CyberCrimson
                    )
                }

                Text(
                    text = payload.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CyberTextPrimary
                )

                if (!payload.isValid) {
                    Surface(
                        color = CyberCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyberCrimson)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Missing required fields: ${payload.missingRequiredFields.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCrimson
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Wszystkie pola klienta i urządzenia zweryfikowane — brak pustych placeholderów." else "All customer & device placeholders verified — zero broken tokens.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showPlainText,
                        onClick = { showPlainText = false },
                        label = { Text("HTML Preview") },
                        leadingIcon = { Icon(Icons.Filled.Preview, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = showPlainText,
                        onClick = { showPlainText = true },
                        label = { Text("Plain-Text") },
                        leadingIcon = { Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                if (!showPlainText) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    // Security hardening: disable JavaScript and file access for email HTML rendering
                                    settings.javaScriptEnabled = false
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = true
                                    setBackgroundColor(android.graphics.Color.parseColor("#070B14"))
                                    loadDataWithBaseURL(null, payload.htmlBody, "text/html", "UTF-8", null)
                                }
                            },
                            update = { webView ->
                                webView.loadDataWithBaseURL(null, payload.htmlBody, "text/html", "UTF-8", null)
                            }
                        )
                    }
                } else {
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = payload.plainTextBody,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextPrimary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isPl) "Zamknij" else "Close", color = CyberTextPrimary)
                    }
                    Button(
                        onClick = onSendNow,
                        enabled = payload.isValid,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_dialog_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPl) "Wyślij teraz" else "Send Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
