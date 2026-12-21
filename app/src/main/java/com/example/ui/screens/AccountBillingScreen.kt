package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.R
import com.example.ui.theme.CyberCrimson
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminPayoutConfig
import com.example.data.model.AuditReportPeriod
import com.example.data.model.BillingInvoice
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.CyberNavDestination
import com.example.data.model.PaymentProvider
import com.example.data.model.PaymentReminderState
import com.example.data.model.ProtectedDevice
import com.example.data.model.PublicCheckoutConfig
import com.example.data.model.SecurityProfile
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThreatEvent
import com.example.security.CYBERSENTRY_COMPANY_NAME
import com.example.security.CYBERSENTRY_POSTAL_ADDRESS
import com.example.security.CYBERSENTRY_PRODUCT_BRAND
import com.example.security.InternationalComplianceAndOsEngine
import com.example.ui.components.CyberCard
import com.example.ui.components.InvoicePreviewDialog
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountBillingScreen(
    isGuestMode: Boolean,
    isDesktopLayout: Boolean,
    userEmail: String,
    userId: String = "",
    profile: SecurityProfile?,
    devices: List<ProtectedDevice>,
    invoices: List<BillingInvoice>,
    onSaveBillingProfile: (
        fullName: String,
        alertEmail: String,
        phoneNumber: String,
        company: String,
        taxId: String,
        address: String,
        city: String,
        postalCode: String,
        country: String,
        paymentMethodLabel: String,
        preferredPayment: PaymentProvider,
        autoRenew: Boolean
    ) -> Unit,
    onPurchasePlan: (
        tier: SubscriptionTier,
        billingCycle: String,
        provider: PaymentProvider,
        customerName: String,
        customerAddress: String,
        taxId: String,
        maskedPaymentLabel: String,
        threeDsVerificationRef: String
    ) -> Unit,
    onExportInvoicePdf: (BillingInvoice) -> Unit,
    onDeleteInvoice: (String) -> Unit = {},
    membershipKey: String = "",
    appPinEnabled: Boolean = false,
    onConfigureAppPin: (enabled: Boolean, pin: String) -> Unit = { _, _ -> },
    onNavigate: (CyberNavDestination) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenDataProtection: () -> Unit,
    onOpenTerms: () -> Unit,
    paymentReminder: PaymentReminderState = PaymentReminderState(),
    onTogglePaymentReminders: (Boolean) -> Unit = {},
    onSendPaymentReminderNow: () -> Unit = {},
    onReportPaymentOrAccountIssue: (String, String) -> Unit = { _, _ -> },
    onSendVerificationLetter: () -> Unit = {},
    onGeneratePeriodicAudit: (AuditReportPeriod) -> Unit = {},
    isAdminGoogleUser: Boolean = false,
    adminPayoutConfig: AdminPayoutConfig = AdminPayoutConfig(),
    publicCheckoutConfig: PublicCheckoutConfig = PublicCheckoutConfig(),
    pendingRegistrationTier: SubscriptionTier? = null,
    pendingRegistrationGateway: PaymentProvider = PaymentProvider.PAYPAL,
    onDismissPendingRegistrationCheckout: () -> Unit = {},
    onSaveAdminPayoutConfig: (
        paypalEmail: String,
        paypalSynced: Boolean,
        googlePayMerchantId: String,
        googlePaySynced: Boolean,
        bankAccountHolder: String,
        bankName: String,
        bankAccountMasked: String,
        payoutCardLabel: String,
        autoRouteToPayPal: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    threats: List<ThreatEvent> = emptyList(),
    scannedFilesCount: Int = 0,
    onDeleteDevice: (ProtectedDevice) -> Unit = {},
    onDeleteThreat: (ThreatEvent) -> Unit = {},
    onClearAllThreats: (List<ThreatEvent>) -> Unit = {},
    onRunFullScan: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val activeTier = profile?.tierEnum() ?: SubscriptionTier.FREE
    var billingCycle by remember { mutableStateOf("MONTHLY") }

    var fullName by remember(profile?.billingFullName) { mutableStateOf(profile?.billingFullName ?: "") }
    var alertEmail by remember(profile?.alertEmail, userEmail) { mutableStateOf(profile?.alertEmail?.ifBlank { userEmail } ?: userEmail) }
    var phoneNumber by remember(profile?.phoneNumber) { mutableStateOf(profile?.phoneNumber ?: "") }
    var company by remember(profile?.billingCompany) { mutableStateOf(profile?.billingCompany ?: "") }
    var taxId by remember(profile?.billingTaxId) { mutableStateOf(profile?.billingTaxId ?: "") }
    var address by remember(profile?.billingAddress) { mutableStateOf(profile?.billingAddress ?: "") }
    var city by remember(profile?.billingCity) { mutableStateOf(profile?.billingCity ?: "") }
    var postalCode by remember(profile?.billingPostalCode) { mutableStateOf(profile?.billingPostalCode ?: "") }
    var country by remember(profile?.billingCountry) { mutableStateOf(profile?.billingCountry?.ifBlank { "United Kingdom" } ?: "United Kingdom") }
    var paymentMethodLabel by remember(profile?.paymentMethodLabel) { mutableStateOf(profile?.paymentMethodLabel ?: "") }
    var preferredPayment by remember(profile?.preferredPayment) {
        mutableStateOf(profile?.paymentEnum() ?: PaymentProvider.STRIPE)
    }
    var autoRenew by remember(profile?.autoRenew) { mutableStateOf(profile?.autoRenew ?: true) }

    val countryLaw = remember(country) { InternationalComplianceAndOsEngine.resolveCountryProfile(country) }

    var checkoutTier by remember(pendingRegistrationTier) { mutableStateOf(pendingRegistrationTier) }
    var selectedCheckoutProvider by remember(preferredPayment, pendingRegistrationGateway) {
        mutableStateOf(if (pendingRegistrationTier != null) pendingRegistrationGateway else preferredPayment)
    }
    var previewInvoice by remember { mutableStateOf<BillingInvoice?>(null) }
    var deviceToRemove by remember { mutableStateOf<ProtectedDevice?>(null) }
    var confirmClearThreats by remember { mutableStateOf(false) }

    if (deviceToRemove != null) {
        val target = deviceToRemove!!
        AlertDialog(
            onDismissRequest = { deviceToRemove = null },
            containerColor = CyberMidnight,
            title = { Text(if (isPl) "Usuń urządzenie" else "Remove Device", color = CyberTextPrimary) },
            text = {
                Text(
                    if (isPl) "Czy na pewno chcesz odłączyć i usunąć „${target.name}” z konta?"
                    else "Are you sure you want to remove \"${target.name}\" from your account?",
                    color = CyberTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDevice(target)
                        deviceToRemove = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = Color.White),
                    modifier = Modifier.testTag("account_confirm_delete_device_btn")
                ) {
                    Text(if (isPl) "Usuń" else "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deviceToRemove = null }) {
                    Text(if (isPl) "Anuluj" else "Cancel", color = CyberCyan)
                }
            }
        )
    }

    if (confirmClearThreats) {
        AlertDialog(
            onDismissRequest = { confirmClearThreats = false },
            containerColor = CyberMidnight,
            title = { Text(if (isPl) "Usuń wykryte zagrożenia" else "Clear Detected Threats", color = CyberTextPrimary) },
            text = {
                Text(
                    if (isPl) "Usunąć wszystkie wykryte wirusy, spyware i alerty (${threats.size}) z historii konta?"
                    else "Remove all detected viruses, spyware, and threat logs (${threats.size}) from your account?",
                    color = CyberTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllThreats(threats)
                        confirmClearThreats = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = Color.White),
                    modifier = Modifier.testTag("account_confirm_clear_threats_btn")
                ) {
                    Text(if (isPl) "Usuń wszystkie" else "Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearThreats = false }) {
                    Text(if (isPl) "Anuluj" else "Cancel", color = CyberCyan)
                }
            }
        )
    }

    if (previewInvoice != null) {
        val inv = previewInvoice!!
        InvoicePreviewDialog(
            invoice = inv,
            onExportPdf = { onExportInvoicePdf(inv) },
            onDismiss = { previewInvoice = null }
        )
    }

    if (checkoutTier != null) {
        val tier = checkoutTier!!
        val combinedAddress = listOf(address, city, postalCode, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { country }
        SecureCheckoutDialog(
            tier = tier,
            initialBillingCycle = billingCycle,
            initialProvider = selectedCheckoutProvider,
            customerName = fullName.ifBlank { userEmail },
            customerEmail = alertEmail.ifBlank { userEmail },
            customerAddress = combinedAddress,
            taxId = taxId,
            adminPayPalMerchantEmail = publicCheckoutConfig.paypalMerchantEmail,
            cloudBillingRestricted = countryLaw.cloudBillingRestricted,
            countryRestrictionReason = if (isPl) countryLaw.legalSummaryPl else countryLaw.legalSummaryEn,
            onPaymentConfirmed = { confirmedTier, confirmedCycle, confirmedProvider, confirmedName, confirmedAddr, confirmedTax, maskedLabel, threeDsRef ->
                onPurchasePlan(
                    confirmedTier,
                    confirmedCycle,
                    confirmedProvider,
                    confirmedName,
                    confirmedAddr,
                    confirmedTax,
                    maskedLabel,
                    threeDsRef
                )
                checkoutTier = null
                onDismissPendingRegistrationCheckout()
            },
            onDismiss = {
                checkoutTier = null
                onDismissPendingRegistrationCheckout()
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isGuestMode) {
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_billing_restriction_card"),
                    borderColor = CyberAmber
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Konto i Płatności Niedostępne w Trybie Gościa" else "Account & Billing Restricted in Guest Mode",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) "Zarządzanie subskrypcją, faktury PDF oraz profile płatności wymagają rejestracji lub zalogowania."
                                else "Subscription management, PDF invoices, and billing profiles require a registered CyberSentry account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenAuth,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Text(if (isPl) "Zaloguj się / Zarejestruj konto" else "Sign In / Register Account", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = strings.userDashboardTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = CyberTextPrimary
            )
        }

        // Automatic background account sync indicator (replaces manual sync panel)
        item {
            val autoCode = remember(userId, userEmail) {
                com.example.security.WebBridgeSyncEngine.generateAccountSyncCode(userId, userEmail)
            }
            Surface(
                color = CyberEmerald.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auto_sync_status_strip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Synchronizacja aktywna • cybersentry.syncpowerhost.com" else "Automatic sync active • cybersentry.syncpowerhost.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (autoCode.isNotBlank()) {
                        Text(
                            text = autoCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (membershipKey.isNotBlank()) {
            item {
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyberEmerald
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = CyberEmerald)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Aktywny Klucz Członkowski (Membership Key)" else "Active Subscription Membership Key",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = membershipKey,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberEmerald
                            )
                        }
                        StatusPill(text = activeTier.name, color = CyberEmerald)
                    }
                }
            }
        }

        // Payment Reminders, Account/Billing Alerts & Periodic Multi-Device Audit Reports Card
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("billing_payment_reminders_card"),
                borderColor = if (paymentReminder.hasPaymentProblem || paymentReminder.hasAccountProblem) CyberAmber else CyberCyan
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
                            tint = if (paymentReminder.hasPaymentProblem) CyberCrimson else CyberAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPl) "Przypomnienia o Płatności i Alerty Konta" else "Service Payment Reminders & Account Alerts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Alerty, faktury, umowy i raporty kierowane na $CYBERSENTRY_SUPPORT_EMAIL"
                                } else {
                                    "Alerts, invoices, contracts & audits dispatched to $CYBERSENTRY_SUPPORT_EMAIL"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald
                            )
                        }
                    }
                    Switch(
                        checked = paymentReminder.autoRemindEnabled,
                        onCheckedChange = onTogglePaymentReminders,
                        modifier = Modifier.testTag("billing_auto_remind_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberObsidian,
                            checkedTrackColor = CyberEmerald
                        )
                    )
                }

                Spacer(Modifier.height(8.dp))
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
                            Text(
                                text = if (paymentReminder.amountDueUsd > 0.0) {
                                    if (isPl) {
                                        "Następna płatność: ${paymentReminder.nextDueDateLabel} (${paymentReminder.daysUntilDue} dni)"
                                    } else {
                                        "Next payment due: ${paymentReminder.nextDueDateLabel} (${paymentReminder.daysUntilDue} days)"
                                    }
                                } else {
                                    if (isPl) "Brak zaległych opłat (Plan FREE)" else "No payment due (FREE Plan)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                            if (paymentReminder.amountDueUsd > 0.0) {
                                StatusPill(
                                    text = String.format(Locale.US, "$%.2f", paymentReminder.amountDueUsd),
                                    color = CyberAmber
                                )
                            }
                        }
                        Text(
                            text = if (isPl) paymentReminder.issueSummaryPl else paymentReminder.issueSummaryEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendPaymentReminderNow,
                        border = BorderStroke(1.dp, CyberAmber),
                        modifier = Modifier.testTag("billing_send_payment_reminder_btn")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isPl) "Wyślij Przypomnienie" else "Send Payment Reminder",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberAmber
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onReportPaymentOrAccountIssue(
                                if (isPl) "Problem z płatnością lub kontem CyberSentry" else "CyberSentry Payment or Account Problem",
                                if (isPl) {
                                    "Konto: $userEmail • Plan: ${activeTier.name} • Zgłoszenie problemu z płatnością lub subskrypcją do weryfikacji."
                                } else {
                                    "Account: $userEmail • Plan: ${activeTier.name} • Billing or account issue reported for support review."
                                }
                            )
                        },
                        border = BorderStroke(1.dp, CyberCrimson),
                        modifier = Modifier.testTag("billing_report_issue_btn")
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isPl) "Zgłoś Problem Płatności" else "Report Payment Issue",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCrimson
                        )
                    }
                    OutlinedButton(
                        onClick = onSendVerificationLetter,
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier.testTag("billing_send_verification_btn")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isPl) "List Weryfikacyjny" else "Verification Letter",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isPl) "Audyt Bezpieczeństwa Urządzeń (E-mail + Skrzynka):" else "Account Device Audit Reports (Email + Inbox):",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuditReportPeriod.entries.forEach { period ->
                        OutlinedButton(
                            onClick = { onGeneratePeriodicAudit(period) },
                            border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("billing_audit_${period.code.lowercase()}_btn")
                        ) {
                            Text(
                                text = when (period) {
                                    AuditReportPeriod.WEEKLY -> if (isPl) "Tygodniowy" else "Weekly"
                                    AuditReportPeriod.MONTHLY -> if (isPl) "Miesięczny" else "Monthly"
                                    AuditReportPeriod.YEARLY -> if (isPl) "Roczny" else "Yearly"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberViolet,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // User Profile & Quota Overview Card
        item {
            val maxDev = activeTier.maxDevices
            val ratio = (devices.size.toFloat() / maxDev.toFloat()).coerceIn(0f, 1f)
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = when (activeTier) {
                    SubscriptionTier.FREE -> CyberCyan
                    SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> CyberEmerald
                    SubscriptionTier.ULTIMATE -> CyberViolet
                    SubscriptionTier.BUSINESS -> CyberAmber
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = fullName.ifBlank { userEmail.substringBefore("@").ifBlank { "CyberSentry User" } },
                                style = MaterialTheme.typography.titleLarge,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    StatusPill(
                        text = activeTier.canonicalTier().name,
                        color = when (activeTier) {
                            SubscriptionTier.FREE -> CyberCyan
                            SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> CyberEmerald
                            SubscriptionTier.ULTIMATE -> CyberViolet
                            SubscriptionTier.BUSINESS -> CyberAmber
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.familyDevicesQuotaPrefix,
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "${devices.size} / ${if (maxDev >= 999) "∞" else maxDev}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (devices.size >= maxDev) CyberAmber else CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (devices.size >= maxDev) CyberAmber else CyberCyan,
                    trackColor = CyberObsidian
                )
                Spacer(Modifier.height(10.dp))
                val authProviderLabel = remember(userId) {
                    val providers = Firebase.auth.currentUser?.providerData
                        ?.map { it.providerId }
                        ?.filter { it != "firebase" }
                        .orEmpty()
                    when {
                        providers.contains("password") && providers.contains("google.com") -> "Email + Google"
                        providers.contains("password") -> if (isPl) "E-mail i Hasło" else "Email & Password"
                        providers.contains("google.com") -> "Google"
                        providers.contains("microsoft.com") -> "Microsoft"
                        providers.contains("apple.com") -> "Apple"
                        isGuestMode -> if (isPl) "Gość" else "Guest"
                        else -> "Firebase Auth"
                    }
                }
                val syncCodeDisplay = remember(userId, userEmail) {
                    com.example.security.WebBridgeSyncEngine.generateAccountSyncCode(userId, userEmail)
                }
                Surface(
                    color = CyberObsidian.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isPl) "Profil powiązany z cybersentry.syncpowerhost.com" else "Unified profile synced with cybersentry.syncpowerhost.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isPl) "Metoda logowania" else "Sign-in method"}: $authProviderLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        if (phoneNumber.isNotBlank()) {
                            Text(
                                text = "${if (isPl) "Telefon" else "Phone"}: $phoneNumber",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                        if (company.isNotBlank()) {
                            Text(
                                text = "${if (isPl) "Firma" else "Company"}: $company",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                        Text(
                            text = "${if (isPl) "Kraj / Region" else "Country / Region"}: $country (${countryLaw.isoCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = "${if (isPl) "Auto-odnawianie" else "Auto-renew"}: ${if (autoRenew) (if (isPl) "Aktywne" else "Enabled") else (if (isPl) "Wyłączone" else "Disabled")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (autoRenew) CyberEmerald else CyberAmber
                        )
                        if (syncCodeDisplay.isNotBlank()) {
                            Text(
                                text = "${if (isPl) "Kod konta" else "Account Sync ID"}: $syncCodeDisplay",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onNavigate(CyberNavDestination.CLOUD_PC_SYNC) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Devices, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "Zarządzaj urządzeniami (limit planu: $maxDev)" else "Manage Devices (plan limit: $maxDev)",
                        color = CyberCyan
                    )
                }
            }
        }

        // Device & Virus / Spyware Threat Management Center
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_device_threat_mgmt_card"),
                borderColor = if (threats.isNotEmpty()) CyberCrimson else CyberEmerald
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = if (threats.isNotEmpty()) CyberCrimson else CyberEmerald
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPl) "Zarządzanie Urządzeniami i Zagrożeniami" else "Device & Threat Management Center",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) {
                                    "Urządzenia: ${devices.size} • Zagrożenia: ${threats.size} • Pliki: $scannedFilesCount"
                                } else {
                                    "Devices: ${devices.size} • Threats: ${threats.size} • Scanned: $scannedFilesCount"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    StatusPill(
                        text = if (threats.isEmpty()) (if (isPl) "CZYSTO" else "CLEAN") else "${threats.size}",
                        color = if (threats.isEmpty()) CyberEmerald else CyberCrimson
                    )
                }

                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onRunFullScan,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        modifier = Modifier.testTag("account_run_scan_btn")
                    ) {
                        Text(if (isPl) "Skanuj teraz" else "Run Scan", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CyberNavDestination.ANTIVIRUS_PANEL) },
                        border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("account_open_antivirus_btn")
                    ) {
                        Text(if (isPl) "Antywirus" else "Antivirus", color = CyberEmerald)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CyberNavDestination.SCANNED_FILES) },
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("account_open_scanned_files_btn")
                    ) {
                        Text(if (isPl) "Pliki ($scannedFilesCount)" else "Files ($scannedFilesCount)", color = CyberCyan)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CyberNavDestination.ANTI_THEFT) },
                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("account_open_antitheft_btn")
                    ) {
                        Text("Anti-Theft", color = CyberAmber)
                    }
                }

                // Connected Devices quick removal list
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.35f))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isPl) "Podłączone urządzenia (${devices.size})" else "Connected Devices (${devices.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                if (devices.isEmpty()) {
                    Text(
                        text = if (isPl) "Brak przypisanych urządzeń." else "No devices linked yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                } else {
                    devices.take(6).forEach { dev ->
                        Surface(
                            color = CyberObsidian.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dev.name.ifBlank { dev.platform },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${dev.platform} • ${dev.osInfo.ifBlank { "Protected" }} • ${dev.securityScore}/100",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { deviceToRemove = dev },
                                    modifier = Modifier.testTag("account_delete_device_${dev.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = if (isPl) "Usuń urządzenie" else "Remove device",
                                        tint = CyberCrimson
                                    )
                                }
                            }
                        }
                    }
                }

                // Detected Viruses / Spyware / Threats list with Delete & Clear All
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.35f))
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPl) "Wykryte wirusy, spyware i alerty (${threats.size})" else "Detected Viruses, Spyware & Threats (${threats.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (threats.isEmpty()) CyberEmerald else CyberCrimson,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (threats.isNotEmpty() && !isGuestMode) {
                        TextButton(
                            onClick = { confirmClearThreats = true },
                            modifier = Modifier.testTag("account_clear_all_threats_btn")
                        ) {
                            Text(
                                text = if (isPl) "Usuń wszystkie" else "Clear All",
                                color = CyberCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (threats.isEmpty()) {
                    Text(
                        text = if (isPl) "Brak aktywnych wirusów, spyware ani złośliwego oprogramowania." else "No detected viruses, spyware, or malware threats.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberEmerald
                    )
                } else {
                    threats.take(8).forEach { threat ->
                        Surface(
                            color = CyberCrimson.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberCrimson.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = threat.title.ifBlank { threat.category },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${threat.category} • ${threat.severity} • ${threat.actionStatus}${if (threat.deviceName.isNotBlank()) " • ${threat.deviceName}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteThreat(threat) },
                                    modifier = Modifier.testTag("account_delete_threat_${threat.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = if (isPl) "Usuń zagrożenie" else "Remove threat",
                                        tint = CyberCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expanded Security Profile & App PIN Lock Settings Card
        item {
            var pinToggle by remember(appPinEnabled) { mutableStateOf(appPinEnabled) }
            var pinDraft by remember { mutableStateOf("") }
            val auditScoreVal = profile?.lastAuditScore?.toInt() ?: 0
            val codeHash = profile?.protectionCodeHash?.ifBlank { "VERIFIED" } ?: "VERIFIED"
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Blokada PIN Dostępu do Aplikacji i Profil" else "App Access PIN Lock & Security Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.securityFingerprintLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    StatusPill(text = codeHash.take(18), color = CyberEmerald)
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.securityScoreLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    StatusPill(text = "$auditScoreVal / 100", color = CyberCyan)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPl) "Wymagaj kodu PIN przy otwieraniu aplikacji" else "Require PIN Lock on App Launch",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = pinToggle,
                        onCheckedChange = { enabled ->
                            pinToggle = enabled
                            if (!enabled) {
                                onConfigureAppPin(false, "")
                            }
                        },
                        modifier = Modifier.testTag("app_pin_lock_switch"),
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberCyan)
                    )
                }
                if (pinToggle) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinDraft,
                        onValueChange = { pinDraft = it.filter { c -> c.isDigit() }.take(8) },
                        label = { Text(if (isPl) "Ustaw 4–8 cyfrowy PIN dostępu" else "Set 4–8 digit App Access PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("app_pin_setting_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (pinDraft.length >= 4) {
                                onConfigureAppPin(true, pinDraft)
                                pinDraft = ""
                            }
                        },
                        enabled = pinDraft.length >= 4,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_app_pin_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                    ) {
                        Text(if (isPl) "Zapisz PIN blokady aplikacji" else "Save App Access PIN", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Plans Header + Billing Cycle Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.plansTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = billingCycle == "MONTHLY",
                        onClick = { billingCycle = "MONTHLY" },
                        label = { Text(if (isPl) "Miesięcznie" else "Monthly") }
                    )
                    FilterChip(
                        selected = billingCycle == "YEARLY",
                        onClick = { billingCycle = "YEARLY" },
                        label = { Text(if (isPl) "Rocznie (-25%)" else "Yearly (-25%)") }
                    )
                }
            }
        }

        // Plan Cards (Unified Android + Web Catalog)
        if (isDesktopLayout) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SubscriptionTier.catalogEntries.forEach { tier ->
                        PlanPackageCard(
                            tier = tier,
                            activeTier = activeTier.canonicalTier(),
                            billingCycle = billingCycle,
                            isPl = isPl,
                            onSelectUpgrade = { checkoutTier = tier },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            items(SubscriptionTier.catalogEntries) { tier ->
                PlanPackageCard(
                    tier = tier,
                    activeTier = activeTier.canonicalTier(),
                    billingCycle = billingCycle,
                    isPl = isPl,
                    onSelectUpgrade = { checkoutTier = tier },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Admin-only Revenue Payout & Settlement Hub (visible strictly for Google Admin skolawa8@gmail.com)
        if (isAdminGoogleUser && !isGuestMode) {
            item {
                val collectedTotal = invoices.sumOf { it.totalUsd }
                AdminPayoutHubCard(
                    adminEmail = userEmail,
                    payoutConfig = adminPayoutConfig,
                    collectedTotalUsd = collectedTotal,
                    onSaveAdminPayoutConfig = onSaveAdminPayoutConfig
                )
            }
        }

        // Personal Details, Billing Profile, Country Law Compliance & Preferred Payment Method Card
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CreditCard, contentDescription = null, tint = CyberCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Dane Osobowe, Biling i Forma Płatności" else "Personal Data, Billing & Payment Method",
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberTextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(if (isPl) "Imię i nazwisko" else "Full Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("account_full_name_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = alertEmail,
                        onValueChange = { alertEmail = it },
                        label = { Text(if (isPl) "E-mail kontaktowy / alertów" else "Personal & Alert Email") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(1.1f).testTag("account_email_input")
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it.take(32) },
                        label = { Text(if (isPl) "Telefon" else "Phone Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(0.9f).testTag("account_phone_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text(if (isPl) "Firma (opcjonalnie)" else "Company (optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = taxId,
                        onValueChange = { taxId = it },
                        label = { Text("Tax ID / VAT / NIP") },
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
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(if (isPl) "Ulica i numer" else "Street Address") },
                    singleLine = true,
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
                        value = postalCode,
                        onValueChange = { postalCode = it },
                        label = { Text(if (isPl) "Kod" else "Postal Code") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(if (isPl) "Miasto" else "City") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text(if (isPl) "Kraj (jurysdykcja prawa międzynarodowego)" else "Country (International Law Jurisdiction)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("account_country_input")
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    InternationalComplianceAndOsEngine.supportedCountries.forEach { c ->
                        FilterChip(
                            selected = countryLaw.isoCode == c.isoCode,
                            onClick = { country = c.countryNameEn },
                            label = { Text("${c.isoCode} ${if (isPl) c.countryNamePl else c.countryNameEn}", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = if (countryLaw.vpnRestricted || countryLaw.cloudBillingRestricted) CyberAmber.copy(alpha = 0.12f) else CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (countryLaw.vpnRestricted || countryLaw.cloudBillingRestricted) CyberAmber else CyberEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("account_country_law_banner")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isPl) "Prawo międzynarodowe (${countryLaw.countryNamePl}): ${countryLaw.governingLawPl}"
                            else "International Law (${countryLaw.countryNameEn}): ${countryLaw.governingLawEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (countryLaw.vpnRestricted || countryLaw.cloudBillingRestricted) CyberAmber else CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPl) countryLaw.legalSummaryPl else countryLaw.legalSummaryEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isPl) "Forma pobrania opłaty (Google Pay / Apple Pay / Stripe / PayPal)" else "Payment Collection Method (Google Pay / Apple Pay / Stripe / PayPal)",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaymentProvider.entries.forEach { provider ->
                        FilterChip(
                            selected = preferredPayment == provider,
                            onClick = { preferredPayment = provider },
                            label = { Text(provider.displayName) },
                            modifier = Modifier.testTag("account_payment_provider_${provider.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = paymentMethodLabel,
                    onValueChange = { paymentMethodLabel = it.take(75) },
                    label = {
                        Text(
                            if (isPl) "Etykieta metody (np. PayPal email lub Visa •••• 4242 — bez pełnego numeru/CVV)"
                            else "Payment Method Reference (e.g. PayPal email or Visa •••• 4242 — never full PAN/CVV)"
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("account_payment_method_label_input")
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPl) "Automatyczne odnawianie subskrypcji" else "Auto-Renew Subscription",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextPrimary
                    )
                    Switch(
                        checked = autoRenew,
                        onCheckedChange = { autoRenew = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveBillingProfile(
                            fullName,
                            alertEmail,
                            phoneNumber,
                            company,
                            taxId,
                            address,
                            city,
                            postalCode,
                            country,
                            paymentMethodLabel,
                            preferredPayment,
                            autoRenew
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_billing_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPl) "Zapisz dane osobowe, biling i płatność" else "Save Personal, Billing & Payment Details", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_PRODUCT_BRAND • $CYBERSENTRY_POSTAL_ADDRESS • $CYBERSENTRY_SUPPORT_EMAIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
            }
        }

        // Invoices List Section (Last 5 Invoices + Delete Option)
        val recentInvoices = invoices.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(5)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPl) "Ostatnie 5 Faktur VAT (PDF)" else "Last 5 VAT Invoices (PDF)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary
                )
                StatusPill(text = "${recentInvoices.size} / 5", color = CyberCyan)
            }
        }

        if (recentInvoices.isEmpty()) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isPl) {
                            "Brak wygenerowanych faktur. Wybierz pakiet Pro, Ultimate lub Business powyżej (PayPal z kodem QR, Google Pay, Apple Pay lub Stripe), aby wygenerować oryginalną fakturę PDF z hologramem."
                        } else {
                            "No invoices yet. Upgrade to Pro, Ultimate, or Business above via PayPal QR, Google Pay, Apple Pay, or Stripe to generate an original holographic PDF invoice."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextSecondary
                    )
                }
            }
        } else {
            items(recentInvoices, key = { it.id }) { inv ->
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyberEmerald
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = CyberEmerald)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${inv.invoiceNumber} • ${inv.planTier}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = "${inv.paymentEnum().displayName} • ${String.format(Locale.US, "£%.2f GBP", inv.totalUsd)} (${inv.billingCycle})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        StatusPill(text = inv.status, color = CyberEmerald)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { previewInvoice = inv },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("preview_invoice_${inv.invoiceNumber}")
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.previewInvoiceBtn, color = CyberCyan)
                        }
                        Button(
                            onClick = { onExportInvoicePdf(inv) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("export_pdf_${inv.invoiceNumber}"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onDeleteInvoice(inv.id) },
                            border = BorderStroke(1.dp, CyberCrimson),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_invoice_${inv.invoiceNumber}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Invoice", tint = CyberCrimson, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Biblioteka Dokumentów Prawnych i Broszura PDF" else "Legal Library, Policies & User Manual PDFs",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "RODO, Umowa, Direct Debit, Zastrzeżenie <100%, Instrukcja Mobile/PC"
                                } else {
                                    "GDPR, Contract, Direct Debit, <100% Disclaimer, Mobile/PC Manual"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.ic_syncpower_logo),
                            contentDescription = "SyncPower Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(56.dp, 36.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenDataProtection,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_data_protection_btn")
                        ) {
                            Text(if (isPl) "Wszystkie PDF" else "All Legal PDFs", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        }
                        OutlinedButton(
                            onClick = onOpenTerms,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_terms_btn")
                        ) {
                            Text(if (isPl) "Regulamin" else "Disclaimer", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        }
                        OutlinedButton(
                            onClick = { onNavigate(CyberNavDestination.INBOX) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_inbox_from_billing_btn")
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Skrzynka" else "Inbox", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanPackageCard(
    tier: SubscriptionTier,
    activeTier: SubscriptionTier,
    billingCycle: String,
    isPl: Boolean,
    onSelectUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCurrent = tier.canonicalTier() == activeTier.canonicalTier()
    val accent = when (tier) {
        SubscriptionTier.FREE -> CyberCyan
        SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> CyberEmerald
        SubscriptionTier.ULTIMATE -> CyberViolet
        SubscriptionTier.BUSINESS -> CyberAmber
    }
    val price = if (billingCycle == "YEARLY") tier.yearlyGbp else tier.monthlyGbp
    val title = when (tier) {
        SubscriptionTier.FREE -> "FREE EDITION"
        SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> "PRO"
        SubscriptionTier.ULTIMATE -> "ULTIMATE"
        SubscriptionTier.BUSINESS -> "BUSINESS"
    }
    val features = when (tier) {
        SubscriptionTier.FREE -> listOf(
            if (isPl) "Maks. 2 urządzenia (Mobile & Web)" else "Up to 2 Devices (Mobile & Web)",
            if (isPl) "Podstawowy antywirus + Wi-Fi Check" else "Basic Antivirus + Wi-Fi Check",
            if (isPl) "Podstawowy VPN + wsparcie społeczności" else "Basic VPN + Community Support"
        )
        SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> listOf(
            if (isPl) "Do 5 urządzeń (Android, Web & PC)" else "Up to 5 Devices (Android, Web & PC)",
            if (isPl) "Pełny VPN (50+ serwerów) + AdShield" else "Full VPN (50+ servers) + AdShield",
            if (isPl) "Auto-skan 24/7, certyfikat i faktury VAT PDF" else "24/7 Auto-scan, Certificate & VAT PDFs"
        )
        SubscriptionTier.ULTIMATE -> listOf(
            if (isPl) "Do 10 urządzeń (Mobile, Rodzina & PC)" else "Up to 10 Family & PC Devices",
            if (isPl) "Dedykowane IP, Onion VPN + mapa globalna" else "Dedicated IP, Onion VPN & Global Map",
            if (isPl) "Find My Live Camera/GPS + Zdalny Lock/Wipe" else "Find My Live Camera/GPS + Remote Lock/Wipe"
        )
        SubscriptionTier.BUSINESS -> listOf(
            if (isPl) "Do 50 urządzeń firmowych (Flota MDM)" else "Up to 50 Company Devices (Fleet MDM)",
            if (isPl) "Panel IT Admin, audyty i zdalne wdrożenia" else "IT Admin Dashboard, Audits & OTA Deploy",
            if (isPl) "Anti-Theft floty + dedykowany opiekun" else "Fleet Anti-Theft + Dedicated Account Manager"
        )
    }

    CyberCard(
        modifier = modifier.testTag("plan_card_${tier.name.lowercase()}"),
        borderColor = if (isCurrent) accent else CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = accent)
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CyberTextPrimary)
            }
            if (isCurrent) {
                StatusPill(text = if (isPl) "AKTYWNY" else "ACTIVE", color = accent)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (price == 0.0) "£0 / ${if (isPl) "zawsze" else "forever"}"
            else String.format(Locale.US, "£%.2f / %s", price, if (billingCycle == "YEARLY") (if (isPl) "rok" else "yr") else (if (isPl) "mies." else "mo")),
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
        Spacer(Modifier.height(6.dp))
        features.forEach { feat ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(feat, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (tier != SubscriptionTier.FREE) {
            Button(
                onClick = onSelectUpgrade,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("upgrade_to_${tier.name.lowercase()}_button"),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = CyberObsidian)
            ) {
                Text(
                    text = if (isCurrent) {
                        if (isPl) "Odnów / Faktura PDF" else "Renew / Invoice PDF"
                    } else {
                        if (isPl) "Wybierz (PayPal / GPay / Apple / Stripe)" else "Choose (PayPal / GPay / Apple / Stripe)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
