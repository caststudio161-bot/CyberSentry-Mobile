package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAgentAction
import com.example.ai.AiAgentActionType
import com.example.data.model.PaymentProvider
import com.example.data.model.SubscriptionTier
import com.example.ui.components.CyberCard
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
import java.util.Locale

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val actions: List<AiAgentAction> = emptyList(),
    val timestampLabel: String = ""
)

data class PendingAgentBillingConsent(
    val targetTier: SubscriptionTier,
    val reason: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAdvisorScreen(
    messages: List<AiChatMessage>,
    streamingText: String?,
    isBusy: Boolean,
    errorMessage: String?,
    userEmail: String = "",
    activePlanTier: SubscriptionTier = SubscriptionTier.FREE,
    activeThreatsCount: Int = 0,
    failedChecksCount: Int = 0,
    syncedDevicesCount: Int = 0,
    dailyBriefDeliveredToday: Boolean = false,
    pendingBillingConsent: PendingAgentBillingConsent? = null,
    onSendPrompt: (String) -> Unit,
    onExecuteAgentAction: (AiAgentAction) -> Unit = {},
    onGenerateRepairPdf: () -> Unit = {},
    onSendDailyBriefToInbox: () -> Unit = {},
    onApproveBillingConsent: (SubscriptionTier, Boolean, PaymentProvider) -> Unit = { _, _, _ -> },
    onDismissBillingConsent: () -> Unit = {},
    onClearChat: () -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText?.length) {
        val total = messages.size + (if (streamingText != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total)
        }
    }

    // Strict Payment Consent Dialog: Agent NEVER charges without explicit user confirmation!
    pendingBillingConsent?.let { consent ->
        var yearlyCycle by remember(consent) { mutableStateOf(false) }
        var selectedProvider by remember(consent) { mutableStateOf(PaymentProvider.GOOGLE_PAY) }
        val basePrice = if (yearlyCycle) consent.targetTier.yearlyUsd else consent.targetTier.monthlyUsd
        val cycleText = if (yearlyCycle) (if (isPl) "rocznie" else "/year") else (if (isPl) "miesięcznie" else "/month")

        AlertDialog(
            onDismissRequest = onDismissBillingConsent,
            containerColor = CyberMidnight,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Payments, contentDescription = null, tint = CyberAmber)
                    Text(
                        text = if (isPl) "Wymagana zgoda na płatność" else "Explicit Payment Consent Required",
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPl) {
                            "Agent CyberSentry AI nigdy nie pobiera opłat bez Twojej wyraźnej zgody. Sprawdź szczegóły przed aktywacją planu:"
                        } else {
                            "CyberSentry AI Agent never charges without your explicit approval. Please review before activating:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberAmber)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CyberSentry ${consent.targetTier.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberAmber,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", basePrice)} USD $cycleText",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = consent.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = !yearlyCycle,
                            onClick = { yearlyCycle = false },
                            label = { Text(if (isPl) "Miesięcznie" else "Monthly") }
                        )
                        FilterChip(
                            selected = yearlyCycle,
                            onClick = { yearlyCycle = true },
                            label = { Text(if (isPl) "Rocznie (-25%)" else "Yearly (-25%)") }
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentProvider.entries.forEach { provider ->
                            FilterChip(
                                selected = selectedProvider == provider,
                                onClick = { selectedProvider = provider },
                                label = { Text(provider.displayName, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberEmerald,
                                    selectedLabelColor = CyberObsidian
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onApproveBillingConsent(consent.targetTier, yearlyCycle, selectedProvider) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                    modifier = Modifier.testTag("ai_consent_approve_btn")
                ) {
                    Text(
                        text = if (isPl) "Wyrażam zgodę i aktywuję" else "Approve & Activate",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissBillingConsent,
                    modifier = Modifier.testTag("ai_consent_decline_btn")
                ) {
                    Text(
                        text = if (isPl) "Odrzuć (bez opłat)" else "Decline (No Charge)",
                        color = CyberTextSecondary
                    )
                }
            }
        )
    }

    val quickPrompts = remember(isPl) {
        if (isPl) {
            listOf(
                "Zdiagnozuj moje konto, napraw znalezione problemy i podaj czy potrzebny jest raport PDF.",
                "Skonfiguruj optymalne ustawienia ochrony 24/7, VPN Kill Switch i aktualizacje na moim koncie.",
                "Sprawdź podejrzaną aktywność i przygotuj instrukcję ochrony dla iOS, Windows i Linux Ubuntu."
            )
        } else {
            listOf(
                "Diagnose my account, auto-repair detected issues, and advise if a Repair PDF is needed.",
                "Configure optimal 24/7 Guard, VPN Kill Switch, and auto-update settings for my account.",
                "Audit suspicious activity and give tailored hardening steps for iOS, Windows & Ubuntu."
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Personalized AI Agent Identity & Live Context Header
        CyberCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = CyberCyan
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPl) "Twój Osobisty Agent CyberSentry AI" else "Personal CyberSentry AI Agent",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (userEmail.isNotBlank()) {
                                if (isPl) "Konto: $userEmail • Plan ${activePlanTier.name}"
                                else "Account: $userEmail • ${activePlanTier.name} Plan"
                            } else {
                                if (isPl) "Indywidualna konfiguracja, diagnoza i naprawa AI"
                                else "Individual AI setup, diagnosis & repair assistant"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                }
                IconButton(
                    onClick = onClearChat,
                    enabled = !isBusy && messages.isNotEmpty(),
                    modifier = Modifier.testTag("ai_clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = if (isPl) "Wyczyść historię" else "Clear chat",
                        tint = CyberTextSecondary
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Live Account Awareness Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    text = if (isPl) "Zagrożenia: $activeThreatsCount" else "Threats: $activeThreatsCount",
                    color = if (activeThreatsCount > 0) CyberCrimson else CyberEmerald
                )
                StatusPill(
                    text = if (isPl) "Do naprawy: $failedChecksCount" else "Issues: $failedChecksCount",
                    color = if (failedChecksCount > 0) CyberAmber else CyberEmerald
                )
                StatusPill(
                    text = if (isPl) "Urządzenia: $syncedDevicesCount" else "Devices: $syncedDevicesCount",
                    color = CyberCyan
                )
                StatusPill(
                    text = if (dailyBriefDeliveredToday) {
                        if (isPl) "Raport dnia w Skrzynce ✓" else "Daily Inbox Brief ✓"
                    } else {
                        if (isPl) "Monitoring aktywny" else "Live Watch Active"
                    },
                    color = CyberViolet
                )
            }

            Spacer(Modifier.height(10.dp))

            // Direct Agent Tool Bar (Repair PDF + Daily Inbox Watch)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onGenerateRepairPdf,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, CyberEmerald),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ai_generate_repair_pdf_btn")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isPl) "Raport Naprawy PDF" else "Repair PDF",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onSendDailyBriefToInbox,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ai_send_daily_inbox_btn")
                ) {
                    Icon(Icons.Filled.MarkEmailUnread, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isPl) "Porada → Skrzynka" else "Tip → Inbox",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEachIndexed { idx, promptText ->
                    AssistChip(
                        onClick = { if (!isBusy) onSendPrompt(promptText) },
                        enabled = !isBusy,
                        label = {
                            Text(
                                text = promptText.take(42) + if (promptText.length > 42) "…" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = CyberMidnight),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("ai_quick_prompt_$idx")
                    )
                }
            }
        }

        if (errorMessage != null) {
            Surface(
                color = CyberCrimson.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CyberCrimson)
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextPrimary
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && streamingText == null) {
                item {
                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorder
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (isPl) {
                                        "Agent AI zna stan Twojego konta i historię skanów"
                                    } else {
                                        "Your AI Agent tracks your live account & scan telemetry"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            }
                            Text(
                                text = if (isPl) {
                                    "Nie musisz powtarzać wcześniejszych ustawień. Zapytaj o diagnozę, konfigurację VPN, naprawę błędów, pakiet iOS/Windows/Ubuntu lub wygeneruj raport naprawy PDF. Agent zawsze pyta o zgodę przed każdą płatną funkcją."
                                } else {
                                    "No need to repeat past settings. Ask for diagnosis, VPN tuning, auto-repair, iOS/Windows/Ubuntu hardening, or a Repair PDF document. Your agent always asks for explicit consent before any paid upgrade."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val bg = when {
                    msg.isError -> CyberCrimson.copy(alpha = 0.16f)
                    msg.fromUser -> CyberViolet.copy(alpha = 0.22f)
                    else -> CyberMidnight
                }
                val border = when {
                    msg.isError -> CyberCrimson
                    msg.fromUser -> CyberViolet
                    else -> CyberCyan.copy(alpha = 0.65f)
                }
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (msg.fromUser) (if (isPl) "TY" else "YOU") else "CYBERSENTRY AI AGENT",
                                color = if (msg.fromUser) CyberViolet else CyberCyan
                            )
                            if (msg.timestampLabel.isNotBlank()) {
                                Text(
                                    text = msg.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextPrimary
                        )
                        if (msg.actions.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                msg.actions.forEach { action ->
                                    val btnColor = if (action.requiresPaymentConsent) CyberAmber else CyberEmerald
                                    val icon = when (action.type) {
                                        AiAgentActionType.GENERATE_REPAIR_PDF -> Icons.Filled.PictureAsPdf
                                        AiAgentActionType.PROPOSE_UPGRADE_PREMIUM,
                                        AiAgentActionType.PROPOSE_UPGRADE_ULTIMATE -> Icons.Filled.Payments
                                        AiAgentActionType.OPEN_PLATFORM_HUB -> Icons.Filled.Devices
                                        AiAgentActionType.RUN_AUTO_REPAIR -> Icons.Filled.Build
                                        else -> Icons.Filled.Shield
                                    }
                                    Button(
                                        onClick = { onExecuteAgentAction(action) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = btnColor,
                                            contentColor = CyberObsidian
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("ai_action_${action.id}")
                                    ) {
                                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isPl) action.labelPl else action.labelEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (streamingText != null) {
                item(key = "streaming_response") {
                    Surface(
                        color = CyberMidnight,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = CyberEmerald,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = if (isPl) "AGENT CYBERSENTRY AI ANALIZUJE KONTO..." else "CYBERSENTRY AI AGENT ANALYZING ACCOUNT...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (streamingText.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = streamingText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CyberTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = {
                    Text(
                        text = if (isPl) "Napisz do swojego Agenta CyberSentry AI..." else "Message your CyberSentry AI Agent...",
                        color = CyberTextSecondary
                    )
                },
                singleLine = true,
                enabled = !isBusy,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input")
            )
            Button(
                onClick = {
                    val trimmed = input.trim()
                    if (trimmed.isNotEmpty() && !isBusy) {
                        input = ""
                        onSendPrompt(trimmed)
                    }
                },
                enabled = !isBusy && input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = CyberObsidian
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("ai_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = if (isPl) "Wyślij" else "Send"
                )
            }
        }
    }
}
