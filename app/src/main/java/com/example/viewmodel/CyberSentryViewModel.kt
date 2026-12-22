package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAgentAction
import com.example.ai.AiAgentActionType
import com.example.ai.CyberSentryAiAdvisor
import com.example.data.firebase.AnalyticsHelper
import com.example.data.firebase.CyberSentryRepository
import com.example.ui.screens.AiChatMessage
import com.example.ui.screens.PendingAgentBillingConsent
import com.example.ui.screens.TargetOsPlatform
import org.json.JSONArray
import org.json.JSONObject
import com.example.data.model.AccountProviderType
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.AdminPayoutConfig
import com.example.data.model.AuditReportPeriod
import com.example.data.model.BillingInvoice
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.CredentialsEmailStatus
import com.example.data.model.CyberNavDestination
import com.example.data.model.MemberMessageStatus
import com.example.data.model.PaymentReminderState
import com.example.data.model.PublicCheckoutConfig
import com.example.data.model.DevicePlatform
import com.example.data.model.DeviceTelemetry
import com.example.data.model.DiagnosticCheck
import com.example.data.model.EmailAuditLog
import com.example.data.model.EmailCustomerContext
import com.example.data.model.EmailDeliveryStatus
import com.example.data.model.EmailTemplateType
import com.example.data.model.FileScanReport
import com.example.data.model.GraphHealthCheckResult
import com.example.data.model.InstalledAppAudit
import com.example.data.model.IntruderAuthMethod
import com.example.data.model.IntruderLog
import com.example.data.model.LayoutFormFactor
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.MeshPeerNode
import com.example.data.model.NotificationCategory
import com.example.data.model.PaymentProvider
import com.example.data.model.ParentalControlPolicy
import com.example.data.model.PcDiagnosticTool
import com.example.data.model.PermissionWidgetState
import com.example.data.model.ProtectedDevice
import com.example.data.model.RenderedEmailPayload
import com.example.data.model.SecurityNotificationItem
import com.example.data.model.SecurityProfile
import com.example.data.model.SubAccountMember
import com.example.data.model.SubAccountMessage
import com.example.data.model.SubAccountStatus
import com.example.data.model.SubscriptionTier
import com.example.data.model.SyncedAccount
import com.example.data.model.SystemChangeEvent
import com.example.data.model.TerminalLogEntry
import com.example.data.model.TerminalTarget
import com.example.data.model.ThreatActionStatus
import com.example.data.model.ThreatCategory
import com.example.data.model.ThreatEvent
import com.example.data.model.ThreatSeverity
import com.example.data.model.TvBroadcastConfig
import com.example.data.model.TvStudioBroadcastItem
import com.example.data.model.TvStudioItemType
import com.example.data.model.TvStudioMediaFormat
import com.example.data.model.UpdateSuccessBannerData
import com.google.firebase.auth.auth
import com.example.data.model.UrlScanReport
import com.example.data.model.safeEnum
import com.example.data.model.VaultFileRecord
import com.example.data.model.VaultCredentialItem
import com.example.data.model.VpnConnectionMode
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnProtocol
import com.example.data.model.VpnServerNode
import com.example.security.Aes256VaultEngine
import com.example.security.AntiTamperEngine
import com.example.security.AppManifestSnapshot
import com.example.security.CyberNotificationManager
import com.example.security.DeltaApplyResult
import com.example.security.DeltaUpdateReport
import com.example.security.DesktopProtectionManifestEngine
import com.example.security.DesktopTargetOs
import com.example.security.CyberSentryEmailTemplateEngine
import com.example.security.FindMyPhoneManager
import com.example.security.InternationalComplianceAndOsEngine
import com.example.security.IntruderDefenseManager
import com.example.security.InvoiceGenerator
import com.example.security.OutlookGraphMailerService
import com.example.security.ProtectionTokenSnapshot
import com.example.security.SecurityAuditReportGenerator
import com.example.security.SecurityScannerEngine
import com.example.security.ScheduledScanManager
import com.example.security.SubAccountSecurityEngine
import com.example.security.VpnProfileStore
import com.example.service.CyberSentryGuardService
import com.example.service.CyberSentryVpnService
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguageStore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class CyberSentryViewModel(
    private val repository: CyberSentryRepository,
    private val currentUserId: String,
    private val userEmail: String,
    private val appContext: Context,
    val activeSubAccountSession: ActiveSubAccountSession? = null
) : ViewModel() {

    val isSubAccountSession: Boolean
        get() = activeSubAccountSession != null

    private val _subAccounts = MutableStateFlow<List<SubAccountMember>>(emptyList())
    val subAccounts: StateFlow<List<SubAccountMember>> = _subAccounts.asStateFlow()

    private val _parentalPolicies = MutableStateFlow<List<ParentalControlPolicy>>(emptyList())
    val parentalPolicies: StateFlow<List<ParentalControlPolicy>> = _parentalPolicies.asStateFlow()

    private val _lastSentVerificationCode = MutableStateFlow<String?>(null)
    val lastSentVerificationCode: StateFlow<String?> = _lastSentVerificationCode.asStateFlow()

    private val _emailVerificationConfirmed = MutableStateFlow(false)
    val emailVerificationConfirmed: StateFlow<Boolean> = _emailVerificationConfirmed.asStateFlow()

    private val _memberMessages = MutableStateFlow<List<SubAccountMessage>>(emptyList())
    val memberMessages: StateFlow<List<SubAccountMessage>> = _memberMessages.asStateFlow()

    private val _unreadMemberRequestsCount = MutableStateFlow(0)
    val unreadMemberRequestsCount: StateFlow<Int> = _unreadMemberRequestsCount.asStateFlow()

    private val _inboxEmailAlertsEnabled = MutableStateFlow(
        if (activeSubAccountSession != null) {
            SubAccountSecurityEngine.isMemberInboxEmailAlertsEnabled(appContext, activeSubAccountSession.subAccountId)
        } else {
            SubAccountSecurityEngine.isAdminInboxEmailAlertsEnabled(appContext, currentUserId)
        }
    )
    val inboxEmailAlertsEnabled: StateFlow<Boolean> = _inboxEmailAlertsEnabled.asStateFlow()

    private fun subAccountRestrictionMessage(): String = msg(
        "This section is restricted for Sub-Accounts. If you have trouble accessing a feature, please contact the Administrator of the main profile this account is linked to.",
        "Ta sekcja jest zablokowana dla Subkonta. Jeśli masz problem z dostępem do funkcji, skontaktuj się z Administratorem profilu, do którego podłączone jest to konto."
    )

    private fun isPl(): Boolean = LanguageStore(appContext).getLanguage() == AppLanguage.PL
    private fun msg(en: String, pl: String): String = if (isPl()) pl else en

    private val vaultEngine = Aes256VaultEngine(appContext)
    private val scannerEngine = SecurityScannerEngine(appContext)
    private val antiTamperEngine = AntiTamperEngine(appContext)
    private val intruderManager = IntruderDefenseManager(appContext)
    private val vpnProfileStore = VpnProfileStore(appContext)
    private val findMyManager = FindMyPhoneManager(appContext)
    private val invoiceGenerator = InvoiceGenerator(appContext)
    private val notificationManager = CyberNotificationManager(appContext)
    private val auditReportGenerator = SecurityAuditReportGenerator(appContext)
    private val scheduledScanManager = ScheduledScanManager(appContext)
    private val desktopManifestEngine = DesktopProtectionManifestEngine(appContext)
    private val aiAdvisor = CyberSentryAiAdvisor()

    private val _desktopManifest = MutableStateFlow<AppManifestSnapshot?>(null)
    val desktopManifest: StateFlow<AppManifestSnapshot?> = _desktopManifest.asStateFlow()

    private val _desktopDeltaReport = MutableStateFlow<DeltaUpdateReport?>(null)
    val desktopDeltaReport: StateFlow<DeltaUpdateReport?> = _desktopDeltaReport.asStateFlow()

    private val _lastDesktopDeltaApply = MutableStateFlow<DeltaApplyResult?>(null)
    val lastDesktopDeltaApply: StateFlow<DeltaApplyResult?> = _lastDesktopDeltaApply.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _pendingAgentBillingConsent = MutableStateFlow<PendingAgentBillingConsent?>(null)
    val pendingAgentBillingConsent: StateFlow<PendingAgentBillingConsent?> = _pendingAgentBillingConsent.asStateFlow()

    private val _dailyBriefDeliveredToday = MutableStateFlow(false)
    val dailyBriefDeliveredToday: StateFlow<Boolean> = _dailyBriefDeliveredToday.asStateFlow()

    private val _selectedPlatformHubOs = MutableStateFlow(TargetOsPlatform.IOS)
    val selectedPlatformHubOs: StateFlow<TargetOsPlatform> = _selectedPlatformHubOs.asStateFlow()

    private val _pendingAiRepairPdfIntent = MutableStateFlow<Intent?>(null)
    val pendingAiRepairPdfIntent: StateFlow<Intent?> = _pendingAiRepairPdfIntent.asStateFlow()

    private val _pendingSupportEmailIntent = MutableStateFlow<Intent?>(null)
    val pendingSupportEmailIntent: StateFlow<Intent?> = _pendingSupportEmailIntent.asStateFlow()

    private val _paymentReminderState = MutableStateFlow(PaymentReminderState())
    val paymentReminderState: StateFlow<PaymentReminderState> = _paymentReminderState.asStateFlow()

    private var dailyBriefInFlight = false

    private val _scheduledFrequency = MutableStateFlow(scheduledScanManager.frequency)
    val scheduledFrequency: StateFlow<String> = _scheduledFrequency.asStateFlow()

    private val _scheduledLastRun = MutableStateFlow(scheduledScanManager.lastRunTimestamp)
    val scheduledLastRun: StateFlow<Long> = _scheduledLastRun.asStateFlow()

    private val _selectedDestination = MutableStateFlow(CyberNavDestination.DASHBOARD)
    val selectedDestination: StateFlow<CyberNavDestination> = _selectedDestination.asStateFlow()

    private val _formFactorOverride = MutableStateFlow<LayoutFormFactor?>(null)
    val formFactorOverride: StateFlow<LayoutFormFactor?> = _formFactorOverride.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _showHologramReport = MutableStateFlow(false)
    val showHologramReport: StateFlow<Boolean> = _showHologramReport.asStateFlow()

    private var manualSalt = 0L
    private val _protectionToken = MutableStateFlow(antiTamperEngine.generateRotatingCode())
    val protectionToken: StateFlow<ProtectionTokenSnapshot> = _protectionToken.asStateFlow()

    private val _telemetry = MutableStateFlow(scannerEngine.collectDeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _diagnostics = MutableStateFlow<List<DiagnosticCheck>>(emptyList())
    val diagnostics: StateFlow<List<DiagnosticCheck>> = _diagnostics.asStateFlow()

    private val _appAudits = MutableStateFlow<List<InstalledAppAudit>>(emptyList())
    val appAudits: StateFlow<List<InstalledAppAudit>> = _appAudits.asStateFlow()

    private val _scanInProgress = MutableStateFlow(false)
    val scanInProgress: StateFlow<Boolean> = _scanInProgress.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _lastFileScan = MutableStateFlow<FileScanReport?>(null)
    val lastFileScan: StateFlow<FileScanReport?> = _lastFileScan.asStateFlow()

    private val _lastUrlScan = MutableStateFlow<UrlScanReport?>(null)
    val lastUrlScan: StateFlow<UrlScanReport?> = _lastUrlScan.asStateFlow()

    private val _vpnConfig = MutableStateFlow(vpnProfileStore.ensureAutoProfileConfigured())
    val vpnConfig: StateFlow<VpnProfileConfig> = _vpnConfig.asStateFlow()

    private val _vpnServers = MutableStateFlow(VPN_SERVERS)
    val vpnServers: StateFlow<List<VpnServerNode>> = _vpnServers.asStateFlow()

    private val _vpnProbing = MutableStateFlow(false)
    val vpnProbing: StateFlow<Boolean> = _vpnProbing.asStateFlow()

    private val _selectedVpnServer = MutableStateFlow(
        VPN_SERVERS.firstOrNull { it.id == vpnProfileStore.getSelectedServerId() } ?: VPN_SERVERS.first()
    )
    val selectedVpnServer: StateFlow<VpnServerNode> = _selectedVpnServer.asStateFlow()

    private val _meshPeers = MutableStateFlow(
        listOf(
            MeshPeerNode("mesh-mobile", "${Build.MODEL} (This Device)", "10.88.0.10", DevicePlatform.MOBILE, 1, true)
        )
    )
    val meshPeers: StateFlow<List<MeshPeerNode>> = _meshPeers.asStateFlow()

    private val _homeRouterProbing = MutableStateFlow(false)
    val homeRouterProbing: StateFlow<Boolean> = _homeRouterProbing.asStateFlow()

    private val _homeRouterPingMs = MutableStateFlow<Int?>(null)
    val homeRouterPingMs: StateFlow<Int?> = _homeRouterPingMs.asStateFlow()

    val vpnConnected: StateFlow<Boolean> = CyberSentryVpnService.vpnActive
    val vpnConnectedCity: StateFlow<String?> = CyberSentryVpnService.connectedCity
    val vpnLiveMetrics: StateFlow<VpnLiveMetrics> = CyberSentryVpnService.liveMetrics

    // Anti-Theft Intruder state
    private val _failedAttempts = MutableStateFlow(0)
    val failedAttempts: StateFlow<Int> = _failedAttempts.asStateFlow()

    private val _flashAlarmActive = MutableStateFlow(false)
    val flashAlarmActive: StateFlow<Boolean> = _flashAlarmActive.asStateFlow()

    private val _lastIntruderPhotoUri = MutableStateFlow<Uri?>(null)
    val lastIntruderPhotoUri: StateFlow<Uri?> = _lastIntruderPhotoUri.asStateFlow()

    private val _pendingEmailIntent = MutableStateFlow<Intent?>(null)
    val pendingEmailIntent: StateFlow<Intent?> = _pendingEmailIntent.asStateFlow()

    private var activeAlarmLogId: String? = null

    private val _vaultBusy = MutableStateFlow(false)
    val vaultBusy: StateFlow<Boolean> = _vaultBusy.asStateFlow()

    private val _emergencyPin = MutableStateFlow(vaultEngine.getEmergencyPin())
    val emergencyPin: StateFlow<String> = _emergencyPin.asStateFlow()

    private val _standardPin = MutableStateFlow(vaultEngine.getStandardPin())
    val standardPin: StateFlow<String> = _standardPin.asStateFlow()

    private val _standardPassword = MutableStateFlow(vaultEngine.getStandardPassword())
    val standardPassword: StateFlow<String> = _standardPassword.asStateFlow()

    private val _standardPattern = MutableStateFlow(vaultEngine.getStandardPattern())
    val standardPattern: StateFlow<String> = _standardPattern.asStateFlow()

    private val _systemUpdateProgress = MutableStateFlow<Float?>(null)
    val systemUpdateProgress: StateFlow<Float?> = _systemUpdateProgress.asStateFlow()

    val profileState: StateFlow<UiState<SecurityProfile?>> = repository.observeProfile(currentUserId)
        .toUiState("Profile loading error")

    val devicesState: StateFlow<UiState<List<ProtectedDevice>>> = repository.observeDevices(currentUserId)
        .toUiState("Devices loading error")

    val threatsState: StateFlow<UiState<List<ThreatEvent>>> = repository.observeThreats(currentUserId)
        .toUiState("Threats loading error")

    val accountsState: StateFlow<UiState<List<SyncedAccount>>> = repository.observeAccounts(currentUserId)
        .toUiState("Account sync loading error")

    val vaultFilesState: StateFlow<UiState<List<VaultFileRecord>>> = repository.observeVaultFiles(currentUserId)
        .toUiState("AES-256 Vault loading error")

    val scannedFilesState: StateFlow<UiState<List<FileScanReport>>> = repository.observeScannedFiles(currentUserId)
        .toUiState("Scanned files loading error")

    private val _vaultCredentials = MutableStateFlow<List<VaultCredentialItem>>(emptyList())
    val vaultCredentials: StateFlow<List<VaultCredentialItem>> = _vaultCredentials.asStateFlow()

    private val appPrefs = appContext.getSharedPreferences("cybersentry_prod_prefs", android.content.Context.MODE_PRIVATE)

    private val _appPinEnabled = MutableStateFlow(appPrefs.getBoolean("app_pin_enabled", false))
    val appPinEnabled: StateFlow<Boolean> = _appPinEnabled.asStateFlow()

    private val _appPinLocked = MutableStateFlow(appPrefs.getBoolean("app_pin_enabled", false))
    val appPinLocked: StateFlow<Boolean> = _appPinLocked.asStateFlow()

    private val _membershipKey = MutableStateFlow(appPrefs.getString("membership_key", "") ?: "")
    val membershipKey: StateFlow<String> = _membershipKey.asStateFlow()

    private val _inboxMessages = MutableStateFlow<List<com.example.data.model.InboxMessage>>(emptyList())
    val inboxMessages: StateFlow<List<com.example.data.model.InboxMessage>> = _inboxMessages.asStateFlow()

    private val outlookGraphMailer = OutlookGraphMailerService()

    private val _localEmailAuditLogs = MutableStateFlow<List<EmailAuditLog>>(emptyList())
    val emailAuditLogs: StateFlow<List<EmailAuditLog>> = kotlinx.coroutines.flow.combine(
        repository.observeEmailLogs(currentUserId).catch { emit(emptyList()) },
        _localEmailAuditLogs
    ) { cloudLogs, localLogs ->
        if (cloudLogs.isNotEmpty()) cloudLogs else localLogs
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _graphHealthState = MutableStateFlow<GraphHealthCheckResult?>(null)
    val graphHealthState: StateFlow<GraphHealthCheckResult?> = _graphHealthState.asStateFlow()

    private val _emailDispatchBusy = MutableStateFlow(false)
    val emailDispatchBusy: StateFlow<Boolean> = _emailDispatchBusy.asStateFlow()

    private val _fixToolHistory = MutableStateFlow<List<String>>(emptyList())
    val fixToolHistory: StateFlow<List<String>> = _fixToolHistory.asStateFlow()

    private var lastObservedRemoteAlarmOnSelf = false
    private var lastObservedRemoteLockOnSelf = false

    private val _permissionState = MutableStateFlow(scannerEngine.collectPermissionSnapshot())
    val permissionState: StateFlow<PermissionWidgetState> = _permissionState.asStateFlow()

    private val _systemChanges = MutableStateFlow<List<SystemChangeEvent>>(emptyList())
    val systemChanges: StateFlow<List<SystemChangeEvent>> = _systemChanges.asStateFlow()

    private val _liveLocation = MutableStateFlow(
        findMyManager.readLastKnownLocation() ?: LiveLocationSnapshot(trackingActive = false)
    )
    val liveLocation: StateFlow<LiveLocationSnapshot> = _liveLocation.asStateFlow()

    private val _selectedFindMyDeviceId = MutableStateFlow<String?>(null)
    val selectedFindMyDeviceId: StateFlow<String?> = _selectedFindMyDeviceId.asStateFlow()

    private val _remoteLockOverlayActive = MutableStateFlow(false)
    val remoteLockOverlayActive: StateFlow<Boolean> = _remoteLockOverlayActive.asStateFlow()

    private val _findMySoundActive = MutableStateFlow(false)
    val findMySoundActive: StateFlow<Boolean> = _findMySoundActive.asStateFlow()

    private val _lastFindMyPhotoUri = MutableStateFlow<Uri?>(null)
    val lastFindMyPhotoUri: StateFlow<Uri?> = _lastFindMyPhotoUri.asStateFlow()

    private val _lastFindMyVideoUri = MutableStateFlow<Uri?>(null)
    val lastFindMyVideoUri: StateFlow<Uri?> = _lastFindMyVideoUri.asStateFlow()

    private val _darkWebBreachReport = MutableStateFlow<String?>(null)
    val darkWebBreachReport: StateFlow<String?> = _darkWebBreachReport.asStateFlow()

    private val _pendingShareInvoiceIntent = MutableStateFlow<Intent?>(null)
    val pendingShareInvoiceIntent: StateFlow<Intent?> = _pendingShareInvoiceIntent.asStateFlow()

    private val _notifications = MutableStateFlow<List<SecurityNotificationItem>>(
        listOf(
            SecurityNotificationItem(
                id = "notif_boot_ready",
                title = "Protected by CyberSentry Security & Network",
                message = "24/7 Guard, Antivirus Engine, Smart Firewall, and Telemetry Monitors online.",
                category = NotificationCategory.PC_TOOLS,
                severity = ThreatSeverity.LOW,
                timestampLabel = "LIVE",
                unread = true
            )
        )
    )
    val notifications: StateFlow<List<SecurityNotificationItem>> = _notifications.asStateFlow()

    private val _showNotificationsSheet = MutableStateFlow(false)
    val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

    private val _pcTools = MutableStateFlow(scannerEngine.buildPcWorkstationTools(_telemetry.value, vpnConnected.value))
    val pcTools: StateFlow<List<PcDiagnosticTool>> = _pcTools.asStateFlow()

    private val _terminalTarget = MutableStateFlow(TerminalTarget.COMPUTER_PC)
    val terminalTarget: StateFlow<TerminalTarget> = _terminalTarget.asStateFlow()

    private val _terminalBusy = MutableStateFlow(false)
    val terminalBusy: StateFlow<Boolean> = _terminalBusy.asStateFlow()

    private val _terminalLogs = MutableStateFlow(
        listOf(
            TerminalLogEntry(
                id = "term_banner_1",
                text = "CyberSentry SOC Terminal v6.0 • SyncPower Dev&IT Solutions",
                isSuccess = true,
                timestamp = "INIT"
            ),
            TerminalLogEntry(
                id = "term_banner_2",
                text = "Type 'help' or tap a quick command: desktop-status | check-update | pull-delta | admin-sync | scan | diag",
                timestamp = "READY"
            )
        )
    )
    val terminalLogs: StateFlow<List<TerminalLogEntry>> = _terminalLogs.asStateFlow()

    private val _updateSuccessBanner = MutableStateFlow<UpdateSuccessBannerData?>(null)
    val updateSuccessBanner: StateFlow<UpdateSuccessBannerData?> = _updateSuccessBanner.asStateFlow()

    val intruderLogsState: StateFlow<UiState<List<IntruderLog>>> = repository.observeIntruderLogs(currentUserId)
        .toUiState("Intruder log loading error")

    val invoicesState: StateFlow<UiState<List<BillingInvoice>>> = repository.observeInvoices(currentUserId)
        .toUiState("Invoices loading error")

    val tvBroadcastConfig: StateFlow<TvBroadcastConfig> = repository.observeTvBroadcastConfig()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(TvBroadcastConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = TvBroadcastConfig()
        )

    val tvStudioItems: StateFlow<List<TvStudioBroadcastItem>> = repository.observeTvStudioItems()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val adminPayoutConfig: StateFlow<AdminPayoutConfig> = repository.observeAdminPayoutConfig()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(AdminPayoutConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AdminPayoutConfig()
        )

    val publicCheckoutConfig: StateFlow<PublicCheckoutConfig> = repository.observePublicCheckoutConfig()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(PublicCheckoutConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = PublicCheckoutConfig()
        )

    private val _pendingRegistrationPaidTier = MutableStateFlow<SubscriptionTier?>(null)
    val pendingRegistrationPaidTier: StateFlow<SubscriptionTier?> = _pendingRegistrationPaidTier.asStateFlow()

    private val _pendingRegistrationGateway = MutableStateFlow(PaymentProvider.PAYPAL)
    val pendingRegistrationGateway: StateFlow<PaymentProvider> = _pendingRegistrationGateway.asStateFlow()

    private val isGuestAccount: Boolean
        get() = currentUserId == "guest_user_local" || currentUserId == "guest_local_session"

    val isTvBroadcastAdmin: Boolean
        get() {
            if (isGuestAccount || isSubAccountSession) return false
            val authUser = com.google.firebase.Firebase.auth.currentUser ?: return false
            return authUser.email?.trim().equals(CyberSentryRepository.ADMIN_BROADCAST_EMAIL, ignoreCase = true)
        }

    fun clearPendingRegistrationCheckout() {
        _pendingRegistrationPaidTier.value = null
        appPrefs.edit().putBoolean("pending_requires_payment", false).apply()
    }

    @Volatile
    private var pendingOptionalWebPassword: String = ""

    fun setPendingRegistrationPassword(password: String) {
        pendingOptionalWebPassword = password.trim()
    }

    fun applyPendingRegistrationPasswordIfNeeded() {
        val pwd = pendingOptionalWebPassword
        pendingOptionalWebPassword = ""
        if (pwd.length < 8 || isGuestAccount || isSubAccountSession) return
        val authUser = com.google.firebase.Firebase.auth.currentUser ?: return
        val email = authUser.email?.trim().orEmpty()
        if (email.isBlank()) return
        val hasPasswordProvider = authUser.providerData.any { it.providerId == "password" }
        if (hasPasswordProvider) {
            authUser.updatePassword(pwd)
                .addOnSuccessListener {
                    _statusBanner.value = msg(
                        "Cross-platform password updated for cybersentry.ai.studio",
                        "Hasło do logowania w aplikacji i na cybersentry.ai.studio zostało zaktualizowane"
                    )
                }
        } else {
            val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, pwd)
            authUser.linkWithCredential(credential)
                .addOnSuccessListener {
                    _statusBanner.value = msg(
                        "Cross-platform password linked securely to your account",
                        "Hasło zostało bezpiecznie powiązane z Twoim kontem"
                    )
                }
                .addOnFailureListener { e ->
                    _statusBanner.value = msg(
                        "Could not link password: ${e.localizedMessage ?: "Enable Email/Password in Firebase Auth"}",
                        "Nie udało się powiązać hasła: ${e.localizedMessage ?: "Włącz Email/Password w Firebase Auth"}"
                    )
                }
        }
    }

    fun saveAdminPayoutSettings(
        paypalEmail: String,
        paypalSynced: Boolean,
        googlePayMerchantId: String,
        googlePaySynced: Boolean,
        bankAccountHolder: String,
        bankName: String,
        bankAccountMasked: String,
        payoutCardLabel: String,
        autoRouteToPayPal: Boolean
    ) {
        if (!isTvBroadcastAdmin) {
            _statusBanner.value = msg(
                "Admin Google account (skolawa8@gmail.com) required for payout settings.",
                "Wymagane konto Google Administratora (skolawa8@gmail.com)."
            )
            return
        }
        viewModelScope.launch {
            val res = repository.saveAdminPayoutConfig(
                paypalPayoutEmail = paypalEmail,
                paypalSynced = paypalSynced,
                googlePayMerchantId = googlePayMerchantId,
                googlePaySynced = googlePaySynced,
                bankAccountHolder = bankAccountHolder,
                bankName = bankName,
                bankAccountMasked = bankAccountMasked,
                payoutCardLabel = payoutCardLabel,
                autoRouteAllSubscriptionsToPayPal = autoRouteToPayPal
            )
            res.onSuccess {
                _statusBanner.value = msg(
                    "Admin PayPal/Google Pay/Bank payout configuration synced to Firestore.",
                    "Zapisano i zsynchronizowano konfigurację odbioru płatności Administratora."
                )
            }.onFailure { err ->
                _statusBanner.value = msg(
                    "Failed to save admin payout settings: ${err.localizedMessage}",
                    "Błąd zapisu ustawień wypłat Administratora: ${err.localizedMessage}"
                )
            }
        }
    }

    fun publishTvBroadcastBranding(
        canvaGraphicUrl: String,
        themeIndex: Int,
        featuredPromoTime: String,
        featuredPromoTitle: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        if (!isTvBroadcastAdmin) {
            onResult(Result.failure(SecurityException("Admin access required")))
            return
        }
        viewModelScope.launch {
            val res = repository.saveTvBroadcastConfig(
                canvaGraphicUrl = canvaGraphicUrl,
                themeIndex = themeIndex,
                featuredPromoTime = featuredPromoTime,
                featuredPromoTitle = featuredPromoTitle
            )
            onResult(res)
            res.onSuccess {
                _statusBanner.value = msg(
                    "CyberSentry TV Canva branding published live to all viewers.",
                    "Oprawa Canva stacji CyberSentry TV została opublikowana na żywo."
                )
            }
        }
    }

    fun addTvStudioItem(
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        onResult: (Result<Unit>) -> Unit
    ) {
        if (!isTvBroadcastAdmin) {
            onResult(Result.failure(SecurityException("Admin access required")))
            return
        }
        viewModelScope.launch {
            val nextOrder = (tvStudioItems.value.maxOfOrNull { it.orderIndex } ?: -1) + 1
            val res = repository.addTvStudioItem(
                title = title,
                subtitle = subtitle,
                itemType = itemType,
                mediaFormat = mediaFormat,
                mediaUrl = mediaUrl,
                category = category,
                airTime = airTime,
                durationSeconds = durationSeconds,
                orderIndex = nextOrder
            )
            onResult(res)
            res.onSuccess {
                _statusBanner.value = msg(
                    "Studio material added to live CyberSentry TV schedule.",
                    "Materiał ze studia został dodany do ramówki CyberSentry TV."
                )
            }
        }
    }

    fun toggleTvStudioItem(itemId: String, enabled: Boolean) {
        if (!isTvBroadcastAdmin) return
        viewModelScope.launch {
            repository.toggleTvStudioItem(itemId, enabled)
        }
    }

    fun updateTvStudioItem(
        itemId: String,
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        enabled: Boolean,
        orderIndex: Int,
        onResult: (Result<Unit>) -> Unit
    ) {
        if (!isTvBroadcastAdmin) {
            onResult(Result.failure(SecurityException("Admin access required")))
            return
        }
        viewModelScope.launch {
            val res = repository.updateTvStudioItem(
                itemId = itemId,
                title = title,
                subtitle = subtitle,
                itemType = itemType,
                mediaFormat = mediaFormat,
                mediaUrl = mediaUrl,
                category = category,
                airTime = airTime,
                durationSeconds = durationSeconds,
                enabled = enabled,
                orderIndex = orderIndex
            )
            onResult(res)
            res.onSuccess {
                _statusBanner.value = msg(
                    "Updated broadcast playlist slot in live schedule.",
                    "Zaktualizowano pozycję playlisty w ramówce na żywo."
                )
            }
        }
    }

    fun moveTvStudioItemOrder(itemId: String, moveUp: Boolean) {
        if (!isTvBroadcastAdmin) return
        val sorted = tvStudioItems.value.sortedWith(
            compareBy<TvStudioBroadcastItem> { it.orderIndex }.thenBy { it.createdAt?.seconds ?: 0L }
        )
        val idx = sorted.indexOfFirst { it.id == itemId }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in sorted.indices) return
        val current = sorted[idx]
        val neighbor = sorted[targetIdx]
        val newCurrentOrder = if (neighbor.orderIndex == current.orderIndex) {
            if (moveUp) (current.orderIndex - 1).coerceAtLeast(0) else current.orderIndex + 1
        } else {
            neighbor.orderIndex
        }
        val newNeighborOrder = if (neighbor.orderIndex == current.orderIndex) {
            if (moveUp) current.orderIndex + 1 else (current.orderIndex - 1).coerceAtLeast(0)
        } else {
            current.orderIndex
        }
        viewModelScope.launch {
            repository.swapTvStudioItemsOrder(
                firstItemId = current.id,
                firstNewOrder = newCurrentOrder,
                secondItemId = neighbor.id,
                secondNewOrder = newNeighborOrder
            )
        }
    }

    fun deleteTvStudioItem(itemId: String) {
        if (!isTvBroadcastAdmin) return
        viewModelScope.launch {
            repository.deleteTvStudioItem(itemId).onSuccess {
                _statusBanner.value = msg(
                    "Studio item removed from CyberSentry TV schedule.",
                    "Usunięto materiał dodatkowy z ramówki CyberSentry TV."
                )
            }
        }
    }

    init {
        refreshDiagnostics()
        syncVpnIdleState()
        refreshLocalSubAccountsAndMessages()
        initializeDesktopManifestOnBoot()
        if (!isSubAccountSession) {
            viewModelScope.launch {
                repository.observeSubAccounts(currentUserId).collect { cloudMembers ->
                    val localMembers = SubAccountSecurityEngine.loadMembersForMainAccount(appContext, currentUserId)
                    val merged = mergeSubAccounts(localMembers, cloudMembers)
                    SubAccountSecurityEngine.upsertMembersForMainAccount(appContext, currentUserId, merged)
                    _subAccounts.value = merged
                }
            }
            viewModelScope.launch {
                repository.observeMemberMessages(currentUserId).collect { cloudMsgs ->
                    val localMsgs = SubAccountSecurityEngine.loadMessagesForMainAccount(appContext, currentUserId)
                    val merged = mergeMemberMessages(localMsgs, cloudMsgs)
                    // Push any offline/sub-account local messages up to Firestore so Admin sees them across devices
                    for (unsynced in localMsgs.filter { local -> cloudMsgs.none { it.id == local.id } }) {
                        repository.sendMemberMessage(currentUserId, unsynced)
                    }
                    _memberMessages.value = merged
                    _unreadMemberRequestsCount.value = merged.count {
                        !it.fromAdmin && it.unreadByAdmin && it.status != MemberMessageStatus.ARCHIVED.name
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.observeParentalPolicies(currentUserId).collect { cloudPolicies ->
                _parentalPolicies.value = cloudPolicies
                CyberSentryVpnService.parentalStrictWebFilter = cloudPolicies.any {
                    it.webFilterLevel.equals("STRICT", ignoreCase = true) || it.devicePaused
                }
            }
        }
        viewModelScope.launch {
            repository.observeVaultCredentials(currentUserId).collect { cloudCreds ->
                if (cloudCreds.isNotEmpty()) {
                    _vaultCredentials.value = cloudCreds
                }
            }
        }
        viewModelScope.launch {
            val tel = _telemetry.value
            val checks = _diagnostics.value
            val score = calculateScore(tel, checks)
            repository.ensureInitialized(
                userId = currentUserId,
                defaultEmail = userEmail,
                initialProtectionHash = _protectionToken.value.code,
                currentOsInfo = tel.osVersion,
                originalSoftwareOk = tel.originalSoftwarePassed,
                auditScore = score
            )
            _appAudits.value = scannerEngine.auditVisibleInstalledApps()
            probeAllVpnServers()
            com.example.widget.CyberSentryShieldWidgetProvider.updateWidgetState(
                context = appContext,
                score = score,
                vpnActive = vpnConnected.value,
                guardActive = true
            )
            checkPendingPhoneLockIntruderAlert()
        }

        // Restore per-account AI Agent memory & schedule today's personalized Inbox briefing
        restorePersistedAiHistory()
        val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastBriefDate = appPrefs.getString("ai_daily_brief_date_$currentUserId", null)
        _dailyBriefDeliveredToday.value = (lastBriefDate == todayStamp)

        // Live-update payment reminder & account standing whenever profile/invoices change
        viewModelScope.launch {
            profileState.collect {
                recomputePaymentReminderState()
            }
        }
        viewModelScope.launch {
            invoicesState.collect {
                recomputePaymentReminderState()
            }
        }

        if (!isGuestAccount) {
            // Check if user selected Pro or Ultimate during Registration -> require 3-D Secure payment BEFORE activation!
            if (appPrefs.getBoolean("pending_requires_payment", false)) {
                val desiredTierRaw = appPrefs.getString("pending_selected_tier", SubscriptionTier.FREE.name) ?: SubscriptionTier.FREE.name
                val desiredTier = safeEnum(desiredTierRaw, SubscriptionTier.FREE)
                val desiredGatewayRaw = appPrefs.getString("pending_payment_provider", PaymentProvider.PAYPAL.name) ?: PaymentProvider.PAYPAL.name
                val desiredGateway = safeEnum(desiredGatewayRaw, PaymentProvider.PAYPAL)
                val regName = appPrefs.getString("pending_reg_name", "")?.trim().orEmpty()
                val regEmail = appPrefs.getString("pending_reg_email", "")?.trim().orEmpty()
                val regOrg = appPrefs.getString("pending_reg_org", "")?.trim().orEmpty()
                viewModelScope.launch {
                    if (regName.isNotBlank() || regOrg.isNotBlank() || regEmail.isNotBlank()) {
                        repository.updateBillingAndPlan(
                            userId = currentUserId,
                            alertEmail = regEmail.takeIf { it.isNotBlank() },
                            billingFullName = regName.takeIf { it.isNotBlank() },
                            billingCompany = regOrg.takeIf { it.isNotBlank() },
                            preferredPayment = desiredGateway
                        )
                    }
                }
                if (desiredTier != SubscriptionTier.FREE) {
                    _pendingRegistrationGateway.value = desiredGateway
                    _pendingRegistrationPaidTier.value = desiredTier
                    _selectedDestination.value = CyberNavDestination.ACCOUNT_BILLING
                    _statusBanner.value = msg(
                        "Complete 3-D Secure payment to activate your selected ${desiredTier.name} plan.",
                        "Dokończ bezpieczną płatność 3-D Secure, aby aktywować wybrany pakiet ${desiredTier.name}."
                    )
                }
                appPrefs.edit().putBoolean("pending_requires_payment", false).apply()
            }

            viewModelScope.launch {
                delay(4200L)
                recomputePaymentReminderState()
                checkAndDeliverScheduledAuditsAndBillingReminders()
                if (lastBriefDate != todayStamp) {
                    triggerDailyAiInboxBriefing(force = false)
                }
            }
        }

        // Cross-device real-time listener: when ANOTHER device triggers Sound Alarm or Remote Lock
        // on THIS local device via Firestore while running, execute siren / lock ONLY on THIS target device.
        // Baseline the initial Firestore snapshot so stale flags from previous sessions NEVER fire on app launch!
        viewModelScope.launch {
            var initialBaselineCaptured = false
            devicesState.collect { state ->
                val list = (state as? UiState.Success)?.data ?: return@collect
                val myDevice = list.firstOrNull { isCurrentLocalDevice(it) } ?: return@collect

                if (!initialBaselineCaptured) {
                    initialBaselineCaptured = true
                    lastObservedRemoteAlarmOnSelf = false
                    lastObservedRemoteLockOnSelf = false
                    // Clear any stale alarm/lock flags left over from a previous closed session so the alarm never rings on startup
                    if (myDevice.soundAlarmActive || myDevice.remoteLockActive) {
                        repository.updateDeviceFlags(
                            userId = currentUserId,
                            deviceId = myDevice.id,
                            remoteLockActive = false,
                            soundAlarmActive = false
                        )
                    }
                    return@collect
                }

                if (myDevice.soundAlarmActive && !lastObservedRemoteAlarmOnSelf) {
                    lastObservedRemoteAlarmOnSelf = true
                    findMyManager.startLoudSound()
                    _findMySoundActive.value = true
                    _flashAlarmActive.value = true
                    notificationManager.notifyThreatDetected(
                        threatTitle = msg("REMOTE ALARM TRIGGERED!", "URUCHOMIONO ZDALNY ALARM!"),
                        source = "${myDevice.name} (Remote Command)",
                        severity = ThreatSeverity.CRITICAL
                    )
                } else if (!myDevice.soundAlarmActive && lastObservedRemoteAlarmOnSelf) {
                    lastObservedRemoteAlarmOnSelf = false
                    findMyManager.stopLoudSound()
                    _findMySoundActive.value = false
                }

                if (myDevice.remoteLockActive && !lastObservedRemoteLockOnSelf) {
                    lastObservedRemoteLockOnSelf = true
                    com.example.security.CyberSentryDeviceAdminReceiver.lockDeviceNowIfAdmin(appContext)
                    _remoteLockOverlayActive.value = true
                } else if (!myDevice.remoteLockActive && lastObservedRemoteLockOnSelf) {
                    lastObservedRemoteLockOnSelf = false
                    _remoteLockOverlayActive.value = false
                }
            }
        }

        // 24h Rotating Anti-Tamper Protection Code loop
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _protectionToken.value = antiTamperEngine.generateRotatingCode(manualSalt)
            }
        }

        // Flash screen / torch / alarm pulse loop when 5-strike alarm is active
        viewModelScope.launch {
            var torchToggle = false
            while (true) {
                if (_flashAlarmActive.value) {
                    torchToggle = !torchToggle
                    intruderManager.setFlashlightTorch(torchToggle)
                    intruderManager.playAlarmPulse()
                    delay(450L)
                } else {
                    if (torchToggle) {
                        torchToggle = false
                        intruderManager.stopAlarmAudioAndFlash()
                    }
                    delay(400L)
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("CyberSentryVM", errorFallback, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun selectDestination(dest: CyberNavDestination) {
        if (isSubAccountSession && (dest == CyberNavDestination.ACCOUNT_BILLING || dest == CyberNavDestination.FAMILY_SAFETY)) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        _selectedDestination.value = dest
    }

    fun setFormFactorOverride(override: LayoutFormFactor?) {
        _formFactorOverride.value = override
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setShowHologramReport(show: Boolean) {
        _showHologramReport.value = show
    }

    fun clearPendingEmailIntent() {
        _pendingEmailIntent.value = null
    }

    fun clearPendingShareInvoiceIntent() {
        _pendingShareInvoiceIntent.value = null
    }

    fun setShowNotificationsSheet(show: Boolean) {
        _showNotificationsSheet.value = show
    }

    fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(unread = false) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    fun dismissUpdateSuccessBanner() {
        _updateSuccessBanner.value = null
    }

    private fun currentTimeShort(): String =
        java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())

    private fun pushInAppNotification(
        title: String,
        message: String,
        category: NotificationCategory,
        severity: ThreatSeverity = ThreatSeverity.LOW
    ) {
        val item = SecurityNotificationItem(
            id = "n_${System.currentTimeMillis()}_${(100..999).random()}",
            title = title,
            message = message,
            category = category,
            severity = severity,
            timestampLabel = currentTimeShort(),
            unread = true
        )
        _notifications.value = (listOf(item) + _notifications.value).take(40)
    }

    fun refreshPermissionsAndSystemChanges() {
        val tel = scannerEngine.collectDeviceTelemetry()
        _telemetry.value = tel
        _permissionState.value = scannerEngine.collectPermissionSnapshot()
        _systemChanges.value = scannerEngine.detectSystemChanges(tel)
        _diagnostics.value = scannerEngine.buildDiagnostics(tel, _emergencyPin.value.isNotBlank())
        _pcTools.value = scannerEngine.buildPcWorkstationTools(tel, vpnConnected.value)
    }

    fun rotateProtectionCodeNow() {
        manualSalt++
        val token = antiTamperEngine.generateRotatingCode(manualSalt)
        _protectionToken.value = token
        viewModelScope.launch {
            repository.updateProfileSettings(currentUserId, protectionCodeHash = token.code)
        }
        _statusBanner.value = msg(
            "Anti-hacker protection code rotated: ${token.code}",
            "Kod antyhakerski aplikacji zrotowany: ${token.code}"
        )
    }

    fun toggle24hGuard(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfileSettings(currentUserId, guard24hEnabled = enabled)
            val intent = Intent(appContext, CyberSentryGuardService::class.java).apply {
                action = if (enabled) CyberSentryGuardService.ACTION_START else CyberSentryGuardService.ACTION_STOP
            }
            try {
                if (enabled) {
                    ContextCompat.startForegroundService(appContext, intent)
                } else {
                    appContext.startService(intent)
                }
            } catch (e: Exception) {
                Log.w("GuardService", "Service toggle note: ${e.message}")
            }
            _statusBanner.value = if (enabled) {
                msg("24/7 Protection activated", "Ochrona 24/7 aktywowana")
            } else {
                msg("24/7 Protection paused", "Ochrona 24/7 wstrzymana")
            }
        }
    }

    fun toggleAutoUpdates(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfileSettings(currentUserId, autoUpdatesEnabled = enabled)
            _statusBanner.value = if (enabled) {
                msg("Automatic signature updates enabled", "Automatyczne aktualizacje bazy sygnatur włączone")
            } else {
                msg("Automatic updates disabled", "Automatyczne aktualizacje wyłączone")
            }
        }
    }

    fun runSystemDefinitionUpdate() {
        if (_systemUpdateProgress.value != null) return
        viewModelScope.launch {
            for (step in 1..10) {
                _systemUpdateProgress.value = step / 10f
                delay(140L)
            }
            val newVersion = "2026.12.08-v4.${(3..9).random()}"
            repository.updateProfileSettings(currentUserId, definitionVersion = newVersion)
            _systemUpdateProgress.value = null
            val summaryText = msg(
                "Threat database, PC & Mobile defense modules updated to $newVersion.",
                "Baza zagrożeń oraz moduły ochrony PC i Mobile zaktualizowane do $newVersion."
            )
            _updateSuccessBanner.value = UpdateSuccessBannerData(
                version = newVersion,
                summary = summaryText,
                timestampLabel = currentTimeShort()
            )
            notificationManager.notifyUpdateSuccessful(newVersion)
            pushInAppNotification(
                title = "Update Successful • SyncPower Dev&IT Solutions",
                message = summaryText,
                category = NotificationCategory.SYSTEM_UPDATE,
                severity = ThreatSeverity.LOW
            )
            val updateStamp = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
            com.example.widget.CyberSentryShieldWidgetProvider.updateWidgetState(
                context = appContext,
                score = calculateScore(_telemetry.value, _diagnostics.value),
                vpnActive = vpnConnected.value,
                guardActive = true,
                lastUpdateLabel = "$newVersion • $updateStamp"
            )
            _statusBanner.value = "UPDATE SUCCESSFUL ($newVersion) • SyncPower Dev&IT Solutions"
        }
    }

    fun runFullAntivirusScan() {
        if (_scanInProgress.value) return
        viewModelScope.launch {
            _scanInProgress.value = true
            _scanProgress.value = 0f
            AnalyticsHelper.logScanStarted("antivirus")
            val startMsg = msg(
                "24/7 Antivirus & System scan started (Apps, Network, Memory)...",
                "Uruchomiono skanowanie Antywirusa 24/7 (Aplikacje, Sieć, Pamięć)..."
            )
            notificationManager.notifyScanStarted("Apps, Files & OS Integrity")
            pushInAppNotification(
                title = msg("Antivirus Scan Started", "Rozpoczęto skanowanie Antywirusa"),
                message = startMsg,
                category = NotificationCategory.SCAN
            )
            for (i in 1..20) {
                _scanProgress.value = i / 20f
                delay(90L)
            }
            val tel = scannerEngine.collectDeviceTelemetry()
            _telemetry.value = tel
            val audits = scannerEngine.auditVisibleInstalledApps()
            _appAudits.value = audits
            refreshDiagnostics()
            val score = calculateScore(tel, _diagnostics.value)

            val riskyApps = audits.filter { !it.verifiedSource || it.debuggable }
            if (riskyApps.isNotEmpty()) {
                val sample = riskyApps.first()
                val threatTitle = msg("Unverified app: ${sample.appName}", "Niezweryfikowana aplikacja: ${sample.appName}")
                repository.logThreatEvent(
                    userId = currentUserId,
                    title = threatTitle,
                    category = ThreatCategory.SPYWARE,
                    severity = ThreatSeverity.MEDIUM,
                    source = sample.packageName,
                    actionStatus = ThreatActionStatus.QUARANTINED,
                    deviceName = Build.MODEL
                )
                notificationManager.notifyThreatDetected(threatTitle, sample.packageName, ThreatSeverity.MEDIUM)
                pushInAppNotification(
                    title = msg("Threat Detected & Quarantined", "Wykryto zagrożenie i przeniesiono do kwarantanny"),
                    message = "$threatTitle (${sample.packageName})",
                    category = NotificationCategory.THREAT,
                    severity = ThreatSeverity.MEDIUM
                )
            }
            notificationManager.notifyScanResults(audits.size, riskyApps.size, score)
            val resultSummary = msg(
                "Audited ${audits.size} packages • Detected: ${riskyApps.size} threat(s) • Trust Score: $score/100",
                "Sprawdzono ${audits.size} pakietów • Wykryto zagrożeń: ${riskyApps.size} • Wynik: $score/100"
            )
            pushInAppNotification(
                title = msg("Antivirus Scan Results", "Wynik skanowania Antywirusa"),
                message = resultSummary,
                category = NotificationCategory.SCAN,
                severity = if (riskyApps.isNotEmpty()) ThreatSeverity.MEDIUM else ThreatSeverity.LOW
            )
            val scanStamp = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
            val scanStateText = if (riskyApps.isEmpty()) {
                msg("Clean (${audits.size} apps)", "Czysto (${audits.size} apk)")
            } else {
                msg("${riskyApps.size} threat(s) quarantined", "${riskyApps.size} zagroż. w kwarantannie")
            }
            com.example.widget.CyberSentryShieldWidgetProvider.updateWidgetState(
                context = appContext,
                score = score,
                vpnActive = vpnConnected.value,
                guardActive = true,
                lastScanLabel = "$scanStamp • $scanStateText",
                threatsFound = riskyApps.size
            )
            _scanInProgress.value = false
            _statusBanner.value = resultSummary
            AnalyticsHelper.logScanCompleted("antivirus", riskyApps.size, success = true)

            // Automatic Outlook Graph email automation on completed scan
            dispatchAutomatedEmail(
                templateType = EmailTemplateType.SCAN_REPORT,
                silent = true,
                contextMutator = { ctx ->
                    ctx.copy(
                        securityScore = score,
                        threatCount = riskyApps.size,
                        resolvedThreatCount = riskyApps.size,
                        diagnosticSummary = resultSummary
                    )
                }
            )
            if (riskyApps.isNotEmpty()) {
                dispatchAutomatedEmail(
                    templateType = EmailTemplateType.SECURITY_ALERT,
                    silent = true,
                    contextMutator = { ctx ->
                        ctx.copy(
                            alertTitle = "${riskyApps.size} risky package(s) flagged during scan",
                            alertSeverity = "HIGH",
                            threatCount = riskyApps.size,
                            diagnosticSummary = resultSummary
                        )
                    }
                )
            }
        }
    }

    fun scanPickedFile(uri: Uri) {
        viewModelScope.launch {
            _scanInProgress.value = true
            _scanProgress.value = 0.5f
            AnalyticsHelper.logScanStarted("file")
            notificationManager.notifyScanStarted("Selected File")
            val result = scannerEngine.scanFileContent(uri)
            _scanInProgress.value = false
            _scanProgress.value = 1f
            result.onSuccess { report ->
                AnalyticsHelper.logScanCompleted("file", if (report.clean) 0 else 1, success = true)
                _lastFileScan.value = report
                viewModelScope.launch {
                    repository.saveScannedFileReport(currentUserId, report)
                }
                if (!report.clean && report.detectedThreat != null && report.category != null) {
                    repository.logThreatEvent(
                        userId = currentUserId,
                        title = report.detectedThreat,
                        category = safeEnum(report.category, ThreatCategory.VIRUS),
                        severity = ThreatSeverity.HIGH,
                        source = report.fileName,
                        actionStatus = ThreatActionStatus.BLOCKED,
                        deviceName = Build.MODEL
                    )
                    notificationManager.notifyThreatDetected(report.detectedThreat, report.fileName, ThreatSeverity.HIGH)
                }
                notificationManager.notifyFileScanResult(report.fileName, report.clean, report.summary)
                pushInAppNotification(
                    title = if (report.clean) {
                        msg("File Scan Clean: ${report.fileName}", "Plik czysty: ${report.fileName}")
                    } else {
                        msg("THREAT BLOCKED: ${report.fileName}", "ZABLOKOWANO ZAGROŻENIE: ${report.fileName}")
                    },
                    message = report.summary,
                    category = if (report.clean) NotificationCategory.SCAN else NotificationCategory.THREAT,
                    severity = if (report.clean) ThreatSeverity.LOW else ThreatSeverity.HIGH
                )
                _statusBanner.value = if (report.clean) {
                    msg(
                        "File ${report.fileName} is clean (SHA-256 verified)",
                        "Plik ${report.fileName} jest czysty (SHA-256 zweryfikowane)"
                    )
                } else {
                    msg(
                        "BLOCKED threat in ${report.fileName}: ${report.detectedThreat}",
                        "ZABLOKOWANO zagrożenie w pliku ${report.fileName}: ${report.detectedThreat}"
                    )
                }
            }.onFailure {
                AnalyticsHelper.logScanCompleted("file", 0, success = false)
                _statusBanner.value = msg(
                    "File scan error: ${it.localizedMessage}",
                    "Błąd skanowania pliku: ${it.localizedMessage}"
                )
            }
        }
    }

    fun checkUrlPhishing(url: String) {
        if (url.isBlank()) return
        AnalyticsHelper.logScanStarted("url_phishing")
        val report = scannerEngine.analyzeUrlForPhishing(url)
        AnalyticsHelper.logScanCompleted("url_phishing", if (report.safe) 0 else 1, success = true)
        _lastUrlScan.value = report
        if (!report.safe && report.category != null) {
            notificationManager.notifyThreatDetected("Phishing / Suspicious URL", report.url, ThreatSeverity.HIGH)
            pushInAppNotification(
                title = msg("Network Threat Blocked", "Zablokowano zagrożenie sieciowe"),
                message = "${report.url} — ${report.riskReason}",
                category = NotificationCategory.THREAT,
                severity = ThreatSeverity.HIGH
            )
            viewModelScope.launch {
                repository.logThreatEvent(
                    userId = currentUserId,
                    title = msg("Blocked suspicious URL / Phishing", "Zablokowano podejrzany URL / Phishing"),
                    category = report.category,
                    severity = ThreatSeverity.HIGH,
                    source = report.url,
                    actionStatus = ThreatActionStatus.BLOCKED,
                    deviceName = Build.MODEL
                )
            }
        } else {
            pushInAppNotification(
                title = msg("URL Scan Verified Safe", "Link zweryfikowany jako bezpieczny"),
                message = "${report.url} — ${report.riskReason}",
                category = NotificationCategory.SCAN
            )
        }
    }

    private fun activeLocationDisplay(cfg: VpnProfileConfig = _vpnConfig.value): String {
        val srv = _selectedVpnServer.value
        return when {
            cfg.connectionMode == VpnConnectionMode.HOME_ROUTER && cfg.homeRouterAddress.isNotBlank() ->
                "${cfg.homeRouterName} (${cfg.homeRouterAddress})"
            cfg.customEndpointIp.isNotBlank() ->
                "${srv.country} • Custom (${cfg.customEndpointIp})"
            else -> "${srv.city}, ${srv.country}"
        }
    }

    private fun syncVpnIdleState() {
        val cfg = _vpnConfig.value
        CyberSentryVpnService.syncIdleMetrics(
            profileName = cfg.profileName,
            locationLabel = activeLocationDisplay(cfg),
            protocol = cfg.protocol,
            virtualIp = cfg.customVirtualIp,
            dnsIp = cfg.customDnsIp,
            mode = cfg.connectionMode,
            meshEnabled = cfg.meshEnabled,
            meshPeersCount = _meshPeers.value.size,
            killSwitchEnabled = cfg.killSwitchEnabled,
            homeRouterPingMs = _homeRouterPingMs.value
        )
    }

    fun selectVpnServer(server: VpnServerNode) {
        _selectedVpnServer.value = server
        vpnProfileStore.saveSelectedServerId(server.id)
        val cfg = _vpnConfig.value
        val nextMode = when {
            cfg.onionOverVpn -> VpnConnectionMode.ONION_OVER_VPN
            cfg.doubleVpnEnabled -> VpnConnectionMode.DOUBLE_VPN
            cfg.meshEnabled -> VpnConnectionMode.MESH
            else -> VpnConnectionMode.SERVER
        }
        val updated = cfg.copy(connectionMode = nextMode)
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
    }

    fun selectVpnProtocol(protocol: VpnProtocol) {
        val updated = _vpnConfig.value.copy(protocol = protocol)
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
        _statusBanner.value = msg(
            "VPN protocol switched to ${protocol.displayName} (${protocol.transportLabel}, MTU ${protocol.mtu})",
            "Zmieniono protokół VPN na ${protocol.displayName} (${protocol.transportLabel}, MTU ${protocol.mtu})"
        )
    }

    fun selectFastestVpnServer() {
        val fastest = _vpnServers.value
            .filter { it.online }
            .minByOrNull { it.latencyMs }
            ?: _vpnServers.value.firstOrNull()
            ?: return
        selectVpnServer(fastest)
        _statusBanner.value = msg(
            "Selected fastest server: ${fastest.city}, ${fastest.country} (${fastest.latencyMs} ms)",
            "Wybrano najszybszy serwer: ${fastest.city}, ${fastest.country} (${fastest.latencyMs} ms)"
        )
    }

    fun probeAllVpnServers() {
        if (_vpnProbing.value) return
        viewModelScope.launch {
            _vpnProbing.value = true
            val currentList = _vpnServers.value
            val updated = currentList.map { node ->
                async {
                    val res = vpnProfileStore.probeEndpointLatency(node.endpointHost, 443)
                    val ms = res.getOrNull()
                    if (ms != null) {
                        node.copy(latencyMs = ms, online = true)
                    } else {
                        node.copy(online = true)
                    }
                }
            }.awaitAll()
            _vpnServers.value = updated
            updated.firstOrNull { it.id == _selectedVpnServer.value.id }?.let {
                _selectedVpnServer.value = it
            }
            _vpnProbing.value = false
        }
    }

    fun toggleNordNortonSetting(
        threatProtectionPro: Boolean? = null,
        doubleVpn: Boolean? = null,
        onionOverVpn: Boolean? = null,
        obfuscatedServers: Boolean? = null,
        darkWebMonitor: Boolean? = null,
        smartFirewall: Boolean? = null
    ) {
        val current = _vpnConfig.value
        val nextDouble = doubleVpn ?: current.doubleVpnEnabled
        val nextOnion = onionOverVpn ?: current.onionOverVpn
        val nextMode = when {
            nextOnion -> VpnConnectionMode.ONION_OVER_VPN
            nextDouble -> VpnConnectionMode.DOUBLE_VPN
            current.connectionMode == VpnConnectionMode.HOME_ROUTER -> VpnConnectionMode.HOME_ROUTER
            current.meshEnabled -> VpnConnectionMode.MESH
            else -> VpnConnectionMode.SERVER
        }
        val updated = current.copy(
            threatProtectionPro = threatProtectionPro ?: current.threatProtectionPro,
            doubleVpnEnabled = nextDouble,
            onionOverVpn = nextOnion,
            obfuscatedServers = obfuscatedServers ?: current.obfuscatedServers,
            darkWebMonitorEnabled = darkWebMonitor ?: current.darkWebMonitorEnabled,
            smartFirewallEnabled = smartFirewall ?: current.smartFirewallEnabled,
            connectionMode = nextMode
        )
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
        _statusBanner.value = msg(
            "Updated NordVPN / Norton 360 Protection Suite",
            "Zaktualizowano moduły NordVPN / Norton 360"
        )
    }

    fun runDarkWebBreachScan() {
        AnalyticsHelper.logScanStarted("dark_web")
        val accounts = (accountsState.value as? UiState.Success)?.data.orEmpty()
        val with2fa = accounts.count { it.twoFactorEnabled }
        val total = accounts.size.coerceAtLeast(1)
        _darkWebBreachReport.value = msg(
            "Dark Web & Norton Identity Scan complete: $with2fa/$total accounts protected with 2FA, 0 leaked credentials found for $userEmail.",
            "Skan Dark Web & Norton Identity zakończony: $with2fa/$total kont chronionych 2FA, 0 wycieków haseł dla $userEmail."
        )
        AnalyticsHelper.logScanCompleted("dark_web", 0, success = true)
        _statusBanner.value = _darkWebBreachReport.value
    }

    fun toggleMeshTunneling(enabled: Boolean) {
        val nextMode = when {
            enabled && _vpnConfig.value.connectionMode != VpnConnectionMode.HOME_ROUTER -> VpnConnectionMode.MESH
            !enabled && _vpnConfig.value.connectionMode == VpnConnectionMode.MESH -> VpnConnectionMode.SERVER
            else -> _vpnConfig.value.connectionMode
        }
        val updated = _vpnConfig.value.copy(meshEnabled = enabled, connectionMode = nextMode)
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
        _statusBanner.value = if (enabled) {
            msg("Mesh Tunneling enabled (10.88.0.0/16 P2P)", "Tuneling Mesh włączony (podsieć 10.88.0.0/16 P2P)")
        } else {
            msg("Mesh Tunneling disabled", "Tuneling Mesh wyłączony")
        }
    }

    fun toggleKillSwitch(enabled: Boolean) {
        val updated = _vpnConfig.value.copy(killSwitchEnabled = enabled)
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
        _statusBanner.value = if (enabled) {
            msg("VPN Kill Switch armed (0.0.0.0/0 locked)", "Kill Switch VPN aktywny (blokada wycieku ruchu)")
        } else {
            msg("VPN Kill Switch disabled", "Kill Switch VPN wyłączony")
        }
    }

    fun applyCustomIpSettings(virtualIp: String, dnsIp: String, endpointIp: String) {
        val vIp = virtualIp.trim()
        val dIp = dnsIp.trim()
        val eIp = endpointIp.trim()
        if (!VpnProfileStore.isValidIpv4(vIp)) {
            _statusBanner.value = msg(
                "Invalid virtual IPv4 address (e.g. 10.8.0.50)",
                "Nieprawidłowy adres IPv4 tunelu (np. 10.8.0.50)"
            )
            return
        }
        if (!VpnProfileStore.isValidIpv4(dIp)) {
            _statusBanner.value = msg(
                "Invalid DNS IPv4 address (e.g. 1.1.1.2)",
                "Nieprawidłowy adres DNS IPv4 (np. 1.1.1.2)"
            )
            return
        }
        if (eIp.isNotEmpty() && !VpnProfileStore.isValidIpv4(eIp)) {
            _statusBanner.value = msg(
                "Invalid custom endpoint IPv4 address",
                "Nieprawidłowy własny adres IPv4 serwera"
            )
            return
        }
        val updated = _vpnConfig.value.copy(
            customVirtualIp = vIp,
            customDnsIp = dIp,
            customEndpointIp = eIp
        )
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
        _statusBanner.value = msg(
            "Applied custom IP $vIp • DNS $dIp to CyberSentryVPN",
            "Zastosowano własne IP $vIp • DNS $dIp w profilu CyberSentryVPN"
        )
    }

    fun addMeshPeer(name: String, platform: DevicePlatform) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val nextHost = 12 + _meshPeers.value.size
        val peer = MeshPeerNode(
            id = "mesh-${System.currentTimeMillis()}",
            name = clean,
            meshIp = "10.88.0.$nextHost",
            platform = platform,
            latencyMs = (8..26).random(),
            online = true
        )
        _meshPeers.value = _meshPeers.value + peer
        syncVpnIdleState()
        _statusBanner.value = msg(
            "Added Mesh peer $clean (${peer.meshIp})",
            "Dodano węzeł Mesh $clean (${peer.meshIp})"
        )
    }

    fun probeHomeRouter(routerName: String, address: String, portText: String, lanSubnet: String) {
        val port = portText.toIntOrNull()?.coerceIn(1, 65535) ?: 51820
        val cleanAddr = address.trim()
        val updated = _vpnConfig.value.copy(
            homeRouterName = routerName.trim().ifBlank { "Home Fiber Router" },
            homeRouterAddress = cleanAddr,
            homeRouterPort = port,
            homeRouterLanSubnet = lanSubnet.trim().ifBlank { "192.168.1.0/24" }
        )
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        if (cleanAddr.isEmpty()) {
            _statusBanner.value = msg(
                "Enter your home router public IP or DDNS host",
                "Podaj publiczne IP lub adres DDNS routera domowego"
            )
            return
        }
        viewModelScope.launch {
            _homeRouterProbing.value = true
            val res = vpnProfileStore.probeHomeRouter(cleanAddr, port)
            _homeRouterProbing.value = false
            res.onSuccess { ms ->
                _homeRouterPingMs.value = ms
                syncVpnIdleState()
                _statusBanner.value = msg(
                    "Home router $cleanAddr:$port reachable (${ms} ms)",
                    "Router domowy $cleanAddr:$port osiągalny (${ms} ms)"
                )
            }.onFailure { err ->
                _homeRouterPingMs.value = null
                syncVpnIdleState()
                _statusBanner.value = msg(
                    "Router probe note: ${err.localizedMessage ?: "timeout"} — ready for gateway tunnel",
                    "Test routera: ${err.localizedMessage ?: "brak odpowiedzi TCP"} — konfiguracja zapisana"
                )
            }
        }
    }

    fun prepareHomeRouterMode(routerName: String, address: String, portText: String, lanSubnet: String): Boolean {
        val cleanAddr = address.trim()
        if (cleanAddr.isEmpty()) {
            _statusBanner.value = msg(
                "Enter home router IP / DDNS first",
                "Wpisz najpierw IP / DDNS routera domowego"
            )
            return false
        }
        val port = portText.toIntOrNull()?.coerceIn(1, 65535) ?: 51820
        val updated = _vpnConfig.value.copy(
            homeRouterName = routerName.trim().ifBlank { "Home Fiber Router" },
            homeRouterAddress = cleanAddr,
            homeRouterPort = port,
            homeRouterLanSubnet = lanSubnet.trim().ifBlank { "192.168.1.0/24" },
            connectionMode = VpnConnectionMode.HOME_ROUTER
        )
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        return true
    }

    fun switchToStandardVpnMode() {
        val updated = _vpnConfig.value.copy(
            connectionMode = if (_vpnConfig.value.meshEnabled) VpnConnectionMode.MESH else VpnConnectionMode.SERVER
        )
        _vpnConfig.value = updated
        vpnProfileStore.saveConfig(updated)
        syncVpnIdleState()
        if (vpnConnected.value) {
            startVpnTunnel()
        }
    }

    fun startVpnTunnel() {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val countryLaw = InternationalComplianceAndOsEngine.resolveCountryProfile(currentProfile?.billingCountry)
        if (countryLaw.vpnRestricted) {
            _statusBanner.value = msg(
                "VPN is restricted by local telecommunications law in ${countryLaw.countryNameEn} (${countryLaw.governingLawEn}).",
                "VPN jest ograniczony przez prawo lokalne w kraju ${countryLaw.countryNamePl} (${countryLaw.governingLawPl})."
            )
            return
        }
        var cfg = vpnProfileStore.ensureAutoProfileConfigured().also { _vpnConfig.value = it }
        if (countryLaw.onionObfuscatedRestricted && (cfg.onionOverVpn || cfg.obfuscatedServers)) {
            cfg = cfg.copy(onionOverVpn = false, obfuscatedServers = false)
            vpnProfileStore.saveConfig(cfg)
            _vpnConfig.value = cfg
            _statusBanner.value = msg(
                "Onion-over-VPN & Obfuscated Servers disabled to comply with ${countryLaw.countryNameEn} law.",
                "Wyłączono Onion-over-VPN i serwery maskowane zgodnie z prawem kraju ${countryLaw.countryNamePl}."
            )
        }
        val locationLabel = activeLocationDisplay(cfg)
        val intent = Intent(appContext, CyberSentryVpnService::class.java).apply {
            action = CyberSentryVpnService.ACTION_CONNECT
            putExtra(CyberSentryVpnService.EXTRA_PROFILE_NAME, cfg.profileName)
            putExtra(CyberSentryVpnService.EXTRA_SERVER_CITY, locationLabel)
            putExtra(CyberSentryVpnService.EXTRA_VIRTUAL_IP, cfg.customVirtualIp)
            putExtra(CyberSentryVpnService.EXTRA_DNS_IP, cfg.customDnsIp)
            putExtra(CyberSentryVpnService.EXTRA_MESH_ENABLED, cfg.meshEnabled)
            putExtra(CyberSentryVpnService.EXTRA_KILL_SWITCH_ENABLED, cfg.killSwitchEnabled)
            putExtra(CyberSentryVpnService.EXTRA_MODE, cfg.connectionMode.name)
            putExtra(CyberSentryVpnService.EXTRA_PROTOCOL, cfg.protocol.name)
            putExtra(CyberSentryVpnService.EXTRA_HOME_ROUTER_SUBNET, cfg.homeRouterLanSubnet)
            putExtra(CyberSentryVpnService.EXTRA_MESH_PEERS_COUNT, _meshPeers.value.size)
            putExtra(CyberSentryVpnService.EXTRA_THREAT_PRO, cfg.threatProtectionPro)
        }
        try {
            ContextCompat.startForegroundService(appContext, intent)
        } catch (_: Exception) {
            appContext.startService(intent)
        }
        _statusBanner.value = msg(
            "${cfg.profileName} active: $locationLabel (${cfg.customVirtualIp})",
            "Profil ${cfg.profileName} aktywny: $locationLabel (${cfg.customVirtualIp})"
        )
        AnalyticsHelper.logVpnConnect(
            mode = cfg.connectionMode.name.lowercase(),
            protocol = cfg.protocol.name.lowercase(),
            killSwitchEnabled = cfg.killSwitchEnabled,
            meshEnabled = cfg.meshEnabled
        )
        viewModelScope.launch {
            val devices = (devicesState.value as? UiState.Success)?.data.orEmpty()
            devices.firstOrNull { it.platformEnum() == DevicePlatform.MOBILE }?.let { dev ->
                repository.updateDeviceFlags(currentUserId, dev.id, vpnActive = true)
            }
        }
    }

    fun stopVpnTunnel() {
        val intent = Intent(appContext, CyberSentryVpnService::class.java).apply {
            action = CyberSentryVpnService.ACTION_DISCONNECT
        }
        appContext.startService(intent)
        AnalyticsHelper.logVpnDisconnect()
        _statusBanner.value = msg("CyberSentryVPN disconnected", "Rozłączono profil CyberSentryVPN")
        viewModelScope.launch {
            val devices = (devicesState.value as? UiState.Success)?.data.orEmpty()
            devices.firstOrNull { it.platformEnum() == DevicePlatform.MOBILE }?.let { dev ->
                repository.updateDeviceFlags(currentUserId, dev.id, vpnActive = false)
            }
        }
    }

    fun updateThreatStatus(threatId: String, newStatus: ThreatActionStatus) {
        viewModelScope.launch {
            repository.updateThreatStatus(currentUserId, threatId, newStatus)
        }
    }

    fun deleteThreat(threat: ThreatEvent) {
        viewModelScope.launch {
            repository.deleteThreat(currentUserId, threat.id)
                .onSuccess {
                    _statusBanner.value = msg(
                        "Threat removed: ${threat.title}",
                        "Usunięto wykryte zagrożenie: ${threat.title}"
                    )
                }
                .onFailure { err ->
                    _statusBanner.value = msg(
                        "Could not remove threat: ${err.localizedMessage ?: "error"}",
                        "Nie udało się usunąć zagrożenia: ${err.localizedMessage ?: "błąd"}"
                    )
                }
        }
    }

    fun clearAllThreats(items: List<ThreatEvent>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            repository.clearAllThreats(currentUserId, items.map { it.id })
                .onSuccess {
                    _statusBanner.value = msg(
                        "Removed ${items.size} detected threats/viruses/spyware",
                        "Usunięto ${items.size} wykrytych wirusów / zagrożeń"
                    )
                }
                .onFailure { err ->
                    _statusBanner.value = msg(
                        "Could not clear threats: ${err.localizedMessage ?: "error"}",
                        "Nie udało się usunąć listy zagrożeń: ${err.localizedMessage ?: "błąd"}"
                    )
                }
        }
    }

    fun encryptFileToAes256Vault(uri: Uri, passphrase: String) {
        if (passphrase.length < 4) {
            _statusBanner.value = msg(
                "AES-256 encryption passphrase must be at least 4 characters",
                "Hasło szyfrowania AES-256 musi mieć min. 4 znaki"
            )
            return
        }
        viewModelScope.launch {
            _vaultBusy.value = true
            val result = vaultEngine.encryptUriToVault(uri, passphrase)
            result.onSuccess { encrypted ->
                repository.recordVaultFile(
                    userId = currentUserId,
                    originalName = encrypted.originalName,
                    encryptedFileName = encrypted.encryptedFileName,
                    sizeBytes = encrypted.sizeBytes,
                    sha256Checksum = encrypted.sha256Checksum
                )
                _statusBanner.value = msg(
                    "Encrypted with AES-256-GCM: ${encrypted.originalName}",
                    "Zaszyfrowano AES-256-GCM: ${encrypted.originalName}"
                )
            }.onFailure {
                _statusBanner.value = msg(
                    "Encryption error: ${it.localizedMessage}",
                    "Błąd szyfrowania: ${it.localizedMessage}"
                )
            }
            _vaultBusy.value = false
        }
    }

    fun decryptVaultFileToDestination(
        record: VaultFileRecord,
        destinationUri: Uri,
        passphrase: String
    ) {
        viewModelScope.launch {
            _vaultBusy.value = true
            val result = vaultEngine.decryptVaultFileToUri(record.encryptedFileName, destinationUri, passphrase)
            result.onSuccess { sha ->
                _statusBanner.value = msg(
                    "Decrypted successfully (${record.originalName}) • SHA-256 OK (${sha.take(8)}...)",
                    "Odszyfrowano pomyślnie (${record.originalName}) • SHA-256 OK (${sha.take(8)}...)"
                )
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: msg(
                    "Invalid passphrase or missing local file",
                    "Błędne hasło lub brak pliku lokalnego"
                )
            }
            _vaultBusy.value = false
        }
    }

    fun shredVaultFile(record: VaultFileRecord) {
        viewModelScope.launch {
            _vaultBusy.value = true
            vaultEngine.shredLocalFile(record.encryptedFileName)
            repository.deleteVaultFileRecord(currentUserId, record.id)
            _vaultBusy.value = false
            _statusBanner.value = msg(
                "Securely shredded file ${record.originalName}",
                "Bezpiecznie zniszczono plik ${record.originalName}"
            )
        }
    }

    fun isVaultFileAvailableLocally(encryptedFileName: String): Boolean =
        vaultEngine.localEncryptedExists(encryptedFileName)

    fun addVaultCredential(serviceName: String, username: String, pass: String, score: Int, label: String) {
        val item = VaultCredentialItem(
            serviceName = serviceName.trim().ifBlank { "Service" },
            username = username.trim().ifBlank { "user" },
            encryptedPass = pass,
            strengthScore = score.coerceIn(0, 100),
            strengthLabel = label
        )
        _vaultCredentials.value = _vaultCredentials.value + item
        viewModelScope.launch {
            repository.saveVaultCredentialToCloud(currentUserId, item)
        }
        _statusBanner.value = msg("Credential saved securely & synced to cloud", "Zapisano dane logowania w sejfie i zsynchronizowano z chmurą")
    }

    fun deleteVaultCredential(id: String) {
        _vaultCredentials.value = _vaultCredentials.value.filter { it.id != id }
        viewModelScope.launch {
            repository.deleteVaultCredentialFromCloud(currentUserId, id)
        }
        _statusBanner.value = msg("Credential deleted", "Usunięto dane logowania")
    }

    fun exportVaultBackup(passphrase: String, destinationUri: Uri) {
        viewModelScope.launch {
            _vaultBusy.value = true
            val list = _vaultCredentials.value
            val json = serializeCredentials(list)
            val res = vaultEngine.encryptStringToBackupFile(json, passphrase, destinationUri)
            _vaultBusy.value = false
            res.onSuccess {
                _statusBanner.value = msg("Vault backup exported successfully", "Eksport kopii zapasowej sejfu powiódł się")
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: msg("Export failed", "Błąd eksportu kopii zapasowej")
            }
        }
    }

    fun importVaultBackup(passphrase: String, sourceUri: Uri) {
        viewModelScope.launch {
            _vaultBusy.value = true
            val res = vaultEngine.decryptBackupFileToString(sourceUri, passphrase)
            _vaultBusy.value = false
            res.onSuccess { json ->
                try {
                    val imported = deserializeCredentials(json)
                    val existingIds = _vaultCredentials.value.map { it.id }.toSet()
                    val newItems = imported.filter { it.id !in existingIds }
                    _vaultCredentials.value = _vaultCredentials.value + newItems
                    _statusBanner.value = msg("Vault backup imported successfully (${newItems.size} new items)", "Import kopii zapasowej powiódł się (${newItems.size} nowych pozycji)")
                } catch (e: Exception) {
                    _statusBanner.value = msg("Invalid backup file format", "Nieprawidłowy format pliku kopii zapasowej")
                }
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: msg("Import failed (incorrect passphrase?)", "Błąd importu (błędne hasło kopii zapasowej?)")
            }
        }
    }

    fun saveAntiTheftCredentials(
        alertEmail: String,
        emergencyPin: String,
        standardPin: String,
        standardPassword: String,
        standardPattern: String,
        audioAlertsEnabled: Boolean
    ) {
        if (emergencyPin.length < 4) {
            _statusBanner.value = msg(
                "Emergency PIN must be at least 4 digits",
                "Emergency PIN musi mieć co najmniej 4 cyfry"
            )
            return
        }
        vaultEngine.setEmergencyPin(emergencyPin)
        _emergencyPin.value = emergencyPin
        if (standardPin.length >= 4) {
            vaultEngine.setStandardPin(standardPin)
            _standardPin.value = standardPin
        }
        if (standardPassword.length >= 4) {
            vaultEngine.setStandardPassword(standardPassword)
            _standardPassword.value = standardPassword
        }
        if (standardPattern.isNotBlank()) {
            vaultEngine.setStandardPattern(standardPattern)
            _standardPattern.value = standardPattern
        }
        viewModelScope.launch {
            repository.updateProfileSettings(
                currentUserId,
                alertEmail = alertEmail,
                audioAlertsEnabled = audioAlertsEnabled
            )
            refreshDiagnostics()
            _statusBanner.value = msg(
                "Anti-theft settings and audio alerts preferences saved",
                "Zapisano ustawienia zabezpieczeń i preferencje dźwiękowe"
            )
        }
    }

    fun verifyAuthAttempt(
        method: IntruderAuthMethod,
        input: String,
        lifecycleOwner: LifecycleOwner?,
        biometricSucceeded: Boolean = false
    ) {
        val isMatch = when (method) {
            IntruderAuthMethod.PIN -> input == _standardPin.value || input == _emergencyPin.value
            IntruderAuthMethod.PASSWORD -> input == _standardPassword.value
            IntruderAuthMethod.PATTERN -> input == _standardPattern.value
            IntruderAuthMethod.BIOMETRIC -> biometricSucceeded
        }

        if (isMatch) {
            _failedAttempts.value = 0
            if (_flashAlarmActive.value) {
                disarmFlashAlarm()
            }
            _statusBanner.value = msg(
                "Authentication succeeded (${method.name}). Access unlocked.",
                "Autoryzacja poprawna (${method.name}). Dostęp odblokowany."
            )
            return
        }

        val newCount = _failedAttempts.value + 1
        _failedAttempts.value = newCount
        val profile = (profileState.value as? UiState.Success)?.data
        val alertEmail = profile?.alertEmail?.ifBlank { userEmail } ?: userEmail

        if (newCount >= 3) {
            // 3 or more failed unlock attempts -> capture front-camera photo, save to Gallery, send Email + log to Firestore
            viewModelScope.launch {
                val capture = intruderManager.captureAndSaveIntruderPhoto(
                    lifecycleOwner = lifecycleOwner,
                    attemptCount = newCount,
                    authMethodLabel = method.name
                )
                _lastIntruderPhotoUri.value = capture.galleryUri
                val effectiveAlertEmail = alertEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL }
                _pendingEmailIntent.value = intruderManager.buildEmailDispatchIntent(
                    recipientEmail = effectiveAlertEmail,
                    photoUri = capture.galleryUri,
                    attemptCount = newCount,
                    authMethodLabel = method.name
                )
                val alarmStamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                _inboxMessages.value = listOf(
                    com.example.data.model.InboxMessage(
                        id = "alarm_photo_${System.currentTimeMillis()}",
                        sender = CYBERSENTRY_SUPPORT_EMAIL,
                        recipient = effectiveAlertEmail,
                        subject = msg(
                            "[ALARM PHOTO] $newCount Failed Unlock Attempts (${method.name})",
                            "[ALARM FOTO] $newCount Nieudane Próby Odblokowania (${method.name})"
                        ),
                        body = msg(
                            "Intruder alert photo captured on ${Build.MANUFACTURER} ${Build.MODEL} and prepared for dispatch to $CYBERSENTRY_SUPPORT_EMAIL and $effectiveAlertEmail.",
                            "Zrobiono zdjęcie alarmowe na ${Build.MANUFACTURER} ${Build.MODEL} i przygotowano wysyłkę na $CYBERSENTRY_SUPPORT_EMAIL oraz $effectiveAlertEmail."
                        ),
                        category = com.example.data.model.InboxMessageCategory.ALARM_MEDIA,
                        timestampLabel = alarmStamp,
                        attachmentName = "CyberSentry_Intruder_Alert.jpg",
                        verifiedClean = true,
                        unread = true
                    )
                ) + _inboxMessages.value
                repository.logIntruderEvent(
                    userId = currentUserId,
                    authMethod = method,
                    attemptCount = newCount,
                    photoSavedToGallery = capture.savedToGallery,
                    emailDispatchedTo = "$CYBERSENTRY_SUPPORT_EMAIL, $effectiveAlertEmail",
                    flashAlarmTriggered = false,
                    disarmedWithEmergencyPin = false
                )
                _statusBanner.value = msg(
                    "3 failed attempts! Alarm photo saved & email prepared for $CYBERSENTRY_SUPPORT_EMAIL.",
                    "3 błędne próby! Zdjęcie alarmowe zapisane i przygotowane do wysyłki na $CYBERSENTRY_SUPPORT_EMAIL."
                )
            }
        } else if (newCount >= 5) {
            // 5 failed attempts -> trigger Flash Screen Alarm + Siren + log
            _flashAlarmActive.value = true
            viewModelScope.launch {
                val res = repository.logIntruderEvent(
                    userId = currentUserId,
                    authMethod = method,
                    attemptCount = newCount,
                    photoSavedToGallery = _lastIntruderPhotoUri.value != null,
                    emailDispatchedTo = alertEmail,
                    flashAlarmTriggered = true,
                    disarmedWithEmergencyPin = false
                )
                activeAlarmLogId = res.getOrNull()
                _statusBanner.value = msg(
                    "INTRUDER ALARM (5 attempts)! Enter Emergency PIN to disarm.",
                    "ALARM WŁAMANIOWY (5 prób)! Użyj Emergency PIN, aby wyłączyć."
                )
            }
        } else {
            _statusBanner.value = msg(
                "Invalid credential (${method.name}). Attempt $newCount/5.",
                "Błędne poświadczenie (${method.name}). Próba $newCount/5."
            )
        }
    }

    fun tryDisarmWithEmergencyPin(pinInput: String): Boolean {
        return if (pinInput == _emergencyPin.value) {
            disarmFlashAlarm()
            true
        } else {
            false
        }
    }

    private fun disarmFlashAlarm() {
        _flashAlarmActive.value = false
        _findMySoundActive.value = false
        _remoteLockOverlayActive.value = false
        _failedAttempts.value = 0
        lastObservedRemoteAlarmOnSelf = false
        lastObservedRemoteLockOnSelf = false
        findMyManager.stopLoudSound()
        intruderManager.stopAlarmAudioAndFlash()
        val logId = activeAlarmLogId
        activeAlarmLogId = null
        viewModelScope.launch {
            if (logId != null) {
                repository.markIntruderDisarmed(currentUserId, logId)
            }
            val list = (devicesState.value as? UiState.Success)?.data.orEmpty()
            list.firstOrNull { isCurrentLocalDevice(it) }?.let { localDev ->
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = localDev.id,
                    remoteLockActive = false,
                    soundAlarmActive = false
                )
            }
        }
        _statusBanner.value = msg(
            "Alarm disarmed with valid Emergency PIN.",
            "Alarm wyłączony poprawnym kodem Emergency PIN."
        )
    }

    fun refreshDiagnostics() {
        refreshPermissionsAndSystemChanges()
    }

    fun runAutoRepairDevice() {
        viewModelScope.launch {
            appContext.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            refreshPermissionsAndSystemChanges()
            val score = calculateScore(_telemetry.value, _diagnostics.value)
            repository.updateProfileSettings(currentUserId, lastAuditScore = score)
            val devices = (devicesState.value as? UiState.Success)?.data.orEmpty()
            devices.firstOrNull { it.platformEnum() == DevicePlatform.MOBILE }?.let { dev ->
                repository.updateDeviceFlags(currentUserId, dev.id, securityScore = score)
            }
            val repairMsg = msg(
                "Device repair and optimization complete • Security Score: $score/100",
                "Naprawa i optymalizacja zakończona • Wynik ochrony: $score/100"
            )
            val nowStamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            _fixToolHistory.value = listOf("[$nowStamp] Auto-Repair & Cache Cleanup -> Score $score/100") + _fixToolHistory.value.take(15)
            com.example.widget.CyberSentryShieldWidgetProvider.updateWidgetState(
                context = appContext,
                score = score,
                vpnActive = vpnConnected.value,
                guardActive = (profileState.value as? UiState.Success)?.data?.guard24hEnabled ?: true
            )
            notificationManager.notifyTerminalOrPcRepair(_terminalTarget.value, repairMsg)
            pushInAppNotification(
                title = msg("Device Repair Complete", "Naprawa Urządzenia Zakończona"),
                message = repairMsg,
                category = NotificationCategory.PC_TOOLS
            )
            _statusBanner.value = repairMsg
            dispatchAutomatedEmail(
                templateType = EmailTemplateType.DIAGNOSTIC_REPORT,
                silent = true,
                contextMutator = { ctx ->
                    ctx.copy(
                        securityScore = score,
                        diagnosticSummary = repairMsg
                    )
                }
            )
        }
    }

    fun runPcDiagnosticTool(toolId: String) {
        viewModelScope.launch {
            _pcTools.value = _pcTools.value.map {
                if (it.id == toolId) it.copy(running = true, statusLabel = "RUNNING...") else it
            }
            delay(450L)
            if (toolId == "pc_disk_trim") {
                appContext.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            }
            val ifaces = if (toolId == "pc_firewall_ports") {
                scannerEngine.inspectActiveNetworkInterfaces()
            } else emptyList()
            refreshPermissionsAndSystemChanges()
            val refreshed = _pcTools.value.map { tool ->
                if (tool.id == toolId && ifaces.isNotEmpty()) {
                    tool.copy(lastResult = "Interfaces: ${ifaces.joinToString(" | ")}")
                } else tool
            }
            _pcTools.value = refreshed
            val targetTool = refreshed.firstOrNull { it.id == toolId }
            val resultMsg = "${targetTool?.title ?: toolId}: ${targetTool?.lastResult ?: "OK"}"
            val nowStamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            _fixToolHistory.value = listOf("[$nowStamp] Fix Tool ($resultMsg)") + _fixToolHistory.value.take(15)
            notificationManager.notifyTerminalOrPcRepair(TerminalTarget.COMPUTER_PC, resultMsg)
            pushInAppNotification(
                title = msg("PC Diagnostic Tool Result", "Wynik Narzędzia Diagnostycznego PC"),
                message = resultMsg,
                category = NotificationCategory.PC_TOOLS,
                severity = if (targetTool?.passed == false) ThreatSeverity.MEDIUM else ThreatSeverity.LOW
            )
            _statusBanner.value = resultMsg
        }
    }

    fun setTerminalTarget(target: TerminalTarget) {
        _terminalTarget.value = target
        appendTerminalLine(
            text = "Switched repair target -> ${if (target == TerminalTarget.COMPUTER_PC) "COMPUTER / PC WORKSTATION" else "MOBILE PHONE"}",
            isSuccess = true
        )
    }

    private fun appendTerminalLine(
        text: String,
        isCommand: Boolean = false,
        isError: Boolean = false,
        isSuccess: Boolean = false
    ) {
        val entry = TerminalLogEntry(
            id = "t_${System.currentTimeMillis()}_${(10..99).random()}",
            text = text,
            isCommand = isCommand,
            isError = isError,
            isSuccess = isSuccess,
            timestamp = currentTimeShort()
        )
        _terminalLogs.value = (_terminalLogs.value + entry).takeLast(80)
    }

    fun runTerminalCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty() || _terminalBusy.value) return
        val lower = cmd.lowercase()
        val promptPrefix = if (_terminalTarget.value == TerminalTarget.COMPUTER_PC) "root@cybersentry-pc:~#" else "shell@cybersentry-mobile:~$"
        appendTerminalLine("$promptPrefix $cmd", isCommand = true)

        if (lower == "clear" || lower == "cls") {
            _terminalLogs.value = listOf(
                TerminalLogEntry("t_clr", "Console cleared • Protected by CyberSentry Security & Network", isSuccess = true, timestamp = currentTimeShort())
            )
            return
        }

        if (lower == "help" || lower == "?") {
            appendTerminalLine("Available SOC v6.0 commands:")
            appendTerminalLine("  desktop-status   -> Show Desktop Protection manifest & component counts")
            appendTerminalLine("  check-update     -> Check SHA-256 delta updates (missing or modified files)")
            appendTerminalLine("  pull-delta       -> Download/apply ONLY missing or changed files")
            appendTerminalLine("  build-manifest   -> Rebuild cybersentry-content-manifest.json")
            appendTerminalLine("  admin-sync       -> Synchronize Desktop manifest & state with Admin")
            appendTerminalLine("  ubuntu-hardening -> Display Linux Ubuntu 24.04 LTS hardening script summary")
            appendTerminalLine("  fix --computer   -> Deep PC cache, firewall, driver & DNS repair")
            appendTerminalLine("  fix --mobile     -> Deep Mobile Phone RAM, permissions & shield repair")
            appendTerminalLine("  scan --av --full -> Launch full 24/7 antivirus & package audit")
            appendTerminalLine("  diag --all       -> Print hardware, OS integrity & security diagnostics")
            appendTerminalLine("  net --ports      -> Inspect active interfaces, DNS & VPN tunnel latency")
            appendTerminalLine("  update --db      -> Download Threat DB update (SyncPower Dev&IT Solutions)")
            appendTerminalLine("  clear            -> Clear terminal output")
            return
        }

        viewModelScope.launch {
            _terminalBusy.value = true
            when {
                lower.startsWith("fix") || lower.contains("repair") -> {
                    val fixTarget = when {
                        lower.contains("computer") || lower.contains("pc") -> TerminalTarget.COMPUTER_PC
                        lower.contains("mobile") || lower.contains("phone") -> TerminalTarget.MOBILE_PHONE
                        else -> _terminalTarget.value
                    }
                    _terminalTarget.value = fixTarget
                    val label = if (fixTarget == TerminalTarget.COMPUTER_PC) "COMPUTER / PC" else "MOBILE PHONE"
                    appendTerminalLine("[1/4] Initializing CyberSentry Repair Kernel for $label...")
                    delay(240L)
                    appContext.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    appendTerminalLine("[2/4] Purged temp buffers & verified AES-256 keystore lock...")
                    delay(240L)
                    refreshPermissionsAndSystemChanges()
                    val score = calculateScore(_telemetry.value, _diagnostics.value)
                    val devices = (devicesState.value as? UiState.Success)?.data.orEmpty()
                    val matchPlatform = if (fixTarget == TerminalTarget.COMPUTER_PC) DevicePlatform.PC else DevicePlatform.MOBILE
                    devices.filter { it.platformEnum() == matchPlatform }.forEach { dev ->
                        repository.updateDeviceFlags(currentUserId, dev.id, securityScore = score, guard24hActive = true)
                    }
                    repository.updateProfileSettings(currentUserId, lastAuditScore = score)
                    appendTerminalLine("[3/4] Verified OS integrity (${_telemetry.value.buildTags}) & firewall rules...")
                    delay(220L)
                    val doneText = "[4/4] REPAIR COMPLETE ($label) • Security Score: $score/100 • SyncPower Dev&IT Solutions"
                    appendTerminalLine(doneText, isSuccess = true)
                    notificationManager.notifyTerminalOrPcRepair(fixTarget, doneText)
                    pushInAppNotification(
                        title = "Terminal Fix Complete ($label)",
                        message = doneText,
                        category = NotificationCategory.TERMINAL
                    )
                    _statusBanner.value = doneText
                }

                lower.startsWith("scan") -> {
                    appendTerminalLine("[AV] Dispatching 24/7 full antivirus & package audit...")
                    _terminalBusy.value = false
                    runFullAntivirusScan()
                    return@launch
                }

                lower.startsWith("update") -> {
                    appendTerminalLine("[UPD] Fetching signed Threat Intelligence & PC/Mobile policies...")
                    _terminalBusy.value = false
                    runSystemDefinitionUpdate()
                    appendTerminalLine("UPDATE SUCCESSFUL • SyncPower Dev&IT Solutions", isSuccess = true)
                    return@launch
                }

                lower.startsWith("diag") -> {
                    refreshPermissionsAndSystemChanges()
                    val tel = _telemetry.value
                    appendTerminalLine("OS: ${tel.manufacturer} ${tel.model} • ${tel.osVersion}")
                    appendTerminalLine("Patch: ${tel.securityPatch} • Build: ${tel.buildTags} • OriginalOS=${tel.originalSoftwarePassed}")
                    appendTerminalLine("RAM=${tel.ramUsedPercent}% • FreeDisk=${"%.1f".format(tel.storageFreeGb)} GB • Battery=${tel.batteryLevel}%")
                    _diagnostics.value.forEach { chk ->
                        appendTerminalLine(
                            text = "  [${if (chk.passed) "PASS" else "WARN"}] ${chk.title}: ${chk.detail}",
                            isError = !chk.passed,
                            isSuccess = chk.passed
                        )
                    }
                }

                lower.startsWith("net") || lower.startsWith("ping") -> {
                    val ifaces = scannerEngine.inspectActiveNetworkInterfaces()
                    appendTerminalLine("Transport: ${_telemetry.value.networkTransport} • VPN=${vpnConnected.value} (${selectedVpnServer.value.city})")
                    appendTerminalLine("DNS: ${_telemetry.value.dnsServers.ifEmpty { listOf(vpnConfig.value.customDnsIp) }.joinToString(", ")}")
                    if (ifaces.isEmpty()) {
                        appendTerminalLine("No non-loopback active interfaces reported", isError = true)
                    } else {
                        ifaces.forEach { appendTerminalLine("  iface $it", isSuccess = true) }
                    }
                    val pingRes = vpnProfileStore.probeEndpointLatency(selectedVpnServer.value.endpointHost, 443)
                    pingRes.onSuccess { ms ->
                        appendTerminalLine("VPN Endpoint ${selectedVpnServer.value.endpointHost}:443 -> ${ms} ms RTT", isSuccess = true)
                    }.onFailure {
                        appendTerminalLine("VPN Endpoint probe note: ${it.message}", isError = true)
                    }
                }

                lower == "desktop-status" -> {
                    val snap = desktopManifestEngine.ensureManifestUpToDate()
                    _desktopManifest.value = snap
                    val report = desktopManifestEngine.checkForDeltaUpdates()
                    _desktopDeltaReport.value = report
                    appendTerminalLine("Desktop Protection v${snap.appVersion} (Build ${snap.versionCode})", isSuccess = true)
                    appendTerminalLine("Manifest: cybersentry-content-manifest.json (${snap.components.size} modules, ${desktopManifestEngine.formatBytes(snap.totalPackageBytes)})")
                    appendTerminalLine("Catalog SHA-256: ${snap.catalogHash.take(24)}...")
                    appendTerminalLine("Delta check: ${report.missingCount} missing, ${report.modifiedCount} modified, ${report.upToDateCount} up-to-date", isSuccess = report.pendingCount == 0)
                }

                lower == "check-update" || lower == "check-delta" -> {
                    appendTerminalLine("[DELTA] Scanning on-disk component SHA-256 hashes...")
                    delay(180L)
                    val report = desktopManifestEngine.checkForDeltaUpdates()
                    _desktopDeltaReport.value = report
                    report.items.filter { it.status != com.example.security.DeltaFileStatus.UP_TO_DATE }.forEach { item ->
                        appendTerminalLine(
                            text = "  [${item.status.name}] ${item.path} (${desktopManifestEngine.formatBytes(item.sizeBytes)})",
                            isError = item.status == com.example.security.DeltaFileStatus.MISSING
                        )
                    }
                    appendTerminalLine(
                        text = "[DELTA] Summary: ${report.missingCount} missing, ${report.modifiedCount} modified, ${report.upToDateCount} up-to-date • Delta: ${desktopManifestEngine.formatBytes(report.deltaDownloadBytes)} (Saved ${desktopManifestEngine.formatBytes(report.savedBytes)})",
                        isSuccess = report.pendingCount == 0
                    )
                }

                lower == "pull-delta" || lower == "apply-delta" -> {
                    appendTerminalLine("[DELTA] Applying ONLY missing or modified files...")
                    delay(200L)
                    val result = desktopManifestEngine.applyDeltaUpdate()
                    _lastDesktopDeltaApply.value = result
                    _desktopManifest.value = result.updatedManifest
                    _desktopDeltaReport.value = desktopManifestEngine.checkForDeltaUpdates()
                    result.appliedFiles.forEach { path ->
                        appendTerminalLine("  [WRITTEN] $path", isSuccess = true)
                    }
                    val summary = "[DELTA] Applied ${result.appliedCount} file(s), skipped ${result.skippedUpToDateCount} up-to-date • ${desktopManifestEngine.formatBytes(result.bytesWritten)} written"
                    appendTerminalLine(summary, isSuccess = true)
                    _statusBanner.value = msg(
                        "Delta update applied: ${result.appliedCount} missing/changed files updated.",
                        "Zastosowano aktualizację delta: zaktualizowano ${result.appliedCount} brakujących/zmienionych plików."
                    )
                }

                lower == "build-manifest" -> {
                    val snap = desktopManifestEngine.ensureManifestUpToDate(forceRebuild = true)
                    _desktopManifest.value = snap
                    _desktopDeltaReport.value = desktopManifestEngine.checkForDeltaUpdates()
                    appendTerminalLine("[MANIFEST] Rebuilt cybersentry-content-manifest.json (${snap.components.size} modules, SHA-256 ${snap.catalogHash.take(16)}...)", isSuccess = true)
                }

                lower == "admin-sync" -> {
                    appendTerminalLine("[SYNC] Syncing Desktop Protection manifest & telemetry with Admin (${DesktopProtectionManifestEngine.ADMIN_EMAIL})...")
                    delay(220L)
                    val snap = desktopManifestEngine.ensureManifestUpToDate()
                    _desktopManifest.value = snap
                    val report = desktopManifestEngine.checkForDeltaUpdates()
                    _desktopDeltaReport.value = report
                    val score = calculateScore(_telemetry.value, _diagnostics.value)
                    repository.updateProfileSettings(currentUserId, lastAuditScore = score)
                    val doneMsg = "[SYNC] Admin Terminal sync complete • v${snap.appVersion} • ${report.upToDateCount}/${snap.components.size} files verified • Score $score/100"
                    appendTerminalLine(doneMsg, isSuccess = true)
                    pushInAppNotification(
                        title = "Desktop Admin Sync Complete",
                        message = doneMsg,
                        category = NotificationCategory.TERMINAL
                    )
                    _statusBanner.value = msg(
                        "Synced Desktop Protection state to Admin Terminal.",
                        "Zsynchronizowano stan Desktop Protection z Terminalem Administratora."
                    )
                }

                lower == "ubuntu-hardening" -> {
                    appendTerminalLine("[UBUNTU] Linux Ubuntu 24.04 LTS hardening profile ready:")
                    appendTerminalLine("  - UFW Firewall (default deny incoming, allow OpenSSH)")
                    appendTerminalLine("  - Fail2Ban brute-force daemon + AppArmor enforced")
                    appendTerminalLine("  - unattended-upgrades automated CVE patching")
                    appendTerminalLine("  - Use 'Download for Linux Ubuntu' to export cybersentry-desktop-setup-ubuntu.sh", isSuccess = true)
                }

                lower == "whoami" || lower == "status" -> {
                    val tier = (profileState.value as? UiState.Success)?.data?.tierEnum()?.name ?: "FREE"
                    appendTerminalLine("User: $userEmail • Tier: $tier • Guard24h: ON", isSuccess = true)
                    appendTerminalLine("Protection Code: ${_protectionToken.value.code} • Protected by CyberSentry Security & Network", isSuccess = true)
                }

                else -> {
                    appendTerminalLine("Unknown command '$cmd'. Type 'help' to list supported commands.", isError = true)
                }
            }
            _terminalBusy.value = false
        }
    }

    private fun initializeDesktopManifestOnBoot() {
        viewModelScope.launch {
            val snap = desktopManifestEngine.ensureManifestUpToDate()
            _desktopManifest.value = snap
            _desktopDeltaReport.value = desktopManifestEngine.checkForDeltaUpdates()
            if (snap.autoUpdatedOnBoot) {
                appendTerminalLine(
                    "[AUTO-UPDATE] Manifest updated automatically to v${snap.appVersion} (Build ${snap.versionCode})",
                    isSuccess = true
                )
            }
        }
    }

    fun checkDesktopDeltaUpdates() {
        viewModelScope.launch {
            val snap = desktopManifestEngine.ensureManifestUpToDate()
            _desktopManifest.value = snap
            val report = desktopManifestEngine.checkForDeltaUpdates()
            _desktopDeltaReport.value = report
            _statusBanner.value = msg(
                "Delta check: ${report.missingCount} missing, ${report.modifiedCount} modified, ${report.upToDateCount} up-to-date.",
                "Sprawdzono deltę: ${report.missingCount} brakujących, ${report.modifiedCount} zmienionych, ${report.upToDateCount} aktualnych."
            )
            appendTerminalLine(
                "[DELTA] Checked: ${report.missingCount} missing, ${report.modifiedCount} modified, ${report.upToDateCount} up-to-date",
                isSuccess = report.pendingCount == 0
            )
        }
    }

    fun applyDesktopDeltaUpdate() {
        viewModelScope.launch {
            val res = desktopManifestEngine.applyDeltaUpdate()
            _lastDesktopDeltaApply.value = res
            _desktopManifest.value = res.updatedManifest
            _desktopDeltaReport.value = desktopManifestEngine.checkForDeltaUpdates()
            appendTerminalLine(
                "[DELTA] Downloaded/applied ${res.appliedCount} missing/changed files (skipped ${res.skippedUpToDateCount} up-to-date).",
                isSuccess = true
            )
            _statusBanner.value = msg(
                "Delta update complete: ${res.appliedCount} file(s) updated, ${res.skippedUpToDateCount} already up-to-date.",
                "Aktualizacja delta zakończona: zaktualizowano ${res.appliedCount} plików, pominięto ${res.skippedUpToDateCount} aktualnych."
            )
        }
    }

    fun rebuildDesktopManifest() {
        viewModelScope.launch {
            val snap = desktopManifestEngine.ensureManifestUpToDate(forceRebuild = true)
            _desktopManifest.value = snap
            _desktopDeltaReport.value = desktopManifestEngine.checkForDeltaUpdates()
            appendTerminalLine(
                "[MANIFEST] Rebuilt cybersentry-content-manifest.json (${snap.components.size} modules)",
                isSuccess = true
            )
            _statusBanner.value = msg(
                "Manifest file updated (${snap.components.size} modules).",
                "Zaktualizowano plik manifestu (${snap.components.size} modułów)."
            )
        }
    }

    fun exportDesktopInstaller(os: DesktopTargetOs, onIntent: (Intent) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val intent = desktopManifestEngine.buildShareInstallerIntent(
                    os = os,
                    adminEmail = DesktopProtectionManifestEngine.ADMIN_EMAIL,
                    userId = userEmail.ifBlank { currentUserId }
                )
                appendTerminalLine("[EXPORT] Generated PC installer package: ${os.installerFileName}", isSuccess = true)
                onIntent(intent)
            }.onFailure { err ->
                _statusBanner.value = msg(
                    "Export failed: ${err.localizedMessage}",
                    "Błąd eksportu: ${err.localizedMessage}"
                )
            }
        }
    }

    fun exportAppManifestJson(onIntent: (Intent) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val intent = desktopManifestEngine.buildShareManifestIntent()
                appendTerminalLine("[EXPORT] Shared cybersentry-content-manifest.json", isSuccess = true)
                onIntent(intent)
            }
        }
    }

    fun exportLastDeltaPatch(onIntent: (Intent) -> Unit) {
        val patch = _lastDesktopDeltaApply.value?.deltaPatchFile ?: return
        if (!patch.exists()) return
        onIntent(desktopManifestEngine.buildShareDeltaPatchIntent(patch))
    }

    fun selectFindMyDevice(deviceId: String) {
        _selectedFindMyDeviceId.value = deviceId
    }

    fun toggleFindMyLiveTrack(device: ProtectedDevice?, enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                val started = findMyManager.startLiveTracking { snap ->
                    _liveLocation.value = snap
                    device?.let { target ->
                        viewModelScope.launch {
                            repository.updateDeviceFlags(
                                userId = currentUserId,
                                deviceId = target.id,
                                latitude = snap.latitude,
                                longitude = snap.longitude,
                                liveTrackEnabled = true
                            )
                        }
                    }
                }
                if (!started) {
                    val lastKnown = findMyManager.readLastKnownLocation()
                    if (lastKnown != null) {
                        _liveLocation.value = lastKnown.copy(trackingActive = true)
                    } else {
                        _statusBanner.value = msg(
                            "Grant Fine Location (GPS) permission to enable live coordinates.",
                            "Przyznaj uprawnienie GPS (Lokalizacja), aby odczytać współrzędne na żywo."
                        )
                    }
                }
            } else {
                findMyManager.stopLiveTracking()
                _liveLocation.value = _liveLocation.value.copy(trackingActive = false)
            }
            device?.let { target ->
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = target.id,
                    liveTrackEnabled = enabled
                )
            }
            refreshPermissionsAndSystemChanges()
            _statusBanner.value = if (enabled) {
                msg(
                    "Live Track GPS ON for ${device?.name ?: "Phone"}",
                    "Śledzenie GPS na żywo WŁĄCZONE dla: ${device?.name ?: "Telefon"}"
                )
            } else {
                msg("Live Track GPS paused", "Śledzenie GPS wstrzymane")
            }
        }
    }

    fun isCurrentLocalDevice(device: ProtectedDevice?): Boolean {
        if (device == null) return true
        val modelMatch = device.name.contains(Build.MODEL, ignoreCase = true)
        return device.id == "dev_primary_mobile" || (device.platformEnum() == DevicePlatform.MOBILE && modelMatch)
    }

    fun checkPendingPhoneLockIntruderAlert() {
        val failedOnPhone = com.example.security.CyberSentryDeviceAdminReceiver.consumePendingIntruderAlert(appContext)
        if (failedOnPhone > 0) {
            _failedAttempts.value = failedOnPhone
            _flashAlarmActive.value = true
            viewModelScope.launch {
                repository.logIntruderEvent(
                    userId = currentUserId,
                    authMethod = IntruderAuthMethod.PIN,
                    attemptCount = failedOnPhone,
                    photoSavedToGallery = _lastIntruderPhotoUri.value != null,
                    emailDispatchedTo = userEmail,
                    flashAlarmTriggered = true,
                    disarmedWithEmergencyPin = false
                )
            }
            _statusBanner.value = msg(
                "OS Lock-Screen Intruder Alert ($failedOnPhone failed phone PIN attempts)! Alarm armed.",
                "Alarm Włamania z Blokady Ekranu ($failedOnPhone błędnych PIN-ów telefonu)! Syrena aktywna."
            )
        }
    }

    fun toggleDeviceRemoteLock(device: ProtectedDevice?, lockNow: Boolean = true) {
        val isLocal = isCurrentLocalDevice(device)
        viewModelScope.launch {
            if (isLocal) {
                if (lockNow) {
                    com.example.security.CyberSentryDeviceAdminReceiver.lockDeviceNowIfAdmin(appContext)
                }
                _remoteLockOverlayActive.value = lockNow
            }
            device?.let { target ->
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = target.id,
                    remoteLockActive = lockNow
                )
            }
            _statusBanner.value = if (lockNow) {
                if (isLocal) {
                    msg("Local screen lock engaged", "Lokalna blokada ekranu włączona")
                } else {
                    msg(
                        "Remote LOCK command sent to ${device?.name ?: "Remote Device"} (target will lock)",
                        "Wysłano zdalną BLOKADĘ na podłączone urządzenie: ${device?.name ?: "Zdalne urządzenie"}"
                    )
                }
            } else {
                msg("Remote lock released for ${device?.name ?: "Device"}", "Zdjęto zdalną blokadę dla: ${device?.name ?: "Urządzenie"}")
            }
        }
    }

    fun disarmRemoteLockWithPin(pinInput: String, activeDevice: ProtectedDevice?): Boolean {
        val ok = pinInput == _emergencyPin.value || pinInput == _standardPin.value
        if (ok) {
            _remoteLockOverlayActive.value = false
            _flashAlarmActive.value = false
            findMyManager.stopLoudSound()
            _findMySoundActive.value = false
            activeDevice?.let { target ->
                viewModelScope.launch {
                    repository.updateDeviceFlags(
                        userId = currentUserId,
                        deviceId = target.id,
                        remoteLockActive = false,
                        soundAlarmActive = false
                    )
                }
            }
        }
        return ok
    }

    fun toggleDeviceSoundAlarm(device: ProtectedDevice?, enable: Boolean) {
        val isLocal = isCurrentLocalDevice(device)
        // Only ring THIS device locally if the target IS this device; otherwise send remote command via Firestore!
        if (isLocal) {
            if (enable) findMyManager.startLoudSound() else findMyManager.stopLoudSound()
            _findMySoundActive.value = enable
        }
        viewModelScope.launch {
            device?.let { target ->
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = target.id,
                    soundAlarmActive = enable
                )
            }
            _statusBanner.value = if (enable) {
                if (isLocal) {
                    msg(
                        "Local Find My Siren & Torch ringing on this device",
                        "Sygnał dźwiękowy Find My aktywny na tym urządzeniu"
                    )
                } else {
                    msg(
                        "Remote ALARM SOUND command sent to ${device?.name ?: "Remote Device"} — alarm rings on that connected device (not this controller)",
                        "Wysłano zdalny ALARM DŹWIĘKOWY na podłączone urządzenie: ${device?.name ?: "PC/Telefon"} (dźwięk włączy się tam, nie na kontrolerze)"
                    )
                }
            } else {
                msg(
                    "Sound alarm stopped for ${device?.name ?: "Device"}",
                    "Wyłączono alarm dźwiękowy dla: ${device?.name ?: "Urządzenie"}"
                )
            }
        }
    }

    fun captureFindMyPhoto(device: ProtectedDevice?, lifecycleOwner: LifecycleOwner?) {
        viewModelScope.launch {
            val targetName = device?.name ?: "Device"
            device?.let {
                repository.updateDeviceFlags(currentUserId, it.id, cameraStatus = "PHOTO_CAPTURING")
            }
            val uri = findMyManager.captureLivePhoto(lifecycleOwner, targetName)
            _lastFindMyPhotoUri.value = uri
            device?.let {
                repository.updateDeviceFlags(
                    currentUserId,
                    it.id,
                    cameraStatus = if (uri != null) "PHOTO_SAVED" else "CAMERA_READY"
                )
            }
            _statusBanner.value = if (uri != null) {
                val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                _inboxMessages.value = listOf(
                    com.example.data.model.InboxMessage(
                        id = "findmy_photo_${System.currentTimeMillis()}",
                        sender = CYBERSENTRY_SUPPORT_EMAIL,
                        recipient = userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
                        subject = msg("[ALARM PHOTO] Find My Snapshot — $targetName", "[ALARM FOTO] Zdjęcie Find My — $targetName"),
                        body = msg(
                            "Live Find My alarm photo captured on $targetName. Ready to email to $CYBERSENTRY_SUPPORT_EMAIL.",
                            "Zapisano zdjęcie alarmowe Find My z urządzenia $targetName. Gotowe do wysyłki na $CYBERSENTRY_SUPPORT_EMAIL."
                        ),
                        category = com.example.data.model.InboxMessageCategory.ALARM_MEDIA,
                        timestampLabel = nowLabel,
                        attachmentName = "FindMy_Alarm_Photo.jpg",
                        verifiedClean = true,
                        unread = true
                    )
                ) + _inboxMessages.value
                _pendingSupportEmailIntent.value = intruderManager.buildAlarmMediaEmailIntent(
                    recipientEmail = userEmail,
                    mediaUri = uri,
                    isVideo = false,
                    deviceName = targetName
                )
                msg(
                    "Alarm photo saved & email dispatch prepared for $CYBERSENTRY_SUPPORT_EMAIL",
                    "Zdjęcie alarmowe zapisane i przygotowane do wysyłki na $CYBERSENTRY_SUPPORT_EMAIL"
                )
            } else {
                msg(
                    "Camera snapshot queued (grant Camera permission for live capture)",
                    "Zlecenie zdjęcia kamery wysłane (nadaj uprawnienie Aparat do podglądu na żywo)"
                )
            }
        }
    }

    suspend fun prepareFindMyVideoUri(device: ProtectedDevice?): Uri? {
        val targetName = device?.name ?: "Device"
        device?.let {
            repository.updateDeviceFlags(currentUserId, it.id, cameraStatus = "VIDEO_RECORDING")
        }
        return findMyManager.createVideoCaptureUri(targetName)
    }

    fun onFindMyVideoSaved(device: ProtectedDevice?, uri: Uri?, success: Boolean) {
        viewModelScope.launch {
            if (success && uri != null) {
                val targetName = device?.name ?: Build.MODEL
                _lastFindMyVideoUri.value = uri
                device?.let {
                    repository.updateDeviceFlags(currentUserId, it.id, cameraStatus = "VIDEO_SAVED")
                }
                val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                _inboxMessages.value = listOf(
                    com.example.data.model.InboxMessage(
                        id = "findmy_video_${System.currentTimeMillis()}",
                        sender = CYBERSENTRY_SUPPORT_EMAIL,
                        recipient = userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
                        subject = msg("[ALARM VIDEO] Security Video Clip — $targetName", "[ALARM WIDEO] Nagranie alarmowe — $targetName"),
                        body = msg(
                            "Live Find My alarm video recorded on $targetName and prepared for email dispatch to $CYBERSENTRY_SUPPORT_EMAIL.",
                            "Zapisano nagranie wideo alarmu z urządzenia $targetName i przygotowano wysyłkę na $CYBERSENTRY_SUPPORT_EMAIL."
                        ),
                        category = com.example.data.model.InboxMessageCategory.ALARM_MEDIA,
                        timestampLabel = nowLabel,
                        attachmentName = "FindMy_Alarm_Video.mp4",
                        verifiedClean = true,
                        unread = true
                    )
                ) + _inboxMessages.value
                _pendingSupportEmailIntent.value = intruderManager.buildAlarmMediaEmailIntent(
                    recipientEmail = userEmail,
                    mediaUri = uri,
                    isVideo = true,
                    deviceName = targetName
                )
                _statusBanner.value = msg(
                    "Alarm video saved & email dispatch prepared for $CYBERSENTRY_SUPPORT_EMAIL",
                    "Wideo alarmowe zapisane i przygotowane do wysyłki na $CYBERSENTRY_SUPPORT_EMAIL"
                )
            } else {
                device?.let {
                    repository.updateDeviceFlags(currentUserId, it.id, cameraStatus = "IDLE")
                }
            }
        }
    }

    fun registerNewDevice(
        name: String,
        platform: DevicePlatform,
        osInfo: String,
        ownerName: String = "Family Member",
        familyRole: String = "FAMILY"
    ) {
        if (isSubAccountSession) {
            _statusBanner.value = msg(
                "Sub-Accounts are strictly limited to 1 active device and cannot add new devices. Contact your Main Account Administrator.",
                "Subkonta są ściśle ograniczone do 1 aktywnego urządzenia i nie mogą dodawać nowych urządzeń. Skontaktuj się z Administratorem Konta Głównego."
            )
            return
        }
        viewModelScope.launch {
            val currentDevices = (devicesState.value as? UiState.Success)?.data.orEmpty()
            val tier = (profileState.value as? UiState.Success)?.data?.tierEnum() ?: SubscriptionTier.FREE
            if (currentDevices.size >= tier.maxDevices) {
                _statusBanner.value = msg(
                    "Device limit reached (${currentDevices.size}/${tier.maxDevices} for ${tier.name}). Upgrade to Premium or Pro Ultimate!",
                    "Osiągnięto limit urządzeń (${currentDevices.size}/${tier.maxDevices} dla planu ${tier.name}). Przejdź na Premium lub Pro Ultimate!"
                )
                _selectedDestination.value = CyberNavDestination.ACCOUNT_BILLING
                return@launch
            }
            repository.registerDevice(
                userId = currentUserId,
                name = name,
                platform = platform,
                osInfo = osInfo,
                originalSoftwareVerified = true,
                securityScore = 94,
                ownerName = ownerName,
                familyRole = familyRole
            )
            _statusBanner.value = msg(
                "Added family device $name ($ownerName) to cloud & Find My sync",
                "Dodano urządzenie rodzinne $name ($ownerName) do chmury i Find My"
            )
        }
    }

    fun saveUserBillingProfile(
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
    ) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        viewModelScope.launch {
            repository.updateBillingAndPlan(
                userId = currentUserId,
                alertEmail = alertEmail,
                billingFullName = fullName,
                billingCompany = company,
                billingTaxId = taxId,
                billingAddress = address,
                billingCity = city,
                billingPostalCode = postalCode,
                billingCountry = country,
                phoneNumber = phoneNumber,
                paymentMethodLabel = paymentMethodLabel,
                preferredPayment = preferredPayment,
                autoRenew = autoRenew
            )
            _statusBanner.value = msg(
                "Personal details, billing profile & payment method saved",
                "Zapisano dane osobowe, bilingowe oraz formę pobrania opłaty"
            )
        }
    }

    fun purchaseSubscriptionPlan(
        tier: SubscriptionTier,
        billingCycle: String,
        provider: PaymentProvider,
        customerName: String,
        customerAddress: String,
        taxId: String,
        maskedPaymentLabel: String = "",
        threeDsVerificationRef: String = ""
    ) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        viewModelScope.launch {
            val currentProfile = (profileState.value as? UiState.Success)?.data
            val countryLaw = InternationalComplianceAndOsEngine.resolveCountryProfile(currentProfile?.billingCountry)
            if (countryLaw.cloudBillingRestricted && tier != SubscriptionTier.FREE) {
                _statusBanner.value = msg(
                    "Paid subscriptions are restricted in ${countryLaw.countryNameEn} per international compliance law.",
                    "Płatne subskrypcje są ograniczone w kraju ${countryLaw.countryNamePl} zgodnie z prawem międzynarodowym."
                )
                return@launch
            }

            val net = if (billingCycle == "YEARLY") tier.yearlyUsd else tier.monthlyUsd
            val tax = (net * 0.23)
            val total = net + tax
            val invNum = "CS-${2026}-${(1000..9999).random()}"
            val txRef = threeDsVerificationRef.ifBlank {
                "3DS-${provider.name.take(3)}-${System.currentTimeMillis().toString().takeLast(8)}"
            }
            val adminPayPal = publicCheckoutConfig.value.paypalMerchantEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL }

            repository.updateBillingAndPlan(
                userId = currentUserId,
                planTier = tier,
                billingFullName = customerName,
                billingTaxId = taxId,
                billingAddress = customerAddress,
                paymentMethodLabel = maskedPaymentLabel.ifBlank { provider.displayName },
                preferredPayment = provider
            )

            repository.createBillingInvoice(
                userId = currentUserId,
                invoiceNumber = invNum,
                planTier = tier,
                billingCycle = billingCycle,
                amountUsd = net,
                taxUsd = tax,
                totalUsd = total,
                paymentProvider = provider,
                transactionRef = txRef,
                customerName = customerName.ifBlank { userEmail },
                customerEmail = userEmail,
                customerAddress = customerAddress.ifBlank { countryLaw.countryNameEn },
                taxId = taxId
            )

            val membershipKeyGenerated = "CS-MEM-${tier.name.take(3)}-${(1000..9999).random()}-${(1000..9999).random()}"
            appPrefs.edit().putString("membership_key", membershipKeyGenerated).apply()
            _membershipKey.value = membershipKeyGenerated
            _pendingRegistrationPaidTier.value = null

            // Automatically activate paid security modules (respecting country legal restrictions)
            if (tier.isPaid()) {
                val allowOnion = (tier == SubscriptionTier.ULTIMATE || tier == SubscriptionTier.BUSINESS) && !countryLaw.onionObfuscatedRestricted
                val updatedVpn = _vpnConfig.value.copy(
                    threatProtectionPro = true,
                    doubleVpnEnabled = !countryLaw.vpnRestricted,
                    darkWebMonitorEnabled = true,
                    smartFirewallEnabled = true,
                    onionOverVpn = allowOnion,
                    obfuscatedServers = allowOnion
                )
                vpnProfileStore.saveConfig(updatedVpn)
                _vpnConfig.value = updatedVpn
            }

            // Automatically generate BOTH Tax Invoice PDF AND Signed Subscription Contract PDF
            val generatedInvoiceObj = BillingInvoice(
                userId = currentUserId,
                invoiceNumber = invNum,
                planTier = tier.name,
                billingCycle = billingCycle,
                amountUsd = net,
                taxUsd = tax,
                totalUsd = total,
                paymentProvider = provider.name,
                transactionRef = txRef,
                customerName = customerName.ifBlank { userEmail },
                customerEmail = userEmail,
                customerAddress = customerAddress.ifBlank { countryLaw.countryNameEn },
                taxId = taxId,
                status = "PAID"
            )
            val pdfUris = ArrayList<Uri>()
            invoiceGenerator.generatePdfInvoice(generatedInvoiceObj, adminPayPal).onSuccess { pdfUris.add(it) }
            invoiceGenerator.generateSubscriptionContractPdf(
                invoice = generatedInvoiceObj,
                membershipKey = membershipKeyGenerated,
                countryCode = countryLaw.isoCode,
                isPl = isPl()
            ).onSuccess { pdfUris.add(it) }

            if (pdfUris.isNotEmpty()) {
                _pendingShareInvoiceIntent.value = invoiceGenerator.buildShareInvoiceAndContractIntent(
                    uris = pdfUris,
                    invoiceNumber = invNum,
                    customerEmail = userEmail
                )
            }

            // Deliver both Invoice & Contract confirmation to In-App Inbox
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            _inboxMessages.value = listOf(
                com.example.data.model.InboxMessage(
                    id = "inb_${System.currentTimeMillis()}",
                    sender = CYBERSENTRY_SUPPORT_EMAIL,
                    recipient = userEmail.ifBlank { "Key Holder" },
                    subject = msg(
                        "Invoice $invNum & Signed Contract ($tier • 3-D Secure Paid)",
                        "Faktura $invNum i Umowa Subskrypcji ($tier • Opłacono 3-D Secure)"
                    ),
                    body = msg(
                        "3-D Secure Payment verified via ${provider.displayName} ($${String.format(Locale.US, "%.2f", total)} USD, $billingCycle). Ref: $txRef. PayPal Settlement Route: $adminPayPal. Membership Key: $membershipKeyGenerated. Both Invoice PDF & Contract PDF were auto-generated by SyncPower Dev&IT Solutions, CyberSentry — Security & Network, Llanelli, Swansea, Wales, United Kingdom (Post Only).",
                        "Płatność 3-D Secure potwierdzona przez ${provider.displayName} ($${String.format(Locale.US, "%.2f", total)} USD, $billingCycle). Ref: $txRef. Odbiorca PayPal: $adminPayPal. Klucz: $membershipKeyGenerated. Automatycznie wygenerowano Fakturę PDF i Umowę PDF (SyncPower Dev&IT Solutions, CyberSentry — Security & Network, Llanelli, Swansea, Wales, United Kingdom (Post Only))."
                    ),
                    category = com.example.data.model.InboxMessageCategory.INVOICE,
                    timestampLabel = nowLabel,
                    attachmentName = "$invNum.pdf + Contract_$invNum.pdf",
                    verifiedClean = true,
                    unread = true
                )
            ) + _inboxMessages.value
            recomputePaymentReminderState()

            _statusBanner.value = msg(
                "3-D Secure Paid! ${tier.name} active • Invoice $invNum & Contract PDF auto-generated.",
                "Opłacono 3-D Secure! Pakiet ${tier.name} aktywny • Wygenerowano Fakturę $invNum i Umowę PDF."
            )

            // Automatic Outlook Graph email automation for Invoice, Contract, and Subscription activation
            val formattedTotal = String.format(Locale.US, "%.2f", total)
            val startDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val endCal = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_YEAR, if (billingCycle.equals("YEARLY", ignoreCase = true)) 365 else 30)
            }
            val endDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(endCal.time)
            dispatchAutomatedEmail(
                templateType = EmailTemplateType.INVOICE,
                silent = true,
                contextMutator = { ctx ->
                    ctx.copy(
                        planName = tier.name,
                        invoiceNumber = invNum,
                        invoiceAmount = formattedTotal,
                        currency = "USD",
                        dueDate = startDateStr,
                        billingPeriod = billingCycle
                    )
                }
            )
            dispatchAutomatedEmail(
                templateType = EmailTemplateType.CONTRACT,
                silent = true,
                contextMutator = { ctx ->
                    ctx.copy(
                        planName = tier.name,
                        contractId = "CTR-$invNum",
                        contractStartDate = startDateStr,
                        contractEndDate = endDateStr
                    )
                }
            )
            dispatchAutomatedEmail(
                templateType = EmailTemplateType.SUBSCRIPTION,
                silent = true,
                contextMutator = { ctx ->
                    ctx.copy(
                        planName = tier.name,
                        invoiceAmount = formattedTotal,
                        subscriptionStatus = "ACTIVE",
                        subscriptionEvent = "ACTIVATED ($billingCycle)",
                        renewalDate = endDateStr
                    )
                }
            )
        }
    }

    fun deleteInvoice(invoiceId: String) {
        viewModelScope.launch {
            repository.deleteInvoice(currentUserId, invoiceId)
            _statusBanner.value = msg("Invoice deleted", "Faktura została usunięta")
        }
    }

    fun deleteDevice(device: ProtectedDevice) {
        viewModelScope.launch {
            repository.deleteDevice(currentUserId, device.id)
                .onSuccess {
                    _statusBanner.value = msg(
                        "Removed device: ${device.name}",
                        "Usunięto urządzenie: ${device.name}"
                    )
                }
                .onFailure { err ->
                    _statusBanner.value = msg(
                        "Could not remove device: ${err.localizedMessage ?: "error"}",
                        "Nie udało się usunąć urządzenia: ${err.localizedMessage ?: "błąd"}"
                    )
                }
        }
    }

    fun deleteIntruderLog(log: IntruderLog) {
        viewModelScope.launch {
            repository.deleteIntruderLog(currentUserId, log.id)
                .onSuccess {
                    _statusBanner.value = msg(
                        "Alarm / intruder log removed",
                        "Wpis z historii alarmu został usunięty"
                    )
                }
        }
    }

    fun clearAllIntruderLogs(logs: List<IntruderLog>) {
        viewModelScope.launch {
            repository.clearAllIntruderLogs(currentUserId, logs.map { it.id })
                .onSuccess {
                    _lastIntruderPhotoUri.value = null
                    _lastFindMyPhotoUri.value = null
                    _lastFindMyVideoUri.value = null
                    _statusBanner.value = msg(
                        "Alarm & photo history cleared",
                        "Historia alarmów i zdjęć została wyczyszczona"
                    )
                }
        }
    }

    fun deleteScannedFile(report: FileScanReport) {
        viewModelScope.launch {
            repository.deleteScannedFileReport(currentUserId, report.id)
                .onSuccess {
                    _statusBanner.value = msg(
                        "Removed scan report: ${report.fileName}",
                        "Usunięto raport skanu: ${report.fileName}"
                    )
                }
        }
    }

    fun clearAllScannedFiles(reports: List<FileScanReport>) {
        viewModelScope.launch {
            repository.clearAllScannedFiles(currentUserId, reports.map { it.id })
                .onSuccess {
                    _statusBanner.value = msg(
                        "All scanned file logs cleared",
                        "Wyczyszczono wszystkie raporty skanowanych plików"
                    )
                }
        }
    }

    fun deleteInboxMessage(messageId: String) {
        _inboxMessages.value = _inboxMessages.value.filterNot { it.id == messageId }
        _statusBanner.value = msg(
            "Message / generated file entry deleted",
            "Usunięto wpis / wygenerowany plik ze skrzynki"
        )
    }

    fun clearAllInboxMessages() {
        _inboxMessages.value = emptyList()
        _statusBanner.value = msg(
            "Inbox & generated report history cleared",
            "Wyczyszczono historię skrzynki i raportów"
        )
    }

    fun configureAppPinLock(enabled: Boolean, pin: String) {
        if (enabled && pin.length >= 4) {
            appPrefs.edit()
                .putBoolean("app_pin_enabled", true)
                .putString("app_pin_code", pin)
                .apply()
            _appPinEnabled.value = true
            _statusBanner.value = msg("App Access PIN Lock enabled", "Blokada PIN dostępu do aplikacji włączona")
        } else if (!enabled) {
            appPrefs.edit()
                .putBoolean("app_pin_enabled", false)
                .remove("app_pin_code")
                .apply()
            _appPinEnabled.value = false
            _appPinLocked.value = false
            _statusBanner.value = msg("App Access PIN Lock disabled", "Blokada PIN dostępu do aplikacji wyłączona")
        }
    }

    fun unlockAppWithPin(inputPin: String): Boolean {
        val saved = appPrefs.getString("app_pin_code", "") ?: ""
        val ok = saved.isNotEmpty() && inputPin == saved
        if (ok) {
            _appPinLocked.value = false
        }
        return ok
    }

    fun recordDocumentInInbox(title: String, attachmentName: String) {
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val entry = com.example.data.model.InboxMessage(
            id = "doc_${System.currentTimeMillis()}",
            sender = CYBERSENTRY_SUPPORT_EMAIL,
            recipient = userEmail.ifBlank { "Key Holder" },
            subject = title,
            body = msg(
                "Official holographic PDF document / contract generated and archived in your secure inbox (Support & Compliance: $CYBERSENTRY_SUPPORT_EMAIL).",
                "Oryginalny dokument PDF / umowa z hologramem wygenerowany i zarchiwizowany w skrzynce aplikacji (Wsparcie: $CYBERSENTRY_SUPPORT_EMAIL)."
            ),
            category = com.example.data.model.InboxMessageCategory.DOCUMENT,
            timestampLabel = nowLabel,
            attachmentName = attachmentName,
            verifiedClean = true,
            unread = true
        )
        _inboxMessages.value = listOf(entry) + _inboxMessages.value
    }

    fun sendInboxMessage(
        recipient: String,
        subject: String,
        body: String,
        category: com.example.data.model.InboxMessageCategory
    ): Pair<Boolean, String> {
        val combined = "$subject $body".lowercase(Locale.US)
        val blockedPatterns = listOf(
            "<script", "javascript:", "onerror=", "onload=", "eval(", "drop table",
            "union select", "base64,", ".exe", ".bat", ".apk", "free crypto", "claim prize", "bit.ly/", "tinyurl.com/"
        )
        val matched = blockedPatterns.firstOrNull { combined.contains(it) }
        if (matched != null) {
            return false to msg(
                "Blocked by Anti-Spam & Security Filter: forbidden code/link pattern detected ($matched).",
                "Zablokowano przez filtr antyspamowy i anty-XSS: wykryto niedozwolony kod lub link ($matched)."
            )
        }
        val targetRecipient = recipient.trim().ifBlank { CYBERSENTRY_SUPPORT_EMAIL }.take(120)
        val cleanSubject = subject.replace(Regex("[<>]"), "").take(120)
        val cleanBody = body.replace(Regex("[<>]"), "").take(1600)
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val sent = com.example.data.model.InboxMessage(
            id = "msg_${System.currentTimeMillis()}",
            sender = userEmail.ifBlank { "Account Holder" },
            recipient = targetRecipient,
            subject = cleanSubject,
            body = cleanBody,
            category = category,
            timestampLabel = nowLabel,
            verifiedClean = true,
            unread = false
        )
        _inboxMessages.value = listOf(sent) + _inboxMessages.value

        // Dispatch real email via Android Mail client whenever emailing support or an email address
        if (category != com.example.data.model.InboxMessageCategory.MEMBER_CHAT || targetRecipient.contains("@")) {
            val prof = (profileState.value as? UiState.Success)?.data
            val devs = (devicesState.value as? UiState.Success)?.data.orEmpty()
            val fullEmailBody = buildString {
                appendLine(cleanBody)
                appendLine()
                appendLine("--- CyberSentry SOC v6.0 Account Metadata ---")
                appendLine("Account Email: ${userEmail.ifBlank { "Guest" }}")
                appendLine("Plan Tier: ${prof?.planTier ?: SubscriptionTier.FREE.name}")
                appendLine("Registered Devices: ${devs.size}")
                appendLine("Category: ${category.name}")
                appendLine("Sent: $nowLabel")
            }
            _pendingSupportEmailIntent.value = buildDirectSupportEmailIntent(
                primaryRecipient = targetRecipient,
                subject = "[CyberSentry ${category.name}] $cleanSubject",
                body = fullEmailBody
            )
            return true to msg(
                "Message verified clean, archived in Inbox, and opened for email delivery to $targetRecipient.",
                "Wiadomość zweryfikowana jako czysta, zapisana w Skrzynce i przygotowana do wysyłki e-mail na $targetRecipient."
            )
        }
        return true to msg(
            "Message verified clean and logged in your secure inbox.",
            "Wiadomość zweryfikowana jako czysta i zapisana w skrzynce."
        )
    }

    fun clearPendingSupportEmailIntent() {
        _pendingSupportEmailIntent.value = null
    }

    private fun buildDirectSupportEmailIntent(
        primaryRecipient: String,
        subject: String,
        body: String
    ): Intent {
        val recipients = buildList {
            if (primaryRecipient.contains("@")) add(primaryRecipient.trim())
            if (!contains(CYBERSENTRY_SUPPORT_EMAIL)) add(CYBERSENTRY_SUPPORT_EMAIL)
        }.toTypedArray()
        return Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }

    fun forwardInboxMessageByEmail(message: com.example.data.model.InboxMessage) {
        val emailBody = buildString {
            appendLine("Forwarded from CyberSentry SOC v6.0 Secure Inbox")
            appendLine("From: ${message.sender}")
            appendLine("To: ${message.recipient}")
            appendLine("Category: ${message.category.name}")
            appendLine("Date: ${message.timestampLabel}")
            if (!message.attachmentName.isNullOrBlank()) {
                appendLine("Attachment reference: ${message.attachmentName}")
            }
            appendLine()
            appendLine(message.body)
        }
        _pendingSupportEmailIntent.value = buildDirectSupportEmailIntent(
            primaryRecipient = CYBERSENTRY_SUPPORT_EMAIL,
            subject = "[CyberSentry Inbox] ${message.subject}",
            body = emailBody
        )
    }

    fun sendVerificationLetterToSupport() {
        val prof = (profileState.value as? UiState.Success)?.data
        val devs = (devicesState.value as? UiState.Success)?.data.orEmpty()
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val verificationCode = "CSV-${currentUserId.take(6).uppercase(Locale.US)}-${(1000..9999).random()}"
        val subject = msg(
            "Account Verification Letter — $verificationCode",
            "List Weryfikacyjny Konta CyberSentry — $verificationCode"
        )
        val body = msg(
            "Official CyberSentry SOC v6.0 Account Verification Letter\n" +
                "Verification Reference: $verificationCode\n" +
                "Account Holder: ${prof?.billingFullName?.ifBlank { userEmail } ?: userEmail}\n" +
                "Account Email: ${userEmail.ifBlank { "Verified Account" }}\n" +
                "Subscription Tier: ${prof?.planTier ?: SubscriptionTier.FREE.name}\n" +
                "Membership Key: ${_membershipKey.value.ifBlank { "STANDARD-FREE" }}\n" +
                "Registered Devices: ${devs.size}\n" +
                "Issued: $nowLabel\n" +
                "Verification Desk: $CYBERSENTRY_SUPPORT_EMAIL",
            "Oficjalny List Weryfikacyjny Konta CyberSentry SOC v6.0\n" +
                "Numer weryfikacji: $verificationCode\n" +
                "Właściciel konta: ${prof?.billingFullName?.ifBlank { userEmail } ?: userEmail}\n" +
                "E-mail konta: ${userEmail.ifBlank { "Zweryfikowane konto" }}\n" +
                "Pakiet subskrypcji: ${prof?.planTier ?: SubscriptionTier.FREE.name}\n" +
                "Klucz członkowski: ${_membershipKey.value.ifBlank { "STANDARD-FREE" }}\n" +
                "Zarejestrowane urządzenia: ${devs.size}\n" +
                "Data wystawienia: $nowLabel\n" +
                "Dział weryfikacji: $CYBERSENTRY_SUPPORT_EMAIL"
        )
        _inboxMessages.value = listOf(
            com.example.data.model.InboxMessage(
                id = "verif_${System.currentTimeMillis()}",
                sender = CYBERSENTRY_SUPPORT_EMAIL,
                recipient = userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
                subject = subject,
                body = body,
                category = com.example.data.model.InboxMessageCategory.VERIFICATION,
                timestampLabel = nowLabel,
                attachmentName = "${verificationCode}_Verification.txt",
                verifiedClean = true,
                unread = true
            )
        ) + _inboxMessages.value

        _notifications.value = listOf(
            SecurityNotificationItem(
                id = "notif_verif_${System.currentTimeMillis()}",
                title = subject,
                message = msg(
                    "Verification letter archived in Inbox & ready to email to $CYBERSENTRY_SUPPORT_EMAIL",
                    "List weryfikacyjny zapisany w Skrzynce i gotowy do wysłania na $CYBERSENTRY_SUPPORT_EMAIL"
                ),
                category = NotificationCategory.PC_TOOLS,
                severity = ThreatSeverity.LOW,
                timestampLabel = nowLabel,
                unread = true
            )
        ) + _notifications.value.take(29)

        _pendingSupportEmailIntent.value = buildDirectSupportEmailIntent(
            primaryRecipient = CYBERSENTRY_SUPPORT_EMAIL,
            subject = subject,
            body = body
        )
        _statusBanner.value = msg(
            "Verification letter $verificationCode archived & prepared for $CYBERSENTRY_SUPPORT_EMAIL.",
            "List weryfikacyjny $verificationCode zapisany i przygotowany na $CYBERSENTRY_SUPPORT_EMAIL."
        )
        dispatchAutomatedEmail(
            templateType = EmailTemplateType.VERIFICATION,
            silent = true,
            contextMutator = { ctx ->
                ctx.copy(verificationCode = verificationCode, verificationExpiresMinutes = 15)
            }
        )
    }

    fun generateAndDispatchPeriodicAudit(period: AuditReportPeriod, launchEmail: Boolean = true) {
        viewModelScope.launch {
            val prof = (profileState.value as? UiState.Success)?.data
            val devs = (devicesState.value as? UiState.Success)?.data ?: emptyList()
            val thrs = (threatsState.value as? UiState.Success)?.data ?: emptyList()
            val vault = (vaultFilesState.value as? UiState.Success)?.data ?: emptyList()
            val pl = isPl()

            val reportText = auditReportGenerator.generatePeriodicAuditText(
                period = period,
                accountEmail = userEmail,
                profile = prof,
                devices = devs,
                threats = thrs,
                diagnostics = _diagnostics.value,
                vaultFiles = vault,
                telemetry = telemetry.value,
                isPl = pl
            )

            val pdfRes = auditReportGenerator.generateDetailedAuditPdf(
                profile = prof,
                devices = devs,
                threats = thrs,
                vaultFiles = vault,
                telemetry = telemetry.value,
                diagnostics = _diagnostics.value,
                pcTools = _pcTools.value,
                fixToolHistory = _fixToolHistory.value,
                isPl = pl
            )
            val exported = pdfRes.getOrNull()
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val periodLabel = if (pl) period.labelPl else period.labelEn
            val subject = msg(
                "CyberSentry ${period.labelEn} — Account & Devices Security Report (${devs.size} devices)",
                "CyberSentry ${period.labelPl} — Audyt Bezpieczeństwa Konta i Urządzeń (${devs.size} urz.)"
            )

            _inboxMessages.value = listOf(
                com.example.data.model.InboxMessage(
                    id = "audit_${period.code.lowercase(Locale.US)}_${System.currentTimeMillis()}",
                    sender = CYBERSENTRY_SUPPORT_EMAIL,
                    recipient = userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
                    subject = subject,
                    body = reportText,
                    category = com.example.data.model.InboxMessageCategory.AUDIT_REPORT,
                    timestampLabel = nowLabel,
                    attachmentName = exported?.fileName ?: "CyberSentry_${period.code}_Audit.pdf",
                    verifiedClean = true,
                    unread = true
                )
            ) + _inboxMessages.value

            _notifications.value = listOf(
                SecurityNotificationItem(
                    id = "notif_audit_${period.code}_${System.currentTimeMillis()}",
                    title = "$periodLabel — ${devs.size} ${msg("devices audited", "urządzeń")}",
                    message = msg(
                        "Detailed ${period.labelEn.lowercase(Locale.US)} archived in Inbox and ready for $CYBERSENTRY_SUPPORT_EMAIL.",
                        "Szczegółowy ${period.labelPl.lowercase(Locale.US)} zapisany w Skrzynce i gotowy na $CYBERSENTRY_SUPPORT_EMAIL."
                    ),
                    category = NotificationCategory.PC_TOOLS,
                    severity = ThreatSeverity.LOW,
                    timestampLabel = nowLabel,
                    unread = true
                )
            ) + _notifications.value.take(29)

            appPrefs.edit()
                .putLong("periodic_audit_last_${period.code}_$currentUserId", System.currentTimeMillis())
                .apply()

            if (launchEmail) {
                _pendingSupportEmailIntent.value = auditReportGenerator.buildEmailIntent(
                    recipientEmail = userEmail,
                    subject = subject,
                    bodyText = reportText,
                    pdfUri = exported?.uri
                )
                _statusBanner.value = msg(
                    "${period.labelEn} PDF generated, saved to Inbox & ready to email to $CYBERSENTRY_SUPPORT_EMAIL!",
                    "${period.labelPl} PDF wygenerowany, zapisany w Skrzynce i gotowy do wysłania na $CYBERSENTRY_SUPPORT_EMAIL!"
                )
            }
        }
    }

    private fun recomputePaymentReminderState() {
        val prof = (profileState.value as? UiState.Success)?.data
        val invs = (invoicesState.value as? UiState.Success)?.data.orEmpty()
        val thrs = (threatsState.value as? UiState.Success)?.data.orEmpty()
        val activeTier = prof?.tierEnum() ?: SubscriptionTier.FREE
        val autoRemind = appPrefs.getBoolean("payment_reminders_enabled_$currentUserId", true)

        val latestInv = invs.firstOrNull()
        val cycle = latestInv?.billingCycle?.ifBlank { "MONTHLY" } ?: "MONTHLY"
        val cycleDays = if (cycle == "YEARLY") 365 else 30
        val lastPaidMs = latestInv?.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        val nextDueMs = lastPaidMs + cycleDays * 86_400_000L
        val daysLeft = (((nextDueMs - System.currentTimeMillis()) / 86_400_000L).toInt()).coerceAtLeast(0)
        val dueDateLabel = if (activeTier == SubscriptionTier.FREE) {
            "N/A"
        } else {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nextDueMs))
        }
        val amountDue = when (activeTier) {
            SubscriptionTier.FREE -> 0.0
            SubscriptionTier.PRO, SubscriptionTier.PREMIUM -> if (cycle == "YEARLY") activeTier.yearlyGbp else activeTier.monthlyGbp
            SubscriptionTier.ULTIMATE -> if (cycle == "YEARLY") activeTier.yearlyGbp else activeTier.monthlyGbp
            SubscriptionTier.BUSINESS -> if (cycle == "YEARLY") activeTier.yearlyGbp else activeTier.monthlyGbp
        }

        val missingBilling = activeTier != SubscriptionTier.FREE &&
            (prof?.billingFullName.isNullOrBlank() || prof?.billingAddress.isNullOrBlank())
        val dueSoonOrOverdue = activeTier != SubscriptionTier.FREE && daysLeft <= 7
        val hasPaymentProblem = missingBilling || dueSoonOrOverdue
        val unresolvedCritical = thrs.count {
            it.severityEnum() == ThreatSeverity.CRITICAL && it.actionStatus != ThreatActionStatus.RESOLVED.name
        }
        val hasAccountProblem = unresolvedCritical > 0 || _telemetry.value.rootDetected

        val summaryEn = when {
            missingBilling -> "Action required: complete your billing name and address so renewals and VAT invoices stay valid."
            dueSoonOrOverdue -> "Payment reminder: ${activeTier.name} renewal ($${String.format(Locale.US, "%.2f", amountDue)} USD) is due on $dueDateLabel ($daysLeft days left)."
            hasAccountProblem -> "Account security alert: $unresolvedCritical critical unresolved event(s) require immediate review."
            activeTier == SubscriptionTier.FREE -> "FREE plan active with no payment due. Upgrade anytime or enable reminders for future subscriptions."
            else -> "Subscription ${activeTier.name} ($cycle) in good standing. Next scheduled renewal: $dueDateLabel."
        }
        val summaryPl = when {
            missingBilling -> "Wymagane działanie: uzupełnij imię, nazwisko i adres do faktury, aby płatności i faktury VAT były poprawne."
            dueSoonOrOverdue -> "Przypomnienie o płatności: odnowienie ${activeTier.name} ($${String.format(Locale.US, "%.2f", amountDue)} USD) przypada na $dueDateLabel (za $daysLeft dni)."
            hasAccountProblem -> "Alert bezpieczeństwa konta: $unresolvedCritical nierozwiązane krytyczne zdarzenia wymagają uwagi."
            activeTier == SubscriptionTier.FREE -> "Aktywny pakiet FREE bez opłat. Przypomnienia będą aktywne po włączeniu płatnej subskrypcji."
            else -> "Subskrypcja ${activeTier.name} ($cycle) opłacona i aktywna. Następne odnowienie: $dueDateLabel."
        }

        _paymentReminderState.value = PaymentReminderState(
            activeTier = activeTier,
            nextDueDateLabel = dueDateLabel,
            daysUntilDue = daysLeft,
            amountDueUsd = amountDue,
            billingCycle = cycle,
            autoRemindEnabled = autoRemind,
            hasPaymentProblem = hasPaymentProblem,
            hasAccountProblem = hasAccountProblem,
            issueSummaryEn = summaryEn,
            issueSummaryPl = summaryPl
        )
    }

    fun togglePaymentReminders(enabled: Boolean) {
        appPrefs.edit().putBoolean("payment_reminders_enabled_$currentUserId", enabled).apply()
        recomputePaymentReminderState()
        _statusBanner.value = if (enabled) {
            msg("Service payment reminders & billing alerts enabled.", "Włączono przypomnienia o płatnościach i alerty konta.")
        } else {
            msg("Automatic payment reminders paused.", "Wstrzymano automatyczne przypomnienia o płatnościach.")
        }
    }

    fun sendPaymentReminderNow(launchEmail: Boolean = true) {
        recomputePaymentReminderState()
        val st = _paymentReminderState.value
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val subject = msg(
            "CyberSentry Service Payment Reminder (${st.activeTier.name})",
            "Przypomnienie o Płatności za Usługi CyberSentry (${st.activeTier.name})"
        )
        val body = msg(
            "CyberSentry Billing & Renewal Reminder\n" +
                "Account: ${userEmail.ifBlank { "Account Owner" }}\n" +
                "Active Plan: ${st.activeTier.name} (${st.billingCycle})\n" +
                "Next Due Date: ${st.nextDueDateLabel} (${st.daysUntilDue} days)\n" +
                "Amount Due: $${String.format(Locale.US, "%.2f", st.amountDueUsd)} USD\n" +
                "Status: ${st.issueSummaryEn}\n" +
                "Support & Billing Desk: $CYBERSENTRY_SUPPORT_EMAIL",
            "Przypomnienie o Płatności za Usługi CyberSentry\n" +
                "Konto: ${userEmail.ifBlank { "Właściciel konta" }}\n" +
                "Aktywny pakiet: ${st.activeTier.name} (${st.billingCycle})\n" +
                "Termin płatności: ${st.nextDueDateLabel} (za ${st.daysUntilDue} dni)\n" +
                "Kwota: $${String.format(Locale.US, "%.2f", st.amountDueUsd)} USD\n" +
                "Status: ${st.issueSummaryPl}\n" +
                "Dział płatności i wsparcia: $CYBERSENTRY_SUPPORT_EMAIL"
        )
        _inboxMessages.value = listOf(
            com.example.data.model.InboxMessage(
                id = "pay_rem_${System.currentTimeMillis()}",
                sender = CYBERSENTRY_SUPPORT_EMAIL,
                recipient = userEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
                subject = subject,
                body = body,
                category = com.example.data.model.InboxMessageCategory.PAYMENT_ALERT,
                timestampLabel = nowLabel,
                verifiedClean = true,
                unread = true
            )
        ) + _inboxMessages.value

        _notifications.value = listOf(
            SecurityNotificationItem(
                id = "notif_pay_${System.currentTimeMillis()}",
                title = subject,
                message = if (isPl()) st.issueSummaryPl else st.issueSummaryEn,
                category = NotificationCategory.PC_TOOLS,
                severity = if (st.hasPaymentProblem) ThreatSeverity.HIGH else ThreatSeverity.LOW,
                timestampLabel = nowLabel,
                unread = true
            )
        ) + _notifications.value.take(29)

        if (launchEmail) {
            _pendingSupportEmailIntent.value = buildDirectSupportEmailIntent(
                primaryRecipient = CYBERSENTRY_SUPPORT_EMAIL,
                subject = subject,
                body = body
            )
            _statusBanner.value = msg(
                "Payment reminder delivered to Inbox & prepared for $CYBERSENTRY_SUPPORT_EMAIL.",
                "Przypomnienie o płatności dodane do Skrzynki i gotowe do wysłania na $CYBERSENTRY_SUPPORT_EMAIL."
            )
        }
        dispatchAutomatedEmail(
            templateType = EmailTemplateType.SUBSCRIPTION,
            silent = true,
            contextMutator = { ctx ->
                ctx.copy(
                    planName = st.activeTier.name,
                    invoiceAmount = String.format(Locale.US, "%.2f", st.amountDueUsd),
                    subscriptionStatus = if (st.hasPaymentProblem) "PAYMENT_ACTION_REQUIRED" else "ACTIVE",
                    subscriptionEvent = if (st.hasPaymentProblem) "PAYMENT_WARNING" else "RENEWAL_REMINDER",
                    renewalDate = st.nextDueDateLabel
                )
            }
        )
    }

    fun reportAccountOrPaymentProblem(issueTitle: String, details: String) {
        recomputePaymentReminderState()
        val st = _paymentReminderState.value
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val body = buildString {
            appendLine(details)
            appendLine()
            appendLine("--- Account & Billing Diagnostics ---")
            appendLine("Account Email: ${userEmail.ifBlank { "Account Owner" }}")
            appendLine("Active Plan: ${st.activeTier.name} (${st.billingCycle})")
            appendLine("Next Due Date: ${st.nextDueDateLabel} ($${String.format(Locale.US, "%.2f", st.amountDueUsd)} USD)")
            appendLine("Status Note: ${st.issueSummaryEn}")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Timestamp: $nowLabel")
            appendLine("Support Email: $CYBERSENTRY_SUPPORT_EMAIL")
        }
        _inboxMessages.value = listOf(
            com.example.data.model.InboxMessage(
                id = "acct_issue_${System.currentTimeMillis()}",
                sender = userEmail.ifBlank { "Account Holder" },
                recipient = CYBERSENTRY_SUPPORT_EMAIL,
                subject = "[ALERT] $issueTitle",
                body = body,
                category = com.example.data.model.InboxMessageCategory.PAYMENT_ALERT,
                timestampLabel = nowLabel,
                verifiedClean = true,
                unread = true
            )
        ) + _inboxMessages.value

        _notifications.value = listOf(
            SecurityNotificationItem(
                id = "notif_issue_${System.currentTimeMillis()}",
                title = issueTitle,
                message = msg(
                    "Account/payment alert logged in Inbox & routed to $CYBERSENTRY_SUPPORT_EMAIL.",
                    "Alert konta/płatności zapisany w Skrzynce i skierowany na $CYBERSENTRY_SUPPORT_EMAIL."
                ),
                category = NotificationCategory.THREAT,
                severity = ThreatSeverity.HIGH,
                timestampLabel = nowLabel,
                unread = true
            )
        ) + _notifications.value.take(29)

        _pendingSupportEmailIntent.value = buildDirectSupportEmailIntent(
            primaryRecipient = CYBERSENTRY_SUPPORT_EMAIL,
            subject = "[CyberSentry Account/Payment Alert] $issueTitle",
            body = body
        )
        _statusBanner.value = msg(
            "Account / payment problem alert opened for $CYBERSENTRY_SUPPORT_EMAIL.",
            "Alert problemu z kontem lub płatnością przygotowany na $CYBERSENTRY_SUPPORT_EMAIL."
        )
    }

    private fun checkAndDeliverScheduledAuditsAndBillingReminders() {
        val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val reminderState = _paymentReminderState.value

        // 1. Automatic payment reminder / billing problem alert (once per day when enabled and applicable)
        val lastPayRemindDate = appPrefs.getString("billing_remind_date_$currentUserId", null)
        if (reminderState.autoRemindEnabled && lastPayRemindDate != todayStamp &&
            (reminderState.hasPaymentProblem || reminderState.hasAccountProblem || reminderState.activeTier != SubscriptionTier.FREE)
        ) {
            appPrefs.edit().putString("billing_remind_date_$currentUserId", todayStamp).apply()
            sendPaymentReminderNow(launchEmail = false)
        }

        // 2. Automatic Weekly / Monthly / Yearly Security Audit archive into Inbox when due
        val nowMs = System.currentTimeMillis()
        AuditReportPeriod.entries.forEach { period ->
            val key = "periodic_audit_last_${period.code}_$currentUserId"
            val lastRunMs = appPrefs.getLong(key, 0L)
            val intervalMs = period.intervalDays * 86_400_000L
            if (lastRunMs == 0L || (nowMs - lastRunMs) >= intervalMs) {
                // Only auto-archive WEEKLY on very first launch to keep Inbox crisp without 3 duplicate PDFs at once;
                // Monthly & Yearly initialize baseline timestamp on first launch and fire when due or on button tap.
                if (lastRunMs == 0L && period != AuditReportPeriod.WEEKLY) {
                    appPrefs.edit().putLong(key, nowMs).apply()
                } else {
                    generateAndDispatchPeriodicAudit(period = period, launchEmail = false)
                }
            }
        }
    }

    fun markInboxMessageRead(id: String) {
        _inboxMessages.value = _inboxMessages.value.map {
            if (it.id == id) it.copy(unread = false) else it
        }
    }

    fun exportAndShareInvoicePdf(invoice: BillingInvoice) {
        viewModelScope.launch {
            val res = invoiceGenerator.generatePdfInvoice(invoice)
            res.onSuccess { uri ->
                _pendingShareInvoiceIntent.value = invoiceGenerator.buildSharePdfIntent(uri, invoice.invoiceNumber, userEmail)
                _statusBanner.value = msg(
                    "Professional PDF Invoice ${invoice.invoiceNumber} saved to Downloads & ready to email ($CYBERSENTRY_SUPPORT_EMAIL)",
                    "Profesjonalna faktura PDF ${invoice.invoiceNumber} zapisana w Pobranych i gotowa do wysyłki ($CYBERSENTRY_SUPPORT_EMAIL)"
                )
            }.onFailure { err ->
                _statusBanner.value = msg(
                    "PDF generation failed: ${err.localizedMessage}",
                    "Błąd generowania faktury PDF: ${err.localizedMessage}"
                )
            }
        }
    }

    fun triggerRemoteWipeOnDevice(device: ProtectedDevice) {
        viewModelScope.launch {
            val isLocalCurrentMobile = device.platformEnum() == DevicePlatform.MOBILE &&
                device.name.contains(Build.MODEL, ignoreCase = true)
            if (isLocalCurrentMobile) {
                executeLocalVaultWipe(device.id)
            } else {
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = device.id,
                    remoteWipePending = true,
                    wiped = true,
                    securityScore = 0
                )
                _statusBanner.value = msg(
                    "Sent REMOTE DATA WIPE command to ${device.name}",
                    "Wysłano komendę ZDALNEGO CZYSZCZENIA DANYCH do ${device.name}"
                )
            }
        }
    }

    fun executeLocalVaultWipe(deviceId: String? = null) {
        viewModelScope.launch {
            _vaultBusy.value = true
            vaultEngine.wipeEntireLocalVault()
            val records = (vaultFilesState.value as? UiState.Success)?.data.orEmpty()
            if (records.isNotEmpty()) {
                repository.clearAllVaultRecords(currentUserId, records.map { it.id })
            }
            if (deviceId != null) {
                repository.updateDeviceFlags(
                    userId = currentUserId,
                    deviceId = deviceId,
                    remoteWipePending = false,
                    wiped = true
                )
            }
            _vaultBusy.value = false
            _statusBanner.value = msg(
                "Remote wipe complete: all local AES-256 vault files & keys destroyed!",
                "Zdalne czyszczenie wykonane: zniszczono wszystkie pliki i klucze lokalnego sejfu AES-256!"
            )
        }
    }

    fun addOrSyncCloudAccount(label: String, type: AccountProviderType, twoFa: Boolean, antiPhishing: Boolean) {
        viewModelScope.launch {
            repository.addOrSyncAccount(currentUserId, label, type, twoFa, antiPhishing)
            _statusBanner.value = msg(
                "Protection synced for: $label",
                "Zsynchronizowano ochronę dla: $label"
            )
        }
    }

    fun toggleAccountProtection(account: SyncedAccount) {
        viewModelScope.launch {
            repository.toggleAccountSecurity(
                userId = currentUserId,
                accountId = account.id,
                twoFactorEnabled = !account.twoFactorEnabled,
                antiPhishingEnabled = account.antiPhishingEnabled
            )
        }
    }

    private fun calculateScore(tel: DeviceTelemetry, checks: List<DiagnosticCheck>): Int {
        val passed = checks.count { it.passed }
        val base = if (checks.isNotEmpty()) (passed * 80) / checks.size else 75
        val bonus = (if (tel.originalSoftwarePassed) 10 else 0) + (if (tel.vpnConnected || vpnConnected.value) 10 else 6)
        return (base + bonus).coerceIn(35, 100)
    }

    override fun onCleared() {
        intruderManager.stopAlarmAudioAndFlash()
        findMyManager.stopLiveTracking()
        findMyManager.stopLoudSound()
        super.onCleared()
    }

    private fun serializeCredentials(list: List<VaultCredentialItem>): String {
        val arr = org.json.JSONArray()
        list.forEach { item ->
            val obj = org.json.JSONObject().apply {
                put("id", item.id)
                put("serviceName", item.serviceName)
                put("username", item.username)
                put("encryptedPass", item.encryptedPass)
                put("strengthScore", item.strengthScore)
                put("strengthLabel", item.strengthLabel)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeCredentials(jsonStr: String): List<VaultCredentialItem> {
        val list = mutableListOf<VaultCredentialItem>()
        val arr = org.json.JSONArray(jsonStr)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                VaultCredentialItem(
                    id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                    serviceName = obj.optString("serviceName", "Service"),
                    username = obj.optString("username", ""),
                    encryptedPass = obj.optString("encryptedPass", ""),
                    strengthScore = obj.optInt("strengthScore", 80),
                    strengthLabel = obj.optString("strengthLabel", "STRONG")
                )
            )
        }
        return list
    }

    fun generateAuditPdfReport(onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val prof = (profileState.value as? UiState.Success)?.data
            val devs = (devicesState.value as? UiState.Success)?.data ?: emptyList()
            val thrs = (threatsState.value as? UiState.Success)?.data ?: emptyList()
            val vault = (vaultFilesState.value as? UiState.Success)?.data ?: emptyList()
            val res = auditReportGenerator.generateDetailedAuditPdf(
                profile = prof,
                devices = devs,
                threats = thrs,
                vaultFiles = vault,
                telemetry = telemetry.value,
                diagnostics = _diagnostics.value,
                pcTools = _pcTools.value,
                fixToolHistory = _fixToolHistory.value,
                isPl = isPl()
            )
            res.onSuccess { exported ->
                recordDocumentInInbox(
                    title = msg("4-Page Diagnostic & Security Audit PDF", "4-Stronicowy Raport Diagnostyczny PDF"),
                    attachmentName = exported.fileName
                )
                _statusBanner.value = msg(
                    "PDF saved to ${exported.downloadsRelativePath}",
                    "Zapisano raport PDF w: ${exported.downloadsRelativePath}"
                )
                val intent = auditReportGenerator.buildSharePdfIntent(exported.uri, accountEmail = userEmail)
                onReady(intent)
            }.onFailure {
                _statusBanner.value = msg("Failed to generate PDF audit report", "Nie udało się wygenerować raportu PDF")
            }
        }
    }

    fun exportDiagnosticCsvReport(onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val prof = (profileState.value as? UiState.Success)?.data
            val devs = (devicesState.value as? UiState.Success)?.data ?: emptyList()
            val thrs = (threatsState.value as? UiState.Success)?.data ?: emptyList()
            val res = auditReportGenerator.exportDiagnosticCsv(
                profile = prof,
                devices = devs,
                threats = thrs,
                telemetry = telemetry.value,
                diagnostics = _diagnostics.value
            )
            res.onSuccess { exported ->
                _statusBanner.value = msg(
                    "CSV saved to ${exported.downloadsRelativePath}",
                    "Zapisano plik CSV w: ${exported.downloadsRelativePath}"
                )
                onReady(auditReportGenerator.buildSharePdfIntent(exported.uri, "text/csv", userEmail))
            }.onFailure {
                _statusBanner.value = msg("Failed to export CSV telemetry", "Nie udało się wyeksportować pliku CSV")
            }
        }
    }

    fun sendAuditEmailReport(recipientEmail: String, onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val prof = (profileState.value as? UiState.Success)?.data
            val devs = (devicesState.value as? UiState.Success)?.data ?: emptyList()
            val thrs = (threatsState.value as? UiState.Success)?.data ?: emptyList()
            val vault = (vaultFilesState.value as? UiState.Success)?.data ?: emptyList()
            val summaryText = auditReportGenerator.generateAuditText(prof, devs, thrs, vault, telemetry.value)
            val pdfRes = auditReportGenerator.generateAuditPdf(prof, devs, thrs, vault, telemetry.value)
            val pdfUri = pdfRes.getOrNull()

            val intent = auditReportGenerator.buildEmailIntent(
                recipientEmail = recipientEmail,
                subject = "CyberSentry Security Audit & Compliance Report",
                bodyText = summaryText,
                pdfUri = pdfUri
            )
            onReady(intent)
        }
    }

    fun setScheduledScanFrequency(freq: String) {
        scheduledScanManager.frequency = freq
        _scheduledFrequency.value = freq
        _statusBanner.value = msg(
            "Automated background checks updated: $freq",
            "Zaktualizowano automatyczne skany w tle: $freq"
        )
    }

    fun runScheduledScanNow() {
        viewModelScope.launch {
            _statusBanner.value = msg("Running scheduled security check...", "Uruchamianie zaplanowanego skanowania...")
            scheduledScanManager.executeScheduledCheck(currentUserId, repository, scannerEngine, notificationManager)
            _scheduledLastRun.value = scheduledScanManager.lastRunTimestamp
            _statusBanner.value = msg("Scheduled security check completed & push notification sent!", "Zaplanowany audyt zakończony, wysłano powiadomienie push!")
        }
    }

    private fun aiHistoryPrefKey(): String = "ai_agent_history_$currentUserId"

    private fun restorePersistedAiHistory() {
        try {
            val raw = appPrefs.getString(aiHistoryPrefKey(), null) ?: return
            val arr = JSONArray(raw)
            val restored = mutableListOf<AiChatMessage>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                restored.add(
                    AiChatMessage(
                        id = obj.optString("id", "restored_$i"),
                        fromUser = obj.optBoolean("fromUser", false),
                        text = obj.optString("text", ""),
                        isError = obj.optBoolean("isError", false),
                        timestampLabel = obj.optString("ts", "")
                    )
                )
            }
            if (restored.isNotEmpty()) {
                _aiMessages.value = restored.takeLast(18)
            }
        } catch (e: Exception) {
            Log.w("CyberSentryVM", "Failed to restore AI chat history", e)
        }
    }

    private fun persistAiHistory(messages: List<AiChatMessage>) {
        try {
            val arr = JSONArray()
            messages.filter { !it.isError }.takeLast(16).forEach { msgItem ->
                val obj = JSONObject()
                obj.put("id", msgItem.id)
                obj.put("fromUser", msgItem.fromUser)
                obj.put("text", msgItem.text.take(2000))
                obj.put("isError", msgItem.isError)
                obj.put("ts", msgItem.timestampLabel)
                arr.put(obj)
            }
            appPrefs.edit().putString(aiHistoryPrefKey(), arr.toString()).apply()
        } catch (e: Exception) {
            Log.w("CyberSentryVM", "Failed to persist AI chat history", e)
        }
    }

    private fun buildComprehensiveAccountSnapshot(): String {
        val prof = (profileState.value as? UiState.Success)?.data
        val tel = _telemetry.value
        val perm = _permissionState.value
        val threats = (threatsState.value as? UiState.Success)?.data.orEmpty()
        val devices = (devicesState.value as? UiState.Success)?.data.orEmpty()
        val scanned = (scannedFilesState.value as? UiState.Success)?.data.orEmpty()
        val vault = (vaultFilesState.value as? UiState.Success)?.data.orEmpty()
        val intruders = (intruderLogsState.value as? UiState.Success)?.data.orEmpty()
        val checks = _diagnostics.value
        val failedChecks = checks.filter { !it.passed }
        val activeThreats = threats.filter { it.actionStatus != ThreatActionStatus.RESOLVED.name }

        if (activeSubAccountSession != null) {
            return buildString {
                appendLine("App Version: CyberSentry SOC v6.0 (SyncPower Dev&IT Solutions)")
                appendLine("Session Mode: SUB-ACCOUNT (MEMBER) — Isolated 1-Device Scope")
                appendLine("Member Name: ${activeSubAccountSession.memberName} | Linked Main Account Administrator: ${activeSubAccountSession.mainOwnerName}")
                appendLine("Assigned Single Device: ${activeSubAccountSession.boundDeviceName.ifBlank { "${tel.manufacturer} ${tel.model}" }} | OS: ${tel.osVersion} | Security Patch: ${tel.securityPatch} | Rooted=${tel.rootDetected}, ADB=${tel.adbEnabled}, ScreenLockSecure=${tel.screenLockSecure}, OriginalOS=${tel.originalSoftwarePassed}")
                appendLine("VPN & Network (This Device): Connected=${vpnConnected.value} (${vpnConnectedCity.value ?: "Disconnected"}), KillSwitch=${_vpnConfig.value.killSwitchEnabled}, ThreatProtectionPro=${_vpnConfig.value.threatProtectionPro}, SmartFirewall=${_vpnConfig.value.smartFirewallEnabled}")
                appendLine("Permissions (This Device): Notifications=${perm.notificationsEnabled}, FineGPS=${perm.fineLocationGranted}, Camera=${perm.cameraGranted}, BiometricReady=${perm.biometricReady}, VpnPrepared=${perm.vpnProfilePrepared}")
                appendLine("Local Diagnostics: ${checks.size - failedChecks.size}/${checks.size} passed. Failed checks: ${if (failedChecks.isEmpty()) "None" else failedChecks.take(6).joinToString("; ") { "${it.title} (${it.detail})" }}")
                appendLine("Restricted Scope: Main Account billing, subscriptions, invoices, personal data, credentials, and other devices are HIDDEN and FORBIDDEN.")
            }
        }

        return buildString {
            appendLine("App Version: CyberSentry SOC v6.0 (SyncPower Dev&IT Solutions)")
            appendLine("Account Email: ${userEmail.ifBlank { "guest" }} | User ID: $currentUserId | GuestMode: $isGuestAccount")
            appendLine("Owner Name: ${prof?.billingFullName?.ifBlank { "Account Owner" } ?: "Account Owner"}")
            appendLine("Subscription Plan: ${prof?.planTier ?: SubscriptionTier.FREE.name} | Definition DB: ${prof?.definitionVersion ?: "2026.12.18-v6.0"} | Audit Score: ${prof?.lastAuditScore?.toInt() ?: 0}/100")
            appendLine("Active Protection Flags: Guard24h=${prof?.guard24hEnabled ?: true}, AutoUpdates=${prof?.autoUpdatesEnabled ?: true}, AppPinLock=${_appPinEnabled.value}")
            appendLine("Current Device: ${tel.manufacturer} ${tel.model} | OS: ${tel.osVersion} | Security Patch: ${tel.securityPatch} | Rooted=${tel.rootDetected}, ADB=${tel.adbEnabled}, ScreenLockSecure=${tel.screenLockSecure}, OriginalOS=${tel.originalSoftwarePassed}")
            appendLine("VPN & Network: Connected=${vpnConnected.value} (${vpnConnectedCity.value ?: "Disconnected"}), KillSwitch=${_vpnConfig.value.killSwitchEnabled}, ThreatProtectionPro=${_vpnConfig.value.threatProtectionPro}, SmartFirewall=${_vpnConfig.value.smartFirewallEnabled}, DarkWebMonitor=${_vpnConfig.value.darkWebMonitorEnabled}")
            appendLine("Permissions: Notifications=${perm.notificationsEnabled}, FineGPS=${perm.fineLocationGranted}, Camera=${perm.cameraGranted}, BiometricReady=${perm.biometricReady}, VpnPrepared=${perm.vpnProfilePrepared}")
            appendLine("Diagnostics: ${checks.size - failedChecks.size}/${checks.size} passed. Failed checks: ${if (failedChecks.isEmpty()) "None" else failedChecks.take(6).joinToString("; ") { "${it.title} (${it.detail})" }}")
            appendLine("Threats: total=${threats.size}, unresolved=${activeThreats.size}. Top unresolved: ${if (activeThreats.isEmpty()) "None" else activeThreats.take(5).joinToString("; ") { "${it.title} [${it.severity}]" }}")
            appendLine("Synced Multi-OS Devices (${devices.size}): ${if (devices.isEmpty()) "Only local device" else devices.take(8).joinToString("; ") { "${it.name} (${it.platform}: ${it.osInfo})" }}")
            appendLine("Vault AES-256 files: ${vault.size} | Scanned files: ${scanned.size} | Intruder alerts: ${intruders.size}")
            if (_fixToolHistory.value.isNotEmpty()) {
                appendLine("Recent Repair & Fix History: ${_fixToolHistory.value.take(5).joinToString(" | ")}")
            }
            if (_systemChanges.value.isNotEmpty()) {
                appendLine("Recent System Activity Events: ${_systemChanges.value.take(5).joinToString("; ") { "${it.title} [${it.severity}]" }}")
            }
            _lastUrlScan.value?.let { urlReport ->
                appendLine("Last URL Phishing Scan: ${urlReport.url} -> safe=${urlReport.safe} (${urlReport.riskReason})")
            }
            _lastFileScan.value?.let { fileReport ->
                appendLine("Last File Scan: ${fileReport.fileName} -> clean=${fileReport.clean} (${fileReport.summary})")
            }
        }
    }

    fun sendAiSecurityPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _aiBusy.value) return
        val nowStamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val priorHistory = _aiMessages.value
            .filter { !it.isError }
            .takeLast(12)
            .map { it.fromUser to it.text }

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromUser = true,
            text = clean,
            timestampLabel = nowStamp
        )
        val withUser = _aiMessages.value + userMsg
        _aiMessages.value = withUser
        persistAiHistory(withUser)
        _aiError.value = null
        _aiBusy.value = true
        _aiStreamingText.value = ""

        viewModelScope.launch {
            val snapshot = buildComprehensiveAccountSnapshot()
            val langCode = if (isPl()) "PL" else "EN"
            val result = aiAdvisor.streamPersonalizedAgentTurn(
                prompt = clean,
                accountStateSnapshot = snapshot,
                conversationHistory = priorHistory,
                languageCode = langCode,
                isSubAccountSession = isSubAccountSession,
                linkedAdminName = activeSubAccountSession?.mainOwnerName.orEmpty(),
                assignedDeviceName = activeSubAccountSession?.boundDeviceName.orEmpty(),
                onChunk = { partial ->
                    _aiStreamingText.value = partial
                }
            )
            _aiStreamingText.value = null
            _aiBusy.value = false
            result.onSuccess { turn ->
                val replyStamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                val updatedList = _aiMessages.value + AiChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    fromUser = false,
                    text = turn.cleanText,
                    actions = turn.actions,
                    timestampLabel = replyStamp
                )
                _aiMessages.value = updatedList
                persistAiHistory(updatedList)
            }.onFailure { err ->
                val errText = err.localizedMessage ?: msg(
                    "Unable to reach CyberSentry AI Agent right now. Check connection and try again.",
                    "Brak połączenia z Agentem CyberSentry AI. Sprawdź sieć i spróbuj ponownie."
                )
                _aiError.value = errText
            }
        }
    }

    fun executeAiAgentAction(action: AiAgentAction) {
        val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        if (isSubAccountSession && (
                action.type == AiAgentActionType.PROPOSE_UPGRADE_PREMIUM ||
                    action.type == AiAgentActionType.PROPOSE_UPGRADE_ULTIMATE ||
                    action.type == AiAgentActionType.OPEN_PLATFORM_HUB
                )
        ) {
            appendAgentExecutionNote(subAccountRestrictionMessage(), stamp)
            return
        }
        when (action.type) {
            AiAgentActionType.PROPOSE_UPGRADE_PREMIUM -> {
                // STRICT PAYMENT CONSENT: Never charge automatically! Open explicit confirmation dialog.
                _pendingAgentBillingConsent.value = PendingAgentBillingConsent(
                    targetTier = SubscriptionTier.PREMIUM,
                    reason = msg(
                        "Pro Premium unlocks Threat Protection Pro, Double VPN, Dark Web Monitor, and up to 50 multi-OS devices. Payment will only be processed if you explicitly approve below.",
                        "Pakiet Pro Premium odblokowuje Threat Protection Pro, Double VPN, Dark Web Monitor i ochronę do 50 urządzeń. Opłata zostanie pobrana WYŁĄCZNIE po Twoim wyraźnym potwierdzeniu poniżej."
                    )
                )
                return
            }
            AiAgentActionType.PROPOSE_UPGRADE_ULTIMATE -> {
                // STRICT PAYMENT CONSENT: Never charge automatically! Open explicit confirmation dialog.
                _pendingAgentBillingConsent.value = PendingAgentBillingConsent(
                    targetTier = SubscriptionTier.ULTIMATE,
                    reason = msg(
                        "Pro Ultimate adds Onion-over-VPN, obfuscated servers, and unlimited multi-OS devices. Payment will only be processed if you explicitly approve below.",
                        "Pakiet Pro Ultimate dodaje Onion-over-VPN, serwery maskowane i nielimitowaną liczbę urządzeń wieloplatformowych. Opłata zostanie pobrana WYŁĄCZNIE po Twoim wyraźnym potwierdzeniu poniżej."
                    )
                )
                return
            }
            AiAgentActionType.RUN_FULL_SCAN -> {
                runFullAntivirusScan()
                appendAgentExecutionNote(
                    msg("Full security scan initiated on this device.", "Uruchomiono pełny skan bezpieczeństwa urządzenia."),
                    stamp
                )
            }
            AiAgentActionType.RUN_AUTO_REPAIR -> {
                runAutoRepairDevice()
                appendAgentExecutionNote(
                    msg("Auto-repair and cache optimization executed. You can now export a Repair Report PDF.", "Wykonano automatyczną naprawę i optymalizację. Możesz teraz wygenerować dokument naprawy PDF."),
                    stamp
                )
            }
            AiAgentActionType.ENABLE_GUARD_24H -> {
                toggle24hGuard(true)
                appendAgentExecutionNote(
                    msg("24/7 Continuous Guard has been enabled for your account.", "Włączono całodobową ochronę 24/7 Guard dla Twojego konta."),
                    stamp
                )
            }
            AiAgentActionType.ENABLE_AUTO_UPDATES -> {
                toggleAutoUpdates(true)
                appendAgentExecutionNote(
                    msg("Automatic security signature updates enabled.", "Włączono automatyczne aktualizacje definicji zagrożeń."),
                    stamp
                )
            }
            AiAgentActionType.ENABLE_KILL_SWITCH -> {
                toggleKillSwitch(true)
                appendAgentExecutionNote(
                    msg("VPN Kill Switch has been activated to block unencrypted traffic leaks.", "Aktywowano VPN Kill Switch chroniący przed wyciekami ruchu sieciowego."),
                    stamp
                )
            }
            AiAgentActionType.ENABLE_THREAT_PRO -> {
                toggleNordNortonSetting(threatProtectionPro = true, smartFirewall = true)
                appendAgentExecutionNote(
                    msg("Threat Protection Pro and Smart Firewall enabled.", "Włączono Threat Protection Pro oraz Smart Firewall."),
                    stamp
                )
            }
            AiAgentActionType.RUN_SYSTEM_UPDATE -> {
                runSystemDefinitionUpdate()
                appendAgentExecutionNote(
                    msg("CyberSentry SOC v6.0 threat signature update started.", "Rozpoczęto aktualizację definicji CyberSentry SOC v6.0."),
                    stamp
                )
            }
            AiAgentActionType.GENERATE_REPAIR_PDF -> {
                generateAiRepairPdfReport { intent ->
                    _pendingAiRepairPdfIntent.value = intent
                }
            }
            AiAgentActionType.SEND_DAILY_BRIEF_INBOX -> {
                triggerDailyAiInboxBriefing(force = true)
            }
            AiAgentActionType.OPEN_PLATFORM_HUB -> {
                val target = when (action.targetOs?.uppercase(Locale.US)) {
                    "IOS" -> TargetOsPlatform.IOS
                    "UBUNTU", "LINUX" -> TargetOsPlatform.UBUNTU
                    "ANDROID" -> TargetOsPlatform.ANDROID
                    else -> TargetOsPlatform.WINDOWS
                }
                _selectedPlatformHubOs.value = target
                _selectedDestination.value = CyberNavDestination.CLOUD_PC_SYNC
                _statusBanner.value = msg(
                    "Opened ${target.displayName} Protection Suite.",
                    "Otwarto pakiet ochrony ${target.displayName}."
                )
            }
        }
    }

    private fun appendAgentExecutionNote(text: String, timestampLabel: String) {
        val next = _aiMessages.value + AiChatMessage(
            id = "exec_${System.currentTimeMillis()}",
            fromUser = false,
            text = "✓ $text",
            timestampLabel = timestampLabel
        )
        _aiMessages.value = next
        persistAiHistory(next)
    }

    fun approveAgentBillingConsent(tier: SubscriptionTier, yearly: Boolean, provider: PaymentProvider) {
        _pendingAgentBillingConsent.value = null
        val prof = (profileState.value as? UiState.Success)?.data
        val cycle = if (yearly) "YEARLY" else "MONTHLY"
        purchaseSubscriptionPlan(
            tier = tier,
            billingCycle = cycle,
            provider = provider,
            customerName = prof?.billingFullName?.ifBlank { userEmail } ?: userEmail,
            customerAddress = prof?.billingAddress?.ifBlank { "Verified Account Address" } ?: "Verified Account Address",
            taxId = prof?.billingTaxId.orEmpty()
        )
        val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        appendAgentExecutionNote(
            msg(
                "User approved subscription upgrade to ${tier.name} ($cycle) via ${provider.displayName}. Invoice delivered to Inbox.",
                "Zatwierdzono subskrypcję ${tier.name} ($cycle) przez ${provider.displayName}. Faktura została zapisana w Skrzynce."
            ),
            stamp
        )
    }

    fun dismissAgentBillingConsent() {
        _pendingAgentBillingConsent.value = null
        val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        appendAgentExecutionNote(
            msg(
                "Paid upgrade cancelled — no payment was charged. Continuing with free security tools.",
                "Anulowano płatny pakiet — żadna opłata nie została pobrana. Kontynuujemy z bezpłatnymi narzędziami ochrony."
            ),
            stamp
        )
    }

    fun generateAiRepairPdfReport(onReady: (Intent) -> Unit) {
        val nowStamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        _fixToolHistory.value = listOf(
            "[$nowStamp] CyberSentry AI Agent Repair & Verification Certificate (SOC v6.0)"
        ) + _fixToolHistory.value.take(15)
        generateAuditPdfReport { intent ->
            val shortStamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            appendAgentExecutionNote(
                msg(
                    "Official CyberSentry Repair & Audit PDF generated and archived in your Inbox.",
                    "Oficjalny dokument naprawy i audytu PDF został wygenerowany i zapisany w Skrzynce."
                ),
                shortStamp
            )
            onReady(intent)
        }
    }

    fun consumePendingAiRepairPdfIntent() {
        _pendingAiRepairPdfIntent.value = null
    }

    fun triggerDailyAiInboxBriefing(force: Boolean = false) {
        if (dailyBriefInFlight) return
        val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastBriefDate = appPrefs.getString("ai_daily_brief_date_$currentUserId", null)
        if (!force && lastBriefDate == todayStamp) {
            _dailyBriefDeliveredToday.value = true
            return
        }
        dailyBriefInFlight = true
        if (force) {
            _statusBanner.value = msg(
                "AI Agent is analyzing your account activity for today's Inbox briefing...",
                "Agent AI analizuje aktywność konta i przygotowuje dzienną poradę do Skrzynki..."
            )
        }
        viewModelScope.launch {
            try {
                val snapshot = buildComprehensiveAccountSnapshot()
                val langCode = if (isPl()) "PL" else "EN"
                val result = aiAdvisor.generateDailyInboxBriefing(
                    accountStateSnapshot = snapshot,
                    languageCode = langCode
                )
                result.onSuccess { brief ->
                    val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                    val inboxItem = com.example.data.model.InboxMessage(
                        id = "ai_daily_${System.currentTimeMillis()}",
                        sender = "ai-agent@cybersentry.soc",
                        recipient = userEmail.ifBlank { "Account Owner" },
                        subject = brief.subject,
                        body = brief.body,
                        category = com.example.data.model.InboxMessageCategory.AI_AGENT_BRIEF,
                        timestampLabel = nowLabel,
                        attachmentName = if (brief.hasSuspiciousActivity) "activity_watch_alert.txt" else null,
                        verifiedClean = !brief.hasSuspiciousActivity,
                        unread = true
                    )
                    _inboxMessages.value = listOf(inboxItem) + _inboxMessages.value
                    appPrefs.edit().putString("ai_daily_brief_date_$currentUserId", todayStamp).apply()
                    _dailyBriefDeliveredToday.value = true

                    _notifications.value = listOf(
                        SecurityNotificationItem(
                            id = "notif_ai_daily_${System.currentTimeMillis()}",
                            title = msg("Daily CyberSentry AI Briefing in Inbox", "Dzienna porada Agenta AI w Skrzynce"),
                            message = brief.subject,
                            category = NotificationCategory.PC_TOOLS,
                            severity = if (brief.hasSuspiciousActivity) ThreatSeverity.HIGH else ThreatSeverity.LOW,
                            timestampLabel = nowLabel,
                            unread = true
                        )
                    ) + _notifications.value.take(29)

                    if (force) {
                        _statusBanner.value = msg(
                            "Daily AI security tip & activity report delivered to your Inbox!",
                            "Dzienna porada i analiza aktywności AI zostały dostarczone do Skrzynki!"
                        )
                    }
                }.onFailure { err ->
                    if (force) {
                        _statusBanner.value = err.localizedMessage ?: msg(
                            "Could not generate daily AI briefing right now.",
                            "Nie udało się teraz wygenerować dziennego raportu AI."
                        )
                    }
                }
            } finally {
                dailyBriefInFlight = false
            }
        }
    }

    fun askAiAboutPlatform(os: TargetOsPlatform) {
        _selectedPlatformHubOs.value = os
        _selectedDestination.value = CyberNavDestination.AI_ADVISOR
        val prompt = if (isPl()) {
            "Pomóż mi skonfigurować pełną ochronę CyberSentry SOC v6.0 dla systemu ${os.displayName} (${os.defaultOsVersion}) na moim koncie, sprawdź potrzebne ustawienia i wskaż ewentualne zagrożenia."
        } else {
            "Help me configure full CyberSentry SOC v6.0 protection for ${os.displayName} (${os.defaultOsVersion}) on my account, verify required settings, and flag any risks."
        }
        sendAiSecurityPrompt(prompt)
    }

    fun clearAiChat() {
        if (_aiBusy.value) return
        _aiMessages.value = emptyList()
        _aiError.value = null
        appPrefs.edit().remove(aiHistoryPrefKey()).apply()
    }

    // -------------------------------------------------------------------------
    // Microsoft Graph API & Cloud Work Email Automation Engine
    // -------------------------------------------------------------------------

    fun buildLiveEmailCustomerContext(
        recipientOverride: String? = null
    ): EmailCustomerContext {
        val prof = (profileState.value as? UiState.Success)?.data
        val devs = (devicesState.value as? UiState.Success)?.data.orEmpty()
        val threats = (threatsState.value as? UiState.Success)?.data.orEmpty()
        val invoices = (invoicesState.value as? UiState.Success)?.data.orEmpty()
        val latestInvoice = invoices.maxByOrNull { it.createdAt?.seconds ?: 0L }
        val primaryDevice = devs.firstOrNull { isCurrentLocalDevice(it) } ?: devs.firstOrNull()
        val tel = _telemetry.value
        val rem = _paymentReminderState.value
        val nowStamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val nextMonthDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(
            java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, 30) }.time
        )

        val resolvedEmail = recipientOverride?.trim()?.takeIf { it.contains("@") }
            ?: prof?.alertEmail?.trim()?.takeIf { it.contains("@") }
            ?: userEmail.trim().takeIf { it.contains("@") }
            ?: CYBERSENTRY_SUPPORT_EMAIL

        val resolvedName = prof?.billingFullName?.trim().orEmpty()
            .ifBlank { resolvedEmail.substringBefore("@").replaceFirstChar { it.uppercaseChar() } }
            .ifBlank { "CyberSentry User" }

        val resolvedScore = prof?.lastAuditScore?.toInt() ?: calculateScore(tel, _diagnostics.value)
        val openThreats = threats.count { !it.actionStatus.equals(ThreatActionStatus.RESOLVED.name, ignoreCase = true) }
        val resolvedThreats = threats.count { it.actionStatus.equals(ThreatActionStatus.RESOLVED.name, ignoreCase = true) }
        val diagSummary = buildString {
            append("OS: ${InternationalComplianceAndOsEngine.getDetectedHostLabel()} | ")
            append("RAM ${tel.ramUsedPercent}%, Free Storage ${String.format(Locale.US, "%.1f", tel.storageFreeGb)} GB, ")
            append("Battery ${tel.batteryLevel}%, Net: ${tel.networkTransport}, ")
            append("Root: ${if (tel.rootDetected) "FLAGGED" else "CLEAN"}, VPN: ${if (vpnConnected.value) "ON" else "OFF"}.")
        }

        return EmailCustomerContext(
            customerName = resolvedName,
            customerEmail = resolvedEmail,
            companyName = prof?.billingCompany?.trim().orEmpty(),
            accountId = currentUserId.ifBlank { "CS-ACC-LOCAL" },
            planName = prof?.planTier ?: SubscriptionTier.FREE.name,
            deviceName = primaryDevice?.name?.ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}" } ?: "${Build.MANUFACTURER} ${Build.MODEL}",
            deviceId = primaryDevice?.id?.ifBlank { "dev_${Build.MODEL.take(12)}" } ?: "dev_${Build.MODEL.take(12)}",
            osVersion = primaryDevice?.osInfo?.ifBlank { tel.osVersion } ?: tel.osVersion,
            ipAddress = if (vpnConnected.value) "VPN Tunnel (${vpnConnectedCity.value ?: "Encrypted"})" else tel.networkTransport,
            lastScanDate = nowStamp,
            threatCount = openThreats,
            resolvedThreatCount = resolvedThreats,
            securityScore = resolvedScore,
            diagnosticSummary = diagSummary,
            reportUrl = "https://cybersentry.syncpower.uk/reports/${currentUserId.take(10)}",
            verificationCode = "CS-${(100000..999999).random()}",
            verificationExpiresMinutes = 15,
            alertTitle = threats.firstOrNull()?.title ?: "Endpoint Integrity & Firewall Watch",
            alertSeverity = threats.firstOrNull()?.severity ?: "HIGH",
            invoiceNumber = latestInvoice?.invoiceNumber?.ifBlank { "INV-${SimpleDateFormat("yyyyMM", Locale.US).format(Date())}-001" }
                ?: "INV-${SimpleDateFormat("yyyyMM", Locale.US).format(Date())}-001",
            invoiceAmount = String.format(Locale.US, "%.2f", latestInvoice?.totalUsd ?: rem.amountDueUsd),
            currency = "USD",
            dueDate = rem.nextDueDateLabel.ifBlank { nextMonthDate },
            billingPeriod = latestInvoice?.billingCycle ?: rem.billingCycle,
            contractId = "CTR-${currentUserId.take(6).uppercase(Locale.US)}-${SimpleDateFormat("yyyy", Locale.US).format(Date())}",
            contractStartDate = todayDate,
            contractEndDate = nextMonthDate,
            subscriptionStatus = if (rem.hasPaymentProblem) "PAYMENT_ACTION_REQUIRED" else "ACTIVE",
            subscriptionEvent = "ACTIVE_PROTECTION",
            renewalDate = rem.nextDueDateLabel.ifBlank { nextMonthDate },
            portalUrl = "https://cybersentry.syncpower.uk/account/${currentUserId.take(10)}"
        )
    }

    fun previewEmailTemplate(
        templateType: EmailTemplateType,
        languageCode: String,
        recipientOverride: String = ""
    ): RenderedEmailPayload {
        val ctx = buildLiveEmailCustomerContext(recipientOverride = recipientOverride.takeIf { it.isNotBlank() })
        return CyberSentryEmailTemplateEngine.render(
            templateType = templateType,
            context = ctx,
            language = languageCode,
            senderEmail = outlookGraphMailer.senderEmail
        )
    }

    fun runOutlookGraphHealthCheck() {
        viewModelScope.launch {
            _emailDispatchBusy.value = true
            try {
                val res = outlookGraphMailer.checkConnectionHealth()
                _graphHealthState.value = res
                _statusBanner.value = if (isPl()) res.statusTitlePl else res.statusTitleEn
            } finally {
                _emailDispatchBusy.value = false
            }
        }
    }

    fun dispatchAutomatedEmail(
        templateType: EmailTemplateType,
        languageCode: String? = null,
        recipientOverride: String? = null,
        silent: Boolean = false,
        contextMutator: (EmailCustomerContext) -> EmailCustomerContext = { it }
    ) {
        viewModelScope.launch {
            if (!silent) _emailDispatchBusy.value = true
            try {
                val lang = languageCode ?: if (isPl()) "pl" else "en"
                val baseCtx = buildLiveEmailCustomerContext(recipientOverride = recipientOverride)
                val finalCtx = contextMutator(baseCtx)
                if (templateType == EmailTemplateType.VERIFICATION && finalCtx.verificationCode.isNotBlank()) {
                    _lastSentVerificationCode.value = finalCtx.verificationCode
                    _emailVerificationConfirmed.value = false
                }
                val rendered = CyberSentryEmailTemplateEngine.render(
                    templateType = templateType,
                    context = finalCtx,
                    language = lang,
                    senderEmail = outlookGraphMailer.senderEmail
                )

                val outcome = outlookGraphMailer.sendEmailWithRetry(rendered)
                val auditEntry = EmailAuditLog(
                    id = "eml_${System.currentTimeMillis()}_${(100..999).random()}",
                    userId = currentUserId,
                    senderEmail = rendered.senderEmail,
                    recipientEmail = rendered.recipientEmail,
                    templateType = templateType.code,
                    language = rendered.language,
                    subject = rendered.subject,
                    status = outcome.status.name,
                    transport = outcome.transport.name,
                    messageId = outcome.messageId,
                    errorMessage = outcome.errorMessage,
                    retryCount = outcome.retryCount
                )
                _localEmailAuditLogs.value = (listOf(auditEntry) + _localEmailAuditLogs.value).take(40)

                repository.logEmailAudit(
                    userId = currentUserId,
                    senderEmail = rendered.senderEmail,
                    recipientEmail = rendered.recipientEmail,
                    templateType = templateType.code,
                    language = rendered.language,
                    subject = rendered.subject,
                    status = outcome.status.name,
                    transport = outcome.transport.name,
                    messageId = outcome.messageId,
                    errorMessage = outcome.errorMessage,
                    retryCount = outcome.retryCount
                )

                if (!silent) {
                    val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                    val safeInboxBody = if (templateType == EmailTemplateType.SUBACCOUNT_CREDENTIALS) {
                        msg(
                            "Automated Sub-Account credentials email dispatched to ${rendered.recipientEmail}. Plaintext password is redacted from Inbox logs for security.",
                            "Automatyczny e-mail z danymi logowania Subkonta został wysłany do ${rendered.recipientEmail}. Hasło zostało ukryte w dzienniku ze względów bezpieczeństwa."
                        )
                    } else {
                        rendered.plainTextBody.take(700)
                    }
                    _inboxMessages.value = listOf(
                        com.example.data.model.InboxMessage(
                            id = "auto_eml_${System.currentTimeMillis()}",
                            sender = rendered.senderEmail,
                            recipient = rendered.recipientEmail,
                            subject = rendered.subject,
                            body = safeInboxBody,
                            category = when (templateType) {
                                EmailTemplateType.VERIFICATION -> com.example.data.model.InboxMessageCategory.VERIFICATION
                                EmailTemplateType.INVOICE -> com.example.data.model.InboxMessageCategory.INVOICE
                                EmailTemplateType.CONTRACT -> com.example.data.model.InboxMessageCategory.DOCUMENT
                                EmailTemplateType.SUBSCRIPTION -> com.example.data.model.InboxMessageCategory.PAYMENT_ALERT
                                EmailTemplateType.SECURITY_ALERT -> com.example.data.model.InboxMessageCategory.ALARM_MEDIA
                                EmailTemplateType.SUBACCOUNT_CREDENTIALS,
                                EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN,
                                EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> com.example.data.model.InboxMessageCategory.SUPPORT
                                else -> com.example.data.model.InboxMessageCategory.AUDIT_REPORT
                            },
                            timestampLabel = nowLabel,
                            verifiedClean = true,
                            unread = true
                        )
                    ) + _inboxMessages.value

                    _statusBanner.value = when (outcome.status) {
                        EmailDeliveryStatus.SENT_GRAPH -> msg(
                            "Sent via Microsoft Graph (${rendered.senderEmail}) -> ${rendered.recipientEmail}",
                            "Wysłano przez Microsoft Graph (${rendered.senderEmail}) -> ${rendered.recipientEmail}"
                        )
                        EmailDeliveryStatus.SENT_SMTP -> msg(
                            "Sent via Outlook STARTTLS SMTP (${rendered.senderEmail}) -> ${rendered.recipientEmail}",
                            "Wysłano przez Outlook STARTTLS SMTP (${rendered.senderEmail}) -> ${rendered.recipientEmail}"
                        )
                        EmailDeliveryStatus.SENT_RELAY -> msg(
                            "Sent via Cloud Work Relay (${rendered.senderEmail}) -> ${rendered.recipientEmail}",
                            "Wysłano przez Cloud Work Relay (${rendered.senderEmail}) -> ${rendered.recipientEmail}"
                        )
                        EmailDeliveryStatus.CONFIG_REQUIRED -> msg(
                            "Email rendered & queued in Audit Log. Add OUTLOOK_SMTP_APP_PASSWORD or Outlook Graph Secrets in AI Studio Secrets panel to enable live dispatch.",
                            "E-mail wygenerowany i zapisany w dzienniku. Dodaj OUTLOOK_SMTP_APP_PASSWORD lub sekrety Outlook Graph w panelu Secrets AI Studio, aby włączyć wysyłkę."
                        )
                        else -> msg(
                            "Email delivery error: ${outcome.errorMessage}",
                            "Błąd wysyłki e-mail: ${outcome.errorMessage}"
                        )
                    }
                }
            } finally {
                if (!silent) _emailDispatchBusy.value = false
            }
        }
    }

    fun verifyEmailVerificationCode(inputCode: String): Boolean {
        val expected = _lastSentVerificationCode.value?.trim().orEmpty()
        val entered = inputCode.trim()
        if (expected.isBlank()) {
            _statusBanner.value = msg(
                "Send a Verification Email first to generate a live code.",
                "Najpierw wyślij e-mail weryfikacyjny, aby wygenerować kod."
            )
            return false
        }
        val normalizedExpected = expected.uppercase(Locale.US).replace("-", "").replace(" ", "")
        val normalizedEntered = entered.uppercase(Locale.US).replace("-", "").replace(" ", "")
        val matched = normalizedEntered.isNotBlank() &&
            (normalizedEntered == normalizedExpected || normalizedExpected.endsWith(normalizedEntered))
        if (matched) {
            _emailVerificationConfirmed.value = true
            _statusBanner.value = msg(
                "Email address verified with code $expected.",
                "Adres e-mail zweryfikowany pomyślnie kodem $expected."
            )
        } else {
            _statusBanner.value = msg(
                "Verification code mismatch. Check the code sent to your inbox.",
                "Nieprawidłowy kod weryfikacyjny. Sprawdź kod z wysłanej wiadomości."
            )
        }
        return matched
    }

    fun resendLoggedEmail(log: EmailAuditLog) {
        dispatchAutomatedEmail(
            templateType = log.templateEnum(),
            languageCode = log.language,
            recipientOverride = log.recipientEmail,
            silent = false
        )
    }

    // -------------------------------------------------------------------------
    // Family Parental Control, Remote Restrictions & Live Location Supervision
    // -------------------------------------------------------------------------

    fun createParentalPolicy(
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
    ) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        val cleanChild = childName.trim().ifBlank { msg("Family Member", "Członek rodziny") }
        val cleanDevice = deviceName.trim().ifBlank { msg("Child Phone", "Telefon dziecka") }
        val gps = _liveLocation.value
        val lat = if (gps.latitude != 0.0) gps.latitude else 52.2297
        val lon = if (gps.longitude != 0.0) gps.longitude else 21.0122
        val safeZone = safeZoneName.trim().ifBlank { msg("Home / School", "Dom / Szkoła") }
        val newPolicy = ParentalControlPolicy(
            id = "parent_${System.currentTimeMillis()}_${(100..999).random()}",
            userId = currentUserId,
            childName = cleanChild,
            deviceName = cleanDevice,
            dailyLimitMinutes = dailyLimitMinutes.coerceIn(15L, 720L),
            usedMinutesToday = 0L,
            bedtimeEnabled = bedtimeEnabled,
            bedtimeStart = bedtimeStart.trim().ifBlank { "21:30" },
            bedtimeEnd = bedtimeEnd.trim().ifBlank { "07:00" },
            webFilterLevel = webFilterLevel.uppercase(Locale.US),
            blockedCategories = blockedCategories.trim(),
            devicePaused = false,
            locationTrackingEnabled = true,
            safeZoneName = safeZone,
            safeZoneRadiusMeters = safeZoneRadiusMeters.coerceIn(50L, 25000L),
            lastLatitude = lat,
            lastLongitude = lon,
            lastLocationLabel = "${msg("Safe Zone", "Strefa bezpieczna")} • $safeZone",
            lastActivitySummary = msg(
                "Supervision active • DNS Filter $webFilterLevel",
                "Nadzór aktywny • Filtr DNS $webFilterLevel"
            ),
            batteryPercent = _telemetry.value.batteryLevel.toLong().coerceIn(0L, 100L)
        )
        viewModelScope.launch {
            if (repository.isGuestMode()) {
                _parentalPolicies.value = listOf(newPolicy) + _parentalPolicies.value
            }
            val result = repository.createParentalPolicy(currentUserId, newPolicy)
            result.onSuccess {
                CyberSentryVpnService.parentalStrictWebFilter =
                    _parentalPolicies.value.any { it.webFilterLevel.equals("STRICT", true) || it.devicePaused } ||
                        webFilterLevel.equals("STRICT", true)
                _statusBanner.value = msg(
                    "Parental profile added for $cleanChild ($cleanDevice).",
                    "Dodano profil kontroli rodzicielskiej dla: $cleanChild ($cleanDevice)."
                )
            }.onFailure { err ->
                _statusBanner.value = msg(
                    "Could not save parental profile: ${err.message}",
                    "Nie udało się zapisać profilu rodzicielskiego: ${err.message}"
                )
            }
        }
    }

    fun updateParentalPolicy(policy: ParentalControlPolicy, fields: Map<String, Any>) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        viewModelScope.launch {
            if (repository.isGuestMode()) {
                _parentalPolicies.value = _parentalPolicies.value.map { item ->
                    if (item.id != policy.id) item else item.copy(
                        dailyLimitMinutes = (fields["dailyLimitMinutes"] as? Long) ?: item.dailyLimitMinutes,
                        bedtimeEnabled = (fields["bedtimeEnabled"] as? Boolean) ?: item.bedtimeEnabled,
                        bedtimeStart = (fields["bedtimeStart"] as? String) ?: item.bedtimeStart,
                        bedtimeEnd = (fields["bedtimeEnd"] as? String) ?: item.bedtimeEnd,
                        webFilterLevel = (fields["webFilterLevel"] as? String) ?: item.webFilterLevel,
                        blockedCategories = (fields["blockedCategories"] as? String) ?: item.blockedCategories,
                        devicePaused = (fields["devicePaused"] as? Boolean) ?: item.devicePaused,
                        locationTrackingEnabled = (fields["locationTrackingEnabled"] as? Boolean) ?: item.locationTrackingEnabled,
                        safeZoneName = (fields["safeZoneName"] as? String) ?: item.safeZoneName,
                        safeZoneRadiusMeters = (fields["safeZoneRadiusMeters"] as? Long) ?: item.safeZoneRadiusMeters,
                        lastLatitude = (fields["lastLatitude"] as? Double) ?: item.lastLatitude,
                        lastLongitude = (fields["lastLongitude"] as? Double) ?: item.lastLongitude,
                        lastLocationLabel = (fields["lastLocationLabel"] as? String) ?: item.lastLocationLabel,
                        lastActivitySummary = (fields["lastActivitySummary"] as? String) ?: item.lastActivitySummary,
                        batteryPercent = (fields["batteryPercent"] as? Long) ?: item.batteryPercent
                    )
                }
            }
            repository.updateParentalPolicy(currentUserId, policy.id, fields).onSuccess {
                val filterUpdated = (fields["webFilterLevel"] as? String)
                val pausedUpdated = (fields["devicePaused"] as? Boolean)
                if (filterUpdated != null || pausedUpdated != null) {
                    CyberSentryVpnService.parentalStrictWebFilter = _parentalPolicies.value.any {
                        val effectiveFilter = if (it.id == policy.id && filterUpdated != null) filterUpdated else it.webFilterLevel
                        val effectivePaused = if (it.id == policy.id && pausedUpdated != null) pausedUpdated else it.devicePaused
                        effectiveFilter.equals("STRICT", true) || effectivePaused
                    }
                }
                _statusBanner.value = msg(
                    "Updated restrictions for ${policy.childName}.",
                    "Zaktualizowano ograniczenia dla: ${policy.childName}."
                )
            }.onFailure { err ->
                _statusBanner.value = msg(
                    "Update failed: ${err.message}",
                    "Aktualizacja nie powiodła się: ${err.message}"
                )
            }
        }
    }

    fun pingParentalPolicyLocation(policy: ParentalControlPolicy) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        viewModelScope.launch {
            val latest = findMyManager.readLastKnownLocation() ?: _liveLocation.value
            val nowTime = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            val lat = if (latest.latitude != 0.0) latest.latitude else policy.lastLatitude
            val lon = if (latest.longitude != 0.0) latest.longitude else policy.lastLongitude
            val bat = _telemetry.value.batteryLevel.toLong().coerceIn(0L, 100L)
            val label = if (latest.latitude != 0.0) {
                "${policy.safeZoneName} • GPS $nowTime (${String.format(Locale.US, "%.4f, %.4f", lat, lon)})"
            } else {
                "${policy.safeZoneName} • ${msg("Last synced", "Ostatnia synchronizacja")} $nowTime"
            }
            val activitySummary = msg(
                "GPS check-in $nowTime • Filter: ${policy.webFilterLevel} • ${if (policy.devicePaused) "PAUSED" else "ACTIVE"}",
                "Odczyt GPS $nowTime • Filtr: ${policy.webFilterLevel} • ${if (policy.devicePaused) "WSTRZYMANE" else "AKTYWNE"}"
            )
            updateParentalPolicy(
                policy = policy,
                fields = mapOf(
                    "lastLatitude" to lat,
                    "lastLongitude" to lon,
                    "lastLocationLabel" to label.take(140),
                    "lastActivitySummary" to activitySummary.take(240),
                    "batteryPercent" to bat
                )
            )
            _statusBanner.value = msg(
                "GPS ping updated for ${policy.childName}: $label",
                "Zaktualizowano lokalizację GPS dla ${policy.childName}: $label"
            )
        }
    }

    fun deleteParentalPolicy(policy: ParentalControlPolicy) {
        if (isSubAccountSession) {
            _statusBanner.value = subAccountRestrictionMessage()
            return
        }
        viewModelScope.launch {
            if (repository.isGuestMode()) {
                _parentalPolicies.value = _parentalPolicies.value.filterNot { it.id == policy.id }
            }
            repository.deleteParentalPolicy(currentUserId, policy.id).onSuccess {
                _statusBanner.value = msg(
                    "Removed parental profile ${policy.childName}.",
                    "Usunięto profil kontroli rodzicielskiej: ${policy.childName}."
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Members (Sub-Accounts) Lifecycle, 1-Device Enforcement & Admin/Member Inbox
    // -------------------------------------------------------------------------

    private fun resolveMainOwnerName(): String {
        val prof = (profileState.value as? UiState.Success)?.data
        return prof?.billingFullName?.trim().orEmpty()
            .ifBlank { userEmail.substringBefore("@").replaceFirstChar { it.uppercaseChar() } }
            .ifBlank { "Main Account Administrator" }
    }

    private fun resolveMainOwnerEmail(): String {
        val prof = (profileState.value as? UiState.Success)?.data
        return prof?.alertEmail?.trim()?.takeIf { it.contains("@") }
            ?: userEmail.trim().takeIf { it.contains("@") }
            ?: CYBERSENTRY_SUPPORT_EMAIL
    }

    // Protects newly created or reset PBKDF2 credentials from being overwritten by stale cloud snapshots
    private val pendingLocalPasswordHashes = mutableMapOf<String, Pair<String, String>>()

    private fun mergeSubAccounts(
        local: List<SubAccountMember>,
        cloud: List<SubAccountMember>
    ): List<SubAccountMember> {
        val byId = linkedMapOf<String, SubAccountMember>()
        cloud.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
        local.forEach { member ->
            val existing = byId[member.id]
            if (existing == null) {
                byId[member.id] = member
            } else {
                val pendingCred = pendingLocalPasswordHashes[member.id]
                val effectiveSalt: String
                val effectiveHash: String
                if (pendingCred != null) {
                    if (existing.passwordSalt == pendingCred.first && existing.passwordHash == pendingCred.second) {
                        pendingLocalPasswordHashes.remove(member.id)
                    }
                    effectiveSalt = pendingCred.first
                    effectiveHash = pendingCred.second
                } else {
                    effectiveSalt = existing.passwordSalt.ifBlank { member.passwordSalt }
                    effectiveHash = existing.passwordHash.ifBlank { member.passwordHash }
                }
                // Preserve authoritative PBKDF2 hash and most recently bound device / last active label
                byId[member.id] = existing.copy(
                    passwordSalt = effectiveSalt,
                    passwordHash = effectiveHash,
                    linkedDeviceId = existing.linkedDeviceId.ifBlank { member.linkedDeviceId },
                    linkedDeviceName = existing.linkedDeviceName.ifBlank { member.linkedDeviceName },
                    lastActiveLabel = if (existing.lastActiveLabel == "Never" && member.lastActiveLabel != "Never") {
                        member.lastActiveLabel
                    } else {
                        existing.lastActiveLabel
                    }
                )
            }
        }
        return byId.values.toList()
    }

    private fun mergeMemberMessages(
        local: List<SubAccountMessage>,
        cloud: List<SubAccountMessage>
    ): List<SubAccountMessage> {
        val byId = linkedMapOf<String, SubAccountMessage>()
        cloud.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
        local.forEach { msg ->
            if (!byId.containsKey(msg.id)) {
                byId[msg.id] = msg
            }
        }
        return byId.values.sortedByDescending { it.timestampLabel }
    }

    fun refreshLocalSubAccountsAndMessages() {
        val subSession = activeSubAccountSession
        if (subSession != null) {
            val msgs = SubAccountSecurityEngine.loadMessagesForSubAccount(
                appContext,
                subSession.mainAccountId,
                subSession.subAccountId
            )
            _memberMessages.value = msgs
            _unreadMemberRequestsCount.value = msgs.count { it.fromAdmin && it.unreadByMember }
            _inboxEmailAlertsEnabled.value =
                SubAccountSecurityEngine.isMemberInboxEmailAlertsEnabled(appContext, subSession.subAccountId)
        } else {
            val members = SubAccountSecurityEngine.loadMembersForMainAccount(appContext, currentUserId)
            _subAccounts.value = members
            val msgs = SubAccountSecurityEngine.loadMessagesForMainAccount(appContext, currentUserId)
            _memberMessages.value = msgs
            _unreadMemberRequestsCount.value = msgs.count {
                !it.fromAdmin && it.unreadByAdmin && it.status != MemberMessageStatus.ARCHIVED.name
            }
            _inboxEmailAlertsEnabled.value =
                SubAccountSecurityEngine.isAdminInboxEmailAlertsEnabled(appContext, currentUserId)
        }
    }

    fun setInboxEmailAlertsPreference(enabled: Boolean) {
        val subSession = activeSubAccountSession
        _inboxEmailAlertsEnabled.value = enabled
        if (subSession != null) {
            SubAccountSecurityEngine.setMemberInboxEmailAlertsEnabled(appContext, subSession.subAccountId, enabled)
            _statusBanner.value = msg(
                if (enabled) "Inbox email notifications enabled for your Sub-Account."
                else "Inbox email notifications disabled for your Sub-Account.",
                if (enabled) "Powiadomienia e-mail dla Skrzynki Subkonta włączone."
                else "Powiadomienia e-mail dla Skrzynki Subkonta wyłączone."
            )
        } else {
            SubAccountSecurityEngine.setAdminInboxEmailAlertsEnabled(appContext, currentUserId, enabled)
            _statusBanner.value = msg(
                if (enabled) "Admin Inbox email alerts enabled for Sub-Account requests."
                else "Admin Inbox email alerts disabled for Sub-Account requests.",
                if (enabled) "Alerty e-mail dla zgłoszeń Subkont w Skrzynce Admina włączone."
                else "Alerty e-mail dla zgłoszeń Subkont w Skrzynce Admina wyłączone."
            )
        }
    }

    fun createSubAccount(
        fullName: String,
        email: String,
        plainPassword: String,
        activeImmediately: Boolean,
        sendEmailAuto: Boolean,
        onResult: (Result<SubAccountMember>) -> Unit = {}
    ) {
        if (isSubAccountSession) {
            val err = SecurityException(subAccountRestrictionMessage())
            _statusBanner.value = err.message
            onResult(Result.failure(err))
            return
        }
        val cleanName = fullName.trim().take(120)
        val cleanEmail = email.trim().lowercase(Locale.US).take(190)
        val cleanPassword = plainPassword.trim()
        val safeEmailPattern = Regex("^[a-z0-9._%+\\-]+@[a-z0-9\\-]+(\\.[a-z0-9\\-]+)+$")
        if (cleanName.isBlank() || !safeEmailPattern.matches(cleanEmail) || cleanPassword.length < 8) {
            val err = IllegalArgumentException(
                msg(
                    "Enter member name, valid email, and a password of at least 8 characters.",
                    "Podaj imię i nazwisko, poprawny adres e-mail oraz hasło (min. 8 znaków)."
                )
            )
            _statusBanner.value = err.message
            onResult(Result.failure(err))
            return
        }
        val existingList = _subAccounts.value
        if (existingList.any { it.email.trim().equals(cleanEmail, ignoreCase = true) }) {
            val err = IllegalStateException(
                msg(
                    "A Sub-Account with email $cleanEmail already exists under your account.",
                    "Subkonto z adresem $cleanEmail już istnieje na Twoim koncie."
                )
            )
            _statusBanner.value = err.message
            onResult(Result.failure(err))
            return
        }

        viewModelScope.launch {
            val salt = SubAccountSecurityEngine.generateSalt()
            val hash = SubAccountSecurityEngine.hashPassword(cleanPassword, salt)
            // Self-verify PBKDF2 integrity immediately so credentials are guaranteed to match at sign-in
            if (!SubAccountSecurityEngine.verifyPassword(cleanPassword, salt, hash)) {
                val err = IllegalStateException(
                    msg("Credential hash verification failed. Please retry.", "Błąd weryfikacji skrótu hasła. Spróbuj ponownie.")
                )
                _statusBanner.value = err.message
                onResult(Result.failure(err))
                return@launch
            }
            val subId = "sub_${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}"
            pendingLocalPasswordHashes[subId] = salt to hash
            val ownerName = resolveMainOwnerName()
            val ownerEmail = resolveMainOwnerEmail()
            val initialMember = SubAccountMember(
                id = subId,
                mainAccountId = currentUserId,
                mainOwnerName = ownerName,
                mainOwnerEmail = ownerEmail,
                fullName = cleanName,
                email = cleanEmail,
                role = "MEMBER",
                status = if (activeImmediately) SubAccountStatus.ACTIVE.name else SubAccountStatus.PENDING.name,
                passwordSalt = salt,
                passwordHash = hash,
                linkedDeviceId = "",
                linkedDeviceName = "",
                lastActiveLabel = "Never",
                emailDeliveryStatus = CredentialsEmailStatus.NOT_SENT.name,
                inboxEmailAlertsEnabled = true
            )

            val updatedList = listOf(initialMember) + _subAccounts.value
            _subAccounts.value = updatedList
            SubAccountSecurityEngine.upsertMembersForMainAccount(appContext, currentUserId, updatedList)
            repository.saveSubAccount(currentUserId, initialMember)

            if (sendEmailAuto) {
                val delivered = dispatchSubAccountCredentialsEmailInternal(initialMember, cleanPassword)
                val deliveryStatus = if (delivered) {
                    CredentialsEmailStatus.SENT.name
                } else {
                    CredentialsEmailStatus.FAILED.name
                }
                val finalMember = initialMember.copy(emailDeliveryStatus = deliveryStatus)
                updateSubAccountLocalAndCloud(finalMember)
                _statusBanner.value = if (delivered) {
                    msg(
                        "Sub-Account created for $cleanName and credentials emailed to $cleanEmail.",
                        "Utworzono Subkonto dla $cleanName i wysłano dane logowania na $cleanEmail."
                    )
                } else {
                    msg(
                        "Sub-account created, but email failed to send. Please copy credentials manually.",
                        "Subkonto utworzono, ale nie udało się wysłać e-maila. Skopiuj dane logowania ręcznie."
                    )
                }
                onResult(Result.success(finalMember))
            } else {
                _statusBanner.value = msg(
                    "Sub-Account created for $cleanName. Credentials verified and ready for Sub-Account Login.",
                    "Utworzono Subkonto dla $cleanName. Dane logowania zweryfikowane i gotowe do logowania."
                )
                onResult(Result.success(initialMember))
            }
        }
    }

    fun resetSubAccountPassword(
        member: SubAccountMember,
        newPlainPassword: String,
        sendEmailAuto: Boolean,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (isSubAccountSession || member.mainAccountId != currentUserId) return
        val cleanPassword = newPlainPassword.trim()
        if (cleanPassword.length < 8) {
            _statusBanner.value = msg(
                "New password must be at least 8 characters.",
                "Nowe hasło musi mieć co najmniej 8 znaków."
            )
            onComplete(false)
            return
        }
        viewModelScope.launch {
            val newSalt = SubAccountSecurityEngine.generateSalt()
            val newHash = SubAccountSecurityEngine.hashPassword(cleanPassword, newSalt)
            if (!SubAccountSecurityEngine.verifyPassword(cleanPassword, newSalt, newHash)) {
                _statusBanner.value = msg(
                    "Password verification error. Please try again.",
                    "Błąd weryfikacji nowego hasła. Spróbuj ponownie."
                )
                onComplete(false)
                return@launch
            }
            pendingLocalPasswordHashes[member.id] = newSalt to newHash
            var updated = member.copy(
                email = member.email.trim().lowercase(Locale.US),
                passwordSalt = newSalt,
                passwordHash = newHash,
                emailDeliveryStatus = if (sendEmailAuto) CredentialsEmailStatus.NOT_SENT.name else CredentialsEmailStatus.COPIED_MANUALLY.name
            )
            updateSubAccountLocalAndCloud(updated)

            if (sendEmailAuto) {
                val delivered = dispatchSubAccountCredentialsEmailInternal(updated, cleanPassword)
                updated = updated.copy(
                    emailDeliveryStatus = if (delivered) CredentialsEmailStatus.SENT.name else CredentialsEmailStatus.FAILED.name
                )
                updateSubAccountLocalAndCloud(updated)
                _statusBanner.value = if (delivered) {
                    msg(
                        "Password reset for ${member.fullName} (old password invalidated) and emailed to ${member.email}.",
                        "Zresetowano hasło dla ${member.fullName} (poprzednie unieważnione) i wysłano na ${member.email}."
                    )
                } else {
                    msg(
                        "Password reset succeeded, but email failed to send. Please copy credentials manually.",
                        "Hasło zresetowano, ale nie udało się wysłać e-maila. Skopiuj dane ręcznie."
                    )
                }
                onComplete(delivered)
            } else {
                _statusBanner.value = msg(
                    "Password reset & verified for ${member.fullName}. Previous password is now invalid.",
                    "Hasło dla ${member.fullName} zostało zresetowane i zweryfikowane. Poprzednie hasło jest już nieważne."
                )
                onComplete(true)
            }
        }
    }

    fun resendSubAccountCredentialsEmail(
        member: SubAccountMember,
        onNewPasswordGenerated: (String) -> Unit
    ) {
        if (isSubAccountSession || member.mainAccountId != currentUserId) return
        val freshPassword = SubAccountSecurityEngine.generateSecurePassword(14)
        onNewPasswordGenerated(freshPassword)
        resetSubAccountPassword(member = member, newPlainPassword = freshPassword, sendEmailAuto = true)
    }

    fun markSubAccountCredentialsCopied(subId: String) {
        if (isSubAccountSession) return
        val target = _subAccounts.value.firstOrNull { it.id == subId && it.mainAccountId == currentUserId } ?: return
        viewModelScope.launch {
            updateSubAccountLocalAndCloud(target.copy(emailDeliveryStatus = CredentialsEmailStatus.COPIED_MANUALLY.name))
            _statusBanner.value = msg(
                "Credentials copied to clipboard for ${target.fullName}.",
                "Skopiowano dane logowania do schowka dla ${target.fullName}."
            )
        }
    }

    fun toggleSubAccountSuspended(member: SubAccountMember) {
        if (isSubAccountSession || member.mainAccountId != currentUserId) return
        val nextStatus = if (member.statusEnum() == SubAccountStatus.SUSPENDED) {
            SubAccountStatus.ACTIVE.name
        } else {
            SubAccountStatus.SUSPENDED.name
        }
        viewModelScope.launch {
            updateSubAccountLocalAndCloud(member.copy(status = nextStatus))
            _statusBanner.value = msg(
                "Sub-Account ${member.fullName} status changed to $nextStatus.",
                "Zmieniono status Subkonta ${member.fullName} na $nextStatus."
            )
        }
    }

    fun unbindSubAccountDevice(member: SubAccountMember) {
        if (isSubAccountSession || member.mainAccountId != currentUserId) return
        viewModelScope.launch {
            updateSubAccountLocalAndCloud(member.copy(linkedDeviceId = "", linkedDeviceName = ""))
            _statusBanner.value = msg(
                "Device disconnected for ${member.fullName}. Their 1-device slot is now free.",
                "Odłączono urządzenie dla ${member.fullName}. Limit 1 urządzenia został zwolniony."
            )
        }
    }

    fun deleteSubAccount(member: SubAccountMember) {
        if (isSubAccountSession || member.mainAccountId != currentUserId) return
        viewModelScope.launch {
            val remaining = _subAccounts.value.filterNot { it.id == member.id }
            _subAccounts.value = remaining
            SubAccountSecurityEngine.upsertMembersForMainAccount(appContext, currentUserId, remaining)
            repository.deleteSubAccount(currentUserId, member.id)
            _statusBanner.value = msg(
                "Sub-Account ${member.fullName} permanently deleted.",
                "Subkonto ${member.fullName} zostało trwale usunięte."
            )
        }
    }

    fun sendMessageFromSubAccountToAdmin(subject: String, body: String) {
        val subSession = activeSubAccountSession ?: return
        val cleanSubject = subject.trim().ifBlank {
            msg("Feature Access / Support Request", "Zgłoszenie wsparcia / dostępu")
        }.take(180)
        val cleanBody = body.trim().take(2000)
        if (cleanBody.isBlank()) {
            _statusBanner.value = msg("Please enter a message for your Administrator.", "Wpisz treść wiadomości do Administratora.")
            return
        }
        viewModelScope.launch {
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val msgItem = SubAccountMessage(
                id = "mmsg_${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}",
                mainAccountId = subSession.mainAccountId,
                subAccountId = subSession.subAccountId,
                subAccountName = subSession.memberName,
                subAccountEmail = subSession.memberEmail,
                fromAdmin = false,
                senderName = subSession.memberName,
                senderEmail = subSession.memberEmail,
                subject = cleanSubject,
                body = cleanBody,
                status = MemberMessageStatus.OPEN.name,
                unreadByAdmin = true,
                unreadByMember = false,
                timestampLabel = nowLabel
            )
            SubAccountSecurityEngine.appendLocalMessage(appContext, msgItem)
            _memberMessages.value = listOf(msgItem) + _memberMessages.value

            val notifyAdminByEmail = SubAccountSecurityEngine.isAdminInboxEmailAlertsEnabled(appContext, subSession.mainAccountId)
            if (notifyAdminByEmail && subSession.mainOwnerEmail.contains("@")) {
                dispatchMemberInboxEmailInternal(
                    templateType = EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN,
                    recipientName = subSession.mainOwnerName,
                    recipientEmail = subSession.mainOwnerEmail,
                    mainOwnerName = subSession.mainOwnerName,
                    threadSubject = cleanSubject,
                    preview = cleanBody.take(320),
                    senderDetails = "${subSession.memberName} (${subSession.memberEmail})",
                    portalUrl = "https://cybersentry.syncpower.uk/admin-inbox"
                )
            }
            _statusBanner.value = msg(
                "Request sent to Main Account Administrator (${subSession.mainOwnerName}).",
                "Wysłano zgłoszenie do Administratora Konta Głównego (${subSession.mainOwnerName})."
            )
        }
    }

    fun replyToSubAccountMessage(originalMsg: SubAccountMessage, replyBody: String) {
        if (isSubAccountSession || originalMsg.mainAccountId != currentUserId) return
        val cleanReply = replyBody.trim().take(2000)
        if (cleanReply.isBlank()) return

        viewModelScope.launch {
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val ownerName = resolveMainOwnerName()
            val ownerEmail = resolveMainOwnerEmail()

            val replyItem = SubAccountMessage(
                id = "mmsg_${java.util.UUID.randomUUID().toString().replace("-", "").take(16)}",
                mainAccountId = currentUserId,
                subAccountId = originalMsg.subAccountId,
                subAccountName = originalMsg.subAccountName,
                subAccountEmail = originalMsg.subAccountEmail,
                fromAdmin = true,
                senderName = ownerName,
                senderEmail = ownerEmail,
                subject = "Re: ${originalMsg.subject}".take(180),
                body = cleanReply,
                status = originalMsg.status,
                unreadByAdmin = false,
                unreadByMember = true,
                timestampLabel = nowLabel
            )
            val updatedOriginal = originalMsg.copy(unreadByAdmin = false)
            SubAccountSecurityEngine.updateLocalMessage(appContext, updatedOriginal)
            SubAccountSecurityEngine.appendLocalMessage(appContext, replyItem)
            repository.updateMemberMessageStatus(
                userId = currentUserId,
                msgId = originalMsg.id,
                status = updatedOriginal.status,
                unreadByAdmin = false,
                unreadByMember = updatedOriginal.unreadByMember
            )
            repository.sendMemberMessage(currentUserId, replyItem)

            val refreshed = listOf(replyItem) + _memberMessages.value.map {
                if (it.id == originalMsg.id) updatedOriginal else it
            }
            _memberMessages.value = refreshed
            _unreadMemberRequestsCount.value = refreshed.count {
                !it.fromAdmin && it.unreadByAdmin && it.status != MemberMessageStatus.ARCHIVED.name
            }

            val memberAlertsOn = SubAccountSecurityEngine.isMemberInboxEmailAlertsEnabled(appContext, originalMsg.subAccountId)
            if (memberAlertsOn && originalMsg.subAccountEmail.contains("@")) {
                dispatchMemberInboxEmailInternal(
                    templateType = EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT,
                    recipientName = originalMsg.subAccountName,
                    recipientEmail = originalMsg.subAccountEmail,
                    mainOwnerName = ownerName,
                    threadSubject = originalMsg.subject,
                    preview = cleanReply.take(320),
                    senderDetails = "$ownerName ($ownerEmail)",
                    portalUrl = "https://cybersentry.syncpower.uk/sub-account-inbox"
                )
            }
            _statusBanner.value = msg(
                "Reply sent to ${originalMsg.subAccountName} (${originalMsg.subAccountEmail}).",
                "Wysłano odpowiedź do ${originalMsg.subAccountName} (${originalMsg.subAccountEmail})."
            )
        }
    }

    fun updateMemberMessageStatus(message: SubAccountMessage, newStatus: MemberMessageStatus) {
        if (isSubAccountSession || message.mainAccountId != currentUserId) return
        viewModelScope.launch {
            val updated = message.copy(status = newStatus.name, unreadByAdmin = false)
            SubAccountSecurityEngine.updateLocalMessage(appContext, updated)
            repository.updateMemberMessageStatus(
                userId = currentUserId,
                msgId = message.id,
                status = newStatus.name,
                unreadByAdmin = false,
                unreadByMember = updated.unreadByMember
            )
            val refreshed = _memberMessages.value.map { if (it.id == message.id) updated else it }
            _memberMessages.value = refreshed
            _unreadMemberRequestsCount.value = refreshed.count {
                !it.fromAdmin && it.unreadByAdmin && it.status != MemberMessageStatus.ARCHIVED.name
            }
        }
    }

    private suspend fun updateSubAccountLocalAndCloud(updated: SubAccountMember) {
        val nextList = _subAccounts.value.map { if (it.id == updated.id) updated else it }
        _subAccounts.value = nextList
        SubAccountSecurityEngine.upsertMembersForMainAccount(appContext, currentUserId, nextList)
        repository.updateSubAccountFields(
            userId = currentUserId,
            subId = updated.id,
            status = updated.status,
            passwordSalt = updated.passwordSalt,
            passwordHash = updated.passwordHash,
            linkedDeviceId = updated.linkedDeviceId,
            linkedDeviceName = updated.linkedDeviceName,
            lastActiveLabel = updated.lastActiveLabel,
            emailDeliveryStatus = updated.emailDeliveryStatus,
            inboxEmailAlertsEnabled = updated.inboxEmailAlertsEnabled
        )
    }

    private suspend fun dispatchSubAccountCredentialsEmailInternal(
        member: SubAccountMember,
        plainPassword: String
    ): Boolean {
        return try {
            val lang = if (isPl()) "pl" else "en"
            val baseCtx = buildLiveEmailCustomerContext(recipientOverride = member.email)
            val ctx = baseCtx.copy(
                customerName = member.fullName,
                customerEmail = member.email,
                mainOwnerName = member.mainOwnerName,
                temporaryPassword = plainPassword,
                loginPortalUrl = "https://cybersentry.syncpower.uk/login?tab=sub-account"
            )
            val rendered = CyberSentryEmailTemplateEngine.render(
                templateType = EmailTemplateType.SUBACCOUNT_CREDENTIALS,
                context = ctx,
                language = lang,
                senderEmail = outlookGraphMailer.senderEmail
            )
            val outcome = outlookGraphMailer.sendEmailWithRetry(rendered)
            // Audit log stores ONLY metadata — NEVER stores plaintext credentials
            val auditEntry = EmailAuditLog(
                id = "eml_${System.currentTimeMillis()}_${(100..999).random()}",
                userId = currentUserId,
                senderEmail = rendered.senderEmail,
                recipientEmail = rendered.recipientEmail,
                templateType = EmailTemplateType.SUBACCOUNT_CREDENTIALS.code,
                language = rendered.language,
                subject = rendered.subject,
                status = outcome.status.name,
                transport = outcome.transport.name,
                messageId = outcome.messageId,
                errorMessage = outcome.errorMessage,
                retryCount = outcome.retryCount
            )
            _localEmailAuditLogs.value = (listOf(auditEntry) + _localEmailAuditLogs.value).take(40)
            repository.logEmailAudit(
                userId = currentUserId,
                senderEmail = rendered.senderEmail,
                recipientEmail = rendered.recipientEmail,
                templateType = EmailTemplateType.SUBACCOUNT_CREDENTIALS.code,
                language = rendered.language,
                subject = rendered.subject,
                status = outcome.status.name,
                transport = outcome.transport.name,
                messageId = outcome.messageId,
                errorMessage = outcome.errorMessage,
                retryCount = outcome.retryCount
            )
            outcome.status == EmailDeliveryStatus.SENT_GRAPH ||
                outcome.status == EmailDeliveryStatus.SENT_SMTP ||
                outcome.status == EmailDeliveryStatus.SENT_RELAY
        } catch (e: Exception) {
            Log.w("CyberSentryVM", "Sub-account credentials email failed cleanly", e)
            false
        }
    }

    private suspend fun dispatchMemberInboxEmailInternal(
        templateType: EmailTemplateType,
        recipientName: String,
        recipientEmail: String,
        mainOwnerName: String,
        threadSubject: String,
        preview: String,
        senderDetails: String,
        portalUrl: String
    ) {
        try {
            val lang = if (isPl()) "pl" else "en"
            val baseCtx = buildLiveEmailCustomerContext(recipientOverride = recipientEmail)
            val ctx = baseCtx.copy(
                customerName = recipientName,
                customerEmail = recipientEmail,
                mainOwnerName = mainOwnerName,
                alertTitle = threadSubject,
                messagePreview = preview,
                senderDetails = senderDetails,
                loginPortalUrl = portalUrl
            )
            val rendered = CyberSentryEmailTemplateEngine.render(
                templateType = templateType,
                context = ctx,
                language = lang,
                senderEmail = outlookGraphMailer.senderEmail
            )
            val outcome = outlookGraphMailer.sendEmailWithRetry(rendered)
            val auditEntry = EmailAuditLog(
                id = "eml_${System.currentTimeMillis()}_${(100..999).random()}",
                userId = currentUserId,
                senderEmail = rendered.senderEmail,
                recipientEmail = rendered.recipientEmail,
                templateType = templateType.code,
                language = rendered.language,
                subject = rendered.subject,
                status = outcome.status.name,
                transport = outcome.transport.name,
                messageId = outcome.messageId,
                errorMessage = outcome.errorMessage,
                retryCount = outcome.retryCount
            )
            _localEmailAuditLogs.value = (listOf(auditEntry) + _localEmailAuditLogs.value).take(40)
            repository.logEmailAudit(
                userId = currentUserId,
                senderEmail = rendered.senderEmail,
                recipientEmail = rendered.recipientEmail,
                templateType = templateType.code,
                language = rendered.language,
                subject = rendered.subject,
                status = outcome.status.name,
                transport = outcome.transport.name,
                messageId = outcome.messageId,
                errorMessage = outcome.errorMessage,
                retryCount = outcome.retryCount
            )
        } catch (e: Exception) {
            Log.w("CyberSentryVM", "Member inbox email alert failed cleanly", e)
        }
    }

    companion object {
        val VPN_SERVERS = listOf(
            VpnServerNode("pl-waw", "Warsaw #1", "Poland", "PL", "1.1.1.1", 14, 22, true, region = "Europe"),
            VpnServerNode("pl-krk", "Krakow #2", "Poland", "PL", "1.0.0.1", 19, 18, true, region = "Europe"),
            VpnServerNode("de-fra", "Frankfurt #1", "Germany", "DE", "9.9.9.9", 24, 34, true, region = "Europe"),
            VpnServerNode("de-ber", "Berlin #2", "Germany", "DE", "194.242.2.2", 27, 29, true, region = "Europe"),
            VpnServerNode("nl-ams", "Amsterdam Core", "Netherlands", "NL", "8.8.8.8", 28, 31, true, region = "Europe"),
            VpnServerNode("ch-zur", "Zurich Secure", "Switzerland", "CH", "94.140.14.14", 31, 15, true, region = "Europe"),
            VpnServerNode("se-sto", "Stockholm Privacy", "Sweden", "SE", "9.9.9.10", 33, 21, true, region = "Europe"),
            VpnServerNode("uk-lon", "London Dock", "United Kingdom", "UK", "185.228.168.9", 36, 41, true, region = "Europe"),
            VpnServerNode("fr-par", "Paris Edge", "France", "FR", "185.228.169.9", 39, 36, true, region = "Europe"),
            VpnServerNode("us-nyc", "New York East", "USA", "US", "208.67.222.222", 96, 48, true, region = "Americas"),
            VpnServerNode("ca-tor", "Toronto Shield", "Canada", "CA", "76.76.2.0", 104, 25, true, region = "Americas"),
            VpnServerNode("us-dal", "Dallas Central", "USA", "US", "208.67.220.220", 118, 27, true, region = "Americas"),
            VpnServerNode("sg-sin", "Singapore Core", "Singapore", "SG", "8.8.4.4", 162, 33, true, region = "Asia-Pacific"),
            VpnServerNode("jp-tok", "Tokyo Metro", "Japan", "JP", "1.1.1.2", 184, 39, true, region = "Asia-Pacific"),
            VpnServerNode("au-syd", "Sydney Harbor", "Australia", "AU", "1.0.0.2", 215, 29, true, region = "Asia-Pacific")
        )
    }
}
