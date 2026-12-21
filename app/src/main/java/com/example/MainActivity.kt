package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.firebase.CyberSentryRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOut
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.CyberNavDestination
import com.example.data.model.LayoutFormFactor
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThreatActionStatus
import com.example.security.SubAccountSecurityEngine
import com.example.ui.components.AppPinLockOverlay
import com.example.ui.components.FlashAlarmOverlay
import com.example.ui.components.HologramSecurityReportDialog
import com.example.ui.components.NotificationsCenterDialog
import com.example.ui.components.PreloaderSplashOverlay
import com.example.ui.components.RemoteLockOverlay
import com.example.ui.components.UpdateSuccessDialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguageStore
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.components.LegalComplianceDialog
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AccountBillingScreen
import com.example.ui.screens.AiAdvisorScreen
import com.example.ui.screens.AntiTheftScreen
import com.example.ui.screens.AntivirusPanelScreen
import com.example.ui.screens.AppFirewallScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CloudPcSyncScreen
import com.example.ui.screens.CredentialBreachScreen
import com.example.ui.screens.CyberDiscoverScreen
import com.example.ui.screens.CyberSentryMarketScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DesktopProtectionScreen
import com.example.ui.screens.PcWorkstationDashboard
import com.example.ui.screens.FamilySafetyScreen
import com.example.ui.screens.GuestBasicDashboard
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.NetworkMonitorScreen
import com.example.ui.screens.ObdDiagnosticsScreen
import com.example.ui.screens.PhishingScannerScreen
import com.example.ui.screens.ProtectionVpnScreen
import com.example.ui.screens.ScannedFilesScreen
import com.example.ui.screens.ThreatMapScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.WifiSecurityScreen
import com.example.ui.theme.BrandHudFontFamily
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberSentryTheme
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.CyberSentryViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            CyberSentryTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val languageStore = remember(context) { LanguageStore(context) }
    var appLanguage by remember { mutableStateOf(languageStore.getLanguage()) }

    val onChangeLanguage: (AppLanguage) -> Unit = { newLang ->
        appLanguage = newLang
        languageStore.setLanguage(newLang)
    }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var forceGuestMode by remember { mutableStateOf(false) }
    var userExplicitlySignedOut by remember { mutableStateOf(false) }
    var activeSubAccountSession by remember {
        mutableStateOf(SubAccountSecurityEngine.loadActiveSession(context))
    }
    var refreshTrigger by remember { mutableStateOf(0) }
    val user = currentUser

    LaunchedEffect(user?.uid) {
        if (user != null) {
            forceGuestMode = false
            userExplicitlySignedOut = false
            if (activeSubAccountSession != null) {
                SubAccountSecurityEngine.clearActiveSession(context)
                activeSubAccountSession = null
            }
        }
    }

    var showPreloader by rememberSaveable { mutableStateOf(true) }
    var pendingOptionalRegPassword by remember { mutableStateOf("") }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalStrings provides stringsFor(appLanguage)
    ) {
        CyberSentryTheme(isPolish = appLanguage == AppLanguage.PL) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (user == null && !forceGuestMode && activeSubAccountSession == null) {
                AuthScreen(
                    credentialManager = credentialManager,
                    skipAutoSignIn = userExplicitlySignedOut,
                    onAuthSuccess = {
                        forceGuestMode = false
                        userExplicitlySignedOut = false
                        activeSubAccountSession = null
                        refreshTrigger++
                    },
                    onSubAccountAuthSuccess = { session ->
                        forceGuestMode = false
                        activeSubAccountSession = session
                        refreshTrigger++
                    },
                    onOptionalRegistrationPassword = { pwd ->
                        pendingOptionalRegPassword = pwd
                    },
                    onContinueGuest = { forceGuestMode = true },
                    onToggleLanguage = {
                        onChangeLanguage(if (appLanguage == AppLanguage.PL) AppLanguage.EN else AppLanguage.PL)
                    }
                )
            } else {
                val subSession = activeSubAccountSession
                val uid = subSession?.subAccountId ?: user?.uid ?: "guest_user_local"
                val email = subSession?.memberEmail ?: user?.email.orEmpty().ifBlank { "guest@cybersentry.local" }
                key(uid, refreshTrigger) {
                    CyberSentryShell(
                        currentUserId = uid,
                        userEmail = email,
                        isGuestMode = (user == null && subSession == null),
                        activeSubAccountSession = subSession,
                        pendingOptionalRegistrationPassword = if (subSession == null && user != null) pendingOptionalRegPassword else "",
                        onConsumePendingRegistrationPassword = { pendingOptionalRegPassword = "" },
                        onOpenAuth = {
                            pendingOptionalRegPassword = ""
                            if (subSession != null) {
                                SubAccountSecurityEngine.clearActiveSession(context)
                                activeSubAccountSession = null
                            }
                            userExplicitlySignedOut = true
                            forceGuestMode = false
                        },
                        onSignOutDone = {
                            pendingOptionalRegPassword = ""
                            if (subSession != null) {
                                SubAccountSecurityEngine.clearActiveSession(context)
                                activeSubAccountSession = null
                            }
                            userExplicitlySignedOut = true
                            forceGuestMode = false
                        },
                        onSubAccountLogout = {
                            pendingOptionalRegPassword = ""
                            SubAccountSecurityEngine.clearActiveSession(context)
                            activeSubAccountSession = null
                            userExplicitlySignedOut = true
                            forceGuestMode = false
                            refreshTrigger++
                        },
                        onChangeLanguage = onChangeLanguage
                    )
                }
            }

            if (showPreloader) {
                PreloaderSplashOverlay(
                    onFinished = { showPreloader = false }
                )
            }
        }
        }
    }
}

data class NavTabItem(
    val destination: CyberNavDestination,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberSentryShell(
    currentUserId: String,
    userEmail: String,
    isGuestMode: Boolean,
    activeSubAccountSession: ActiveSubAccountSession? = null,
    pendingOptionalRegistrationPassword: String = "",
    onConsumePendingRegistrationPassword: () -> Unit = {},
    onOpenAuth: () -> Unit,
    onSignOutDone: () -> Unit,
    onSubAccountLogout: () -> Unit = {},
    onChangeLanguage: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalStrings.current
    val currentLanguage = LocalAppLanguage.current
    val isSubAccountMode = activeSubAccountSession != null
    var showLangMenu by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }
    var legalDialogIsTerms by remember { mutableStateOf(false) }

    val viewModel: CyberSentryViewModel = viewModel(
        key = activeSubAccountSession?.subAccountId ?: currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CyberSentryViewModel(
                    repository = CyberSentryRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    appContext = app.applicationContext,
                    activeSubAccountSession = activeSubAccountSession
                )
            }
        }
    )

    LaunchedEffect(currentUserId, pendingOptionalRegistrationPassword) {
        if (!isSubAccountMode && !isGuestMode && pendingOptionalRegistrationPassword.isNotBlank()) {
            val pwd = pendingOptionalRegistrationPassword
            onConsumePendingRegistrationPassword()
            viewModel.setPendingRegistrationPassword(pwd)
            viewModel.applyPendingRegistrationPasswordIfNeeded()
        }
    }

    val selectedDest by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val formFactorOverride by viewModel.formFactorOverride.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val showHologramReport by viewModel.showHologramReport.collectAsStateWithLifecycle()
    val protectionToken by viewModel.protectionToken.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val appAudits by viewModel.appAudits.collectAsStateWithLifecycle()
    val scanInProgress by viewModel.scanInProgress.collectAsStateWithLifecycle()
    val scanProgress by viewModel.scanProgress.collectAsStateWithLifecycle()
    val lastFileScan by viewModel.lastFileScan.collectAsStateWithLifecycle()
    val lastUrlScan by viewModel.lastUrlScan.collectAsStateWithLifecycle()
    val vpnServers by viewModel.vpnServers.collectAsStateWithLifecycle()
    val vpnProbing by viewModel.vpnProbing.collectAsStateWithLifecycle()
    val selectedVpnServer by viewModel.selectedVpnServer.collectAsStateWithLifecycle()
    val vpnConnected by viewModel.vpnConnected.collectAsStateWithLifecycle()
    val vpnConnectedCity by viewModel.vpnConnectedCity.collectAsStateWithLifecycle()
    val vpnConfig by viewModel.vpnConfig.collectAsStateWithLifecycle()
    val vpnLiveMetrics by viewModel.vpnLiveMetrics.collectAsStateWithLifecycle()
    val meshPeers by viewModel.meshPeers.collectAsStateWithLifecycle()
    val homeRouterProbing by viewModel.homeRouterProbing.collectAsStateWithLifecycle()
    val homeRouterPingMs by viewModel.homeRouterPingMs.collectAsStateWithLifecycle()
    val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
    val systemChanges by viewModel.systemChanges.collectAsStateWithLifecycle()
    val liveLocation by viewModel.liveLocation.collectAsStateWithLifecycle()
    val selectedFindMyDeviceId by viewModel.selectedFindMyDeviceId.collectAsStateWithLifecycle()
    val remoteLockOverlayActive by viewModel.remoteLockOverlayActive.collectAsStateWithLifecycle()
    val findMySoundActive by viewModel.findMySoundActive.collectAsStateWithLifecycle()
    val lastFindMyPhotoUri by viewModel.lastFindMyPhotoUri.collectAsStateWithLifecycle()
    val lastFindMyVideoUri by viewModel.lastFindMyVideoUri.collectAsStateWithLifecycle()
    val darkWebBreachReport by viewModel.darkWebBreachReport.collectAsStateWithLifecycle()
    val pendingShareInvoiceIntent by viewModel.pendingShareInvoiceIntent.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val showNotificationsSheet by viewModel.showNotificationsSheet.collectAsStateWithLifecycle()
    val pcTools by viewModel.pcTools.collectAsStateWithLifecycle()
    val terminalTarget by viewModel.terminalTarget.collectAsStateWithLifecycle()
    val terminalLogs by viewModel.terminalLogs.collectAsStateWithLifecycle()
    val terminalBusy by viewModel.terminalBusy.collectAsStateWithLifecycle()
    val updateSuccessBanner by viewModel.updateSuccessBanner.collectAsStateWithLifecycle()
    val scheduledFrequency by viewModel.scheduledFrequency.collectAsStateWithLifecycle()
    val scheduledLastRun by viewModel.scheduledLastRun.collectAsStateWithLifecycle()
    val failedAttempts by viewModel.failedAttempts.collectAsStateWithLifecycle()
    val flashAlarmActive by viewModel.flashAlarmActive.collectAsStateWithLifecycle()
    val lastIntruderPhotoUri by viewModel.lastIntruderPhotoUri.collectAsStateWithLifecycle()
    val pendingEmailIntent by viewModel.pendingEmailIntent.collectAsStateWithLifecycle()
    val vaultBusy by viewModel.vaultBusy.collectAsStateWithLifecycle()
    val emergencyPin by viewModel.emergencyPin.collectAsStateWithLifecycle()
    val standardPin by viewModel.standardPin.collectAsStateWithLifecycle()
    val standardPassword by viewModel.standardPassword.collectAsStateWithLifecycle()
    val standardPattern by viewModel.standardPattern.collectAsStateWithLifecycle()
    val systemUpdateProgress by viewModel.systemUpdateProgress.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val devicesState by viewModel.devicesState.collectAsStateWithLifecycle()
    val parentalPolicies by viewModel.parentalPolicies.collectAsStateWithLifecycle()
    val lastSentVerificationCode by viewModel.lastSentVerificationCode.collectAsStateWithLifecycle()
    val emailVerificationConfirmed by viewModel.emailVerificationConfirmed.collectAsStateWithLifecycle()
    val threatsState by viewModel.threatsState.collectAsStateWithLifecycle()
    val accountsState by viewModel.accountsState.collectAsStateWithLifecycle()
    val vaultFilesState by viewModel.vaultFilesState.collectAsStateWithLifecycle()
    val vaultCredentials by viewModel.vaultCredentials.collectAsStateWithLifecycle()
    val scannedFilesState by viewModel.scannedFilesState.collectAsStateWithLifecycle()
    val scannedFiles = (scannedFilesState as? UiState.Success)?.data.orEmpty()
    val intruderLogsState by viewModel.intruderLogsState.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoicesState.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val aiBusy by viewModel.aiBusy.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val pendingAgentBillingConsent by viewModel.pendingAgentBillingConsent.collectAsStateWithLifecycle()
    val dailyBriefDeliveredToday by viewModel.dailyBriefDeliveredToday.collectAsStateWithLifecycle()
    val selectedPlatformHubOs by viewModel.selectedPlatformHubOs.collectAsStateWithLifecycle()
    val pendingAiRepairPdfIntent by viewModel.pendingAiRepairPdfIntent.collectAsStateWithLifecycle()
    val pendingSupportEmailIntent by viewModel.pendingSupportEmailIntent.collectAsStateWithLifecycle()
    val paymentReminderState by viewModel.paymentReminderState.collectAsStateWithLifecycle()
    val appPinEnabled by viewModel.appPinEnabled.collectAsStateWithLifecycle()
    val appPinLocked by viewModel.appPinLocked.collectAsStateWithLifecycle()
    val membershipKey by viewModel.membershipKey.collectAsStateWithLifecycle()
    val inboxMessages by viewModel.inboxMessages.collectAsStateWithLifecycle()
    val tvBroadcastConfig by viewModel.tvBroadcastConfig.collectAsStateWithLifecycle()
    val tvStudioItems by viewModel.tvStudioItems.collectAsStateWithLifecycle()
    val adminPayoutConfig by viewModel.adminPayoutConfig.collectAsStateWithLifecycle()
    val publicCheckoutConfig by viewModel.publicCheckoutConfig.collectAsStateWithLifecycle()
    val pendingRegistrationPaidTier by viewModel.pendingRegistrationPaidTier.collectAsStateWithLifecycle()
    val pendingRegistrationGateway by viewModel.pendingRegistrationGateway.collectAsStateWithLifecycle()
    val emailAuditLogs by viewModel.emailAuditLogs.collectAsStateWithLifecycle()
    val graphHealthState by viewModel.graphHealthState.collectAsStateWithLifecycle()
    val emailDispatchBusy by viewModel.emailDispatchBusy.collectAsStateWithLifecycle()
    val subAccounts by viewModel.subAccounts.collectAsStateWithLifecycle()
    val memberMessages by viewModel.memberMessages.collectAsStateWithLifecycle()
    val unreadMemberRequestsCount by viewModel.unreadMemberRequestsCount.collectAsStateWithLifecycle()
    val inboxEmailAlertsEnabled by viewModel.inboxEmailAlertsEnabled.collectAsStateWithLifecycle()
    val desktopManifest by viewModel.desktopManifest.collectAsStateWithLifecycle()
    val desktopDeltaReport by viewModel.desktopDeltaReport.collectAsStateWithLifecycle()
    val lastDesktopDeltaApply by viewModel.lastDesktopDeltaApply.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedDest != CyberNavDestination.DASHBOARD) {
        viewModel.selectDestination(CyberNavDestination.DASHBOARD)
    }

    val profile = (profileState as? UiState.Success)?.data
    val devices = (devicesState as? UiState.Success)?.data.orEmpty()
    val threats = (threatsState as? UiState.Success)?.data.orEmpty()
    val accounts = (accountsState as? UiState.Success)?.data.orEmpty()
    val vaultFiles = (vaultFilesState as? UiState.Success)?.data.orEmpty()
    val intruderLogs = (intruderLogsState as? UiState.Success)?.data.orEmpty()
    val invoices = (invoicesState as? UiState.Success)?.data.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startVpnTunnel()
        }
    }

    val requestVpnConnect: () -> Unit = {
        val prepIntent = VpnService.prepare(context)
        if (prepIntent != null) {
            vpnPermissionLauncher.launch(prepIntent)
        } else {
            viewModel.startVpnTunnel()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissionsAndSystemChanges()
    }

    LaunchedEffect(currentLanguage) {
        viewModel.refreshDiagnostics()
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(pendingEmailIntent) {
        val intent = pendingEmailIntent
        if (intent != null) {
            viewModel.clearPendingEmailIntent()
            try {
                context.startActivity(Intent.createChooser(intent, "Send Intruder Alert Email"))
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(pendingShareInvoiceIntent) {
        val shareIntent = pendingShareInvoiceIntent
        if (shareIntent != null) {
            viewModel.clearPendingShareInvoiceIntent()
            try {
                context.startActivity(Intent.createChooser(shareIntent, "Share CyberSentry Invoice PDF"))
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(pendingAiRepairPdfIntent) {
        val pdfIntent = pendingAiRepairPdfIntent
        if (pdfIntent != null) {
            viewModel.consumePendingAiRepairPdfIntent()
            try {
                context.startActivity(Intent.createChooser(pdfIntent, "Share CyberSentry Repair Report PDF"))
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(pendingSupportEmailIntent) {
        val supportIntent = pendingSupportEmailIntent
        if (supportIntent != null) {
            viewModel.clearPendingSupportEmailIntent()
            try {
                context.startActivity(Intent.createChooser(supportIntent, "Send Email to CyberSentry Support"))
            } catch (_: Exception) {
            }
        }
    }

    val allNavItems = listOf(
        NavTabItem(CyberNavDestination.DASHBOARD, strings.navDashboard, strings.navDashboard, Icons.Filled.Dashboard),
        NavTabItem(CyberNavDestination.AI_ADVISOR, if (currentLanguage == AppLanguage.PL) "Doradca AI" else "AI Advisor", "AI", Icons.Filled.AutoAwesome),
        NavTabItem(CyberNavDestination.PROTECTION_VPN, strings.navProtectionVpn, strings.navProtectionVpn, Icons.Filled.VpnLock),
        NavTabItem(CyberNavDestination.ANTIVIRUS_PANEL, strings.navAntivirus, strings.navAntivirus, Icons.Filled.Security),
        NavTabItem(CyberNavDestination.THREAT_MAP, strings.navThreatMap, strings.navThreatMap, Icons.Filled.Public),
        NavTabItem(CyberNavDestination.NETWORK_MONITOR, strings.navNetworkMonitor, strings.navNetworkMonitor, Icons.Filled.NetworkCheck),
        NavTabItem(CyberNavDestination.APP_FIREWALL, strings.navAppFirewall, strings.navAppFirewall, Icons.Filled.Block),
        NavTabItem(CyberNavDestination.PHISHING_SCANNER, strings.navPhishingScanner, strings.navPhishingScanner, Icons.Filled.Phishing),
        NavTabItem(CyberNavDestination.WIFI_SECURITY, if (currentLanguage == AppLanguage.PL) "Bezpieczeństwo Wi-Fi" else "Wi-Fi Security", "Wi-Fi", Icons.Filled.Wifi),
        NavTabItem(CyberNavDestination.CREDENTIAL_BREACH, if (currentLanguage == AppLanguage.PL) "Wycieki Danych" else "Credential Breach", if (currentLanguage == AppLanguage.PL) "Wycieki" else "Breach", Icons.Filled.LockOpen),
        NavTabItem(CyberNavDestination.SCANNED_FILES, strings.navScannedFiles, strings.navScannedFiles, Icons.Filled.FolderOpen),
        NavTabItem(CyberNavDestination.VAULT_AES256, strings.navVault, strings.navVault, Icons.Filled.EnhancedEncryption),
        NavTabItem(CyberNavDestination.ANTI_THEFT, strings.navAntiTheft, strings.navAntiTheft, Icons.Filled.LockPerson),
        NavTabItem(CyberNavDestination.CLOUD_PC_SYNC, strings.navCloudPc, strings.navCloudPc, Icons.Filled.CloudSync),
        NavTabItem(CyberNavDestination.DESKTOP_PROTECTION, if (currentLanguage == AppLanguage.PL) "Desktop Protection (PC)" else "Desktop Protection", "Desktop", Icons.Filled.DesktopWindows),
        NavTabItem(CyberNavDestination.OBD_DIAGNOSTICS, if (currentLanguage == AppLanguage.PL) "Diagnostyka OBD Base" else "OBD Diagnostics", "OBD Base", Icons.Filled.Usb),
        NavTabItem(CyberNavDestination.DIAGNOSTICS, strings.navDiagnostics, strings.navDiagnostics, Icons.Filled.Build),
        NavTabItem(CyberNavDestination.ACCOUNT_BILLING, strings.navAccountBilling, strings.navAccountBilling, Icons.Filled.AccountCircle),
        NavTabItem(CyberNavDestination.INBOX, if (currentLanguage == AppLanguage.PL) "Skrzynka" else "Inbox", if (currentLanguage == AppLanguage.PL) "Skrzynka" else "Inbox", Icons.Filled.Email),
        NavTabItem(CyberNavDestination.CYBER_DISCOVER, if (currentLanguage == AppLanguage.PL) "CyberSentry TV" else "CyberSentry TV", "TV", Icons.Filled.Info),
        NavTabItem(CyberNavDestination.CYBERSENTRY_MARKET, "CyberSentry Market", "Market", Icons.Filled.Storefront),
        NavTabItem(CyberNavDestination.FAMILY_SAFETY, if (currentLanguage == AppLanguage.PL) "Członkowie i Sub-konta" else "Members & Sub-Accounts", if (currentLanguage == AppLanguage.PL) "Członkowie" else "Members", Icons.Filled.FamilyRestroom)
    )
    // Strictly hide billing/subscriptions/main account profile and member management for Sub-Accounts
    val mobileNavItems = if (isSubAccountMode) {
        allNavItems.filter {
            it.destination != CyberNavDestination.ACCOUNT_BILLING &&
                it.destination != CyberNavDestination.FAMILY_SAFETY
        }
    } else {
        allNavItems
    }
    val railNavItems = mobileNavItems
    val activeTier = profile?.tierEnum() ?: SubscriptionTier.FREE

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var desktopRailExpanded by rememberSaveable { mutableStateOf(false) }

    // Minimal 5 core icons for mobile bottom bar (never duplicates the entire drawer!)
    val compactBottomItems = listOf(
        NavTabItem(CyberNavDestination.DASHBOARD, strings.navDashboard, strings.navDashboard, Icons.Filled.Dashboard),
        NavTabItem(CyberNavDestination.ANTIVIRUS_PANEL, strings.navAntivirus, strings.navAntivirus, Icons.Filled.Security),
        NavTabItem(CyberNavDestination.PROTECTION_VPN, strings.navProtectionVpn, "VPN", Icons.Filled.VpnLock),
        NavTabItem(CyberNavDestination.ANTI_THEFT, strings.navAntiTheft, if (currentLanguage == AppLanguage.PL) "Anti-Theft" else "Anti-Theft", Icons.Filled.LockPerson)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val autoDesktop = maxWidth >= 1024.dp
        val isDesktopLayout = when (formFactorOverride) {
            LayoutFormFactor.PC_WORKSTATION -> true
            LayoutFormFactor.PHONE -> false
            null -> autoDesktop
        }
        val isTabletLayout = !isDesktopLayout && maxWidth >= 600.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isGuestMode,
            drawerContent = {
                if (!isGuestMode) {
                    ModalDrawerSheet(
                        drawerContainerColor = CyberMidnight,
                        drawerContentColor = CyberTextPrimary,
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.cybersentry_logo),
                                    contentDescription = "CyberSentry Logo",
                                    modifier = Modifier.size(36.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "CYBERSENTRY",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = BrandHudFontFamily,
                                            letterSpacing = 1.4.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = if (activeSubAccountSession != null) {
                                            "MEMBERS (SUB-ACCOUNT) • ${activeSubAccountSession.mainOwnerName}"
                                        } else if (isDesktopLayout) {
                                            "DESKTOP CONSOLE • SOC v6.0"
                                        } else if (isTabletLayout) {
                                            "TABLET CONTROL CENTER • v6.0"
                                        } else {
                                            "MOBILE SHIELD • SOC v6.0"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            letterSpacing = 0.7.sp
                                        ),
                                        color = if (activeSubAccountSession != null) CyberAmber else CyberCyan,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { scope.launch { drawerState.close() } },
                                modifier = Modifier.testTag("close_drawer_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (currentLanguage == AppLanguage.PL) "Ukryj menu" else "Close Menu",
                                    tint = CyberCyan
                                )
                            }
                        }
                        if (activeSubAccountSession != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CyberAmber.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                                    .testTag("drawer_subaccount_linked_badge")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Members (Sub-Account) — Linked to: ${activeSubAccountSession.mainOwnerName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberAmber
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (currentLanguage == AppLanguage.PL) {
                                            "Limit 1 urządzenia • ${activeSubAccountSession.boundDeviceName.ifBlank { "Urządzenie przypisane" }}"
                                        } else {
                                            "1-Device Limit • ${activeSubAccountSession.boundDeviceName.ifBlank { "Assigned Device" }}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = CyberBorder)
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(mobileNavItems) { item ->
                                val selected = selectedDest == item.destination
                                val showUnreadMemberBadge = !isSubAccountMode &&
                                    unreadMemberRequestsCount > 0 &&
                                    (item.destination == CyberNavDestination.INBOX || item.destination == CyberNavDestination.FAMILY_SAFETY)
                                NavigationDrawerItem(
                                    icon = { Icon(item.icon, contentDescription = null, tint = if (selected) CyberObsidian else CyberCyan) },
                                    label = { Text(item.label, color = if (selected) CyberObsidian else CyberTextPrimary, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                                    badge = if (showUnreadMemberBadge) {
                                        {
                                            Badge(
                                                containerColor = CyberCrimson,
                                                contentColor = Color.White,
                                                modifier = Modifier.testTag("drawer_unread_badge_${item.destination.name.lowercase()}")
                                            ) {
                                                Text(unreadMemberRequestsCount.coerceAtMost(99).toString())
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                    selected = selected,
                                    onClick = {
                                        viewModel.selectDestination(item.destination)
                                        scope.launch { drawerState.close() }
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = CyberCyan,
                                        unselectedContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag("drawer_item_${item.destination.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CyberObsidian,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = CyberMidnight,
                            titleContentColor = CyberTextPrimary
                        ),
                        navigationIcon = {
                            if (!isGuestMode) {
                                val menuIsOpen = if (isDesktopLayout) desktopRailExpanded else drawerState.isOpen
                                IconButton(
                                    onClick = {
                                        if (isDesktopLayout) {
                                            desktopRailExpanded = !desktopRailExpanded
                                        } else {
                                            scope.launch {
                                                if (drawerState.isOpen) drawerState.close() else drawerState.open()
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("hamburger_menu_button")
                                ) {
                                    Icon(
                                        imageVector = if (menuIsOpen) Icons.Filled.MenuOpen else Icons.Filled.Menu,
                                        contentDescription = if (menuIsOpen) {
                                            if (currentLanguage == AppLanguage.PL) "Ukryj menu" else "Hide Menu"
                                        } else {
                                            if (currentLanguage == AppLanguage.PL) "Wysuń menu" else "Expand Menu"
                                        },
                                        tint = CyberCyan
                                    )
                                }
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.cybersentry_logo),
                                    contentDescription = "CyberSentry Logo",
                                    modifier = Modifier.size(30.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CYBERSENTRY",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = BrandHudFontFamily,
                                            letterSpacing = 1.4.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (activeSubAccountSession != null) {
                                            "SUB-ACCOUNT • ${activeSubAccountSession.mainOwnerName}"
                                        } else if (isDesktopLayout) {
                                            "DESKTOP CONSOLE • SOC v6.0"
                                        } else if (isTabletLayout) {
                                            "TABLET CONTROL CENTER • v6.0"
                                        } else {
                                            "MOBILE SHIELD • SOC v6.0"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            letterSpacing = 0.7.sp
                                        ),
                                        color = if (activeSubAccountSession != null) CyberAmber else CyberCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("topbar_role_subtitle")
                                    )
                                }
                            }
                        },
                    actions = {
                        Box {
                            TextButton(
                                onClick = { showLangMenu = true },
                                modifier = Modifier.testTag("language_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.languageSwitchDesc,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = currentLanguage.code,
                                    color = CyberCyan,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            DropdownMenu(
                                expanded = showLangMenu,
                                onDismissRequest = { showLangMenu = false }
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${lang.code} • ${lang.displayName}",
                                                fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showLangMenu = false
                                            onChangeLanguage(lang)
                                        }
                                    )
                                }
                            }
                        }

                        val unreadAlerts = notifications.count { it.unread }
                        IconButton(
                            onClick = { viewModel.setShowNotificationsSheet(true) },
                            modifier = Modifier.testTag("topbar_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadAlerts > 0) {
                                        Badge {
                                            Text(unreadAlerts.coerceAtMost(99).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = strings.notificationsCenterTitle,
                                    tint = if (unreadAlerts > 0) CyberEmerald else CyberCyan
                                )
                            }
                        }
                        if (isSubAccountMode) {
                            TextButton(
                                onClick = onSubAccountLogout,
                                modifier = Modifier.testTag("subaccount_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = if (currentLanguage == AppLanguage.PL) "Wyloguj Sub-konto" else "Logout Sub-Account",
                                    tint = CyberCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (currentLanguage == AppLanguage.PL) "Wyloguj" else "Logout",
                                    color = CyberCrimson,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (isDesktopLayout) {
                            IconButton(
                                onClick = {
                                    viewModel.setFormFactorOverride(LayoutFormFactor.PHONE)
                                },
                                modifier = Modifier.testTag("toggle_form_factor_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = strings.switchFormFactorDesc,
                                    tint = CyberCyan
                                )
                            }
                            if (!isSubAccountMode) {
                                IconButton(
                                    onClick = { viewModel.selectDestination(CyberNavDestination.ACCOUNT_BILLING) },
                                    modifier = Modifier.testTag("topbar_account_billing_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = strings.userDashboardTitle,
                                        tint = if (activeTier == SubscriptionTier.FREE) CyberCyan else CyberEmerald
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.setShowHologramReport(true) },
                                modifier = Modifier.testTag("topbar_hologram_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = strings.hologramReportDesc,
                                    tint = CyberEmerald
                                )
                            }
                            if (!isSubAccountMode) {
                                IconButton(
                                    onClick = {
                                        signOut(credentialManager, scope, onSignOutComplete = onSignOutDone)
                                    },
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = strings.signOutDesc,
                                        tint = CyberTextSecondary
                                    )
                                }
                            }
                        } else {
                            Box {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier.testTag("topbar_overflow_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "More actions",
                                        tint = CyberCyan
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false }
                                ) {
                                    if (!isSubAccountMode) {
                                        DropdownMenuItem(
                                            text = { Text(strings.userDashboardTitle) },
                                            leadingIcon = {
                                                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = CyberCyan)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.selectDestination(CyberNavDestination.ACCOUNT_BILLING)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(strings.hologramReportDesc) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald)
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            viewModel.setShowHologramReport(true)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.switchFormFactorDesc) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.LaptopMac, contentDescription = null, tint = CyberCyan)
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            viewModel.setFormFactorOverride(LayoutFormFactor.PC_WORKSTATION)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isSubAccountMode) {
                                                    if (currentLanguage == AppLanguage.PL) "Wyloguj Sub-konto" else "Logout (Sub-Account)"
                                                } else {
                                                    strings.signOutDesc
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = if (isSubAccountMode) CyberCrimson else CyberTextSecondary)
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            if (isSubAccountMode) {
                                                onSubAccountLogout()
                                            } else {
                                                signOut(credentialManager, scope, onSignOutComplete = onSignOutDone)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberMidnight)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isDesktopLayout && !isGuestMode) {
                        NavigationBar(
                            containerColor = CyberMidnight,
                            contentColor = CyberTextPrimary,
                            windowInsets = WindowInsets(0, 0, 0, 0)
                        ) {
                            compactBottomItems.forEach { item ->
                                val selected = selectedDest == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectDestination(item.destination) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.shortLabel, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyberObsidian,
                                        selectedTextColor = CyberCyan,
                                        indicatorColor = CyberCyan,
                                        unselectedIconColor = CyberTextSecondary,
                                        unselectedTextColor = CyberTextSecondary
                                    ),
                                    modifier = Modifier.testTag("mobile_nav_tab_${item.destination.name.lowercase()}")
                                )
                            }
                            NavigationBarItem(
                                selected = drawerState.isOpen,
                                onClick = {
                                    scope.launch {
                                        if (drawerState.isOpen) drawerState.close() else drawerState.open()
                                    }
                                },
                                icon = { Icon(if (drawerState.isOpen) Icons.Filled.MenuOpen else Icons.Filled.Menu, contentDescription = "Menu") },
                                label = { Text(if (currentLanguage == AppLanguage.PL) "Menu" else "Menu", maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyberObsidian,
                                    selectedTextColor = CyberCyan,
                                    indicatorColor = CyberCyan,
                                    unselectedIconColor = CyberCyan,
                                    unselectedTextColor = CyberCyan
                                ),
                                modifier = Modifier.testTag("mobile_nav_tab_menu")
                            )
                        }
                    }
                    HorizontalDivider(color = CyberBorder.copy(alpha = 0.45f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("app_bottom_version_bar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CYBERSENTRY SOC v6.0 // SYNCPOWER DEV&IT SOLUTIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                letterSpacing = 0.9.sp
                            ),
                            color = CyberCyan.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (isGuestMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    GuestBasicDashboard(
                        telemetry = telemetry,
                        vpnConnected = vpnConnected,
                        vpnConnectedCity = vpnConnectedCity ?: "Frankfurt, DE",
                        scanInProgress = scanInProgress,
                        scanProgress = scanProgress,
                        appAuditsCount = appAudits.size,
                        permissionState = permissionState,
                        onRunQuickScan = viewModel::runFullAntivirusScan,
                        onToggleVpn = {
                            if (vpnConnected) viewModel.stopVpnTunnel() else requestVpnConnect()
                        },
                        onOpenAuth = onOpenAuth,
                        onOpenFullLegalDocs = {
                            legalDialogIsTerms = false
                            showLegalDialog = true
                        }
                    )
                }
            } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isDesktopLayout && desktopRailExpanded) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(CyberMidnight),
                        containerColor = CyberMidnight
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.size(8.dp))
                            railNavItems.forEach { item ->
                                val showRailBadge = !isSubAccountMode &&
                                    unreadMemberRequestsCount > 0 &&
                                    (item.destination == CyberNavDestination.INBOX || item.destination == CyberNavDestination.FAMILY_SAFETY)
                                NavigationRailItem(
                                    selected = selectedDest == item.destination,
                                    onClick = { viewModel.selectDestination(item.destination) },
                                    icon = {
                                        if (showRailBadge) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = CyberCrimson,
                                                        contentColor = Color.White
                                                    ) {
                                                        Text(unreadMemberRequestsCount.coerceAtMost(99).toString())
                                                    }
                                                }
                                            ) {
                                                Icon(item.icon, contentDescription = item.label)
                                            }
                                        } else {
                                            Icon(item.icon, contentDescription = item.label)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = item.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CyberObsidian,
                                        selectedTextColor = CyberCyan,
                                        indicatorColor = CyberCyan,
                                        unselectedIconColor = CyberTextSecondary,
                                        unselectedTextColor = CyberTextSecondary
                                    )
                                )
                            }
                            Spacer(Modifier.size(12.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(CyberBorder.copy(alpha = 0.6f))
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (activeSubAccountSession != null) {
                        Surface(
                            color = CyberMidnight,
                            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("subaccount_support_notice_banner"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Members (Sub-Account) — Linked to: ${activeSubAccountSession.mainOwnerName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberAmber
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (currentLanguage == AppLanguage.PL) {
                                            "Jeśli masz problem z dostępem do funkcji, skontaktuj się z Administratorem profilu, do którego podłączone jest to konto."
                                        } else {
                                            "If you have trouble accessing a feature, please contact the Administrator of the main profile this account is linked to."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                TextButton(
                                    onClick = { viewModel.selectDestination(CyberNavDestination.INBOX) },
                                    modifier = Modifier.testTag("subaccount_banner_contact_admin_btn")
                                ) {
                                    Text(
                                        text = if (currentLanguage == AppLanguage.PL) "Napisz" else "Inbox",
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                    when (selectedDest) {
                        CyberNavDestination.DASHBOARD -> {
                            if (isDesktopLayout) {
                                PcWorkstationDashboard(
                                    isDesktopLayout = isDesktopLayout,
                                    devices = devices,
                                    threats = threats,
                                    vaultFiles = vaultFiles,
                                    telemetry = telemetry,
                                    vpnConnected = vpnConnected,
                                    vpnConnectedCity = vpnConnectedCity,
                                    selectedVpnServer = selectedVpnServer,
                                    vpnConfig = vpnConfig,
                                    vpnLiveMetrics = vpnLiveMetrics,
                                    scanInProgress = scanInProgress,
                                    scanProgress = scanProgress,
                                    onRunQuickScan = viewModel::runFullAntivirusScan,
                                    onToggleVpnQuick = {
                                        if (vpnConnected) viewModel.stopVpnTunnel() else requestVpnConnect()
                                    },
                                    onOpenHologramReport = { viewModel.setShowHologramReport(true) },
                                    onOpenNetworkMonitor = { viewModel.selectDestination(CyberNavDestination.NETWORK_MONITOR) },
                                    onOpenCloudSync = { viewModel.selectDestination(CyberNavDestination.CLOUD_PC_SYNC) },
                                    onOpenDiagnostics = { viewModel.selectDestination(CyberNavDestination.DIAGNOSTICS) },
                                    onOpenVault = { viewModel.selectDestination(CyberNavDestination.VAULT_AES256) },
                                    onNavigate = viewModel::selectDestination
                                )
                            } else {
                                DashboardScreen(
                                    isDesktopLayout = isDesktopLayout,
                                    isTabletLayout = isTabletLayout,
                                    profile = profile,
                                    devices = devices,
                                    accounts = accounts,
                                    threats = threats,
                                    vaultFiles = vaultFiles,
                                    telemetry = telemetry,
                                    permissionState = permissionState,
                                    systemChanges = systemChanges,
                                    liveLocation = liveLocation,
                                    lastFileScan = lastFileScan,
                                    protectionToken = protectionToken,
                                    vpnConnected = vpnConnected,
                                    vpnConnectedCity = vpnConnectedCity,
                                    selectedVpnServer = selectedVpnServer,
                                    vpnConfig = vpnConfig,
                                    vpnLiveMetrics = vpnLiveMetrics,
                                    scanInProgress = scanInProgress,
                                    scanProgress = scanProgress,
                                    appAuditsCount = appAudits.size,
                                    systemUpdateProgress = systemUpdateProgress,
                                    unreadNotificationsCount = notifications.count { it.unread },
                                    updateSuccessBanner = updateSuccessBanner,
                                    onDismissUpdateBanner = viewModel::dismissUpdateSuccessBanner,
                                    onOpenNotifications = { viewModel.setShowNotificationsSheet(true) },
                                    onToggle24hGuard = { enabled ->
                                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.toggle24hGuard(enabled)
                                    },
                                    onToggleAutoUpdates = viewModel::toggleAutoUpdates,
                                    onRotateCodeNow = viewModel::rotateProtectionCodeNow,
                                    onRunSystemUpdate = viewModel::runSystemDefinitionUpdate,
                                    onRunQuickScan = viewModel::runFullAntivirusScan,
                                    onScanFileUri = viewModel::scanPickedFile,
                                    onRefreshPermissions = viewModel::refreshPermissionsAndSystemChanges,
                                    onToggleVpnQuick = {
                                        if (vpnConnected) viewModel.stopVpnTunnel() else requestVpnConnect()
                                    },
                                    onToggleMeshQuick = viewModel::toggleMeshTunneling,
                                    onToggleKillSwitchQuick = viewModel::toggleKillSwitch,
                                    onOpenHologramReport = { viewModel.setShowHologramReport(true) },
                                    onExportAuditPdf = {
                                        viewModel.generateAuditPdfReport { intent ->
                                            try {
                                                context.startActivity(Intent.createChooser(intent, "Export Security Audit Report"))
                                            } catch (_: Exception) {}
                                        }
                                    },
                                    onEmailAuditReport = { recipient ->
                                        viewModel.sendAuditEmailReport(recipient) { intent ->
                                            try {
                                                context.startActivity(Intent.createChooser(intent, "Send Audit Email Report"))
                                            } catch (_: Exception) {}
                                        }
                                    },
                                    onNavigate = viewModel::selectDestination,
                                    onResolveThreat = { id ->
                                        viewModel.updateThreatStatus(id, ThreatActionStatus.RESOLVED)
                                    },
                                    scheduledFrequency = scheduledFrequency,
                                    scheduledLastRun = scheduledLastRun,
                                    onSetScheduledFrequency = viewModel::setScheduledScanFrequency,
                                    onRunScheduledScanNow = viewModel::runScheduledScanNow
                                )
                            }
                        }

                        CyberNavDestination.PROTECTION_VPN -> ProtectionVpnScreen(
                            isDesktopLayout = isDesktopLayout,
                            telemetry = telemetry,
                            scanInProgress = scanInProgress,
                            scanProgress = scanProgress,
                            lastFileScan = lastFileScan,
                            lastUrlScan = lastUrlScan,
                            appAudits = appAudits,
                            vpnConnected = vpnConnected,
                            vpnConnectedCity = vpnConnectedCity,
                            vpnServers = vpnServers,
                            vpnProbing = vpnProbing,
                            selectedServer = selectedVpnServer,
                            vpnConfig = vpnConfig,
                            vpnLiveMetrics = vpnLiveMetrics,
                            meshPeers = meshPeers,
                            homeRouterProbing = homeRouterProbing,
                            homeRouterPingMs = homeRouterPingMs,
                            darkWebBreachReport = darkWebBreachReport,
                            onRunFullScan = viewModel::runFullAntivirusScan,
                            onScanFileUri = viewModel::scanPickedFile,
                            onAnalyzeUrl = viewModel::checkUrlPhishing,
                            onSelectVpnServer = viewModel::selectVpnServer,
                            onSelectVpnProtocol = viewModel::selectVpnProtocol,
                            onSelectFastestServer = viewModel::selectFastestVpnServer,
                            onProbeVpnServers = viewModel::probeAllVpnServers,
                            onToggleNordNorton = viewModel::toggleNordNortonSetting,
                            onScanDarkWeb = viewModel::runDarkWebBreachScan,
                            onRequestConnectVpn = requestVpnConnect,
                            onDisconnectVpn = viewModel::stopVpnTunnel,
                            onToggleMesh = viewModel::toggleMeshTunneling,
                            onToggleKillSwitch = viewModel::toggleKillSwitch,
                            onApplyCustomIp = viewModel::applyCustomIpSettings,
                            onAddMeshPeer = viewModel::addMeshPeer,
                            onProbeHomeRouter = viewModel::probeHomeRouter,
                            onConnectHomeRouter = { name, addr, port, subnet ->
                                if (viewModel.prepareHomeRouterMode(name, addr, port, subnet)) {
                                    requestVpnConnect()
                                }
                            },
                            onSwitchStandardVpn = viewModel::switchToStandardVpnMode
                        )

                        CyberNavDestination.ANTIVIRUS_PANEL -> AntivirusPanelScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.THREAT_MAP -> ThreatMapScreen(
                            threats = threats,
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.NETWORK_MONITOR -> NetworkMonitorScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.APP_FIREWALL -> AppFirewallScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.PHISHING_SCANNER -> PhishingScannerScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.WIFI_SECURITY -> WifiSecurityScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.CREDENTIAL_BREACH -> CredentialBreachScreen(
                            isDesktopLayout = isDesktopLayout,
                            initialEmail = userEmail
                        )

                        CyberNavDestination.SCANNED_FILES -> ScannedFilesScreen(
                            scannedFiles = scannedFiles,
                            onScanFileUri = viewModel::scanPickedFile,
                            onDeleteScannedFile = viewModel::deleteScannedFile,
                            onClearAllScannedFiles = viewModel::clearAllScannedFiles
                        )

                        CyberNavDestination.VAULT_AES256 -> VaultScreen(
                            vaultFiles = vaultFiles,
                            vaultCredentials = vaultCredentials,
                            vaultBusy = vaultBusy,
                            onAddCredential = viewModel::addVaultCredential,
                            onDeleteCredential = viewModel::deleteVaultCredential,
                            onExportBackup = viewModel::exportVaultBackup,
                            onImportBackup = viewModel::importVaultBackup,
                            isLocallyAvailable = viewModel::isVaultFileAvailableLocally,
                            onEncryptFileUri = viewModel::encryptFileToAes256Vault,
                            onDecryptFileToUri = viewModel::decryptVaultFileToDestination,
                            onShredFile = viewModel::shredVaultFile,
                            onWipeEntireVault = { viewModel.executeLocalVaultWipe(null) }
                        )

                        CyberNavDestination.ANTI_THEFT -> AntiTheftScreen(
                            failedAttempts = failedAttempts,
                            alertEmail = profile?.alertEmail?.ifBlank { userEmail } ?: userEmail,
                            emergencyPin = emergencyPin,
                            standardPin = standardPin,
                            standardPassword = standardPassword,
                            standardPattern = standardPattern,
                            lastPhotoUri = lastIntruderPhotoUri,
                            intruderLogs = intruderLogs,
                            devices = devices,
                            selectedFindMyDeviceId = selectedFindMyDeviceId,
                            liveLocation = liveLocation,
                            permissionState = permissionState,
                            findMySoundActive = findMySoundActive,
                            lastFindMyPhotoUri = lastFindMyPhotoUri,
                            lastFindMyVideoUri = lastFindMyVideoUri,
                            onSelectFindMyDevice = viewModel::selectFindMyDevice,
                            onToggleLiveTrack = viewModel::toggleFindMyLiveTrack,
                            onToggleRemoteLock = viewModel::toggleDeviceRemoteLock,
                            onTriggerWipe = viewModel::triggerRemoteWipeOnDevice,
                            onToggleSoundAlarm = viewModel::toggleDeviceSoundAlarm,
                            onCaptureCameraPhoto = viewModel::captureFindMyPhoto,
                            onPrepareVideoUri = viewModel::prepareFindMyVideoUri,
                            onVideoSaved = viewModel::onFindMyVideoSaved,
                            onRefreshPermissions = viewModel::refreshPermissionsAndSystemChanges,
                            onVerifyAttempt = viewModel::verifyAuthAttempt,
                            onSaveCredentials = viewModel::saveAntiTheftCredentials,
                            onDeleteIntruderLog = viewModel::deleteIntruderLog,
                            onClearAllIntruderLogs = viewModel::clearAllIntruderLogs,
                            audioAlertsEnabled = profile?.audioAlertsEnabled ?: true
                        )

                        CyberNavDestination.CLOUD_PC_SYNC -> CloudPcSyncScreen(
                            isGuestMode = isGuestMode,
                            isSubAccountMode = isSubAccountMode,
                            linkedAdminName = activeSubAccountSession?.mainOwnerName.orEmpty(),
                            profile = profile,
                            devices = devices,
                            accounts = accounts,
                            onRegisterDevice = viewModel::registerNewDevice,
                            onDeleteDevice = viewModel::deleteDevice,
                            onTriggerRemoteWipe = viewModel::triggerRemoteWipeOnDevice,
                            onAddSyncedAccount = viewModel::addOrSyncCloudAccount,
                            onToggleAccountProtection = viewModel::toggleAccountProtection,
                            onUpgradePlanClick = { viewModel.selectDestination(CyberNavDestination.ACCOUNT_BILLING) },
                            onOpenAuth = onOpenAuth,
                            initialOs = selectedPlatformHubOs,
                            onAskAiForOs = viewModel::askAiAboutPlatform
                        )

                        CyberNavDestination.DESKTOP_PROTECTION -> DesktopProtectionScreen(
                            isDesktopLayout = isDesktopLayout,
                            manifest = desktopManifest,
                            deltaReport = desktopDeltaReport,
                            lastDeltaApply = lastDesktopDeltaApply,
                            terminalLogs = terminalLogs,
                            terminalBusy = terminalBusy,
                            onCheckDeltaUpdates = viewModel::checkDesktopDeltaUpdates,
                            onApplyDeltaUpdate = viewModel::applyDesktopDeltaUpdate,
                            onRebuildManifest = viewModel::rebuildDesktopManifest,
                            onExportInstaller = viewModel::exportDesktopInstaller,
                            onExportManifest = viewModel::exportAppManifestJson,
                            onExportLastDeltaPatch = viewModel::exportLastDeltaPatch,
                            onRunTerminalCommand = viewModel::runTerminalCommand
                        )

                        CyberNavDestination.OBD_DIAGNOSTICS -> ObdDiagnosticsScreen(
                            onAddDeviceToAccount = viewModel::registerNewDevice
                        )

                        CyberNavDestination.DIAGNOSTICS -> DiagnosticsScreen(
                            isDesktopLayout = isDesktopLayout,
                            telemetry = telemetry,
                            checks = diagnostics,
                            pcTools = pcTools,
                            permissionState = permissionState,
                            systemChanges = systemChanges,
                            terminalTarget = terminalTarget,
                            terminalLogs = terminalLogs,
                            terminalBusy = terminalBusy,
                            currentLanguage = currentLanguage,
                            onChangeLanguage = onChangeLanguage,
                            onRefreshDiagnostics = viewModel::refreshDiagnostics,
                            onRunAutoRepair = viewModel::runAutoRepairDevice,
                            onRunPcTool = viewModel::runPcDiagnosticTool,
                            onSelectTerminalTarget = viewModel::setTerminalTarget,
                            onRunTerminalCommand = viewModel::runTerminalCommand,
                            onRunSystemUpdate = viewModel::runSystemDefinitionUpdate,
                            onExportPdf = {
                                viewModel.generateAuditPdfReport { intent ->
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Share Diagnostic PDF Report"))
                                    }
                                }
                            },
                            onExportCsv = {
                                viewModel.exportDiagnosticCsvReport { intent ->
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Share Diagnostic CSV Report"))
                                    }
                                }
                            },
                            onRefreshPermissions = viewModel::refreshPermissionsAndSystemChanges
                        )

                        CyberNavDestination.ACCOUNT_BILLING -> AccountBillingScreen(
                            isGuestMode = isGuestMode,
                            isDesktopLayout = isDesktopLayout,
                            userEmail = userEmail,
                            userId = profile?.userId.orEmpty(),
                            profile = profile,
                            devices = devices,
                            invoices = invoices,
                            onSaveBillingProfile = viewModel::saveUserBillingProfile,
                            onPurchasePlan = viewModel::purchaseSubscriptionPlan,
                            onExportInvoicePdf = viewModel::exportAndShareInvoicePdf,
                            onDeleteInvoice = viewModel::deleteInvoice,
                            membershipKey = membershipKey,
                            appPinEnabled = appPinEnabled,
                            onConfigureAppPin = viewModel::configureAppPinLock,
                            onNavigate = viewModel::selectDestination,
                            onOpenAuth = onOpenAuth,
                            onOpenDataProtection = { legalDialogIsTerms = false; showLegalDialog = true },
                            onOpenTerms = { legalDialogIsTerms = true; showLegalDialog = true },
                            paymentReminder = paymentReminderState,
                            onTogglePaymentReminders = viewModel::togglePaymentReminders,
                            onSendPaymentReminderNow = { viewModel.sendPaymentReminderNow(launchEmail = true) },
                            onReportPaymentOrAccountIssue = viewModel::reportAccountOrPaymentProblem,
                            onSendVerificationLetter = viewModel::sendVerificationLetterToSupport,
                            onGeneratePeriodicAudit = { period ->
                                viewModel.generateAndDispatchPeriodicAudit(period = period, launchEmail = true)
                            },
                            isAdminGoogleUser = viewModel.isTvBroadcastAdmin && !isGuestMode,
                            adminPayoutConfig = adminPayoutConfig,
                            publicCheckoutConfig = publicCheckoutConfig,
                            pendingRegistrationTier = pendingRegistrationPaidTier,
                            pendingRegistrationGateway = pendingRegistrationGateway,
                            onDismissPendingRegistrationCheckout = viewModel::clearPendingRegistrationCheckout,
                            onSaveAdminPayoutConfig = viewModel::saveAdminPayoutSettings,
                            threats = threats,
                            scannedFilesCount = scannedFiles.size,
                            onDeleteDevice = viewModel::deleteDevice,
                            onDeleteThreat = viewModel::deleteThreat,
                            onClearAllThreats = viewModel::clearAllThreats,
                            onRunFullScan = viewModel::runFullAntivirusScan
                        )

                        CyberNavDestination.INBOX -> InboxScreen(
                            messages = inboxMessages,
                            userEmail = userEmail,
                            paymentReminder = paymentReminderState,
                            graphHealth = graphHealthState,
                            emailAuditLogs = emailAuditLogs,
                            emailDispatchBusy = emailDispatchBusy,
                            activeSubAccountSession = activeSubAccountSession,
                            memberMessages = memberMessages,
                            unreadMemberRequestsCount = unreadMemberRequestsCount,
                            inboxEmailAlertsEnabled = inboxEmailAlertsEnabled,
                            onToggleInboxEmailAlerts = viewModel::setInboxEmailAlertsPreference,
                            onSendSubAccountMessageToAdmin = viewModel::sendMessageFromSubAccountToAdmin,
                            onReplyToSubAccountMessage = viewModel::replyToSubAccountMessage,
                            onUpdateMemberMessageStatus = viewModel::updateMemberMessageStatus,
                            onCheckGraphHealth = viewModel::runOutlookGraphHealthCheck,
                            onPreviewEmailTemplate = viewModel::previewEmailTemplate,
                            onTriggerEmailTemplate = { tpl, lang, recipient ->
                                viewModel.dispatchAutomatedEmail(
                                    templateType = tpl,
                                    languageCode = lang,
                                    recipientOverride = recipient,
                                    silent = false
                                )
                            },
                            onResendLoggedEmail = viewModel::resendLoggedEmail,
                            onSendMessage = viewModel::sendInboxMessage,
                            onMarkRead = viewModel::markInboxMessageRead,
                            onRequestDailyAiBriefing = { viewModel.triggerDailyAiInboxBriefing(force = true) },
                            onGeneratePeriodicAudit = { period ->
                                viewModel.generateAndDispatchPeriodicAudit(period = period, launchEmail = true)
                            },
                            onSendVerificationLetter = viewModel::sendVerificationLetterToSupport,
                            onSendPaymentReminder = { viewModel.sendPaymentReminderNow(launchEmail = true) },
                            onReportBillingOrAccountIssue = viewModel::reportAccountOrPaymentProblem,
                            onForwardInboxItemByEmail = viewModel::forwardInboxMessageByEmail,
                            lastSentVerificationCode = lastSentVerificationCode,
                            emailVerificationConfirmed = emailVerificationConfirmed,
                            onVerifyEmailCode = viewModel::verifyEmailVerificationCode,
                            onDeleteMessage = viewModel::deleteInboxMessage,
                            onClearAllMessages = viewModel::clearAllInboxMessages
                        )

                        CyberNavDestination.CYBER_DISCOVER -> CyberDiscoverScreen(
                            isDesktopLayout = isDesktopLayout,
                            isTvBroadcastAdmin = viewModel.isTvBroadcastAdmin && !isGuestMode && !isSubAccountMode,
                            broadcastConfig = tvBroadcastConfig,
                            studioItems = tvStudioItems,
                            onPublishBroadcastBranding = viewModel::publishTvBroadcastBranding,
                            onAddStudioItem = viewModel::addTvStudioItem,
                            onUpdateStudioItem = viewModel::updateTvStudioItem,
                            onMoveStudioItemOrder = viewModel::moveTvStudioItemOrder,
                            onToggleStudioItem = viewModel::toggleTvStudioItem,
                            onDeleteStudioItem = viewModel::deleteTvStudioItem
                        )

                        CyberNavDestination.CYBERSENTRY_MARKET -> CyberSentryMarketScreen(
                            isDesktopLayout = isDesktopLayout
                        )

                        CyberNavDestination.FAMILY_SAFETY -> FamilySafetyScreen(
                            isDesktopLayout = isDesktopLayout,
                            keyHolderEmail = userEmail,
                            mainOwnerName = profile?.billingFullName.orEmpty(),
                            subAccounts = subAccounts,
                            unreadMemberRequestsCount = unreadMemberRequestsCount,
                            onCreateSubAccount = viewModel::createSubAccount,
                            onResetSubAccountPassword = viewModel::resetSubAccountPassword,
                            onResendCredentialsEmail = viewModel::resendSubAccountCredentialsEmail,
                            onMarkCredentialsCopied = viewModel::markSubAccountCredentialsCopied,
                            onToggleSuspend = viewModel::toggleSubAccountSuspended,
                            onUnbindDevice = viewModel::unbindSubAccountDevice,
                            onDeleteSubAccount = viewModel::deleteSubAccount,
                            onOpenMemberInbox = { viewModel.selectDestination(CyberNavDestination.INBOX) },
                            parentalPolicies = parentalPolicies,
                            devices = devices,
                            liveLocation = liveLocation,
                            onCreateParentalPolicy = viewModel::createParentalPolicy,
                            onUpdateParentalPolicy = viewModel::updateParentalPolicy,
                            onPingParentalPolicyLocation = viewModel::pingParentalPolicyLocation,
                            onDeleteParentalPolicy = viewModel::deleteParentalPolicy,
                            onToggleFamilyLiveGps = { enabled ->
                                viewModel.toggleFindMyLiveTrack(devices.firstOrNull(), enabled)
                            }
                        )

                        CyberNavDestination.AI_ADVISOR -> AiAdvisorScreen(
                            messages = aiMessages,
                            streamingText = aiStreamingText,
                            isBusy = aiBusy,
                            errorMessage = aiError,
                            userEmail = userEmail,
                            activePlanTier = activeTier,
                            activeThreatsCount = threats.count { it.actionStatus != ThreatActionStatus.RESOLVED.name },
                            failedChecksCount = diagnostics.count { !it.passed },
                            syncedDevicesCount = devices.size,
                            dailyBriefDeliveredToday = dailyBriefDeliveredToday,
                            pendingBillingConsent = pendingAgentBillingConsent,
                            onSendPrompt = viewModel::sendAiSecurityPrompt,
                            onExecuteAgentAction = viewModel::executeAiAgentAction,
                            onGenerateRepairPdf = {
                                viewModel.generateAiRepairPdfReport { intent ->
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Share CyberSentry Repair Report PDF"))
                                    }
                                }
                            },
                            onSendDailyBriefToInbox = { viewModel.triggerDailyAiInboxBriefing(force = true) },
                            onApproveBillingConsent = viewModel::approveAgentBillingConsent,
                            onDismissBillingConsent = viewModel::dismissAgentBillingConsent,
                            onClearChat = viewModel::clearAiChat
                        )
                    }
                    }
                }
            }
            }
        }

        if (showLegalDialog) {
            LegalComplianceDialog(
                initialTabIsTerms = legalDialogIsTerms,
                accountEmail = userEmail,
                membershipKey = membershipKey,
                onDocumentExportedToInbox = viewModel::recordDocumentInInbox,
                onDismiss = { showLegalDialog = false }
            )
        }

        if (showHologramReport) {
            HologramSecurityReportDialog(
                telemetry = telemetry,
                protectionToken = protectionToken,
                definitionVersion = profile?.definitionVersion ?: "2026.12.18-v6.0",
                score = profile?.lastAuditScore?.toInt() ?: 94,
                blockedThreats = threats.size,
                encryptedFilesCount = vaultFiles.size,
                onDismiss = { viewModel.setShowHologramReport(false) }
            )
        }

        if (showNotificationsSheet) {
            NotificationsCenterDialog(
                notifications = notifications,
                systemNotificationsEnabled = permissionState.notificationsEnabled,
                onRequestEnableNotifications = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        runCatching {
                            context.startActivity(
                                Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    }
                },
                onMarkAllRead = viewModel::markAllNotificationsRead,
                onClearAll = viewModel::clearNotifications,
                onDismiss = { viewModel.setShowNotificationsSheet(false) }
            )
        }

        updateSuccessBanner?.let { banner ->
            UpdateSuccessDialog(
                banner = banner,
                onDismiss = viewModel::dismissUpdateSuccessBanner
            )
        }

        if (remoteLockOverlayActive) {
            val activeLockDevice = devices.firstOrNull { it.id == selectedFindMyDeviceId } ?: devices.firstOrNull()
            RemoteLockOverlay(
                targetDeviceName = activeLockDevice?.name ?: "Phone",
                onUnlockWithPin = { pin -> viewModel.disarmRemoteLockWithPin(pin, activeLockDevice) }
            )
        }

        if (flashAlarmActive) {
            FlashAlarmOverlay(
                failedAttempts = failedAttempts,
                onDisarmWithEmergencyPin = viewModel::tryDisarmWithEmergencyPin
            )
        }

        if (appPinLocked) {
            AppPinLockOverlay(
                onVerifyPin = viewModel::unlockAppWithPin
            )
        }
    }
}
}


