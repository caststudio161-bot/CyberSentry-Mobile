package com.example.security

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AdminPayoutConfig
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.SecurityProfile
import com.example.data.model.SubscriptionTier
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Unified Web <-> Android Connection Bridge.
 * Bridges the CyberSentry Android app (`com.aistudio.cybersentry.kxvqpm`, Firestore project gen-lang-client-0022109366)
 * with the CyberSentry Web app (`gen-lang-client-0362450563` / Base44) using shared URLs, unified plan catalog,
 * account identity comparison, and JSON snapshot export/import.
 */
object WebBridgeSyncEngine {

    const val WEB_SHARED_URL = "https://cybersentry.ai.studio"
    const val WEB_SYNCPOWERHOST_URL = "https://cybersentry.syncpowerhost.com"
    const val WEB_DEV_URL = "https://ais-dev-eifado5ojf6k7kvdw3r3ek-70835068607.europe-west2.run.app"
    const val ANDROID_PACKAGE_ID = "com.aistudio.cybersentry.kxvqpm"
    const val ANDROID_FIREBASE_PROJECT = "gen-lang-client-0362450563"
    const val WEB_FIREBASE_PROJECT = "gen-lang-client-0362450563"
    const val UNIFIED_ADMIN_EMAIL = "skolawa8@gmail.com"
    const val SCHEMA_VERSION = "unified-v1"

    data class UnifiedAccountSnapshot(
        val platform: String = "ANDROID",
        val schemaVersion: String = SCHEMA_VERSION,
        val email: String = "",
        val uid: String = "",
        val accountSyncCode: String = "",
        val planTier: String = SubscriptionTier.FREE.name,
        val currency: String = "GBP",
        val maxDevices: Int = SubscriptionTier.FREE.maxDevices,
        val devicesCount: Int = 0,
        val billingFullName: String = "",
        val billingCountry: String = "United Kingdom",
        val paymentProvider: String = "PAYPAL",
        val payoutPayPalEmail: String = "",
        val payoutGooglePayId: String = "",
        val payoutBankMasked: String = "",
        val autoRouteToPayPal: Boolean = false,
        val isAdmin: Boolean = false,
        val exportedAtIso: String = ""
    )

    data class ComparisonRow(
        val fieldEn: String,
        val fieldPl: String,
        val androidValue: String,
        val webValue: String,
        val matched: Boolean
    )

    data class AccountComparisonReport(
        val rows: List<ComparisonRow>,
        val matchedCount: Int,
        val totalCount: Int,
        val isSameAccount: Boolean,
        val isFullySynced: Boolean,
        val summaryEn: String,
        val summaryPl: String
    )

    /**
     * Computes a deterministic, non-secret per-account pairing code (CS-XXXX-XXXX-XXXX)
     * from the account UID and normalized email using SHA-256.
     * Matches Web's computeAccountSyncCodeAsync() byte-for-byte.
     */
    fun generateAccountSyncCode(uid: String, email: String): String {
        val cleanUid = uid.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanUid.isEmpty() && cleanEmail.isEmpty()) return ""
        val input = "$SCHEMA_VERSION:$cleanUid:$cleanEmail".toByteArray(Charsets.UTF_8)
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(input)
        val hex = buildString {
            for (i in 0 until 6) {
                append(String.format(Locale.US, "%02X", digest[i]))
            }
        }
        return "CS-${hex.substring(0, 4)}-${hex.substring(4, 8)}-${hex.substring(8, 12)}"
    }

    fun buildAndroidSnapshot(
        userEmail: String,
        userId: String,
        profile: SecurityProfile?,
        devicesCount: Int,
        adminPayoutConfig: AdminPayoutConfig,
        isAdmin: Boolean
    ): UnifiedAccountSnapshot {
        val canonical = SubscriptionTier.normalize(profile?.planTier)
        val cleanEmail = userEmail.trim().lowercase(Locale.US)
        val effectiveIsAdmin = isAdmin || cleanEmail.equals(UNIFIED_ADMIN_EMAIL, ignoreCase = true)
        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return UnifiedAccountSnapshot(
            platform = "ANDROID",
            schemaVersion = SCHEMA_VERSION,
            email = cleanEmail,
            uid = userId,
            accountSyncCode = generateAccountSyncCode(userId, cleanEmail),
            planTier = canonical.name,
            currency = "GBP",
            maxDevices = canonical.maxDevices,
            devicesCount = devicesCount,
            billingFullName = profile?.billingFullName.orEmpty(),
            billingCountry = profile?.billingCountry?.ifBlank { "United Kingdom" } ?: "United Kingdom",
            paymentProvider = profile?.preferredPayment?.ifBlank { "PAYPAL" } ?: "PAYPAL",
            payoutPayPalEmail = if (effectiveIsAdmin) {
                adminPayoutConfig.paypalPayoutEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL }
            } else {
                ""
            },
            payoutGooglePayId = if (effectiveIsAdmin) adminPayoutConfig.googlePayMerchantId else "",
            payoutBankMasked = if (effectiveIsAdmin) adminPayoutConfig.bankAccountMasked else "",
            autoRouteToPayPal = if (effectiveIsAdmin) adminPayoutConfig.autoRouteAllSubscriptionsToPayPal else false,
            isAdmin = effectiveIsAdmin,
            exportedAtIso = isoFmt.format(Date())
        )
    }

    fun exportSnapshotJson(snapshot: UnifiedAccountSnapshot): String {
        val syncCode = snapshot.accountSyncCode.ifBlank {
            generateAccountSyncCode(snapshot.uid, snapshot.email)
        }
        val json = JSONObject().apply {
            put("schemaVersion", snapshot.schemaVersion)
            put("platform", snapshot.platform)
            put("androidPackageId", ANDROID_PACKAGE_ID)
            put("webSharedUrl", WEB_SHARED_URL)
            put("webDevUrl", WEB_DEV_URL)
            put("email", snapshot.email)
            put("uid", snapshot.uid)
            put("accountSyncCode", syncCode)
            put("planTier", SubscriptionTier.normalize(snapshot.planTier).name)
            put("currency", snapshot.currency)
            put("maxDevices", snapshot.maxDevices)
            put("devicesCount", snapshot.devicesCount)
            put("billingFullName", snapshot.billingFullName)
            put("billingCountry", snapshot.billingCountry)
            put("paymentProvider", snapshot.paymentProvider)
            put("isAdmin", snapshot.isAdmin)
            put("exportedAtIso", snapshot.exportedAtIso)
            if (snapshot.isAdmin) {
                put("adminEmail", UNIFIED_ADMIN_EMAIL)
                put(
                    "payoutConfig",
                    JSONObject().apply {
                        put("paypalPayoutEmail", snapshot.payoutPayPalEmail)
                        put("googlePayMerchantId", snapshot.payoutGooglePayId)
                        put("bankAccountMasked", snapshot.payoutBankMasked)
                        put("autoRouteAllSubscriptionsToPayPal", snapshot.autoRouteToPayPal)
                    }
                )
            }
        }
        return json.toString(2)
    }

    fun parseSnapshotJson(rawJson: String): Result<UnifiedAccountSnapshot> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.startsWith("{")) { "Invalid JSON snapshot format" }
            val obj = JSONObject(trimmed)
            val payout = obj.optJSONObject("payoutConfig")
            val rawTier = obj.optString("planTier", obj.optString("package_tier", "FREE"))
            val canonical = SubscriptionTier.normalize(rawTier)
            val emailVal = obj.optString("email", "").trim().lowercase(Locale.US)
            val uidVal = obj.optString("uid", "").trim()
            val verifiedAdmin = emailVal.equals(UNIFIED_ADMIN_EMAIL, ignoreCase = true)
            val codeVal = obj.optString("accountSyncCode", "").trim().ifBlank {
                generateAccountSyncCode(uidVal, emailVal)
            }
            UnifiedAccountSnapshot(
                platform = obj.optString("platform", "WEB").uppercase(Locale.US),
                schemaVersion = obj.optString("schemaVersion", SCHEMA_VERSION),
                email = emailVal,
                uid = uidVal,
                accountSyncCode = codeVal,
                planTier = canonical.name,
                currency = obj.optString("currency", "GBP").uppercase(Locale.US),
                maxDevices = obj.optInt("maxDevices", canonical.maxDevices),
                devicesCount = obj.optInt("devicesCount", 0),
                billingFullName = obj.optString("billingFullName", obj.optString("fullName", "")),
                billingCountry = obj.optString("billingCountry", obj.optString("country", "United Kingdom")),
                paymentProvider = obj.optString("paymentProvider", "PAYPAL").uppercase(Locale.US),
                payoutPayPalEmail = if (verifiedAdmin) {
                    payout?.optString("paypalPayoutEmail", "") ?: obj.optString("payoutPayPalEmail", "")
                } else {
                    ""
                },
                payoutGooglePayId = if (verifiedAdmin) {
                    payout?.optString("googlePayMerchantId", "") ?: obj.optString("payoutGooglePayId", "")
                } else {
                    ""
                },
                payoutBankMasked = if (verifiedAdmin) {
                    payout?.optString("bankAccountMasked", "") ?: obj.optString("payoutBankMasked", "")
                } else {
                    ""
                },
                autoRouteToPayPal = if (verifiedAdmin) {
                    payout?.optBoolean("autoRouteAllSubscriptionsToPayPal", true)
                        ?: obj.optBoolean("autoRouteToPayPal", true)
                } else {
                    false
                },
                isAdmin = verifiedAdmin,
                exportedAtIso = obj.optString("exportedAtIso", "")
            )
        }
    }

    fun compareSnapshots(
        android: UnifiedAccountSnapshot,
        web: UnifiedAccountSnapshot
    ): AccountComparisonReport {
        val emailMatch = android.email.isNotBlank() &&
            android.email.equals(web.email, ignoreCase = true)
        val uidMatch = (android.uid.isBlank() || web.uid.isBlank()) ||
            android.uid.trim() == web.uid.trim()
        val isSameAccount = emailMatch && uidMatch
        val androidCode = android.accountSyncCode.ifBlank { generateAccountSyncCode(android.uid, android.email) }
        val webCode = web.accountSyncCode.ifBlank { generateAccountSyncCode(web.uid, web.email) }
        val codeMatch = androidCode.isNotBlank() && androidCode.equals(webCode, ignoreCase = true)
        val androidTier = SubscriptionTier.normalize(android.planTier)
        val webTier = SubscriptionTier.normalize(web.planTier)
        val tierMatch = androidTier == webTier
        val devicesMatch = android.devicesCount == web.devicesCount
        val billingMatch = android.billingCountry.ifBlank { "United Kingdom" }
            .equals(web.billingCountry.ifBlank { "United Kingdom" }, ignoreCase = true) &&
            (android.billingFullName.isBlank() && web.billingFullName.isBlank() ||
                android.billingFullName.equals(web.billingFullName, ignoreCase = true))
        val adminMatch = android.isAdmin == web.isAdmin

        val rows = mutableListOf(
            ComparisonRow(
                fieldEn = "Account Email",
                fieldPl = "E-mail konta",
                androidValue = android.email.ifBlank { "—" },
                webValue = web.email.ifBlank { "—" },
                matched = emailMatch
            ),
            ComparisonRow(
                fieldEn = "Individual Account Code",
                fieldPl = "Indywidualny kod konta",
                androidValue = androidCode.ifBlank { "—" },
                webValue = webCode.ifBlank { "—" },
                matched = codeMatch
            ),
            ComparisonRow(
                fieldEn = "Unified Plan Tier",
                fieldPl = "Wspólny pakiet",
                androidValue = "${androidTier.name} (${androidTier.maxDevices} dev)",
                webValue = "${webTier.name} (${webTier.maxDevices} dev)",
                matched = tierMatch
            ),
            ComparisonRow(
                fieldEn = "Protected Devices",
                fieldPl = "Chronione urządzenia",
                androidValue = "${android.devicesCount}",
                webValue = "${web.devicesCount}",
                matched = devicesMatch
            ),
            ComparisonRow(
                fieldEn = "Billing Profile",
                fieldPl = "Profil bilingowy",
                androidValue = "${android.billingFullName.ifBlank { "—" }} (${android.billingCountry})",
                webValue = "${web.billingFullName.ifBlank { "—" }} (${web.billingCountry})",
                matched = billingMatch
            ),
            ComparisonRow(
                fieldEn = "Account Role",
                fieldPl = "Rola konta",
                androidValue = if (android.isAdmin) "ADMIN" else "USER",
                webValue = if (web.isAdmin) "ADMIN" else "USER",
                matched = adminMatch
            )
        )
        if (android.isAdmin && web.isAdmin) {
            val payoutMatch = android.payoutPayPalEmail.equals(web.payoutPayPalEmail, ignoreCase = true) &&
                android.autoRouteToPayPal == web.autoRouteToPayPal
            rows.add(
                ComparisonRow(
                    fieldEn = "Admin Payout Routing",
                    fieldPl = "Odbiór płatności (Admin)",
                    androidValue = "${android.payoutPayPalEmail.ifBlank { "—" }} (${if (android.autoRouteToPayPal) "ON" else "OFF"})",
                    webValue = "${web.payoutPayPalEmail.ifBlank { "—" }} (${if (web.autoRouteToPayPal) "ON" else "OFF"})",
                    matched = payoutMatch
                )
            )
        }
        val matchedCount = rows.count { it.matched }
        val isFullySynced = isSameAccount && matchedCount == rows.size
        val summaryEn = when {
            !isSameAccount -> "Different accounts detected (${android.email} vs ${web.email}). Sign in with the same account on both platforms."
            isFullySynced -> "100% matched & synced between Android and Web ($matchedCount/${rows.size} checks)."
            else -> "Same user account verified ($matchedCount/${rows.size} synced). Review highlighted differences below."
        }
        val summaryPl = when {
            !isSameAccount -> "Wykryto różne konta (${android.email} vs ${web.email}). Zaloguj się tym samym kontem na obu platformach."
            isFullySynced -> "100% zgodności Android ↔ Web ($matchedCount/${rows.size} pól)."
            else -> "To samo konto użytkownika ($matchedCount/${rows.size} zgodnych pól). Sprawdź zaznaczone różnice poniżej."
        }
        return AccountComparisonReport(
            rows = rows,
            matchedCount = matchedCount,
            totalCount = rows.size,
            isSameAccount = isSameAccount,
            isFullySynced = isFullySynced,
            summaryEn = summaryEn,
            summaryPl = summaryPl
        )
    }

    fun buildRouteUrl(route: String = "/dashboard", useDev: Boolean = false): String {
        val base = (if (useDev) WEB_DEV_URL else WEB_SHARED_URL).trimEnd('/')
        val cleanRoute = if (route.startsWith("/")) route else "/$route"
        return "$base$cleanRoute"
    }

    fun openWebRoute(context: Context, route: String = "/dashboard", useDev: Boolean = false): Result<String> {
        val url = buildRouteUrl(route, useDev)
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            url
        }
    }

    fun exportSnapshotFileUri(context: Context, jsonContent: String): Result<Uri> {
        return runCatching {
            val dir = File(context.cacheDir, "web_sync").apply { mkdirs() }
            val file = File(dir, "cybersentry-unified-sync.json")
            file.writeText(jsonContent, Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    fun shareSnapshotFile(context: Context, jsonContent: String): Result<Unit> {
        return runCatching {
            val uri = exportSnapshotFileUri(context, jsonContent).getOrThrow()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CyberSentry Unified Account Snapshot (Android ↔ Web)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Share CyberSentry Sync Snapshot").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
