package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DevicePlatform { MOBILE, PC }
enum class ThreatCategory { VIRUS, PHISHING, TROJAN, SPYWARE, NETWORK }
enum class ThreatSeverity { LOW, MEDIUM, HIGH, CRITICAL }
enum class ThreatActionStatus { BLOCKED, QUARANTINED, RESOLVED }
enum class AccountProviderType { CLOUD, BROWSER, ACCOUNT }
enum class AccountSyncStatus { SYNCED, WARNING, ACTION_REQUIRED }
enum class IntruderAuthMethod { PIN, PASSWORD, PATTERN, BIOMETRIC }

enum class SubscriptionTier(
    val maxDevices: Int,
    val monthlyUsd: Double,
    val yearlyUsd: Double,
    val monthlyGbp: Double = monthlyUsd,
    val yearlyGbp: Double = yearlyUsd,
    val displayTitle: String = ""
) {
    FREE(maxDevices = 2, monthlyUsd = 0.0, yearlyUsd = 0.0, monthlyGbp = 0.0, yearlyGbp = 0.0, displayTitle = "Free"),
    PRO(maxDevices = 5, monthlyUsd = 9.99, yearlyUsd = 89.99, monthlyGbp = 9.99, yearlyGbp = 89.99, displayTitle = "Pro"),
    // Backward-compatible alias for legacy Android Firestore records using planTier="PREMIUM"
    PREMIUM(maxDevices = 5, monthlyUsd = 9.99, yearlyUsd = 89.99, monthlyGbp = 9.99, yearlyGbp = 89.99, displayTitle = "Pro"),
    ULTIMATE(maxDevices = 10, monthlyUsd = 19.99, yearlyUsd = 179.99, monthlyGbp = 19.99, yearlyGbp = 179.99, displayTitle = "Ultimate"),
    BUSINESS(maxDevices = 50, monthlyUsd = 49.99, yearlyUsd = 449.99, monthlyGbp = 49.99, yearlyGbp = 449.99, displayTitle = "Business");

    fun canonicalTier(): SubscriptionTier = if (this == PREMIUM) PRO else this
    fun isPaid(): Boolean = canonicalTier() != FREE

    companion object {
        /** Canonical unified catalog displayed on both Android and Web. */
        val catalogEntries: List<SubscriptionTier> = listOf(FREE, PRO, ULTIMATE, BUSINESS)

        fun normalize(raw: String?): SubscriptionTier {
            return when (raw?.trim()?.uppercase()) {
                "PRO", "PREMIUM" -> PRO
                "ULTIMATE", "PRO ULTIMATE" -> ULTIMATE
                "BUSINESS", "ENTERPRISE" -> BUSINESS
                else -> FREE
            }
        }
    }
}

enum class PaymentProvider(val displayName: String) {
    PAYPAL("PayPal"),
    GOOGLE_PAY("Google Pay"),
    APPLE_PAY("Apple Pay"),
    STRIPE("Stripe")
}

inline fun <reified T : Enum<T>> safeEnum(raw: String, fallback: T): T =
    enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: fallback

@Keep
@IgnoreExtraProperties
data class SecurityProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val alertEmail: String = "",
    val emergencyPinConfigured: Boolean = true,
    val guard24hEnabled: Boolean = true,
    val autoUpdatesEnabled: Boolean = true,
    val definitionVersion: String = "2026.12.08-v4",
    val protectionCodeHash: String = "CS-8A4F-991C",
    val lastAuditScore: Long = 94L,
    val planTier: String = SubscriptionTier.FREE.name,
    val billingFullName: String = "",
    val billingCompany: String = "",
    val billingTaxId: String = "",
    val billingAddress: String = "",
    val billingCity: String = "",
    val billingPostalCode: String = "",
    val billingCountry: String = "United Kingdom",
    val phoneNumber: String = "",
    val paymentMethodLabel: String = "",
    val preferredPayment: String = PaymentProvider.STRIPE.name,
    val autoRenew: Boolean = true,
    val audioAlertsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun tierEnum(): SubscriptionTier = SubscriptionTier.normalize(planTier)
    fun paymentEnum(): PaymentProvider = safeEnum(preferredPayment, PaymentProvider.STRIPE)
}

@Keep
@IgnoreExtraProperties
data class ProtectedDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val platform: String = DevicePlatform.MOBILE.name,
    val osInfo: String = "",
    val originalSoftwareVerified: Boolean = true,
    val guard24hActive: Boolean = true,
    val vpnActive: Boolean = false,
    val remoteWipePending: Boolean = false,
    val wiped: Boolean = false,
    val securityScore: Long = 95L,
    val ownerName: String = "Primary User",
    val familyRole: String = "ADMIN",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val liveTrackEnabled: Boolean = false,
    val remoteLockActive: Boolean = false,
    val soundAlarmActive: Boolean = false,
    val cameraStatus: String = "IDLE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun platformEnum(): DevicePlatform = safeEnum(platform, DevicePlatform.MOBILE)
}

@Keep
@IgnoreExtraProperties
data class BillingInvoice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val invoiceNumber: String = "",
    val planTier: String = SubscriptionTier.PRO.name,
    val billingCycle: String = "MONTHLY",
    val amountUsd: Double = 0.0,
    val taxUsd: Double = 0.0,
    val totalUsd: Double = 0.0,
    val paymentProvider: String = PaymentProvider.STRIPE.name,
    val transactionRef: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerAddress: String = "",
    val taxId: String = "",
    val status: String = "PAID",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun tierEnum(): SubscriptionTier = SubscriptionTier.normalize(planTier)
    fun paymentEnum(): PaymentProvider = safeEnum(paymentProvider, PaymentProvider.STRIPE)
}

@Keep
@IgnoreExtraProperties
data class ThreatEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = ThreatCategory.VIRUS.name,
    val severity: String = ThreatSeverity.MEDIUM.name,
    val source: String = "",
    val actionStatus: String = ThreatActionStatus.BLOCKED.name,
    val deviceName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): ThreatCategory = safeEnum(category, ThreatCategory.VIRUS)
    fun severityEnum(): ThreatSeverity = safeEnum(severity, ThreatSeverity.MEDIUM)
    fun statusEnum(): ThreatActionStatus = safeEnum(actionStatus, ThreatActionStatus.BLOCKED)
}

@Keep
@IgnoreExtraProperties
data class SyncedAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val providerType: String = AccountProviderType.CLOUD.name,
    val twoFactorEnabled: Boolean = true,
    val antiPhishingEnabled: Boolean = true,
    val syncStatus: String = AccountSyncStatus.SYNCED.name,
    val breachCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun providerEnum(): AccountProviderType = safeEnum(providerType, AccountProviderType.CLOUD)
    fun syncStatusEnum(): AccountSyncStatus = safeEnum(syncStatus, AccountSyncStatus.SYNCED)
}

@Keep
@IgnoreExtraProperties
data class VaultFileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val originalName: String = "",
    val encryptedFileName: String = "",
    val sizeBytes: Long = 0L,
    val sha256Checksum: String = "",
    val algorithm: String = "AES-256-GCM",
    val encrypted: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IntruderLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authMethod: String = IntruderAuthMethod.PIN.name,
    val attemptCount: Long = 1L,
    val photoSavedToGallery: Boolean = false,
    val emailDispatchedTo: String = "",
    val flashAlarmTriggered: Boolean = false,
    val disarmedWithEmergencyPin: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun methodEnum(): IntruderAuthMethod = safeEnum(authMethod, IntruderAuthMethod.PIN)
}

data class DiagnosticCheck(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean,
    val canAutoRepair: Boolean = false,
    val opensSystemSettings: Boolean = false
)

data class InstalledAppAudit(
    val appName: String,
    val packageName: String,
    val installerLabel: String,
    val dangerousPermissions: List<String>,
    val debuggable: Boolean,
    val verifiedSource: Boolean,
    val certFingerprintShort: String
)

data class DeviceTelemetry(
    val model: String,
    val manufacturer: String,
    val osVersion: String,
    val securityPatch: String,
    val buildTags: String,
    val originalSoftwarePassed: Boolean,
    val rootDetected: Boolean,
    val adbEnabled: Boolean,
    val screenLockSecure: Boolean,
    val ramUsedPercent: Int,
    val storageFreeGb: Double,
    val batteryLevel: Int,
    val networkTransport: String,
    val vpnConnected: Boolean,
    val dnsServers: List<String>
)

data class PermissionWidgetState(
    val notificationsEnabled: Boolean = false,
    val fineLocationGranted: Boolean = false,
    val coarseLocationGranted: Boolean = false,
    val gpsProviderEnabled: Boolean = false,
    val cameraGranted: Boolean = false,
    val biometricReady: Boolean = false,
    val vpnProfilePrepared: Boolean = false
)

data class SystemChangeEvent(
    val id: String,
    val title: String,
    val detail: String,
    val severity: ThreatSeverity,
    val timestampLabel: String
)

data class LiveLocationSnapshot(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracyMeters: Float = 12f,
    val provider: String = "GPS",
    val speedKmh: Float = 0f,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val trackingActive: Boolean = false
)

enum class VpnProtocol(
    val displayName: String,
    val shortLabel: String,
    val transportLabel: String,
    val cipher: String,
    val defaultPort: Int,
    val mtu: Int,
    val summaryEn: String,
    val summaryPl: String,
    val badgeEn: String,
    val badgePl: String
) {
    AUTO(
        displayName = "Automatic (Smart Select)",
        shortLabel = "Auto",
        transportLabel = "Smart UDP/TCP",
        cipher = "ChaCha20-Poly1305 / AES-256-GCM",
        defaultPort = 51820,
        mtu = 1420,
        summaryEn = "Automatically selects the fastest stable tunnel for your current Wi-Fi or cellular network.",
        summaryPl = "Automatycznie dobiera najszybszy i najstabilniejszy tunel dla bieżącej sieci Wi-Fi lub LTE/5G.",
        badgeEn = "Recommended",
        badgePl = "Zalecany"
    ),
    WIREGUARD(
        displayName = "WireGuard (CyberLynx)",
        shortLabel = "WireGuard",
        transportLabel = "UDP :51820",
        cipher = "ChaCha20-Poly1305",
        defaultPort = 51820,
        mtu = 1420,
        summaryEn = "Ultra-low latency modern protocol ideal for mobile roaming and maximum throughput.",
        summaryPl = "Nowoczesny protokół o najniższym pingu, idealny do płynnego przełączania Wi-Fi/5G i wysokiej prędkości.",
        badgeEn = "Fastest",
        badgePl = "Najszybszy"
    ),
    OPENVPN_UDP(
        displayName = "OpenVPN (UDP)",
        shortLabel = "OpenVPN UDP",
        transportLabel = "UDP :1194",
        cipher = "AES-256-GCM",
        defaultPort = 1194,
        mtu = 1400,
        summaryEn = "Battle-tested security balancing high throughput with broad network compatibility.",
        summaryPl = "Sprawdzone szyfrowanie AES-256-GCM łączące dobrą wydajność z szeroką kompatybilnością sieciową.",
        badgeEn = "Balanced",
        badgePl = "Zbalansowany"
    ),
    OPENVPN_TCP(
        displayName = "OpenVPN (TCP)",
        shortLabel = "OpenVPN TCP",
        transportLabel = "TCP :443",
        cipher = "AES-256-GCM • TLS 1.3",
        defaultPort = 443,
        mtu = 1380,
        summaryEn = "Routes over HTTPS port 443 to bypass strict corporate firewalls and public Wi-Fi blocks.",
        summaryPl = "Działa na porcie HTTPS 443 — omija restrykcyjne zapory korporacyjne i blokady publicznego Wi-Fi.",
        badgeEn = "Stealth / Firewall",
        badgePl = "Omijanie Zapór"
    ),
    IKEV2(
        displayName = "IKEv2 / IPsec",
        shortLabel = "IKEv2/IPsec",
        transportLabel = "UDP :500/4500",
        cipher = "AES-256-CBC • SHA-384",
        defaultPort = 4500,
        mtu = 1400,
        summaryEn = "MOBIKE-enabled mobile protocol for seamless reconnection when switching networks.",
        summaryPl = "Protokół mobilny MOBIKE zapewniający błyskawiczne wznawianie połączenia przy zmianie sieci.",
        badgeEn = "Mobile Roaming",
        badgePl = "Mobilny"
    )
}

data class VpnServerNode(
    val id: String,
    val city: String,
    val country: String,
    val countryCode: String = "",
    val endpointHost: String = "1.1.1.1",
    val latencyMs: Int,
    val loadPercent: Int = 24,
    val online: Boolean = true,
    val protocol: String = "WireGuard • ChaCha20-Poly1305",
    val region: String = "Europe"
)

enum class VpnConnectionMode {
    SERVER,
    MESH,
    HOME_ROUTER,
    DOUBLE_VPN,
    ONION_OVER_VPN
}

data class VpnProfileConfig(
    val profileName: String = "CyberSentryVPN",
    val autoConfigured: Boolean = true,
    val protocol: VpnProtocol = VpnProtocol.WIREGUARD,
    val meshEnabled: Boolean = false,
    val killSwitchEnabled: Boolean = true,
    val customVirtualIp: String = "10.8.0.2",
    val customDnsIp: String = "1.1.1.2",
    val customEndpointIp: String = "",
    val homeRouterName: String = "Home Fiber Router",
    val homeRouterAddress: String = "",
    val homeRouterPort: Int = 51820,
    val homeRouterLanSubnet: String = "192.168.1.0/24",
    val connectionMode: VpnConnectionMode = VpnConnectionMode.SERVER,
    val threatProtectionPro: Boolean = true,
    val doubleVpnEnabled: Boolean = false,
    val onionOverVpn: Boolean = false,
    val obfuscatedServers: Boolean = false,
    val darkWebMonitorEnabled: Boolean = true,
    val smartFirewallEnabled: Boolean = true
)

data class VpnLiveMetrics(
    val connected: Boolean = false,
    val profileName: String = "CyberSentryVPN",
    val activeLocation: String = "Warsaw, Poland",
    val activeProtocol: VpnProtocol = VpnProtocol.WIREGUARD,
    val activeVirtualIp: String = "10.8.0.2",
    val activeDns: String = "1.1.1.2",
    val mode: VpnConnectionMode = VpnConnectionMode.SERVER,
    val meshActive: Boolean = false,
    val meshPeersCount: Int = 2,
    val killSwitchActive: Boolean = true,
    val killSwitchBlocked: Boolean = false,
    val homeRouterConnected: Boolean = false,
    val homeRouterPingMs: Int? = null,
    val blockedTrackersCount: Int = 0,
    val uptimeSeconds: Long = 0L,
    val rxKbps: Long = 0L,
    val txKbps: Long = 0L,
    val totalRxBytes: Long = 0L,
    val totalTxBytes: Long = 0L
)

data class MeshPeerNode(
    val id: String,
    val name: String,
    val meshIp: String,
    val platform: DevicePlatform,
    val latencyMs: Int,
    val online: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class FileScanReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val sizeBytes: Long = 0L,
    val sha256: String = "",
    val detectedThreat: String? = null,
    val category: String? = null,
    val clean: Boolean = true,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class UrlScanReport(
    val url: String,
    val safe: Boolean,
    val riskReason: String,
    val category: ThreatCategory?
)

enum class CyberNavDestination {
    DASHBOARD,
    PROTECTION_VPN,
    ANTIVIRUS_PANEL,
    THREAT_MAP,
    NETWORK_MONITOR,
    APP_FIREWALL,
    PHISHING_SCANNER,
    WIFI_SECURITY,
    CREDENTIAL_BREACH,
    SCANNED_FILES,
    VAULT_AES256,
    ANTI_THEFT,
    CLOUD_PC_SYNC,
    DESKTOP_PROTECTION,
    OBD_DIAGNOSTICS,
    DIAGNOSTICS,
    ACCOUNT_BILLING,
    CYBER_DISCOVER,
    CYBERSENTRY_MARKET,
    FAMILY_SAFETY,
    AI_ADVISOR,
    INBOX
}

enum class LayoutFormFactor {
    PHONE,
    PC_WORKSTATION
}

enum class NotificationCategory {
    SCAN,
    THREAT,
    PC_TOOLS,
    TERMINAL,
    SYSTEM_UPDATE
}

data class SecurityNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val category: NotificationCategory,
    val severity: ThreatSeverity = ThreatSeverity.LOW,
    val timestampLabel: String,
    val unread: Boolean = true
)

enum class TerminalTarget {
    COMPUTER_PC,
    MOBILE_PHONE
}

data class TerminalLogEntry(
    val id: String,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isSuccess: Boolean = false,
    val timestamp: String = ""
)

data class PcDiagnosticTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val platformBadge: String,
    val statusLabel: String,
    val lastResult: String,
    val passed: Boolean = true,
    val running: Boolean = false
)

data class UpdateSuccessBannerData(
    val version: String,
    val summary: String,
    val timestampLabel: String
)

@Keep
@IgnoreExtraProperties
data class VaultCredentialItem(
    @DocumentId val id: String = java.util.UUID.randomUUID().toString(),
    val userId: String = "",
    val serviceName: String = "",
    val username: String = "",
    val encryptedPass: String = "",
    val strengthScore: Int = 0,
    val strengthLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AppNetworkUsageItem(
    val id: String,
    val appName: String,
    val packageName: String,
    val rxBytes: Long,
    val txBytes: Long,
    val activeConnectionsCount: Int,
    val isSuspiciousLeak: Boolean = false,
    val firewallBlocked: Boolean = false
)

data class ActiveNetworkConnection(
    val id: String,
    val processName: String,
    val remoteHost: String,
    val remotePort: Int,
    val protocol: String,
    val bytesTransferred: Long,
    val flaggedLeak: Boolean = false
)

const val CYBERSENTRY_SUPPORT_EMAIL = "skolawa8@gmail.com"

enum class AuditReportPeriod(
    val code: String,
    val labelEn: String,
    val labelPl: String,
    val intervalDays: Int
) {
    WEEKLY("WEEKLY", "Weekly Audit", "Raport Tygodniowy", 7),
    MONTHLY("MONTHLY", "Monthly Audit", "Raport Miesięczny", 30),
    YEARLY("YEARLY", "Yearly Audit", "Raport Roczny", 365)
}

data class PaymentReminderState(
    val activeTier: SubscriptionTier = SubscriptionTier.FREE,
    val nextDueDateLabel: String = "N/A",
    val daysUntilDue: Int = 30,
    val amountDueUsd: Double = 0.0,
    val billingCycle: String = "MONTHLY",
    val autoRemindEnabled: Boolean = true,
    val hasPaymentProblem: Boolean = false,
    val hasAccountProblem: Boolean = false,
    val issueSummaryEn: String = "Account & billing standing is healthy.",
    val issueSummaryPl: String = "Status konta i płatności jest prawidłowy."
)

enum class InboxMessageCategory {
    DOCUMENT,
    INVOICE,
    SUPPORT,
    MEMBER_CHAT,
    AI_AGENT_BRIEF,
    VERIFICATION,
    ALARM_MEDIA,
    AUDIT_REPORT,
    PAYMENT_ALERT
}

data class InboxMessage(
    val id: String,
    val sender: String,
    val recipient: String,
    val subject: String,
    val body: String,
    val category: InboxMessageCategory,
    val timestampLabel: String,
    val attachmentName: String? = null,
    val verifiedClean: Boolean = true,
    val unread: Boolean = true
)

enum class SubAccountStatus {
    ACTIVE,
    SUSPENDED,
    PENDING
}

enum class CredentialsEmailStatus {
    SENT,
    FAILED,
    COPIED_MANUALLY,
    NOT_SENT
}

enum class MemberMessageStatus {
    OPEN,
    RESOLVED,
    ARCHIVED
}

@Keep
@IgnoreExtraProperties
data class SubAccountMember(
    @DocumentId val id: String = "",
    val mainAccountId: String = "",
    val mainOwnerName: String = "",
    val mainOwnerEmail: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "MEMBER",
    val status: String = SubAccountStatus.ACTIVE.name,
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val deviceModel: String = "",
    val linkedDeviceId: String = "",
    val linkedDeviceName: String = "",
    val lastActiveLabel: String = "Never",
    val emailDeliveryStatus: String = CredentialsEmailStatus.NOT_SENT.name,
    val inboxEmailAlertsEnabled: Boolean = true,
    val accessCode: String = "",
    val maxScreenTimeMinutes: Int = 180,
    val webFilterActive: Boolean = true,
    val remoteLocked: Boolean = false,
    val canManageBilling: Boolean = false,
    val canChangeGlobalSettings: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): SubAccountStatus = safeEnum(status, SubAccountStatus.ACTIVE)
    fun emailStatusEnum(): CredentialsEmailStatus = safeEnum(emailDeliveryStatus, CredentialsEmailStatus.NOT_SENT)
}

@Keep
@IgnoreExtraProperties
data class SubAccountMessage(
    @DocumentId val id: String = "",
    val mainAccountId: String = "",
    val subAccountId: String = "",
    val subAccountName: String = "",
    val subAccountEmail: String = "",
    val fromAdmin: Boolean = false,
    val senderName: String = "",
    val senderEmail: String = "",
    val subject: String = "",
    val body: String = "",
    val status: String = MemberMessageStatus.OPEN.name,
    val unreadByAdmin: Boolean = true,
    val unreadByMember: Boolean = false,
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): MemberMessageStatus = safeEnum(status, MemberMessageStatus.OPEN)
}

data class ActiveSubAccountSession(
    val subAccountId: String,
    val mainAccountId: String,
    val mainOwnerName: String,
    val mainOwnerEmail: String,
    val memberName: String,
    val memberEmail: String,
    val boundDeviceId: String,
    val boundDeviceName: String
)

@Keep
@IgnoreExtraProperties
data class TvBroadcastConfig(
    @DocumentId val id: String = "cybersentry_tv",
    val channelId: String = "cybersentry_tv",
    val canvaGraphicUrl: String = "",
    val themeIndex: Int = 0,
    val featuredPromoTime: String = "16:00 • 4:00 PM",
    val featuredPromoTitle: String = "How Fix Your Screen — Live Repair & Protection Desk",
    val updatedByEmail: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TvStudioItemType {
    STATION_INTRO,
    COMMERCIAL_AD,
    CUSTOM_VIDEO,
    CANVA_BUMPER
}

enum class TvStudioMediaFormat {
    VIDEO_STREAM,
    CANVA_IMAGE
}

@Keep
@IgnoreExtraProperties
data class TvStudioBroadcastItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val itemType: String = TvStudioItemType.CUSTOM_VIDEO.name,
    val mediaFormat: String = TvStudioMediaFormat.VIDEO_STREAM.name,
    val mediaUrl: String = "",
    val category: String = "ALL",
    val airTime: String = "AUTO",
    val durationSeconds: Int = 10,
    val enabled: Boolean = true,
    val orderIndex: Int = 0,
    val createdByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun itemTypeEnum(): TvStudioItemType = safeEnum(itemType, TvStudioItemType.CUSTOM_VIDEO)
    fun mediaFormatEnum(): TvStudioMediaFormat = safeEnum(mediaFormat, TvStudioMediaFormat.VIDEO_STREAM)
}

@Keep
@IgnoreExtraProperties
data class AdminPayoutConfig(
    @DocumentId val id: String = "primary",
    val adminEmail: String = "skolawa8@gmail.com",
    val paypalPayoutEmail: String = CYBERSENTRY_SUPPORT_EMAIL,
    val paypalSynced: Boolean = true,
    val googlePayMerchantId: String = "GPay-SyncPower-UK",
    val googlePaySynced: Boolean = false,
    val bankAccountHolder: String = "SyncPower Dev&IT Solutions",
    val bankName: String = "UK Business Bank",
    val bankAccountMasked: String = "GB** **** 0000",
    val payoutCardLabel: String = "Business Debit •••• 0000",
    val autoRouteAllSubscriptionsToPayPal: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicCheckoutConfig(
    @DocumentId val id: String = "primary",
    val merchantDisplayName: String = "SyncPower Dev&IT Solutions",
    val paypalMerchantEmail: String = CYBERSENTRY_SUPPORT_EMAIL,
    val payoutRoutingEnabled: Boolean = true,
    val updatedByEmail: String = "skolawa8@gmail.com",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class EmailTemplateType(val code: String, val labelEn: String, val labelPl: String) {
    VERIFICATION("verification", "Verification", "Weryfikacja"),
    SCAN_REPORT("scan_report", "Scan Report", "Raport Skanu"),
    DIAGNOSTIC_REPORT("diagnostic_report", "Diagnostics", "Diagnostyka"),
    SECURITY_ALERT("security_alert", "Security Alert", "Alert Bezp."),
    INVOICE("invoice", "Invoice", "Faktura"),
    CONTRACT("contract", "Contract", "Umowa"),
    SUBSCRIPTION("subscription", "Subscription", "Subskrypcja"),
    SUBACCOUNT_CREDENTIALS("subaccount_credentials", "Sub-Account Invite", "Dane Subkonta"),
    SUBACCOUNT_INBOX_TO_ADMIN("subaccount_inbox_to_admin", "Member Request", "Prośba Członka"),
    ADMIN_REPLY_TO_SUBACCOUNT("admin_reply_to_subaccount", "Admin Reply", "Odpowiedź Admina")
}

enum class EmailDeliveryStatus {
    SENT_GRAPH,
    SENT_RELAY,
    SENT_SMTP,
    QUEUED_RETRY,
    CONFIG_REQUIRED,
    FAILED
}

enum class EmailTransportMode {
    CLOUD_RELAY,
    MICROSOFT_GRAPH,
    SMTP_STARTTLS,
    LOCAL_INTENT_FALLBACK
}

data class EmailCustomerContext(
    // Customer Profile
    val customerName: String = "",
    val customerEmail: String = "",
    val companyName: String = "",
    val accountId: String = "",
    val planName: String = "FREE",
    // Device & Security Context
    val deviceName: String = "",
    val deviceId: String = "",
    val osVersion: String = "",
    val ipAddress: String = "",
    val lastScanDate: String = "",
    val threatCount: Int = 0,
    val resolvedThreatCount: Int = 0,
    val securityScore: Int = 0,
    val diagnosticSummary: String = "",
    val reportUrl: String = "https://cybersentry.syncpower.uk/reports",
    // Verification & Alert Context
    val verificationCode: String = "",
    val verificationExpiresMinutes: Int = 15,
    val alertTitle: String = "",
    val alertSeverity: String = "HIGH",
    // Billing & Legal Context
    val invoiceNumber: String = "",
    val invoiceAmount: String = "",
    val currency: String = "USD",
    val dueDate: String = "",
    val billingPeriod: String = "MONTHLY",
    val contractId: String = "",
    val contractStartDate: String = "",
    val contractEndDate: String = "",
    val subscriptionStatus: String = "ACTIVE",
    val subscriptionEvent: String = "ACTIVATED",
    val renewalDate: String = "",
    val portalUrl: String = "https://cybersentry.syncpower.uk/portal",
    // Sub-Account & Inbox Notification Context
    val mainOwnerName: String = "",
    val temporaryPassword: String = "",
    val messagePreview: String = "",
    val senderDetails: String = "",
    val loginPortalUrl: String = "https://cybersentry.syncpower.uk/login?tab=sub-account"
)

data class RenderedEmailPayload(
    val templateType: EmailTemplateType,
    val language: String,
    val senderEmail: String,
    val recipientEmail: String,
    val subject: String,
    val htmlBody: String,
    val plainTextBody: String,
    val missingRequiredFields: List<String> = emptyList()
) {
    val isValid: Boolean get() = missingRequiredFields.isEmpty() && recipientEmail.contains("@")
}

data class GraphHealthCheckResult(
    val healthy: Boolean,
    val transportMode: EmailTransportMode,
    val senderEmail: String,
    val statusTitleEn: String,
    val statusTitlePl: String,
    val detailsEn: String,
    val detailsPl: String,
    val checkedAtLabel: String
)

@Keep
@IgnoreExtraProperties
data class EmailAuditLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderEmail: String = CYBERSENTRY_SUPPORT_EMAIL,
    val recipientEmail: String = "",
    val templateType: String = EmailTemplateType.VERIFICATION.code,
    val language: String = "en",
    val subject: String = "",
    val status: String = EmailDeliveryStatus.CONFIG_REQUIRED.name,
    val transport: String = EmailTransportMode.MICROSOFT_GRAPH.name,
    val messageId: String = "",
    val errorMessage: String = "",
    val retryCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): EmailDeliveryStatus = safeEnum(status, EmailDeliveryStatus.CONFIG_REQUIRED)
    fun templateEnum(): EmailTemplateType =
        EmailTemplateType.entries.firstOrNull { it.code.equals(templateType, ignoreCase = true) || it.name.equals(templateType, ignoreCase = true) }
            ?: EmailTemplateType.VERIFICATION
}

@Keep
@IgnoreExtraProperties
data class ParentalControlPolicy(
    @DocumentId val id: String = "",
    val userId: String = "",
    val childName: String = "",
    val deviceName: String = "",
    val dailyLimitMinutes: Long = 120L,
    val usedMinutesToday: Long = 35L,
    val bedtimeEnabled: Boolean = true,
    val bedtimeStart: String = "21:30",
    val bedtimeEnd: String = "07:00",
    val webFilterLevel: String = "STRICT",
    val blockedCategories: String = "ADULT,GAMBLING,GAMES,SOCIAL",
    val devicePaused: Boolean = false,
    val locationTrackingEnabled: Boolean = true,
    val safeZoneName: String = "Home / School",
    val safeZoneRadiusMeters: Long = 500L,
    val lastLatitude: Double = 52.2297,
    val lastLongitude: Double = 21.0122,
    val lastLocationLabel: String = "Safe Zone • Home",
    val lastActivitySummary: String = "Safe browsing active • 0 blocked attempts",
    val batteryPercent: Long = 86L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
