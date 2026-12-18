package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.mutableIntStateOf
import com.example.data.model.CredentialsEmailStatus
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.ParentalControlPolicy
import com.example.data.model.ProtectedDevice
import com.example.data.model.SubAccountMember
import com.example.data.model.SubAccountStatus
import com.example.security.SubAccountSecurityEngine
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

private data class ShareableCredentialsDialogData(
    val subId: String,
    val memberName: String,
    val email: String,
    val plainPassword: String,
    val emailWasSent: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilySafetyScreen(
    isDesktopLayout: Boolean,
    keyHolderEmail: String = "",
    mainOwnerName: String = "",
    subAccounts: List<SubAccountMember> = emptyList(),
    unreadMemberRequestsCount: Int = 0,
    onCreateSubAccount: (
        fullName: String,
        email: String,
        plainPassword: String,
        activeImmediately: Boolean,
        sendEmailAuto: Boolean,
        onResult: (Result<SubAccountMember>) -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onResetSubAccountPassword: (
        member: SubAccountMember,
        newPlainPassword: String,
        sendEmailAuto: Boolean,
        onComplete: (Boolean) -> Unit
    ) -> Unit = { _, _, _, _ -> },
    onResendCredentialsEmail: (
        member: SubAccountMember,
        onNewPasswordGenerated: (String) -> Unit
    ) -> Unit = { _, _ -> },
    onMarkCredentialsCopied: (subId: String) -> Unit = {},
    onToggleSuspend: (SubAccountMember) -> Unit = {},
    onUnbindDevice: (SubAccountMember) -> Unit = {},
    onDeleteSubAccount: (SubAccountMember) -> Unit = {},
    onOpenMemberInbox: () -> Unit = {},
    parentalPolicies: List<ParentalControlPolicy> = emptyList(),
    devices: List<ProtectedDevice> = emptyList(),
    liveLocation: LiveLocationSnapshot = LiveLocationSnapshot(),
    onCreateParentalPolicy: (
        childName: String,
        deviceName: String,
        dailyLimitMinutes: Long,
        bedtimeEnabled: Boolean,
        bedtimeStart: String,
        bedtimeEnd: String,
        webFilterLevel: String,
        blockedCategories: String,
        safeZoneName: String,
        safeZoneRadiusMeters: Long
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onUpdateParentalPolicy: (ParentalControlPolicy, Map<String, Any>) -> Unit = { _, _ -> },
    onPingParentalPolicyLocation: (ParentalControlPolicy) -> Unit = {},
    onDeleteParentalPolicy: (ParentalControlPolicy) -> Unit = {},
    onToggleFamilyLiveGps: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val resolvedOwnerName = mainOwnerName.ifBlank {
        keyHolderEmail.substringBefore("@").ifBlank { "Main Account Administrator" }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddParentalModal by remember { mutableStateOf(false) }

    var showCreateModal by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf(SubAccountSecurityEngine.generateSecurePassword(14)) }
    var activeImmediately by remember { mutableStateOf(true) }
    var sendEmailAuto by remember { mutableStateOf(true) }

    var resetTargetMember by remember { mutableStateOf<SubAccountMember?>(null) }
    var resetPasswordValue by remember { mutableStateOf(SubAccountSecurityEngine.generateSecurePassword(14)) }
    var resetSendEmailAuto by remember { mutableStateOf(true) }

    var deleteConfirmMember by remember { mutableStateOf<SubAccountMember?>(null) }
    var shareableDialogData by remember { mutableStateOf<ShareableCredentialsDialogData?>(null) }

    fun copyCredentialsToClipboard(memberName: String, email: String, password: String, subId: String?) {
        val text = SubAccountSecurityEngine.formatShareableCredentialsText(
            memberName = memberName,
            memberEmail = email,
            plainPassword = password,
            mainOwnerName = resolvedOwnerName,
            isPl = isPl
        )
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("CyberSentry Sub-Account Credentials", text))
        if (!subId.isNullOrBlank()) {
            onMarkCredentialsCopied(subId)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberViolet)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.FamilyRestroom,
                            contentDescription = null,
                            tint = CyberViolet,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Członkowie (Subkonta) — Panel Administratora" else "Members (Sub-Accounts) — Admin Panel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Zarządzaj subkontami członków (limit 1 urządzenia na konto), hasłami i automatyczną wysyłką e-mail."
                                } else {
                                    "Manage linked member sub-accounts (strict 1-device limit), credentials, resets & automated Outlook emails."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }

                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "ADMIN: $resolvedOwnerName",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberEmerald
                                    )
                                    if (keyHolderEmail.isNotBlank()) {
                                        Text(
                                            text = keyHolderEmail,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                }
                            }
                            StatusPill(
                                text = "${subAccounts.size} ${if (isPl) "Subkont" else "Members"}",
                                color = CyberCyan
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                newName = ""
                                newEmail = ""
                                newPassword = SubAccountSecurityEngine.generateSecurePassword(14)
                                activeImmediately = true
                                sendEmailAuto = true
                                showCreateModal = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_subaccount_member_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "+ Utwórz Subkonto" else "+ Create Sub-Account",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenMemberInbox,
                            border = BorderStroke(1.dp, if (unreadMemberRequestsCount > 0) CyberAmber else CyberBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_member_requests_inbox_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null,
                                tint = if (unreadMemberRequestsCount > 0) CyberAmber else CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "Zgłoszenia ($unreadMemberRequestsCount)" else "Requests ($unreadMemberRequestsCount)",
                                color = if (unreadMemberRequestsCount > 0) CyberAmber else CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Clean 3-tab section switcher to keep family features organized without clutter
                    val tabs = if (isPl) {
                        listOf(
                            "Kontrola Rodzicielska (${parentalPolicies.size})",
                            "Lokalizacja i Aktywność",
                            "Subkonta (${subAccounts.size})"
                        )
                    } else {
                        listOf(
                            "Parental Control (${parentalPolicies.size})",
                            "Location & Activity",
                            "Sub-Accounts (${subAccounts.size})"
                        )
                    }
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = CyberObsidian,
                        contentColor = CyberCyan,
                        edgePadding = 4.dp,
                        indicator = { tabPositions ->
                            if (selectedTab < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = CyberCyan
                                )
                            }
                        }
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                modifier = Modifier.testTag("family_tab_$idx"),
                                text = {
                                    Text(
                                        text = label,
                                        color = if (selectedTab == idx) CyberCyan else CyberTextSecondary,
                                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            item {
                FamilyParentalControlContent(
                    policies = parentalPolicies,
                    onOpenAddDialog = { showAddParentalModal = true },
                    onUpdatePolicy = onUpdateParentalPolicy,
                    onPingLocation = onPingParentalPolicyLocation,
                    onDeletePolicy = onDeleteParentalPolicy
                )
            }
        } else if (selectedTab == 1) {
            item {
                FamilyLocationActivityContent(
                    policies = parentalPolicies,
                    devices = devices,
                    liveLocation = liveLocation,
                    onToggleLiveGps = onToggleFamilyLiveGps,
                    onPingPolicyLocation = onPingParentalPolicyLocation
                )
            }
        } else if (subAccounts.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(40.dp))
                        Text(
                            text = if (isPl) "Brak utworzonych Subkont" else "No Sub-Accounts Created Yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (isPl) {
                                "Kliknij „+ Utwórz Subkonto”, aby utworzyć dostęp dla członka z bezpiecznym hasłem, limitem 1 urządzenia i automatycznym powiadomieniem e-mail."
                            } else {
                                "Tap \"+ Create Sub-Account\" to invite a member with a generated password, strict 1-device limit, and automated welcome credentials email."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        } else {
            items(subAccounts, key = { it.id }) { member ->
                val statusEnum = member.statusEnum()
                val statusColor = when (statusEnum) {
                    SubAccountStatus.ACTIVE -> CyberEmerald
                    SubAccountStatus.SUSPENDED -> CyberCrimson
                    SubAccountStatus.PENDING -> CyberAmber
                }
                val deliveryEnum = member.emailStatusEnum()
                val deliveryLabel = when (deliveryEnum) {
                    CredentialsEmailStatus.SENT -> if (isPl) "E-mail: Wysłano" else "Email: Sent"
                    CredentialsEmailStatus.FAILED -> if (isPl) "E-mail: Błąd wysyłki" else "Email: Failed"
                    CredentialsEmailStatus.COPIED_MANUALLY -> if (isPl) "Skopiowano ręcznie" else "Copied Manually"
                    CredentialsEmailStatus.NOT_SENT -> if (isPl) "Nie wysłano e-maila" else "Not Emailed"
                }
                val deliveryColor = when (deliveryEnum) {
                    CredentialsEmailStatus.SENT -> CyberEmerald
                    CredentialsEmailStatus.FAILED -> CyberCrimson
                    CredentialsEmailStatus.COPIED_MANUALLY -> CyberCyan
                    CredentialsEmailStatus.NOT_SENT -> CyberTextSecondary
                }
                val hasDevice = member.linkedDeviceId.isNotBlank()

                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (statusEnum == SubAccountStatus.SUSPENDED) CyberCrimson else CyberBorder
                    ),
                    modifier = Modifier.testTag("subaccount_card_${member.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = member.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                            StatusPill(text = statusEnum.name, color = statusColor)
                        }

                        // Metadata & Delivery Status Row
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Filled.Devices,
                                            contentDescription = null,
                                            tint = if (hasDevice) CyberEmerald else CyberAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (hasDevice) {
                                                "${if (isPl) "Urządzenie (1/1)" else "Linked Device (1/1)"}: ${member.linkedDeviceName.ifBlank { member.linkedDeviceId }}"
                                            } else {
                                                if (isPl) "Urządzenie (0/1): Nieprzypisane" else "Linked Device (0/1): Unassigned"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hasDevice) CyberTextPrimary else CyberAmber,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isPl) "Ostatnia aktywność" else "Last Active"}: ${member.lastActiveLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                    StatusPill(text = deliveryLabel, color = deliveryColor)
                                }
                            }
                        }

                        // Quick Actions
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    resetTargetMember = member
                                    resetPasswordValue = SubAccountSecurityEngine.generateSecurePassword(14)
                                    resetSendEmailAuto = true
                                },
                                border = BorderStroke(1.dp, CyberCyan),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reset_pwd_sub_${member.id}")
                            ) {
                                Icon(Icons.Filled.VpnKey, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPl) "Reset hasła" else "Reset Password", color = CyberTextPrimary)
                            }

                            OutlinedButton(
                                onClick = {
                                    onResendCredentialsEmail(member) { freshPass ->
                                        shareableDialogData = ShareableCredentialsDialogData(
                                            subId = member.id,
                                            memberName = member.fullName,
                                            email = member.email,
                                            plainPassword = freshPass,
                                            emailWasSent = true
                                        )
                                    }
                                },
                                border = BorderStroke(1.dp, CyberViolet),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("resend_email_sub_${member.id}")
                            ) {
                                Icon(Icons.Filled.MailOutline, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPl) "Wyślij ponownie e-mail" else "Resend Credentials Email", color = CyberTextPrimary)
                            }

                            OutlinedButton(
                                onClick = { onToggleSuspend(member) },
                                border = BorderStroke(
                                    1.dp,
                                    if (statusEnum == SubAccountStatus.SUSPENDED) CyberEmerald else CyberAmber
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("suspend_toggle_sub_${member.id}")
                            ) {
                                Icon(
                                    imageVector = if (statusEnum == SubAccountStatus.SUSPENDED) Icons.Filled.CheckCircle else Icons.Filled.Block,
                                    contentDescription = null,
                                    tint = if (statusEnum == SubAccountStatus.SUSPENDED) CyberEmerald else CyberAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (statusEnum == SubAccountStatus.SUSPENDED) {
                                        if (isPl) "Aktywuj" else "Activate"
                                    } else {
                                        if (isPl) "Zawieś" else "Suspend"
                                    },
                                    color = CyberTextPrimary
                                )
                            }

                            if (hasDevice) {
                                OutlinedButton(
                                    onClick = { onUnbindDevice(member) },
                                    border = BorderStroke(1.dp, CyberAmber),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("unbind_device_sub_${member.id}")
                                ) {
                                    Icon(Icons.Filled.LinkOff, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPl) "Odłącz urządzenie" else "Disconnect Device", color = CyberTextPrimary)
                                }
                            }

                            OutlinedButton(
                                onClick = { deleteConfirmMember = member },
                                border = BorderStroke(1.dp, CyberCrimson),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("delete_sub_${member.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPl) "Usuń" else "Delete", color = CyberCrimson)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddParentalModal) {
        AddParentalPolicyDialog(
            onDismiss = { showAddParentalModal = false },
            onCreate = onCreateParentalPolicy
        )
    }

    // + Create Sub-Account Modal
    if (showCreateModal) {
        AlertDialog(
            onDismissRequest = { showCreateModal = false },
            containerColor = CyberMidnight,
            title = {
                Text(
                    text = if (isPl) "Utwórz Subkonto Członka" else "Create Member Sub-Account",
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(if (isPl) "Imię i nazwisko członka" else "Member Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_sub_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text(if (isPl) "E-mail Subkonta" else "Sub-Account Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            autoCorrectEnabled = false,
                            capitalization = KeyboardCapitalization.None
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_sub_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text(if (isPl) "Wygenerowane hasło (min. 8 znaków)" else "Generated Password (min 8 chars)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            autoCorrectEnabled = false,
                            capitalization = KeyboardCapitalization.None
                        ),
                        trailingIcon = {
                            IconButton(
                                onClick = { newPassword = SubAccountSecurityEngine.generateSecurePassword(14) },
                                modifier = Modifier.testTag("generate_sub_password_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Generate Secure Password", tint = CyberCyan)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_sub_password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberAmber,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { newPassword = SubAccountSecurityEngine.generateSecurePassword(14) },
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Generuj hasło" else "Generate", color = CyberTextPrimary, style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = {
                                copyCredentialsToClipboard(
                                    memberName = newName.ifBlank { "Member" },
                                    email = newEmail,
                                    password = newPassword,
                                    subId = null
                                )
                            },
                            border = BorderStroke(1.dp, CyberEmerald),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_sub_credentials_btn")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Kopiuj dane" else "Copy Creds", color = CyberEmerald, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = sendEmailAuto,
                            onCheckedChange = { sendEmailAuto = it },
                            colors = CheckboxDefaults.colors(checkedColor = CyberCyan, checkmarkColor = CyberObsidian),
                            modifier = Modifier.testTag("send_sub_email_checkbox")
                        )
                        Text(
                            text = if (isPl) "Wyślij dane logowania automatycznie e-mailem" else "Send login credentials automatically via email",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPl) "Aktywne natychmiast" else "Active immediately",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                        Switch(
                            checked = activeImmediately,
                            onCheckedChange = { activeImmediately = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald),
                            modifier = Modifier.testTag("sub_active_immediately_switch")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pwdCopy = newPassword.trim()
                        val emailCopy = newEmail.trim()
                        onCreateSubAccount(
                            newName.trim(),
                            emailCopy,
                            pwdCopy,
                            activeImmediately,
                            sendEmailAuto
                        ) { res ->
                            res.onSuccess { created ->
                                showCreateModal = false
                                shareableDialogData = ShareableCredentialsDialogData(
                                    subId = created.id,
                                    memberName = created.fullName,
                                    email = created.email,
                                    plainPassword = pwdCopy,
                                    emailWasSent = created.emailStatusEnum() == CredentialsEmailStatus.SENT
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_create_subaccount_btn")
                ) {
                    Text(if (isPl) "Utwórz Subkonto" else "Create Sub-Account", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreateModal = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isPl) "Anuluj" else "Cancel", color = CyberTextSecondary)
                }
            }
        )
    }

    // Reset Password Modal
    resetTargetMember?.let { target ->
        AlertDialog(
            onDismissRequest = { resetTargetMember = null },
            containerColor = CyberMidnight,
            title = {
                Text(
                    text = if (isPl) "Resetuj hasło: ${target.fullName}" else "Reset Password: ${target.fullName}",
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPl) {
                            "Poprzednie hasło zostanie natychmiast unieważnione po zatwierdzeniu."
                        } else {
                            "The previous password will be invalidated immediately upon saving."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                    OutlinedTextField(
                        value = resetPasswordValue,
                        onValueChange = { resetPasswordValue = it },
                        label = { Text(if (isPl) "Nowe hasło" else "New Password") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            autoCorrectEnabled = false,
                            capitalization = KeyboardCapitalization.None
                        ),
                        trailingIcon = {
                            IconButton(onClick = { resetPasswordValue = SubAccountSecurityEngine.generateSecurePassword(14) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Generate", tint = CyberCyan)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = resetSendEmailAuto,
                            onCheckedChange = { resetSendEmailAuto = it },
                            colors = CheckboxDefaults.colors(checkedColor = CyberCyan, checkmarkColor = CyberObsidian)
                        )
                        Text(
                            text = if (isPl) "Wyślij nowe hasło automatycznie e-mailem" else "Email new credentials automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pwdCopy = resetPasswordValue.trim()
                        if (pwdCopy.length < 8) return@Button
                        onResetSubAccountPassword(target, pwdCopy, resetSendEmailAuto) { delivered ->
                            resetTargetMember = null
                            shareableDialogData = ShareableCredentialsDialogData(
                                subId = target.id,
                                memberName = target.fullName,
                                email = target.email,
                                plainPassword = pwdCopy,
                                emailWasSent = delivered
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isPl) "Zapisz nowe hasło" else "Save New Password", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetTargetMember = null }, modifier = Modifier.height(48.dp)) {
                    Text(if (isPl) "Anuluj" else "Cancel", color = CyberTextSecondary)
                }
            }
        )
    }

    // One-time Copy Credentials Confirmation Modal with separate exact Copy Email & Copy Password actions
    shareableDialogData?.let { data ->
        var copiedFieldHint by remember(data.subId, data.plainPassword) { mutableStateOf<String?>(null) }
        fun copySingleField(label: String, value: String) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText(label, value.trim()))
            copiedFieldHint = label
            onMarkCredentialsCopied(data.subId)
        }

        AlertDialog(
            onDismissRequest = { shareableDialogData = null },
            containerColor = CyberMidnight,
            title = {
                Text(
                    text = if (isPl) "Dane logowania Subkonta" else "Sub-Account Access Credentials",
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = CyberEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberEmerald)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isPl) {
                                    "Dane zweryfikowane (PBKDF2) i gotowe w zakładce Logowanie Subkonta."
                                } else {
                                    "Credentials verified (PBKDF2) & ready for the Sub-Account Login tab."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        color = if (data.emailWasSent) CyberEmerald.copy(alpha = 0.10f) else CyberAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (data.emailWasSent) CyberEmerald.copy(alpha = 0.6f) else CyberAmber)
                    ) {
                        Text(
                            text = if (data.emailWasSent) {
                                if (isPl) "E-mail z danymi został wysłany automatycznie na ${data.email}."
                                else "Welcome credentials email dispatched to ${data.email}."
                            } else {
                                if (isPl) "Użyj osobnych przycisków poniżej, aby skopiować dokładnie sam e-mail i samo hasło bez dodatkowego tekstu."
                                else "Use the separate buttons below to copy the exact email and exact password with zero extra text."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = "${if (isPl) "Członek" else "Member"}: ${data.memberName}",
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    // Exact Email Copy Row
                    Surface(
                        color = CyberObsidian.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPl) "E-mail logowania" else "Login Email",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                                Text(
                                    text = data.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { copySingleField(if (isPl) "E-mail" else "Email", data.email) },
                                modifier = Modifier.testTag("copy_sub_email_only_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = if (isPl) "Kopiuj e-mail" else "Copy email",
                                    tint = CyberCyan
                                )
                            }
                        }
                    }

                    // Exact Password Copy Row
                    Surface(
                        color = CyberObsidian.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPl) "Dokładne hasło" else "Exact Password",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                                Text(
                                    text = data.plainPassword,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberAmber,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            IconButton(
                                onClick = { copySingleField(if (isPl) "Hasło" else "Password", data.plainPassword) },
                                modifier = Modifier.testTag("copy_sub_password_only_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = if (isPl) "Kopiuj hasło" else "Copy password",
                                    tint = CyberAmber
                                )
                            }
                        }
                    }

                    if (copiedFieldHint != null) {
                        Text(
                            text = if (isPl) "Skopiowano do schowka: $copiedFieldHint"
                            else "Copied to clipboard: $copiedFieldHint",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        copyCredentialsToClipboard(data.memberName, data.email, data.plainPassword, data.subId)
                        shareableDialogData = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("modal_copy_credentials_btn")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPl) "Kopiuj instrukcję" else "Copy Full Info", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { shareableDialogData = null }, modifier = Modifier.height(48.dp)) {
                    Text(if (isPl) "Zamknij" else "Close", color = CyberTextSecondary)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    deleteConfirmMember?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmMember = null },
            containerColor = CyberMidnight,
            title = {
                Text(
                    text = if (isPl) "Usuń Subkonto?" else "Delete Sub-Account?",
                    color = CyberCrimson,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isPl) {
                        "Czy na pewno trwale usunąć subkonto ${target.fullName} (${target.email})? Natychmiast straci ono dostęp do aplikacji."
                    } else {
                        "Permanently delete ${target.fullName} (${target.email})? Their access and device binding will be revoked immediately."
                    },
                    color = CyberTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSubAccount(target)
                        deleteConfirmMember = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isPl) "Usuń trwale" else "Delete Permanently", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmMember = null }, modifier = Modifier.height(48.dp)) {
                    Text(if (isPl) "Anuluj" else "Cancel", color = CyberTextSecondary)
                }
            }
        )
    }
}
