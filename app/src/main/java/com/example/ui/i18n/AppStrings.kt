package com.example.ui.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val displayName: String) {
    EN("EN", "English"),
    PL("PL", "Polski")
}

class LanguageStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("cybersentry_lang_prefs", Context.MODE_PRIVATE)

    fun getLanguage(): AppLanguage {
        val raw = prefs.getString(KEY_LANG, AppLanguage.EN.code)
        return AppLanguage.entries.firstOrNull { it.code == raw } ?: AppLanguage.EN
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANG, language.code).apply()
    }

    companion object {
        private const val KEY_LANG = "selected_language"
    }
}

interface CyberStrings {
    val createdBySyncPower: String
        get() = "Created by SyncPower Dev & IT Solutions"
    // Top bar & Nav
    val subtitlePc: String
    val subtitleMobile: String
    val switchFormFactorDesc: String
    val hologramReportDesc: String
    val languageSwitchDesc: String
    val signOutDesc: String
    val navDashboard: String
    val navProtectionVpn: String
    val navAntivirus: String
    val antivirusPanelHeader: String
    val dataProtectionTitle: String
    val termsConditionsTitle: String
    val navThreatMap: String
    val threatMapHeader: String
    val navNetworkMonitor: String
    val networkMonitorHeader: String
    val navAppFirewall: String
    val appFirewallHeader: String
    val navScannedFiles: String
    val scannedFilesHeader: String
    val navPhishingScanner: String
    val phishingScannerHeader: String
    val navVault: String
    val navAntiTheft: String
    val navCloudPc: String
    val navDiagnostics: String
    val navAccountBilling: String
    val navAiAdvisor: String
    val navWifiSecurity: String
    val navCredentialBreach: String
    val navCredentialBreachShort: String
    val navDesktopProtection: String
    val navObdDiagnostics: String
    val navInbox: String
    val navCyberDiscover: String
    val navCyberMarket: String
    val navFamilySafety: String
    val navFamilySafetyShort: String
    val navSectionOverview: String
    val navSectionDefense: String
    val navSectionNetwork: String
    val navSectionDevices: String
    val navSectionAccount: String
    val drawerCloseMenuDesc: String
    val drawerExpandSectionDesc: String
    val drawerCollapseSectionDesc: String
    val drawerSubAccountDeviceLimitPrefix: String
    val drawerSubAccountAssignedFallback: String
    // Auth
    val authTagline: String
    val authHeaderTitle: String
    val authHeaderSubtitle: String
    val authBullet1: String
    val authBullet2: String
    val authBullet3: String
    val authBullet4: String
    val signInGoogle: String
    val connectingCloud: String
    val authFooterNote: String
    // Dashboard
    val guard24hActivePill: String
    val guard24hPausedPill: String
    val pcViewPill: String
    val mobileViewPill: String
    val systemProtected: String
    val devicesCountLabel: String
    val accountsCountLabel: String
    val vpnEncrypted: String
    val vpnReady: String
    val hologramButton: String
    val summaryHeader: String
    val allSafePill: String
    val attentionNeededPill: String
    val vpnSummaryTitle: String
    val vpnConnectedLabel: String
    val vpnDisconnectedLabel: String
    val vpnNodeLabel: String
    val vpnEncryptionLabel: String
    val vpnNetworkLabel: String
    val connectBtn: String
    val disconnectBtn: String
    val nodesBtn: String
    val avSummaryTitle: String
    val avScanningLabel: String
    val avProtectedLabel: String
    val avPausedLabel: String
    val avGuard24hRow: String
    val avGuardActiveDetail: String
    val avGuardOffDetail: String
    val avPackagesThreatsRow: String
    val avSignaturesRow: String
    val scanBtn: String
    val scanningBtn: String
    val filesUrlBtn: String
    val cloudSummaryTitle: String
    val cloudSyncedLabel: String
    val cloudCheckAccountsLabel: String
    val cloudDevicesRow: String
    val cloudAccountsRow: String
    val cloudVaultRow: String
    val cloudPcBtn: String
    val vaultShortBtn: String
    val guard24hTitle: String
    val guard24hDesc: String
    val autoUpdatesTitle: String
    val dbVersionLabel: String
    val originalOsLabel: String
    val yesLabel: String
    val warnLabel: String
    val scanNowBtn: String
    val updateDbBtn: String
    val threatFeedTitle: String
    val eventsSuffix: String
    val noActiveThreatsTitle: String
    val noActiveThreatsDesc: String
    val markResolvedBtn: String
    // Components
    val rotatingCodeTitle: String
    val apkSigLabel: String
    val rotateCodeDesc: String
    val telemetryTitle: String
    val scorePrefix: String
    val blockedLabel: String
    val quarantinedLabel: String
    val monitoringLiveLabel: String
    val hologramTitle: String
    val hologramTiltHint: String
    val closeReportBtn: String
    val alarmActiveTitle: String
    val emergencyPinHint: String
    val invalidEmergencyPin: String
    val unlockEmergencyPinBtn: String
    // Protection & VPN
    val protectionVpnHeader: String
    val vpnShieldTitle: String
    val vpnShieldDesc: String
    val avScannerTitle: String
    val avScannerDesc: String
    val fullScanBtn: String
    val scanAnyFileBtn: String
    val fileCleanPill: String
    val fileThreatPill: String
    val networkScannerTitle: String
    val urlInputLabel: String
    val checkUrlBtn: String
    val urlSafePill: String
    val urlThreatPill: String
    val appAuditHeader: String
    val packagesSuffix: String
    val sourceLabel: String
    val accessLabel: String
    // Vault
    val vaultHeader: String
    val vaultTitle: String
    val vaultDesc: String
    val vaultPassphraseLabel: String
    val encryptFileBtn: String
    val wipeVaultBtn: String
    val wipeConfirmTitle: String
    val wipeConfirmBody: String
    val destroyDataBtn: String
    val cancelBtn: String
    val encryptedDocsTitle: String
    val vaultEmptyHint: String
    val localReadyLabel: String
    val cloudMetadataOnlyLabel: String
    val encryptedPill: String
    val decryptBtn: String
    val shredBtn: String
    // Anti-Theft
    val antiTheftHeader: String
    val attemptsLabel: String
    val intruderRulesTitle: String
    val intruderRulesBody: String
    val grantCameraBtn: String
    val lastPhotoSavedLabel: String
    val lockConsoleTitle: String
    val enterPinLabel: String
    val enterPasswordLabel: String
    val verifyAccessBtn: String
    val patternHint: String
    val biometricHint: String
    val scanBiometricBtn: String
    val emergencySettingsTitle: String
    val emergencyPinFieldLabel: String
    val alertEmailFieldLabel: String
    val standardPinFieldLabel: String
    val standardPasswordFieldLabel: String
    val standardPatternFieldLabel: String
    val saveSettingsBtn: String
    val intruderLogTitle: String
    // Cloud & PC Sync
    val cloudPcHeader: String
    val addBtn: String
    val addDeviceTitle: String
    val deviceNameLabel: String
    val osNameLabel: String
    val syncBtn: String
    val addAccountTitle: String
    val accountNameLabel: String
    val remoteWipeConfirmTitle: String
    val remoteWipeBtn: String
    val remoteWipeActionLabel: String
    val remoteWipeDoneLabel: String
    val syncedAccountsHeader: String
    // Diagnostics
    val diagnosticsHeader: String
    val refreshBtn: String
    val deviceTelemetryTitle: String
    val originalOsBadge: String
    val rootRiskBadge: String
    val autoRepairBtn: String
    val setBtn: String
    val languageLabel: String
    // Advanced VPN (Dashboard card + Mesh + Kill Switch + Custom IP + Home Router)
    val vpnProfileLabel: String
    val vpnAutoProfileBadge: String
    val vpnLocationLabel: String
    val vpnVirtualIpLabel: String
    val vpnRealtimeSpeedLabel: String
    val vpnUptimeLabel: String
    val vpnMeshTitle: String
    val vpnMeshDesc: String
    val vpnKillSwitchTitle: String
    val vpnKillSwitchDesc: String
    val vpnKillSwitchBlockedBadge: String
    val vpnCountrySelectLabel: String
    val vpnServerSelectLabel: String
    val vpnCustomIpTitle: String
    val vpnCustomVirtualIpLabel: String
    val vpnCustomDnsLabel: String
    val vpnCustomEndpointLabel: String
    val vpnApplyIpBtn: String
    val vpnHomeRouterTitle: String
    val vpnHomeRouterDesc: String
    val vpnHomeRouterAddressLabel: String
    val vpnHomeRouterPortLabel: String
    val vpnHomeRouterSubnetLabel: String
    val vpnConnectHomeRouterBtn: String
    val vpnDisconnectHomeRouterBtn: String
    val vpnTestRouterBtn: String
    val vpnSystemProfileBtn: String
    val vpnAddMeshPeerLabel: String
    // Statistics Widgets & Upgraded 24/7 AV Card
    val statsWidgetsHeader: String
    val widgetNotificationsTitle: String
    val widgetLocationTitle: String
    val widgetFilesContentTitle: String
    val widgetSystemChangesTitle: String
    val avCard247Badge: String
    val avInspectFileNowBtn: String
    val avThreatLogsTitle: String
    // NordVPN / Norton 360 Features
    val nordNortonSuiteTitle: String
    val threatProtectionProTitle: String
    val doubleVpnTitle: String
    val onionOverVpnTitle: String
    val obfuscatedServersTitle: String
    val darkWebMonitorTitle: String
    val smartFirewallTitle: String
    val pingServersBtn: String
    val scanDarkWebBtn: String
    // Find My Phone & Mama Live Track
    val findMyHeader: String
    val findMyLiveTrackSwitch: String
    val findMyLockBtn: String
    val findMyUnlockBtn: String
    val findMyWipeBtn: String
    val findMySoundBtn: String
    val findMyStopSoundBtn: String
    val findMyCameraPhotoBtn: String
    val findMyCameraVideoBtn: String
    val findMyGrantLocationBtn: String
    // User Dashboard, Family Limit, Billing & Invoices
    val userDashboardTitle: String
    val upgradePlanBtn: String
    val familyDevicesQuotaPrefix: String
    val plansTitle: String
    val billingSettingsTitle: String
    val invoicesHistoryTitle: String
    val previewInvoiceBtn: String
    val exportPdfShareBtn: String
    val payAndUpgradeBtn: String
    // Protected By Badge, Notifications Center, PC Tools, Terminal & Update Successful
    val protectedByTitle: String
    val protectedBySubtitle: String
    val notificationsCenterTitle: String
    val notificationsCenterEmpty: String
    val markAllReadBtn: String
    val clearAllBtn: String
    val pcToolsHeader: String
    val pcToolsSubtitle: String
    val runToolBtn: String
    val terminalTitle: String
    val terminalTargetComputer: String
    val terminalTargetMobile: String
    val terminalFixComputerBtn: String
    val terminalFixMobileBtn: String
    val terminalInputHint: String
    val terminalRunBtn: String
    val updateSuccessBigTitle: String
    val updateSuccessBrandSubtitle: String
    val openTerminalBtn: String
    // Registration & Profile Expansion & Service Widgets
    val registerTabBtn: String
    val registerTitle: String
    val registerSubtitle: String
    val emailLabel: String
    val passwordLabel: String
    val confirmPasswordLabel: String
    val registerActionBtn: String
    val alreadyHaveAccountBtn: String
    val profileExpandedTitle: String
    val securityFingerprintLabel: String
    val twoFactorAuthLabel: String
    val securityScoreLabel: String
    val quickServiceWidgetsTitle: String
    val quickBoostBtn: String
    val pingSpeedTestBtn: String
    val adminPanelTitle: String
    val generateContractBtn: String
    val securityCertificateTitle: String
    val legalTermsTitle: String
    val lockScreenWidgetLabel: String
    val backgroundScanActiveLabel: String
}

object EnglishStrings : CyberStrings {
    override val subtitlePc = "PC Workstation SOC"
    override val subtitleMobile = "Mobile Security Suite"
    override val switchFormFactorDesc = "Switch Phone / PC Layout"
    override val hologramReportDesc = "Hologram Security Report"
    override val languageSwitchDesc = "Switch Language (EN / PL)"
    override val signOutDesc = "Sign out"
    override val navDashboard = "Home"
    override val navProtectionVpn = "VPN/AV"
    override val navAntivirus = "Antivirus"
    override val antivirusPanelHeader = "Advanced Antivirus & Device Security Panel"
    override val dataProtectionTitle = "Data Protection & Zero-Trust Policy"
    override val termsConditionsTitle = "Terms & Conditions (SyncPower UK)"
    override val navThreatMap = "Map"
    override val threatMapHeader = "Global Cyber Threat Map & Live Attack Defense"
    override val navNetworkMonitor = "Traffic"
    override val networkMonitorHeader = "Real-Time Network Traffic & Bandwidth Monitor"
    override val navAppFirewall = "Firewall"
    override val appFirewallHeader = "Per-App Firewall & Internet Access Control"
    override val navScannedFiles = "Scans"
    override val scannedFilesHeader = "Scanned Files & Inspection History"
    override val navPhishingScanner = "Phishing"
    override val phishingScannerHeader = "SMS & URL Phishing Link Scanner"
    override val navVault = "AES-256"
    override val navAntiTheft = "Guard"
    override val navCloudPc = "Cloud"
    override val navDiagnostics = "System"
    override val navAccountBilling = "Account"
    override val navAiAdvisor = "AI Advisor"
    override val navWifiSecurity = "Wi-Fi Security"
    override val navCredentialBreach = "Credential Breach"
    override val navCredentialBreachShort = "Breach"
    override val navDesktopProtection = "Desktop Protection"
    override val navObdDiagnostics = "OBD Diagnostics"
    override val navInbox = "Inbox"
    override val navCyberDiscover = "CyberSentry TV"
    override val navCyberMarket = "CyberSentry Market"
    override val navFamilySafety = "Members & Sub-Accounts"
    override val navFamilySafetyShort = "Members"
    override val navSectionOverview = "Overview"
    override val navSectionDefense = "Threat Defense"
    override val navSectionNetwork = "Network & Privacy"
    override val navSectionDevices = "Devices & Tools"
    override val navSectionAccount = "Account & Ecosystem"
    override val drawerCloseMenuDesc = "Close Menu"
    override val drawerExpandSectionDesc = "Expand section"
    override val drawerCollapseSectionDesc = "Collapse section"
    override val drawerSubAccountDeviceLimitPrefix = "1-Device Limit"
    override val drawerSubAccountAssignedFallback = "Assigned Device"
    override val authTagline = "24/7 Mobile & PC Threat Defense"
    override val authHeaderTitle = "Connect your devices to CyberSentry Cloud"
    override val authHeaderSubtitle = "Sign in with Google to enable Mobile & PC sync, intruder photo & email alerts, AES-256 file vault, and remote theft data wipe."
    override val authBullet1 = "Antivirus, File/Network Scanner, VPN & Diagnostics"
    override val authBullet2 = "Private file encryption powered by AES-256-GCM"
    override val authBullet3 = "Cloud, account, browser sync & remote data wipe"
    override val authBullet4 = "Adaptive Mobile Phone and PC Workstation views"
    override val signInGoogle = "Sign in with Google"
    override val connectingCloud = "Connecting to cloud..."
    override val authFooterNote = "Secured by Firebase Auth • Zero-Trust Isolation"
    override val guard24hActivePill = "24H GUARD ACTIVE"
    override val guard24hPausedPill = "GUARD PAUSED"
    override val pcViewPill = "PC WORKSTATION VIEW"
    override val mobileViewPill = "MOBILE VIEW"
    override val systemProtected = "System Protected"
    override val devicesCountLabel = "devices"
    override val accountsCountLabel = "accounts"
    override val vpnEncrypted = "VPN Encrypted"
    override val vpnReady = "VPN Ready"
    override val hologramButton = "Hologram"
    override val summaryHeader = "Protection Summary (VPN • Antivirus • Cloud Sync)"
    override val allSafePill = "ALL SECURE"
    override val attentionNeededPill = "ATTENTION"
    override val vpnSummaryTitle = "CyberSentryVPN"
    override val vpnConnectedLabel = "CONNECTED"
    override val vpnDisconnectedLabel = "DISCONNECTED"
    override val vpnNodeLabel = "Server Location"
    override val vpnEncryptionLabel = "Encryption"
    override val vpnNetworkLabel = "Network"
    override val connectBtn = "Connect"
    override val disconnectBtn = "Disconnect"
    override val nodesBtn = "Configure"
    override val avSummaryTitle = "Antivirus & Scanner"
    override val avScanningLabel = "SCANNING"
    override val avProtectedLabel = "PROTECTED"
    override val avPausedLabel = "PAUSED"
    override val avGuard24hRow = "24h Shield"
    override val avGuardActiveDetail = "Active (Malware/Phishing)"
    override val avGuardOffDetail = "Disabled"
    override val avPackagesThreatsRow = "Packages / Threats"
    override val avSignaturesRow = "Signatures"
    override val scanBtn = "Scan"
    override val scanningBtn = "Scanning..."
    override val filesUrlBtn = "Files/URL"
    override val cloudSummaryTitle = "Cloud Sync & Vault"
    override val cloudSyncedLabel = "SYNCED"
    override val cloudCheckAccountsLabel = "CHECK ACCOUNTS"
    override val cloudDevicesRow = "Devices"
    override val cloudAccountsRow = "Accounts & Browsers"
    override val cloudVaultRow = "AES-256-GCM Vault"
    override val cloudPcBtn = "Cloud & PC"
    override val vaultShortBtn = "Vault"
    override val guard24hTitle = "24h Real-Time Monitoring & Protection"
    override val guard24hDesc = "Continuous network, packet, anti-tamper, and intrusion defense"
    override val autoUpdatesTitle = "Automatic Signature & Policy Updates"
    override val dbVersionLabel = "DB Version"
    override val originalOsLabel = "Original OS"
    override val yesLabel = "YES"
    override val warnLabel = "WARN"
    override val scanNowBtn = "Scan Now"
    override val updateDbBtn = "Update DB"
    override val threatFeedTitle = "Detected & Blocked Threat Alerts"
    override val eventsSuffix = "EVENTS"
    override val noActiveThreatsTitle = "No Active Threats"
    override val noActiveThreatsDesc = "Antivirus, anti-phishing, and network monitors report zero incidents."
    override val markResolvedBtn = "Mark Resolved"
    override val rotatingCodeTitle = "ANTI-HACKER CODE (ROTATES"
    override val apkSigLabel = "APK Signature"
    override val rotateCodeDesc = "Rotate protection code now"
    override val telemetryTitle = "24h Threat Telemetry"
    override val scorePrefix = "SCORE"
    override val blockedLabel = "Blocked"
    override val quarantinedLabel = "Quarantined"
    override val monitoringLiveLabel = "Monitor: 24/7 LIVE"
    override val hologramTitle = "Security Report • Hologram"
    override val hologramTiltHint = "Drag across the hologram seal to inspect 3D prism refraction"
    override val closeReportBtn = "Close Certificate"
    override val alarmActiveTitle = "ANTI-THEFT ALARM TRIGGERED"
    override val emergencyPinHint = "Enter Emergency PIN"
    override val invalidEmergencyPin = "Invalid Emergency PIN!"
    override val unlockEmergencyPinBtn = "Unlock with Emergency PIN"
    override val protectionVpnHeader = "Antivirus, Network Scanner & CyberSentryVPN"
    override val vpnShieldTitle = "CyberSentryVPN Shield"
    override val vpnShieldDesc = "Auto-configured VPN profile with Mesh Tunneling, Kill Switch, Custom IP & Home Router Gateway"
    override val avScannerTitle = "Antivirus & File Scanner"
    override val avScannerDesc = "Detects viruses, trojans, spyware, hidden PE/ELF binaries, and file phishing."
    override val fullScanBtn = "Full System Scan"
    override val scanAnyFileBtn = "Scan Any File (SHA-256 + Signatures)"
    override val fileCleanPill = "FILE CLEAN"
    override val fileThreatPill = "THREAT"
    override val networkScannerTitle = "Network & Anti-Phishing URL Scanner"
    override val urlInputLabel = "Paste URL or domain for Phishing/Trojan analysis"
    override val checkUrlBtn = "Check Link (Phishing / Spyware)"
    override val urlSafePill = "LINK SAFE"
    override val urlThreatPill = "THREAT DETECTED"
    override val appAuditHeader = "Installed Apps & APK Signature Audit"
    override val packagesSuffix = "PACKAGES"
    override val sourceLabel = "Source"
    override val accessLabel = "Access"
    override val vaultHeader = "Advanced AES-256-GCM Vault"
    override val vaultTitle = "Private File Encryption (AES-256)"
    override val vaultDesc = "256-bit key derived locally via PBKDF2WithHmacSHA256 (100,000 iterations, random 16B salt & 12B IV). Plaintext never leaves the device."
    override val vaultPassphraseLabel = "AES-256 Vault Master Passphrase (min. 4 chars)"
    override val encryptFileBtn = "Encrypt File"
    override val wipeVaultBtn = "Wipe Vault"
    override val wipeConfirmTitle = "Emergency / Remote Vault Wipe"
    override val wipeConfirmBody = "All locally encrypted files will be overwritten with random bytes and permanently deleted. Continue?"
    override val destroyDataBtn = "Destroy Data"
    override val cancelBtn = "Cancel"
    override val encryptedDocsTitle = "Encrypted Documents"
    override val vaultEmptyHint = "Vault is empty. Enter a passphrase above and pick any document, photo, or archive to encrypt with AES-256."
    override val localReadyLabel = "Local file ready"
    override val cloudMetadataOnlyLabel = "Cloud metadata only"
    override val encryptedPill = "ENCRYPTED"
    override val decryptBtn = "Decrypt"
    override val shredBtn = "Shred"
    override val antiTheftHeader = "Anti-Theft Defense & Alarm"
    override val attemptsLabel = "ATTEMPTS"
    override val intruderRulesTitle = "Intruder Defense Rules"
    override val intruderRulesBody = "• After 3 failed attempts (PIN, Password, Pattern, Biometric/Face): captures front-camera photo, saves to Gallery, and dispatches email alert.\n• After 5 failed attempts: triggers full-screen Flash Screen Alarm (strobe + torch + siren) locked until Emergency PIN is entered."
    override val grantCameraBtn = "Allow Front Camera (3-strike intruder photo)"
    override val lastPhotoSavedLabel = "Latest evidence saved to Gallery"
    override val lockConsoleTitle = "Verification Console (PIN / Password / Pattern / Biometric)"
    override val enterPinLabel = "Enter PIN (default 1234)"
    override val enterPasswordLabel = "Enter Password"
    override val verifyAccessBtn = "Verify Access"
    override val patternHint = "Draw pattern on the 3x3 grid (default: top row + right column 0-1-2-5-8):"
    override val biometricHint = "Use Android fingerprint or Face unlock. Failed authentication counts as an intrusion attempt."
    override val scanBiometricBtn = "Scan Face / Fingerprint"
    override val emergencySettingsTitle = "Emergency PIN & Email Alert Settings"
    override val emergencyPinFieldLabel = "Emergency PIN (disarms 5-strike alarm)"
    override val alertEmailFieldLabel = "Alert Email for 3-strike intruder photos"
    override val standardPinFieldLabel = "Standard PIN"
    override val standardPasswordFieldLabel = "Standard Password"
    override val standardPatternFieldLabel = "Pattern (0..8 indices, e.g. 0-1-2-5-8)"
    override val saveSettingsBtn = "Save Emergency PIN & Security Settings"
    override val intruderLogTitle = "Anti-Theft Incident Log"
    override val cloudPcHeader = "Mobile Devices, PC & Cloud Sync"
    override val addBtn = "Add"
    override val addDeviceTitle = "Add Mobile or PC Device"
    override val deviceNameLabel = "Device name"
    override val osNameLabel = "Operating system"
    override val syncBtn = "Sync"
    override val addAccountTitle = "Add Cloud / Browser / Account"
    override val accountNameLabel = "Name (e.g. Firefox PC, OneDrive)"
    override val remoteWipeConfirmTitle = "Remote Data Wipe"
    override val remoteWipeBtn = "Wipe Remotely"
    override val remoteWipeActionLabel = "Remote Data Wipe (Theft)"
    override val remoteWipeDoneLabel = "Data wiped remotely"
    override val syncedAccountsHeader = "Cloud, Account & Browser Sync"
    override val diagnosticsHeader = "Diagnostics, Original OS & Repair"
    override val refreshBtn = "Refresh"
    override val deviceTelemetryTitle = "Device Telemetry & OS Check"
    override val originalOsBadge = "ORIGINAL OS"
    override val rootRiskBadge = "ROOT RISK"
    override val autoRepairBtn = "Repair & Optimize Device"
    override val setBtn = "Fix"
    override val languageLabel = "Language"
    override val vpnProfileLabel = "VPN Profile"
    override val vpnAutoProfileBadge = "AUTO PROFILE"
    override val vpnLocationLabel = "Server Location"
    override val vpnVirtualIpLabel = "Virtual / Custom IP"
    override val vpnRealtimeSpeedLabel = "Live Traffic (RX / TX)"
    override val vpnUptimeLabel = "Live Uptime"
    override val vpnMeshTitle = "Mesh Tunneling (P2P Subnet)"
    override val vpnMeshDesc = "Routes encrypted 10.88.0.0/16 mesh traffic directly between your paired Mobile & PC devices."
    override val vpnKillSwitchTitle = "VPN Kill Switch"
    override val vpnKillSwitchDesc = "Locks all routes (0.0.0.0/0) inside CyberSentryVPN and blocks leaks if the uplink drops."
    override val vpnKillSwitchBlockedBadge = "KILL SWITCH LOCKED"
    override val vpnCountrySelectLabel = "Select Country"
    override val vpnServerSelectLabel = "Select Server"
    override val vpnCustomIpTitle = "Custom IP & DNS Configuration"
    override val vpnCustomVirtualIpLabel = "Custom Virtual Tunnel IP (IPv4, e.g. 10.8.0.50)"
    override val vpnCustomDnsLabel = "Custom DNS Server IP (e.g. 1.1.1.2)"
    override val vpnCustomEndpointLabel = "Custom Exit Node / VPS IP (optional)"
    override val vpnApplyIpBtn = "Apply Custom IP"
    override val vpnHomeRouterTitle = "Home Router Remote Gateway"
    override val vpnHomeRouterDesc = "Connect remotely to your home router to exit internet traffic via your residential ISP & access LAN."
    override val vpnHomeRouterAddressLabel = "Router Public IP / DDNS (e.g. home.ddns.net)"
    override val vpnHomeRouterPortLabel = "WireGuard / Tunnel Port"
    override val vpnHomeRouterSubnetLabel = "Home LAN Subnet (CIDR)"
    override val vpnConnectHomeRouterBtn = "Connect via Home Router"
    override val vpnDisconnectHomeRouterBtn = "Switch Back to VPN Server"
    override val vpnTestRouterBtn = "Probe Router"
    override val vpnSystemProfileBtn = "Device VPN Settings"
    override val vpnAddMeshPeerLabel = "Add Mesh Device (name)"
    override val statsWidgetsHeader = "Live Security & Permission Widgets"
    override val widgetNotificationsTitle = "Notifications"
    override val widgetLocationTitle = "GPS Location"
    override val widgetFilesContentTitle = "Files & Content"
    override val widgetSystemChangesTitle = "System Changes"
    override val avCard247Badge = "24/7 REAL-TIME"
    override val avInspectFileNowBtn = "Inspect File (Virus / Trojan / Phishing)"
    override val avThreatLogsTitle = "Malware & Threat Logs"
    override val nordNortonSuiteTitle = "NordVPN & Norton 360 Protection Suite"
    override val threatProtectionProTitle = "Threat Protection Pro (Ads & Trackers)"
    override val doubleVpnTitle = "Double VPN (Multi-Hop AES-256)"
    override val onionOverVpnTitle = "Onion Over VPN Routing"
    override val obfuscatedServersTitle = "Obfuscated Servers (Firewall Bypass)"
    override val darkWebMonitorTitle = "Norton Dark Web & Breach Monitor"
    override val smartFirewallTitle = "Norton Smart Wi-Fi Firewall"
    override val pingServersBtn = "Ping All Servers"
    override val scanDarkWebBtn = "Scan Dark Web for Breaches"
    override val findMyHeader = "Find My Device • Live GPS Track"
    override val findMyLiveTrackSwitch = "GPS Live Track"
    override val findMyLockBtn = "Live Lock"
    override val findMyUnlockBtn = "Release Lock"
    override val findMyWipeBtn = "Remote Wipe"
    override val findMySoundBtn = "Play Sound"
    override val findMyStopSoundBtn = "Stop Sound"
    override val findMyCameraPhotoBtn = "Camera Photo"
    override val findMyCameraVideoBtn = "Camera Video"
    override val findMyGrantLocationBtn = "Allow GPS Location"
    override val userDashboardTitle = "User Account, Plans & Billing"
    override val upgradePlanBtn = "Upgrade Plan"
    override val familyDevicesQuotaPrefix = "Family Devices Quota"
    override val plansTitle = "Subscription Packages (Free / Premium / Pro Ultimate)"
    override val billingSettingsTitle = "User Billing & Tax Data"
    override val invoicesHistoryTitle = "Professional Invoices (PDF)"
    override val previewInvoiceBtn = "Preview"
    override val exportPdfShareBtn = "PDF / Share"
    override val payAndUpgradeBtn = "Pay & Activate"
    override val protectedByTitle = "PROTECTED BY"
    override val protectedBySubtitle = "CyberSentry Security & Network"
    override val notificationsCenterTitle = "Notifications & Scan Results"
    override val notificationsCenterEmpty = "No notifications yet. Run an antivirus scan, file check, or terminal fix to see alerts."
    override val markAllReadBtn = "Mark Read"
    override val clearAllBtn = "Clear"
    override val pcToolsHeader = "PC Workstation Diagnostic & Repair Tools"
    override val pcToolsSubtitle = "Disk health, Smart Firewall ports, driver signatures & multi-device repair"
    override val runToolBtn = "Run Tool"
    override val terminalTitle = "CyberSentry SOC Terminal"
    override val terminalTargetComputer = "Computer (PC)"
    override val terminalTargetMobile = "Mobile Phone"
    override val terminalFixComputerBtn = "Fix Computer (PC)"
    override val terminalFixMobileBtn = "Fix Mobile Phone"
    override val terminalInputHint = "Command (help, fix --computer, fix --mobile, scan, update)"
    override val terminalRunBtn = "Run"
    override val updateSuccessBigTitle = "UPDATE SUCCESSFUL"
    override val updateSuccessBrandSubtitle = "SyncPower Dev&IT Solutions"
    override val openTerminalBtn = "Terminal / PC Fix"
    override val registerTabBtn = "Create CyberSentry Account"
    override val registerTitle = "CyberSentry Account Registration"
    override val registerSubtitle = "Register with email, password, and security PIN to activate cloud sync and 24/7 defense"
    override val emailLabel = "Email Address"
    override val passwordLabel = "Password"
    override val confirmPasswordLabel = "Confirm Password"
    override val registerActionBtn = "Register & Activate Protection"
    override val alreadyHaveAccountBtn = "Already have an account? Sign in"
    override val profileExpandedTitle = "Advanced Security Profile & Telemetry"
    override val securityFingerprintLabel = "AES-256 Vault Key Fingerprint"
    override val twoFactorAuthLabel = "Two-Factor Auth (2FA) & Biometrics"
    override val securityScoreLabel = "System Security Health Score"
    override val quickServiceWidgetsTitle = "Quick Service & Threat Widgets"
    override val quickBoostBtn = "Quick Security Boost & RAM Clean"
    override val pingSpeedTestBtn = "Test VPN Latency & Bandwidth"
    override val adminPanelTitle = "SyncPower UK Admin & Subscription Collection Portal"
    override val generateContractBtn = "Generate Service Contract"
    override val securityCertificateTitle = "App & Device Security Certificate"
    override val legalTermsTitle = "Terms, Privacy & Zero-Trust Statement"
    override val lockScreenWidgetLabel = "Lock Screen & Clock Face Shield"
    override val backgroundScanActiveLabel = "Background 24/7 Shield & Continuous Scan Active"
}

object PolishStrings : CyberStrings {
    override val subtitlePc = "PC Workstation SOC"
    override val subtitleMobile = "Mobile Security Suite"
    override val switchFormFactorDesc = "Przełącz widok Telefon / PC"
    override val hologramReportDesc = "Raport z hologramem"
    override val languageSwitchDesc = "Zmień język (EN / PL)"
    override val signOutDesc = "Wyloguj"
    override val navDashboard = "Pulpit"
    override val navProtectionVpn = "VPN/AV"
    override val navAntivirus = "Antywirus"
    override val antivirusPanelHeader = "Zaawansowany Panel Antywirusowy i Bezpieczeństwa Urządzeń"
    override val dataProtectionTitle = "Ochrona Danych i Polityka Zero-Trust"
    override val termsConditionsTitle = "Regulamin i Warunki Usług (SyncPower UK)"
    override val navThreatMap = "Mapa"
    override val threatMapHeader = "Globalna Mapa Zagrożeń Cybernetycznych i Blokady"
    override val navNetworkMonitor = "Ruch"
    override val networkMonitorHeader = "Monitor Ruchu Sieciowego i Zużycia Danych w Czasie Rzeczywistym"
    override val navAppFirewall = "Zapora"
    override val appFirewallHeader = "Zapora Sieciowa i Kontrola Dostępu do Internetu dla Aplikacji"
    override val navScannedFiles = "Skany"
    override val scannedFilesHeader = "Historia Skanowania i Sprawdzone Pliki"
    override val navPhishingScanner = "Phishing"
    override val phishingScannerHeader = "Skaner Linków Phishing SMS i URL"
    override val navVault = "AES-256"
    override val navAntiTheft = "Alarm"
    override val navCloudPc = "Chmura"
    override val navDiagnostics = "System"
    override val navAccountBilling = "Konto"
    override val navAiAdvisor = "Doradca AI"
    override val navWifiSecurity = "Bezpieczeństwo Wi-Fi"
    override val navCredentialBreach = "Wycieki Danych"
    override val navCredentialBreachShort = "Wycieki"
    override val navDesktopProtection = "Desktop Protection (PC)"
    override val navObdDiagnostics = "Diagnostyka OBD Base"
    override val navInbox = "Skrzynka"
    override val navCyberDiscover = "CyberSentry TV"
    override val navCyberMarket = "CyberSentry Market"
    override val navFamilySafety = "Członkowie i Sub-konta"
    override val navFamilySafetyShort = "Członkowie"
    override val navSectionOverview = "Przegląd"
    override val navSectionDefense = "Obrona przed zagrożeniami"
    override val navSectionNetwork = "Sieć i prywatność"
    override val navSectionDevices = "Urządzenia i narzędzia"
    override val navSectionAccount = "Konto i ekosystem"
    override val drawerCloseMenuDesc = "Ukryj menu"
    override val drawerExpandSectionDesc = "Rozwiń sekcję"
    override val drawerCollapseSectionDesc = "Zwiń sekcję"
    override val drawerSubAccountDeviceLimitPrefix = "Limit 1 urządzenia"
    override val drawerSubAccountAssignedFallback = "Urządzenie przypisane"
    override val authTagline = "Ochrona 24/7 dla Telefonu i PC"
    override val authHeaderTitle = "Połącz swoje urządzenia z chmurą CyberSentry"
    override val authHeaderSubtitle = "Zaloguj się kontem Google, aby uruchomić synchronizację urządzeń mobilnych i PC, alerty włamań, sejf AES-256 i zdalne czyszczenie danych."
    override val authBullet1 = "Antywirus, Skaner Plików/Sieci, VPN i Diagnostyka"
    override val authBullet2 = "Szyfrowanie prywatnych plików algorytmem AES-256-GCM"
    override val authBullet3 = "Synchronizacja kont, przeglądarek i zdalnego usuwania danych"
    override val authBullet4 = "Adaptacyjny widok Telefonu i Stacji Roboczej PC"
    override val signInGoogle = "Zaloguj przez Google"
    override val connectingCloud = "Łączenie z chmurą..."
    override val authFooterNote = "Chronione przez Firebase Auth • Izolacja Zero-Trust"
    override val guard24hActivePill = "OCHRONA 24H AKTYWNA"
    override val guard24hPausedPill = "OCHRONA WSTRZYMANA"
    override val pcViewPill = "WIDOK PC WORKSTATION"
    override val mobileViewPill = "WIDOK MOBILNY"
    override val systemProtected = "System Chroniony"
    override val devicesCountLabel = "urządzeń"
    override val accountsCountLabel = "kont"
    override val vpnEncrypted = "VPN Szyfrowany"
    override val vpnReady = "VPN Gotowy"
    override val hologramButton = "Hologram"
    override val summaryHeader = "Podsumowanie Ochrony (VPN • Antywirus • Chmura)"
    override val allSafePill = "WSZYSTKO BEZPIECZNE"
    override val attentionNeededPill = "WYMAGANA UWAGA"
    override val vpnSummaryTitle = "CyberSentryVPN"
    override val vpnConnectedLabel = "POŁĄCZONO"
    override val vpnDisconnectedLabel = "ROZŁĄCZONO"
    override val vpnNodeLabel = "Lokalizacja serwera"
    override val vpnEncryptionLabel = "Szyfrowanie"
    override val vpnNetworkLabel = "Sieć"
    override val connectBtn = "Połącz"
    override val disconnectBtn = "Rozłącz"
    override val nodesBtn = "Konfiguruj"
    override val avSummaryTitle = "Antywirus & Skaner"
    override val avScanningLabel = "SKANOWANIE"
    override val avProtectedLabel = "CHRONIONY"
    override val avPausedLabel = "WSTRZYMANY"
    override val avGuard24hRow = "Ochrona 24h"
    override val avGuardActiveDetail = "Aktywna (Wirusy/Phishing)"
    override val avGuardOffDetail = "Wyłączona"
    override val avPackagesThreatsRow = "Pakiety / Zagrożenia"
    override val avSignaturesRow = "Sygnatury"
    override val scanBtn = "Skanuj"
    override val scanningBtn = "Skanuję..."
    override val filesUrlBtn = "Pliki/URL"
    override val cloudSummaryTitle = "Cloud Sync & Sejf"
    override val cloudSyncedLabel = "ZSYNCHRONIZOWANO"
    override val cloudCheckAccountsLabel = "SPRAWDŹ KONTA"
    override val cloudDevicesRow = "Urządzenia"
    override val cloudAccountsRow = "Konta i Przeglądarki"
    override val cloudVaultRow = "Sejf AES-256-GCM"
    override val cloudPcBtn = "Chmura & PC"
    override val vaultShortBtn = "Sejf"
    override val guard24hTitle = "Monitoring i Ochrona 24h"
    override val guard24hDesc = "Ciągła kontrola sieci, pakietów, anty-tamper i blokady włamań"
    override val autoUpdatesTitle = "Automatyczne aktualizacje sygnatur"
    override val dbVersionLabel = "Wersja bazy"
    override val originalOsLabel = "Oryginalny OS"
    override val yesLabel = "TAK"
    override val warnLabel = "UWAGA"
    override val scanNowBtn = "Skanuj Teraz"
    override val updateDbBtn = "Aktualizuj Bazę"
    override val threatFeedTitle = "Komunikaty o wykrytych i zablokowanych zagrożeniach"
    override val eventsSuffix = "ZDARZEŃ"
    override val noActiveThreatsTitle = "Brak aktywnych zagrożeń"
    override val noActiveThreatsDesc = "Wszystkie skanery antywirusowe, anty-phishingowe i sieciowe nie wykryły incydentów."
    override val markResolvedBtn = "Oznacz jako rozwiązane"
    override val rotatingCodeTitle = "KOD ANTYHAKERSKI (ROTACJA"
    override val apkSigLabel = "Podpis APK"
    override val rotateCodeDesc = "Zmień kod ochrony teraz"
    override val telemetryTitle = "Telemetria zagrożeń 24h"
    override val scorePrefix = "WYNIK"
    override val blockedLabel = "Zablokowane"
    override val quarantinedLabel = "Kwarantanna"
    override val monitoringLiveLabel = "Monitoring: 24/7 LIVE"
    override val hologramTitle = "Raport Bezpieczeństwa • Hologram"
    override val hologramTiltHint = "Przesuń palcem po hologramie, aby zweryfikować efekt pryzmatu 3D"
    override val closeReportBtn = "Zamknij Certyfikat"
    override val alarmActiveTitle = "ALARM ANTYKRADZIEŻOWY AKTYWNY"
    override val emergencyPinHint = "Wprowadź Emergency PIN"
    override val invalidEmergencyPin = "Nieprawidłowy Emergency PIN!"
    override val unlockEmergencyPinBtn = "Odblokuj Emergency PIN"
    override val protectionVpnHeader = "Antywirus, Skaner Sieci i CyberSentryVPN"
    override val vpnShieldTitle = "CyberSentryVPN Shield"
    override val vpnShieldDesc = "Automatyczny profil VPN na urządzeniu z Mesh Tunneling, Kill Switch, własnym IP i bramką routera domowego"
    override val avScannerTitle = "Skaner Antywirusowy & Plików"
    override val avScannerDesc = "Wykrywanie wirusów, trojanów, spyware, ukrytych binariów PE/ELF oraz phishingu w plikach."
    override val fullScanBtn = "Pełne Skanowanie Systemu"
    override val scanAnyFileBtn = "Skanuj Dowolny Plik (SHA-256 + Sygnatury)"
    override val fileCleanPill = "PLIK CZYSTY"
    override val fileThreatPill = "ZAGROŻENIE"
    override val networkScannerTitle = "Skaner Sieci & Anty-Phishing URL"
    override val urlInputLabel = "Wklej link lub domenę do analizy Phishing/Trojan"
    override val checkUrlBtn = "Sprawdź Link (Phishing / Spyware)"
    override val urlSafePill = "LINK BEZPIECZNY"
    override val urlThreatPill = "WYKRYTO ZAGROŻENIE"
    override val appAuditHeader = "Audyt zainstalowanych aplikacji i podpisów APK"
    override val packagesSuffix = "PAKIETÓW"
    override val sourceLabel = "Źródło"
    override val accessLabel = "Dostęp"
    override val vaultHeader = "Zaawansowany Sejf AES-256-GCM"
    override val vaultTitle = "Szyfrowanie prywatnych plików AES-256"
    override val vaultDesc = "Klucz 256-bitowy generowany lokalnie z hasła (PBKDF2WithHmacSHA256, 100 000 iteracji, losowy Salt 16B i IV 12B). Żaden plik jawny nie opuszcza urządzenia."
    override val vaultPassphraseLabel = "Hasło główne Sejfu AES-256 (min. 4 znaki)"
    override val encryptFileBtn = "Szyfruj Plik"
    override val wipeVaultBtn = "Wymaż Sejf"
    override val wipeConfirmTitle = "Zdalne / Awaryjne Czyszczenie Sejfu"
    override val wipeConfirmBody = "Wszystkie zaszyfrowane pliki lokalne zostaną nadpisane losowymi bajtami i bezpowrotnie usunięte. Czy kontynuować?"
    override val destroyDataBtn = "Zniszcz Dane"
    override val cancelBtn = "Anuluj"
    override val encryptedDocsTitle = "Zaszyfrowane dokumenty"
    override val vaultEmptyHint = "Sejf jest pusty. Wpisz hasło powyżej i wybierz dowolny dokument, zdjęcie lub archiwum, aby zaszyfrować je algorytmem AES-256."
    override val localReadyLabel = "Plik lokalny gotowy"
    override val cloudMetadataOnlyLabel = "Tylko metadane chmury"
    override val encryptedPill = "ZASZYFROWANY"
    override val decryptBtn = "Odszyfruj"
    override val shredBtn = "Zniszcz"
    override val antiTheftHeader = "Ochrona Antykradzieżowa & Alarm"
    override val attemptsLabel = "PRÓBY"
    override val intruderRulesTitle = "Zasady Obrony Przed Intruzem"
    override val intruderRulesBody = "• Po 3 błędnych próbach (PIN, Hasło, Wzór, Biometria/Face): automatyczne zdjęcie z przedniej kamery, zapis do Galerii oraz wysyłka alertu na e-mail.\n• Po 5 błędnych próbach: pełnoekranowy Alarm Stroboskopowy (Flash Screen + Latarka + Syrena) blokujący dostęp do czasu podania Emergency PIN."
    override val grantCameraBtn = "Zezwól na przednią kamerę (zdjęcie przy 3 błędach)"
    override val lastPhotoSavedLabel = "Ostatni dowód zapisany w Galerii"
    override val lockConsoleTitle = "Konsola Weryfikacji (PIN / Hasło / Wzór / Biometria)"
    override val enterPinLabel = "Wpisz PIN (domyślnie 1234)"
    override val enterPasswordLabel = "Wpisz Hasło"
    override val verifyAccessBtn = "Sprawdź Dostęp"
    override val patternHint = "Narysuj wzór na siatce 3x3 (domyślnie: górny rząd i prawa kolumna 0-1-2-5-8):"
    override val biometricHint = "Użyj czytnika linii papilarnych lub Face ID systemu Android. Niepowodzenie zalicza próbę włamania."
    override val scanBiometricBtn = "Skanuj Twarz / Palec"
    override val emergencySettingsTitle = "Ustawienia Emergency PIN i Alertów E-mail"
    override val emergencyPinFieldLabel = "Emergency PIN (odblokowanie alarmu 5-prób)"
    override val alertEmailFieldLabel = "E-mail alarmowy na zdjęcia sprawcy (po 3 błędach)"
    override val standardPinFieldLabel = "PIN Standardowy"
    override val standardPasswordFieldLabel = "Hasło Standardowe"
    override val standardPatternFieldLabel = "Wzór (indeksy 0..8, np. 0-1-2-5-8)"
    override val saveSettingsBtn = "Zapisz Emergency PIN i Dane Ochrony"
    override val intruderLogTitle = "Dziennik Zdarzeń Antykradzieżowych"
    override val cloudPcHeader = "Urządzenia Mobilne, PC & Chmura"
    override val addBtn = "Dodaj"
    override val addDeviceTitle = "Dodaj Urządzenie Mobilne lub PC"
    override val deviceNameLabel = "Nazwa urządzenia"
    override val osNameLabel = "System operacyjny"
    override val syncBtn = "Synchronizuj"
    override val addAccountTitle = "Dodaj Chmurę / Przeglądarkę / Konto"
    override val accountNameLabel = "Nazwa (np. Firefox PC, OneDrive)"
    override val remoteWipeConfirmTitle = "Zdalne Usuwanie Danych"
    override val remoteWipeBtn = "Wyczyść Zdalnie"
    override val remoteWipeActionLabel = "Zdalne Usuwanie Danych (Kradzież)"
    override val remoteWipeDoneLabel = "Dane wyczyszczone zdalnie"
    override val syncedAccountsHeader = "Synchronizacja Chmury, Kont i Przeglądarek"
    override val diagnosticsHeader = "Diagnostyka, Oryginalność OS & Naprawa"
    override val refreshBtn = "Odśwież"
    override val deviceTelemetryTitle = "Odczyt Parametrów Urządzenia"
    override val originalOsBadge = "ORYGINALNY OS"
    override val rootRiskBadge = "RYZYKO ROOT"
    override val autoRepairBtn = "Napraw i Zoptymalizuj Urządzenie"
    override val setBtn = "Ustaw"
    override val languageLabel = "Język"
    override val vpnProfileLabel = "Profil VPN"
    override val vpnAutoProfileBadge = "AUTO PROFIL"
    override val vpnLocationLabel = "Lokalizacja serwera"
    override val vpnVirtualIpLabel = "Własne / Wirtualne IP"
    override val vpnRealtimeSpeedLabel = "Ruch na żywo (RX / TX)"
    override val vpnUptimeLabel = "Czas połączenia"
    override val vpnMeshTitle = "Tuneling Mesh (Podsieć P2P)"
    override val vpnMeshDesc = "Kieruje szyfrowany ruch podsieci 10.88.0.0/16 bezpośrednio między Twoim telefonem i PC."
    override val vpnKillSwitchTitle = "Kill Switch VPN"
    override val vpnKillSwitchDesc = "Blokuje wszystkie trasy (0.0.0.0/0) w CyberSentryVPN i odcina wycieki przy utracie łącza."
    override val vpnKillSwitchBlockedBadge = "KILL SWITCH ZABLOKOWAŁ"
    override val vpnCountrySelectLabel = "Wybierz Kraj"
    override val vpnServerSelectLabel = "Wybierz Serwer"
    override val vpnCustomIpTitle = "Własne IP i Konfiguracja DNS"
    override val vpnCustomVirtualIpLabel = "Własne IP tunelu (IPv4, np. 10.8.0.50)"
    override val vpnCustomDnsLabel = "Własny serwer DNS (np. 1.1.1.2)"
    override val vpnCustomEndpointLabel = "Własny adres IP serwera / VPS (opcjonalnie)"
    override val vpnApplyIpBtn = "Zastosuj Własne IP"
    override val vpnHomeRouterTitle = "Zdalny Router Domowy (Odbiór Internetu)"
    override val vpnHomeRouterDesc = "Połącz zdalnie z routerem domowym, aby odbierać internet przez domowe łącze i mieć dostęp do sieci LAN."
    override val vpnHomeRouterAddressLabel = "Publiczne IP / DDNS routera (np. dom.ddns.net)"
    override val vpnHomeRouterPortLabel = "Port tunelu (domyślnie 51820)"
    override val vpnHomeRouterSubnetLabel = "Podsieć LAN domu (CIDR)"
    override val vpnConnectHomeRouterBtn = "Połącz z Routerem Domowym"
    override val vpnDisconnectHomeRouterBtn = "Wróć do Serwera VPN"
    override val vpnTestRouterBtn = "Testuj Router"
    override val vpnSystemProfileBtn = "Profil VPN w Systemie"
    override val vpnAddMeshPeerLabel = "Dodaj węzeł Mesh (nazwa)"
    override val statsWidgetsHeader = "Widżety Statystyk, Uprawnień i Systemu"
    override val widgetNotificationsTitle = "Powiadomienia"
    override val widgetLocationTitle = "Lokalizacja GPS"
    override val widgetFilesContentTitle = "Pliki i Zawartość"
    override val widgetSystemChangesTitle = "Zmiany Systemu"
    override val avCard247Badge = "OCHRONA 24/7"
    override val avInspectFileNowBtn = "Skanuj Plik (Wirus / Trojan / Phishing)"
    override val avThreatLogsTitle = "Dziennik Zagrożeń Malware"
    override val nordNortonSuiteTitle = "Moduły NordVPN & Norton 360"
    override val threatProtectionProTitle = "Threat Protection Pro (Blokada Trackerów)"
    override val doubleVpnTitle = "Double VPN (Podwójne Szyfrowanie)"
    override val onionOverVpnTitle = "Onion Over VPN (Sieć Tor)"
    override val obfuscatedServersTitle = "Serwery Maskowane (Obfuscated)"
    override val darkWebMonitorTitle = "Norton Dark Web & Wycieki Haseł"
    override val smartFirewallTitle = "Norton Smart Firewall Wi-Fi"
    override val pingServersBtn = "Testuj Ping Serwerów"
    override val scanDarkWebBtn = "Skanuj Dark Web"
    override val findMyHeader = "Znajdź Urządzenie • Śledzenie GPS Live"
    override val findMyLiveTrackSwitch = "Śledzenie GPS Live"
    override val findMyLockBtn = "Blokuj Ekran"
    override val findMyUnlockBtn = "Odblokuj"
    override val findMyWipeBtn = "Wyczyść Zdalnie"
    override val findMySoundBtn = "Dźwięk / Syrena"
    override val findMyStopSoundBtn = "Wyłącz Dźwięk"
    override val findMyCameraPhotoBtn = "Kamera: Zdjęcie"
    override val findMyCameraVideoBtn = "Kamera: Wideo"
    override val findMyGrantLocationBtn = "Nadaj Uprawnienie GPS"
    override val userDashboardTitle = "Konto Użytkownika, Pakiety i Faktury"
    override val upgradePlanBtn = "Ulepsz Plan"
    override val familyDevicesQuotaPrefix = "Limit Urządzeń Rodziny"
    override val plansTitle = "Pakiety Ochrony (Free / Premium / Pro Ultimate)"
    override val billingSettingsTitle = "Dane Rozliczeniowe i NIP do Faktury"
    override val invoicesHistoryTitle = "Profesjonalne Faktury VAT (PDF)"
    override val previewInvoiceBtn = "Podgląd"
    override val exportPdfShareBtn = "PDF / Wyślij"
    override val payAndUpgradeBtn = "Zapłać i Aktywuj"
    override val protectedByTitle = "CHRONIONE PRZEZ"
    override val protectedBySubtitle = "CyberSentry Security & Network"
    override val notificationsCenterTitle = "Powiadomienia, Wyniki Skanowania i Alerty"
    override val notificationsCenterEmpty = "Brak powiadomień. Uruchom skanowanie antywirusowe, plik lub naprawę w terminalu."
    override val markAllReadBtn = "Przeczytane"
    override val clearAllBtn = "Wyczyść"
    override val pcToolsHeader = "Narzędzia Diagnostyczne i Naprawcze PC"
    override val pcToolsSubtitle = "Kontrola dysku SSD, portów zapory sieciowej, sterowników i naprawa komputerów"
    override val runToolBtn = "Uruchom"
    override val terminalTitle = "CyberSentry SOC Terminal"
    override val terminalTargetComputer = "Komputer (PC)"
    override val terminalTargetMobile = "Telefon (Mobile)"
    override val terminalFixComputerBtn = "Napraw Komputer (PC)"
    override val terminalFixMobileBtn = "Napraw Telefon"
    override val terminalInputHint = "Polecenie (help, fix --computer, fix --mobile, scan, update)"
    override val terminalRunBtn = "Wykonaj"
    override val updateSuccessBigTitle = "UPDATE SUCCESSFUL"
    override val updateSuccessBrandSubtitle = "SyncPower Dev&IT Solutions"
    override val openTerminalBtn = "Terminal / Naprawa PC"
    override val registerTabBtn = "Utwórz konto CyberSentry"
    override val registerTitle = "Rejestracja konta CyberSentry"
    override val registerSubtitle = "Zarejestruj się przez e-mail, hasło i PIN, aby aktywować chmurę i ochronę 24/7"
    override val emailLabel = "Adres e-mail"
    override val passwordLabel = "Hasło"
    override val confirmPasswordLabel = "Potwierdź hasło"
    override val registerActionBtn = "Zarejestruj i aktywuj ochronę"
    override val alreadyHaveAccountBtn = "Masz już konto? Zaloguj się"
    override val profileExpandedTitle = "Zaawansowany profil bezpieczeństwa i telemetria"
    override val securityFingerprintLabel = "Odcisk klucza sejfu AES-256"
    override val twoFactorAuthLabel = "Uwierzytelnianie dwuskładnikowe (2FA) i biometria"
    override val securityScoreLabel = "Wynik stanu bezpieczeństwa systemu"
    override val quickServiceWidgetsTitle = "Szybkie usługi i widżety zagrożeń"
    override val quickBoostBtn = "Szybkie czyszczenie pamięci i optymalizacja"
    override val pingSpeedTestBtn = "Test opóźnienia i prędkości VPN"
    override val adminPanelTitle = "Panel administratora i poboru subskrypcji SyncPower UK"
    override val generateContractBtn = "Generuj umowę świadczenia usług"
    override val securityCertificateTitle = "Certyfikat bezpieczeństwa aplikacji i urządzenia"
    override val legalTermsTitle = "Regulamin, prywatność i oświadczenie Zero-Trust"
    override val lockScreenWidgetLabel = "Tarcza zegara i blokada ekranu z ochroną"
    override val backgroundScanActiveLabel = "Tarcza 24/7 w tle i ciągłe skanowanie aktywne"
}

fun stringsFor(language: AppLanguage): CyberStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.PL -> PolishStrings
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }
val LocalStrings = staticCompositionLocalOf<CyberStrings> { EnglishStrings }
