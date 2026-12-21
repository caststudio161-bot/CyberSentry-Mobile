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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.AuditReportPeriod
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.EmailAuditLog
import com.example.data.model.EmailTemplateType
import com.example.data.model.GraphHealthCheckResult
import com.example.data.model.InboxMessage
import com.example.data.model.InboxMessageCategory
import com.example.data.model.MemberMessageStatus
import com.example.data.model.PaymentReminderState
import com.example.data.model.RenderedEmailPayload
import com.example.data.model.SubAccountMessage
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InboxScreen(
    messages: List<InboxMessage>,
    userEmail: String,
    paymentReminder: PaymentReminderState = PaymentReminderState(),
    graphHealth: GraphHealthCheckResult? = null,
    emailAuditLogs: List<EmailAuditLog> = emptyList(),
    emailDispatchBusy: Boolean = false,
    activeSubAccountSession: ActiveSubAccountSession? = null,
    memberMessages: List<SubAccountMessage> = emptyList(),
    unreadMemberRequestsCount: Int = 0,
    inboxEmailAlertsEnabled: Boolean = true,
    onToggleInboxEmailAlerts: (Boolean) -> Unit = {},
    onSendSubAccountMessageToAdmin: (subject: String, body: String) -> Unit = { _, _ -> },
    onReplyToSubAccountMessage: (SubAccountMessage, String) -> Unit = { _, _ -> },
    onUpdateMemberMessageStatus: (SubAccountMessage, MemberMessageStatus) -> Unit = { _, _ -> },
    onCheckGraphHealth: () -> Unit = {},
    onPreviewEmailTemplate: (EmailTemplateType, String, String) -> RenderedEmailPayload = { tpl, lang, rec ->
        RenderedEmailPayload(tpl, lang, CYBERSENTRY_SUPPORT_EMAIL, rec, "", "", "")
    },
    onTriggerEmailTemplate: (EmailTemplateType, String, String) -> Unit = { _, _, _ -> },
    onResendLoggedEmail: (EmailAuditLog) -> Unit = {},
    onSendMessage: (recipient: String, subject: String, body: String, category: InboxMessageCategory) -> Pair<Boolean, String>,
    onMarkRead: (String) -> Unit,
    onRequestDailyAiBriefing: () -> Unit = {},
    onGeneratePeriodicAudit: (AuditReportPeriod) -> Unit = {},
    onSendVerificationLetter: () -> Unit = {},
    onSendPaymentReminder: () -> Unit = {},
    onReportBillingOrAccountIssue: (subject: String, details: String) -> Unit = { _, _ -> },
    onForwardInboxItemByEmail: (InboxMessage) -> Unit = {},
    lastSentVerificationCode: String? = null,
    emailVerificationConfirmed: Boolean = false,
    onVerifyEmailCode: (String) -> Boolean = { false },
    onDeleteMessage: (String) -> Unit = {},
    onClearAllMessages: () -> Unit = {}
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val isSubAccount = activeSubAccountSession != null
    var selectedFilter by remember { mutableStateOf<InboxMessageCategory?>(null) }
    var composeRecipient by remember { mutableStateOf(CYBERSENTRY_SUPPORT_EMAIL) }
    var composeSubject by remember { mutableStateOf("") }
    var composeBody by remember { mutableStateOf("") }
    var composeCategory by remember { mutableStateOf(InboxMessageCategory.SUPPORT) }
    var sendFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var subRequestSubject by remember { mutableStateOf("") }
    var subRequestBody by remember { mutableStateOf("") }
    var activeReplyTargetId by remember { mutableStateOf<String?>(null) }
    var replyDraftText by remember { mutableStateOf("") }
    var showArchivedMemberRequests by remember { mutableStateOf(false) }

    val filtered = remember(messages, selectedFilter) {
        if (selectedFilter == null) messages else messages.filter { it.category == selectedFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Support Desk Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Skrzynka Wsparcia, Raportów i Agenta AI" else "Support, Reports & AI Agent Inbox",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Oficjalny e-mail wsparcia i raportów: $CYBERSENTRY_SUPPORT_EMAIL"
                                } else {
                                    "Official Support & Audit Dispatch: $CYBERSENTRY_SUPPORT_EMAIL"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = onRequestDailyAiBriefing,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_request_daily_ai_brief_btn")
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Pobierz dzisiejszą poradę i analizę podejrzanej aktywności AI" else "Run Today's AI Security Tip & Activity Watch",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (messages.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = onClearAllMessages,
                                modifier = Modifier.testTag("inbox_clear_all_btn")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isPl) "Wyczyść skrzynkę" else "Clear All Reports", color = CyberCrimson, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text(if (isPl) "Wszystkie (${messages.size})" else "All (${messages.size})") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberCyan, selectedLabelColor = CyberObsidian)
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.AUDIT_REPORT,
                            onClick = { selectedFilter = InboxMessageCategory.AUDIT_REPORT },
                            label = { Text(if (isPl) "Audyty" else "Audits") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.PAYMENT_ALERT,
                            onClick = { selectedFilter = InboxMessageCategory.PAYMENT_ALERT },
                            label = { Text(if (isPl) "Płatności / Alerty" else "Billing / Alerts") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.VERIFICATION,
                            onClick = { selectedFilter = InboxMessageCategory.VERIFICATION },
                            label = { Text(if (isPl) "Weryfikacja" else "Verification") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.ALARM_MEDIA,
                            onClick = { selectedFilter = InboxMessageCategory.ALARM_MEDIA },
                            label = { Text(if (isPl) "Alarm Foto/Wideo" else "Alarm Media") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.AI_AGENT_BRIEF,
                            onClick = { selectedFilter = InboxMessageCategory.AI_AGENT_BRIEF },
                            label = { Text(if (isPl) "Agent AI" else "AI Agent") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberEmerald, selectedLabelColor = CyberObsidian)
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.INVOICE,
                            onClick = { selectedFilter = InboxMessageCategory.INVOICE },
                            label = { Text(if (isPl) "Faktury" else "Invoices") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.DOCUMENT,
                            onClick = { selectedFilter = InboxMessageCategory.DOCUMENT },
                            label = { Text(if (isPl) "Dokumenty" else "Docs") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.SUPPORT,
                            onClick = { selectedFilter = InboxMessageCategory.SUPPORT },
                            label = { Text("Support") }
                        )
                        FilterChip(
                            selected = selectedFilter == InboxMessageCategory.MEMBER_CHAT,
                            onClick = { selectedFilter = InboxMessageCategory.MEMBER_CHAT },
                            label = { Text(if (isPl) "Członkowie" else "Members") }
                        )
                    }
                }
            }
        }

        // Notification Preferences Toggle (Both Main Account & Sub-Account)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("inbox_notification_preferences_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPl) "Preferencje powiadomień (Alerty E-mail)" else "Notification Preferences (Inbox Email Alerts)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isSubAccount) {
                                    if (isPl) "Otrzymuj powiadomienie e-mail, gdy Administrator odpowie na Twoje zgłoszenie."
                                    else "Receive email alerts whenever your Main Account Administrator replies in Inbox."
                                } else {
                                    if (isPl) "Otrzymuj powiadomienie e-mail o każdym nowym zgłoszeniu od powiązanych Subkont."
                                    else "Receive email alerts whenever linked Sub-Accounts send a new support request."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = inboxEmailAlertsEnabled,
                        onCheckedChange = onToggleInboxEmailAlerts,
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald),
                        modifier = Modifier.testTag("inbox_email_alerts_switch")
                    )
                }
            }
        }

        // Sub-Account Direct Messaging to Main Account Administrator
        if (activeSubAccountSession != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyberAmber),
                    modifier = Modifier.testTag("subaccount_admin_contact_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isPl) "Wiadomość do Administratora Konta Głównego" else "Message Main Account Administrator",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = "${activeSubAccountSession.mainOwnerName} (${activeSubAccountSession.mainOwnerEmail.ifBlank { "Administrator" }})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberAmber
                                )
                            }
                        }

                        OutlinedTextField(
                            value = subRequestSubject,
                            onValueChange = { subRequestSubject = it },
                            label = { Text(if (isPl) "Temat zgłoszenia / prośby o dostęp" else "Request Subject") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subaccount_admin_msg_subject"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberAmber,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = subRequestBody,
                            onValueChange = { subRequestBody = it },
                            label = { Text(if (isPl) "Opisz swój problem lub prośbę do Administratora" else "Describe your issue or access request") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subaccount_admin_msg_body"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberAmber,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                        Button(
                            onClick = {
                                if (subRequestBody.isNotBlank()) {
                                    onSendSubAccountMessageToAdmin(subRequestSubject, subRequestBody)
                                    subRequestSubject = ""
                                    subRequestBody = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberAmber, contentColor = CyberObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("subaccount_send_admin_msg_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) "Wyślij do Administratora" else "Send Request to Administrator",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            if (memberMessages.isNotEmpty()) {
                item {
                    Text(
                        text = if (isPl) "Korespondencja z Administratorem (${memberMessages.size})" else "Administrator Conversation (${memberMessages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                }
                items(memberMessages, key = { it.id }) { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (m.fromAdmin) CyberEmerald else CyberBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (m.fromAdmin) "ADMIN: ${m.senderName}" else "${if (isPl) "Ty" else "You"} (${m.senderName})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.fromAdmin) CyberEmerald else CyberCyan
                                )
                                StatusPill(text = m.status, color = if (m.statusEnum() == MemberMessageStatus.RESOLVED) CyberEmerald else CyberAmber)
                            }
                            Text(m.subject, style = MaterialTheme.typography.titleSmall, color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                            Text(m.body, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Text(m.timestampLabel, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                        }
                    }
                }
            }
        } else {
            // Main Account: Member Requests / Sub-Accounts Admin Inbox Section
            item {
                val visibleMemberRequests = memberMessages.filter {
                    showArchivedMemberRequests || it.statusEnum() != MemberMessageStatus.ARCHIVED
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (unreadMemberRequestsCount > 0) CyberAmber else CyberViolet),
                    modifier = Modifier.testTag("admin_member_requests_section")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPl) "Zgłoszenia Członków / Subkont ($unreadMemberRequestsCount nowych)" else "Member Requests / Sub-Accounts ($unreadMemberRequestsCount unread)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (isPl) "Wiadomości wyłącznie od subkont podłączonych do Twojego Konta Głównego." else "Direct inbox thread from Sub-Accounts linked strictly to your Main Account.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                            }
                            FilterChip(
                                selected = showArchivedMemberRequests,
                                onClick = { showArchivedMemberRequests = !showArchivedMemberRequests },
                                label = { Text(if (isPl) "Archiwum" else "Archived") }
                            )
                        }

                        if (visibleMemberRequests.isEmpty()) {
                            Text(
                                text = if (isPl) "Brak aktywnych zgłoszeń od Subkont." else "No active Sub-Account requests right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        } else {
                            visibleMemberRequests.forEach { req ->
                                val statusEnum = req.statusEnum()
                                Surface(
                                    color = CyberObsidian,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            !req.fromAdmin && req.unreadByAdmin -> CyberAmber
                                            req.fromAdmin -> CyberEmerald.copy(alpha = 0.6f)
                                            else -> CyberBorder
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (req.fromAdmin) {
                                                        "${if (isPl) "Twoja odpowiedź do" else "Admin Reply to"} ${req.subAccountName}"
                                                    } else {
                                                        "${req.subAccountName} (${req.subAccountEmail})"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (req.fromAdmin) CyberEmerald else CyberCyan
                                                )
                                                Text(req.timestampLabel, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                                            }
                                            StatusPill(
                                                text = if (!req.fromAdmin && req.unreadByAdmin) "NEW • ${statusEnum.name}" else statusEnum.name,
                                                color = when {
                                                    !req.fromAdmin && req.unreadByAdmin -> CyberAmber
                                                    statusEnum == MemberMessageStatus.RESOLVED -> CyberEmerald
                                                    statusEnum == MemberMessageStatus.ARCHIVED -> CyberTextSecondary
                                                    else -> CyberCyan
                                                }
                                            )
                                        }
                                        Text(req.subject, style = MaterialTheme.typography.titleSmall, color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                                        Text(req.body, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)

                                        if (!req.fromAdmin) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        activeReplyTargetId = if (activeReplyTargetId == req.id) null else req.id
                                                        replyDraftText = ""
                                                    },
                                                    border = BorderStroke(1.dp, CyberCyan),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("admin_reply_toggle_${req.id}")
                                                ) {
                                                    Icon(Icons.Filled.Reply, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(if (isPl) "Odpowiedz" else "Reply", color = CyberTextPrimary)
                                                }
                                                if (statusEnum != MemberMessageStatus.RESOLVED) {
                                                    OutlinedButton(
                                                        onClick = { onUpdateMemberMessageStatus(req, MemberMessageStatus.RESOLVED) },
                                                        border = BorderStroke(1.dp, CyberEmerald),
                                                        modifier = Modifier
                                                            .height(48.dp)
                                                            .testTag("admin_resolve_req_${req.id}")
                                                    ) {
                                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(if (isPl) "Rozwiązane" else "Mark Resolved", color = CyberEmerald)
                                                    }
                                                }
                                                if (statusEnum != MemberMessageStatus.ARCHIVED) {
                                                    OutlinedButton(
                                                        onClick = { onUpdateMemberMessageStatus(req, MemberMessageStatus.ARCHIVED) },
                                                        border = BorderStroke(1.dp, CyberBorder),
                                                        modifier = Modifier
                                                            .height(48.dp)
                                                            .testTag("admin_archive_req_${req.id}")
                                                    ) {
                                                        Icon(Icons.Filled.Archive, contentDescription = null, tint = CyberTextSecondary, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(if (isPl) "Archiwizuj" else "Archive", color = CyberTextSecondary)
                                                    }
                                                }
                                            }

                                            if (activeReplyTargetId == req.id) {
                                                OutlinedTextField(
                                                    value = replyDraftText,
                                                    onValueChange = { replyDraftText = it },
                                                    label = { Text(if (isPl) "Wpisz odpowiedź dla ${req.subAccountName}" else "Write reply to ${req.subAccountName}") },
                                                    minLines = 2,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_reply_input_${req.id}"),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = CyberEmerald,
                                                        unfocusedBorderColor = CyberBorder,
                                                        focusedTextColor = CyberTextPrimary,
                                                        unfocusedTextColor = CyberTextPrimary
                                                    )
                                                )
                                                Button(
                                                    onClick = {
                                                        if (replyDraftText.isNotBlank()) {
                                                            onReplyToSubAccountMessage(req, replyDraftText)
                                                            replyDraftText = ""
                                                            activeReplyTargetId = null
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .testTag("admin_reply_member_btn_${req.id}")
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(if (isPl) "Wyślij odpowiedź + Alert E-mail" else "Send Reply & Notify Member", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Microsoft Graph API & Cloud Work Email Automation Studio (Main Account Only)
            item {
                EmailAutomationStudioCard(
                    userEmail = userEmail,
                    graphHealth = graphHealth,
                    emailLogs = emailAuditLogs,
                    isBusy = emailDispatchBusy,
                    onCheckGraphHealth = onCheckGraphHealth,
                    onPreviewTemplate = onPreviewEmailTemplate,
                    onTriggerTemplate = onTriggerEmailTemplate,
                    onResendLog = onResendLoggedEmail,
                    lastSentVerificationCode = lastSentVerificationCode,
                    emailVerificationConfirmed = emailVerificationConfirmed,
                    onVerifyEmailCode = onVerifyEmailCode
                )
            }
        }

        // Periodic Security Audits (Weekly / Monthly / Yearly) + Verification + Billing Alerts Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (paymentReminder.hasPaymentProblem || paymentReminder.hasAccountProblem) CyberAmber else CyberViolet
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Assessment, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Okresowe Raporty Audytu Urządzeń (E-mail + Skrzynka)" else "Periodic Account Device Audit Reports (Email + Inbox)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Szczegółowy raport PDF wszystkich urządzeń wysyłany na $CYBERSENTRY_SUPPORT_EMAIL oraz do Skrzynki"
                                } else {
                                    "Detailed multi-device PDF audit sent to $CYBERSENTRY_SUPPORT_EMAIL and archived in Inbox"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuditReportPeriod.entries.forEach { period ->
                            OutlinedButton(
                                onClick = { onGeneratePeriodicAudit(period) },
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("inbox_audit_${period.code.lowercase()}_btn")
                            ) {
                                Text(
                                    text = when (period) {
                                        AuditReportPeriod.WEEKLY -> if (isPl) "Tydzień" else "Weekly"
                                        AuditReportPeriod.MONTHLY -> if (isPl) "Miesiąc" else "Monthly"
                                        AuditReportPeriod.YEARLY -> if (isPl) "Rok" else "Yearly"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Billing Reminder & Account Status Strip
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (paymentReminder.hasPaymentProblem || paymentReminder.hasAccountProblem) CyberAmber else CyberBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Payments,
                                        contentDescription = null,
                                        tint = if (paymentReminder.hasPaymentProblem) CyberCrimson else CyberAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPl) "Przypomnienia o Płatności i Status Konta" else "Payment Reminders & Account Status",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberTextPrimary
                                    )
                                }
                                StatusPill(
                                    text = if (paymentReminder.amountDueUsd > 0.0) {
                                        String.format(Locale.US, "$%.2f • %s", paymentReminder.amountDueUsd, paymentReminder.nextDueDateLabel)
                                    } else {
                                        paymentReminder.activeTier.name
                                    },
                                    color = if (paymentReminder.hasPaymentProblem) CyberCrimson else CyberEmerald
                                )
                            }
                            Text(
                                text = if (isPl) paymentReminder.issueSummaryPl else paymentReminder.issueSummaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSendVerificationLetter,
                            border = BorderStroke(1.dp, CyberEmerald),
                            modifier = Modifier.testTag("inbox_verification_letter_btn")
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "Wyślij List Weryfikacyjny" else "Send Verification Letter",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onSendPaymentReminder,
                            border = BorderStroke(1.dp, CyberAmber),
                            modifier = Modifier.testTag("inbox_payment_reminder_btn")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "Przypomnienie o Płatności" else "Payment Reminder",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onReportBillingOrAccountIssue(
                                    if (isPl) "Zgłoszenie problemu z kontem lub płatnością" else "Account or Payment Issue Alert",
                                    if (isPl) {
                                        "Użytkownik ${userEmail.ifBlank { "Account Holder" }} zgłosił problem wymagający weryfikacji płatności lub konta."
                                    } else {
                                        "User ${userEmail.ifBlank { "Account Holder" }} reported an account or payment problem requiring support review."
                                    }
                                )
                            },
                            border = BorderStroke(1.dp, CyberCrimson),
                            modifier = Modifier.testTag("inbox_report_account_issue_btn")
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "Zgłoś Problem Konta / Płatności" else "Report Account / Payment Problem",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Compose & Dispatch Support Email Form (routed to cybersentry-it@outlook.com)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Formularz E-mail do Supportu ($CYBERSENTRY_SUPPORT_EMAIL)" else "Support Email Form ($CYBERSENTRY_SUPPORT_EMAIL)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = composeCategory == InboxMessageCategory.SUPPORT,
                            onClick = {
                                composeCategory = InboxMessageCategory.SUPPORT
                                composeRecipient = CYBERSENTRY_SUPPORT_EMAIL
                            },
                            label = { Text("Support (Outlook)") }
                        )
                        FilterChip(
                            selected = composeCategory == InboxMessageCategory.PAYMENT_ALERT,
                            onClick = {
                                composeCategory = InboxMessageCategory.PAYMENT_ALERT
                                composeRecipient = CYBERSENTRY_SUPPORT_EMAIL
                                if (composeSubject.isBlank()) {
                                    composeSubject = if (isPl) "Problem z płatnością / subskrypcją" else "Payment / Subscription Support"
                                }
                            },
                            label = { Text(if (isPl) "Płatności / Konto" else "Billing / Account") }
                        )
                        FilterChip(
                            selected = composeCategory == InboxMessageCategory.VERIFICATION,
                            onClick = {
                                composeCategory = InboxMessageCategory.VERIFICATION
                                composeRecipient = CYBERSENTRY_SUPPORT_EMAIL
                                if (composeSubject.isBlank()) {
                                    composeSubject = if (isPl) "List weryfikacyjny konta CyberSentry" else "CyberSentry Account Verification Letter"
                                }
                            },
                            label = { Text(if (isPl) "Weryfikacja" else "Verification") }
                        )
                        FilterChip(
                            selected = composeCategory == InboxMessageCategory.MEMBER_CHAT,
                            onClick = {
                                composeCategory = InboxMessageCategory.MEMBER_CHAT
                                composeRecipient = ""
                            },
                            label = { Text(if (isPl) "Członek rodziny" else "Member Chat") }
                        )
                    }

                    OutlinedTextField(
                        value = composeRecipient,
                        onValueChange = { composeRecipient = it },
                        label = { Text(if (isPl) "Odbiorca e-mail (domyślnie $CYBERSENTRY_SUPPORT_EMAIL)" else "Recipient email (default $CYBERSENTRY_SUPPORT_EMAIL)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("inbox_recipient_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = composeSubject,
                        onValueChange = { composeSubject = it },
                        label = { Text(if (isPl) "Temat wiadomości" else "Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("inbox_subject_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = composeBody,
                        onValueChange = { composeBody = it },
                        label = { Text(if (isPl) "Treść wiadomości do supportu (skrypty i spam blokowane)" else "Message body to support (scripts & spam blocked)") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("inbox_body_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )

                    sendFeedback?.let { (ok, feedbackMsg) ->
                        Surface(
                            color = (if (ok) CyberEmerald else CyberCrimson).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (ok) CyberEmerald else CyberCrimson)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = if (ok) CyberEmerald else CyberCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(feedbackMsg, style = MaterialTheme.typography.bodySmall, color = if (ok) CyberEmerald else CyberCrimson)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val targetRecipient = composeRecipient.trim().ifBlank { CYBERSENTRY_SUPPORT_EMAIL }
                            val res = onSendMessage(
                                targetRecipient,
                                composeSubject.trim(),
                                composeBody.trim(),
                                composeCategory
                            )
                            sendFeedback = res
                            if (res.first) {
                                composeSubject = ""
                                composeBody = ""
                            }
                        },
                        enabled = composeRecipient.isNotBlank() && composeSubject.isNotBlank() && composeBody.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("inbox_send_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Wyślij na e-mail i zapisz w Skrzynce" else "Send Email & Archive in Inbox",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.MarkEmailRead, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isPl) "Skrzynka jest pusta" else "Inbox is Empty",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isPl) {
                                "Wygenerowane faktury PDF, umowy, listy weryfikacyjne, okresowe raporty audytu, zdjęcia/wideo alarmu oraz korespondencja z $CYBERSENTRY_SUPPORT_EMAIL pojawią się tutaj automatycznie."
                            } else {
                                "Generated PDF invoices, contracts, verification letters, periodic security audits, alarm photos/videos, and correspondence with $CYBERSENTRY_SUPPORT_EMAIL will appear here automatically."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { msg ->
                val pillLabel = when (msg.category) {
                    InboxMessageCategory.AI_AGENT_BRIEF -> "AI AGENT"
                    InboxMessageCategory.AUDIT_REPORT -> if (isPl) "AUDYT" else "AUDIT"
                    InboxMessageCategory.PAYMENT_ALERT -> if (isPl) "PŁATNOŚĆ" else "BILLING"
                    InboxMessageCategory.VERIFICATION -> if (isPl) "WERYFIKACJA" else "VERIFIED"
                    InboxMessageCategory.ALARM_MEDIA -> "ALARM"
                    else -> msg.category.name
                }
                val pillColor = when (msg.category) {
                    InboxMessageCategory.INVOICE -> CyberEmerald
                    InboxMessageCategory.DOCUMENT -> CyberCyan
                    InboxMessageCategory.SUPPORT -> CyberAmber
                    InboxMessageCategory.MEMBER_CHAT -> CyberTextPrimary
                    InboxMessageCategory.AI_AGENT_BRIEF -> CyberEmerald
                    InboxMessageCategory.VERIFICATION -> CyberCyan
                    InboxMessageCategory.ALARM_MEDIA -> CyberCrimson
                    InboxMessageCategory.AUDIT_REPORT -> CyberViolet
                    InboxMessageCategory.PAYMENT_ALERT -> CyberAmber
                }

                Card(
                    onClick = { onMarkRead(msg.id) },
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (msg.unread) CyberCyan else CyberBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg.subject,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            StatusPill(text = pillLabel, color = pillColor)
                        }
                        Text(
                            text = "${msg.sender} -> ${msg.recipient} • ${msg.timestampLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = msg.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!msg.attachmentName.isNullOrBlank()) {
                                Surface(
                                    color = CyberObsidian,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.AttachFile, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(msg.attachmentName, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                                    }
                                }
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { onForwardInboxItemByEmail(msg) },
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Filled.Email, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isPl) "Wyślij e-mail" else "Email Support",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMessage(msg.id) },
                                    modifier = Modifier.testTag("delete_inbox_msg_${msg.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = if (isPl) "Usuń wiadomość / raport" else "Delete message / report",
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
    }
}
