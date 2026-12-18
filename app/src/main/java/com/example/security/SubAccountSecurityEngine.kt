package com.example.security

import android.content.Context
import android.os.Build
import android.util.Base64
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.CredentialsEmailStatus
import com.example.data.model.MemberMessageStatus
import com.example.data.model.SubAccountMember
import com.example.data.model.SubAccountMessage
import com.example.data.model.SubAccountStatus
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic credential generator, salted PBKDF2 password verifier, 1-device slot binder,
 * and synchronized local registry for CyberSentry Sub-Accounts (Members).
 *
 * Security invariants:
 * - Plaintext passwords are NEVER persisted or written to logs.
 * - Passwords are verified via PBKDF2WithHmacSHA256 + constant-time MessageDigest.isEqual.
 * - Enforces strict 1-active-device binding per Sub-Account.
 */
object SubAccountSecurityEngine {

    private const val PREFS_NAME = "cybersentry_subaccounts_v2"
    private const val KEY_MEMBERS = "members_json"
    private const val KEY_MESSAGES = "member_messages_json"
    private const val KEY_ACTIVE_SESSION = "active_subaccount_session_json"
    private const val KEY_LOCAL_DEVICE_ID = "local_device_installation_id"
    private const val KEY_ADMIN_INBOX_EMAIL_ALERTS = "admin_inbox_email_alerts_"
    private const val KEY_MEMBER_INBOX_EMAIL_ALERTS = "member_inbox_email_alerts_"

    private val secureRandom = SecureRandom()
    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "@#\$%&*!?"

    fun generateSecurePassword(length: Int = 14): String {
        val len = length.coerceAtLeast(12)
        val all = UPPER + LOWER + DIGITS + SYMBOLS
        val chars = mutableListOf(
            UPPER[secureRandom.nextInt(UPPER.length)],
            UPPER[secureRandom.nextInt(UPPER.length)],
            LOWER[secureRandom.nextInt(LOWER.length)],
            LOWER[secureRandom.nextInt(LOWER.length)],
            DIGITS[secureRandom.nextInt(DIGITS.length)],
            DIGITS[secureRandom.nextInt(DIGITS.length)],
            SYMBOLS[secureRandom.nextInt(SYMBOLS.length)]
        )
        while (chars.size < len) {
            chars.add(all[secureRandom.nextInt(all.length)])
        }
        chars.shuffle(secureRandom)
        return chars.joinToString("")
    }

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPassword(plainPassword: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(plainPassword.toCharArray(), salt, 65536, 256)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val encoded = factory.generateSecret(spec).encoded
            Base64.encodeToString(encoded, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(plainPassword: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val trimmed = plainPassword.trim()
        if (trimmed.isBlank() || saltBase64.isBlank() || expectedHashBase64.isBlank()) return false
        return runCatching {
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val computedTrimmed = Base64.decode(hashPassword(trimmed, saltBase64), Base64.NO_WRAP)
            if (MessageDigest.isEqual(computedTrimmed, expected)) {
                true
            } else if (plainPassword != trimmed) {
                val computedRaw = Base64.decode(hashPassword(plainPassword, saltBase64), Base64.NO_WRAP)
                MessageDigest.isEqual(computedRaw, expected)
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun getOrCreateLocalDeviceId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_LOCAL_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        prefs.edit().putString(KEY_LOCAL_DEVICE_ID, generated).apply()
        return generated
    }

    fun getLocalDeviceDisplayName(): String =
        "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})".trim()

    fun isAdminInboxEmailAlertsEnabled(context: Context, mainAccountId: String): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("$KEY_ADMIN_INBOX_EMAIL_ALERTS$mainAccountId", true)

    fun setAdminInboxEmailAlertsEnabled(context: Context, mainAccountId: String, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("$KEY_ADMIN_INBOX_EMAIL_ALERTS$mainAccountId", enabled)
            .apply()
    }

    fun isMemberInboxEmailAlertsEnabled(context: Context, subAccountId: String): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("$KEY_MEMBER_INBOX_EMAIL_ALERTS$subAccountId", true)

    fun setMemberInboxEmailAlertsEnabled(context: Context, subAccountId: String, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("$KEY_MEMBER_INBOX_EMAIL_ALERTS$subAccountId", enabled)
            .apply()
    }

    fun loadAllMembers(context: Context): List<SubAccountMember> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_MEMBERS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SubAccountMember(
                    id = o.optString("id"),
                    mainAccountId = o.optString("mainAccountId"),
                    mainOwnerName = o.optString("mainOwnerName"),
                    mainOwnerEmail = o.optString("mainOwnerEmail"),
                    fullName = o.optString("fullName"),
                    email = o.optString("email"),
                    role = o.optString("role", "SUB_ACCOUNT_MEMBER"),
                    status = o.optString("status", SubAccountStatus.ACTIVE.name),
                    passwordSalt = o.optString("passwordSalt"),
                    passwordHash = o.optString("passwordHash"),
                    deviceModel = o.optString("deviceModel"),
                    linkedDeviceId = o.optString("linkedDeviceId"),
                    linkedDeviceName = o.optString("linkedDeviceName"),
                    lastActiveLabel = o.optString("lastActiveLabel", "Never"),
                    emailDeliveryStatus = o.optString("emailDeliveryStatus", CredentialsEmailStatus.NOT_SENT.name),
                    inboxEmailAlertsEnabled = o.optBoolean("inboxEmailAlertsEnabled", true),
                    accessCode = o.optString("accessCode"),
                    maxScreenTimeMinutes = o.optInt("maxScreenTimeMinutes", 180),
                    webFilterActive = o.optBoolean("webFilterActive", true),
                    remoteLocked = o.optBoolean("remoteLocked", false)
                )
            }
        }.getOrElse { emptyList() }
    }

    fun saveAllMembers(context: Context, list: List<SubAccountMember>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("mainAccountId", m.mainAccountId)
                    put("mainOwnerName", m.mainOwnerName)
                    put("mainOwnerEmail", m.mainOwnerEmail)
                    put("fullName", m.fullName)
                    put("email", m.email.trim().lowercase(Locale.US))
                    put("role", m.role)
                    put("status", m.status)
                    put("passwordSalt", m.passwordSalt)
                    put("passwordHash", m.passwordHash)
                    put("deviceModel", m.deviceModel)
                    put("linkedDeviceId", m.linkedDeviceId)
                    put("linkedDeviceName", m.linkedDeviceName)
                    put("lastActiveLabel", m.lastActiveLabel)
                    put("emailDeliveryStatus", m.emailDeliveryStatus)
                    put("inboxEmailAlertsEnabled", m.inboxEmailAlertsEnabled)
                    put("accessCode", m.accessCode)
                    put("maxScreenTimeMinutes", m.maxScreenTimeMinutes)
                    put("webFilterActive", m.webFilterActive)
                    put("remoteLocked", m.remoteLocked)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MEMBERS, arr.toString())
            .commit()
    }

    fun loadMembersForMainAccount(context: Context, mainAccountId: String): List<SubAccountMember> =
        loadAllMembers(context).filter { it.mainAccountId == mainAccountId }

    fun upsertMembersForMainAccount(context: Context, mainAccountId: String, cloudMembers: List<SubAccountMember>) {
        val others = loadAllMembers(context).filterNot { it.mainAccountId == mainAccountId }
        // Keep newest mainAccount members first so active credentials are never shadowed
        saveAllMembers(context, cloudMembers + others)
    }

    fun loadAllMemberMessages(context: Context): List<SubAccountMessage> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_MESSAGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SubAccountMessage(
                    id = o.optString("id"),
                    mainAccountId = o.optString("mainAccountId"),
                    subAccountId = o.optString("subAccountId"),
                    subAccountName = o.optString("subAccountName"),
                    subAccountEmail = o.optString("subAccountEmail"),
                    fromAdmin = o.optBoolean("fromAdmin", false),
                    senderName = o.optString("senderName"),
                    senderEmail = o.optString("senderEmail"),
                    subject = o.optString("subject"),
                    body = o.optString("body"),
                    status = o.optString("status", MemberMessageStatus.OPEN.name),
                    unreadByAdmin = o.optBoolean("unreadByAdmin", false),
                    unreadByMember = o.optBoolean("unreadByMember", false),
                    timestampLabel = o.optString("timestampLabel")
                )
            }
        }.getOrElse { emptyList() }
    }

    fun saveAllMemberMessages(context: Context, list: List<SubAccountMessage>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("mainAccountId", m.mainAccountId)
                    put("subAccountId", m.subAccountId)
                    put("subAccountName", m.subAccountName)
                    put("subAccountEmail", m.subAccountEmail)
                    put("fromAdmin", m.fromAdmin)
                    put("senderName", m.senderName)
                    put("senderEmail", m.senderEmail)
                    put("subject", m.subject)
                    put("body", m.body)
                    put("status", m.status)
                    put("unreadByAdmin", m.unreadByAdmin)
                    put("unreadByMember", m.unreadByMember)
                    put("timestampLabel", m.timestampLabel)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MESSAGES, arr.toString())
            .apply()
    }

    fun loadMessagesForMainAccount(context: Context, mainAccountId: String): List<SubAccountMessage> =
        loadAllMemberMessages(context).filter { it.mainAccountId == mainAccountId }

    fun loadMessagesForSubAccount(
        context: Context,
        mainAccountId: String,
        subAccountId: String
    ): List<SubAccountMessage> =
        loadAllMemberMessages(context).filter {
            it.mainAccountId == mainAccountId && it.subAccountId == subAccountId
        }

    fun appendLocalMessage(context: Context, msg: SubAccountMessage) {
        val current = loadAllMemberMessages(context).filterNot { it.id == msg.id }
        saveAllMemberMessages(context, listOf(msg) + current)
    }

    fun updateLocalMessage(context: Context, updated: SubAccountMessage) {
        updateLocalMessage(context, updated.id) { updated }
    }

    fun updateLocalMessage(context: Context, msgId: String, transform: (SubAccountMessage) -> SubAccountMessage) {
        val next = loadAllMemberMessages(context).map { if (it.id == msgId) transform(it) else it }
        saveAllMemberMessages(context, next)
    }

    fun loadActiveSession(context: Context): ActiveSubAccountSession? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_SESSION, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val subId = o.optString("subAccountId")
            if (subId.isBlank()) return null
            // Verify sub-account still exists and is ACTIVE
            val member = loadAllMembers(context).firstOrNull { it.id == subId }
            if (member == null || member.statusEnum() == SubAccountStatus.SUSPENDED) {
                clearActiveSession(context)
                return null
            }
            ActiveSubAccountSession(
                subAccountId = subId,
                mainAccountId = o.optString("mainAccountId"),
                mainOwnerName = o.optString("mainOwnerName"),
                mainOwnerEmail = o.optString("mainOwnerEmail"),
                memberName = member.fullName,
                memberEmail = member.email,
                boundDeviceId = member.linkedDeviceId.ifBlank { o.optString("boundDeviceId") },
                boundDeviceName = member.linkedDeviceName.ifBlank { o.optString("boundDeviceName") }
            )
        }.getOrNull()
    }

    fun saveActiveSession(context: Context, session: ActiveSubAccountSession) {
        val obj = JSONObject().apply {
            put("subAccountId", session.subAccountId)
            put("mainAccountId", session.mainAccountId)
            put("mainOwnerName", session.mainOwnerName)
            put("mainOwnerEmail", session.mainOwnerEmail)
            put("memberName", session.memberName)
            put("memberEmail", session.memberEmail)
            put("boundDeviceId", session.boundDeviceId)
            put("boundDeviceName", session.boundDeviceName)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACTIVE_SESSION, obj.toString())
            .commit()
    }

    fun clearActiveSession(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ACTIVE_SESSION)
            .commit()
    }

    /**
     * Authenticates a Sub-Account by Email + Password provided by the Main Account owner.
     * Enforces:
     * - Salted PBKDF2-HMAC-SHA256 verification (constant-time) across all matching email records
     * - Active status check (blocks SUSPENDED accounts)
     * - Strict 1-device slot binding (binds current device if unassigned; rejects if bound to another device)
     */
    fun authenticateSubAccount(
        context: Context,
        emailInput: String,
        passwordInput: String,
        isPl: Boolean
    ): Result<ActiveSubAccountSession> {
        val normalizedEmail = emailInput.trim().lowercase(Locale.US)
        val cleanPassword = passwordInput.trim()
        if (normalizedEmail.isBlank() || !normalizedEmail.contains("@") || cleanPassword.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    if (isPl) "Wpisz poprawny adres e-mail subkonta oraz hasło otrzymane od właściciela konta głównego."
                    else "Enter a valid sub-account email and the password provided by your Main Account owner."
                )
            )
        }

        val all = loadAllMembers(context)
        val candidates = all.filter { it.email.trim().lowercase(Locale.US) == normalizedEmail }
        if (candidates.isEmpty()) {
            return Result.failure(
                SecurityException(
                    if (isPl) "Nie znaleziono subkonta dla adresu $normalizedEmail. Upewnij się, że subkonto zostało utworzone w panelu Członkowie na koncie głównym."
                    else "No sub-account found for $normalizedEmail. Ensure the account was created under Members on the Main Account."
                )
            )
        }

        val matched = candidates.firstOrNull { candidate ->
            verifyPassword(cleanPassword, candidate.passwordSalt, candidate.passwordHash) ||
                (passwordInput != cleanPassword && verifyPassword(passwordInput, candidate.passwordSalt, candidate.passwordHash))
        } ?: return Result.failure(
            SecurityException(
                if (isPl) "Nieprawidłowe hasło dla $normalizedEmail. Sprawdź wielkość liter i skopiuj samo hasło (bez dodatkowego tekstu) lub poproś Administratora o reset hasła."
                else "Incorrect password for $normalizedEmail. Check letter case, paste only the password (without extra text), or ask your Administrator to reset it."
            )
        )

        if (matched.statusEnum() == SubAccountStatus.SUSPENDED) {
            return Result.failure(
                SecurityException(
                    if (isPl) "To subkonto zostało zawieszone przez Administratora konta głównego (${matched.mainOwnerName})."
                    else "This sub-account has been suspended by the Main Account Administrator (${matched.mainOwnerName})."
                )
            )
        }

        val thisDeviceId = getOrCreateLocalDeviceId(context)
        val thisDeviceName = getLocalDeviceDisplayName()

        // Enforce strict 1-active-device limit!
        if (matched.linkedDeviceId.isNotBlank() && matched.linkedDeviceId != thisDeviceId) {
            return Result.failure(
                SecurityException(
                    if (isPl) {
                        "Limit 1 aktywnego urządzenia został osiągnięty (przypisano: ${matched.linkedDeviceName.ifBlank { matched.linkedDeviceId }}). Poproś Administratora (${matched.mainOwnerName}) o rozłączenie urządzenia w panelu Członkowie."
                    } else {
                        "1-device limit reached (currently bound to: ${matched.linkedDeviceName.ifBlank { matched.linkedDeviceId }}). Ask your Main Account Administrator (${matched.mainOwnerName}) to disconnect/reset your device slot."
                    }
                )
            )
        }

        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val updated = matched.copy(
            email = normalizedEmail,
            status = SubAccountStatus.ACTIVE.name,
            linkedDeviceId = thisDeviceId,
            linkedDeviceName = thisDeviceName,
            deviceModel = thisDeviceName,
            lastActiveLabel = nowLabel
        )
        saveAllMembers(context, all.map { if (it.id == matched.id) updated else it })

        val session = ActiveSubAccountSession(
            subAccountId = updated.id,
            mainAccountId = updated.mainAccountId,
            mainOwnerName = updated.mainOwnerName.ifBlank { updated.mainOwnerEmail },
            mainOwnerEmail = updated.mainOwnerEmail,
            memberName = updated.fullName,
            memberEmail = updated.email,
            boundDeviceId = thisDeviceId,
            boundDeviceName = thisDeviceName
        )
        saveActiveSession(context, session)
        return Result.success(session)
    }

    fun formatShareableCredentialsText(
        memberName: String,
        memberEmail: String,
        plainPassword: String,
        mainOwnerName: String,
        isPl: Boolean
    ): String = if (isPl) {
        """
        Dane dostępu do Subkonta CyberSentry Devices Protection
        Powiązane z kontem głównym: $mainOwnerName
        Członek: $memberName
        E-mail logowania: $memberEmail
        Hasło tymczasowe: $plainPassword
        Instrukcja: Otwórz aplikację CyberSentry -> wybierz zakładkę "Logowanie Subkonta" -> wpisz powyższy e-mail i hasło.
        Uwaga: Subkonto obsługuje ściśle 1 aktywne urządzenie i podlega Administratorowi konta głównego.
        """.trimIndent()
    } else {
        """
        CyberSentry Devices Protection — Sub-Account Credentials
        Linked to Main Account: $mainOwnerName
        Member: $memberName
        Login Email: $memberEmail
        Temporary Password: $plainPassword
        Instructions: Open CyberSentry -> select the "Sub-Account Login" tab -> enter the email and password above.
        Security Note: Restricted to 1 active device and managed by the Main Account Administrator.
        """.trimIndent()
    }
}
