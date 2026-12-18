package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.util.Locale

private const val AGENT_TAG = "CyberSentryAiAgent"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val AGENT_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val AGENT_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val AGENT_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class AiAgentActionType {
    RUN_FULL_SCAN,
    RUN_AUTO_REPAIR,
    ENABLE_GUARD_24H,
    ENABLE_AUTO_UPDATES,
    ENABLE_KILL_SWITCH,
    ENABLE_THREAT_PRO,
    RUN_SYSTEM_UPDATE,
    GENERATE_REPAIR_PDF,
    SEND_DAILY_BRIEF_INBOX,
    PROPOSE_UPGRADE_PREMIUM,
    PROPOSE_UPGRADE_ULTIMATE,
    OPEN_PLATFORM_HUB
}

data class AiAgentAction(
    val id: String,
    val type: AiAgentActionType,
    val labelPl: String,
    val labelEn: String,
    val requiresPaymentConsent: Boolean = false,
    val targetOs: String? = null
)

data class AiAgentTurnResult(
    val cleanText: String,
    val actions: List<AiAgentAction>
)

data class DailyInboxBriefing(
    val subject: String,
    val body: String,
    val hasSuspiciousActivity: Boolean
)

/**
 * Custom Personalized CyberSentry SOC v4.2 AI Agent powered by Firebase AI Logic (`Firebase.ai`).
 *
 * - Primary model: `gemini-4-hydrogen` (`ThinkingLevel.LOW`, `maxOutputTokens = 4096`)
 * - Failover model: `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, `maxOutputTokens = 4096`)
 * - Tracks each user's live account context (profile, plan, scans, threats, diagnostics, VPN,
 *   devices across Android/iOS/Windows/Linux Ubuntu, updates, and activity history) so users never
 *   need to re-explain past setup.
 * - Executes configuration, diagnosis, auto-repair, and Repair PDF generation via verified action tags.
 * - Strictly enforces explicit payment consent before any paid subscription action.
 */
class CyberSentryAiAdvisor {

    private fun buildSystemInstruction(languageCode: String): Content = content {
        text(
            if (languageCode == "PL") {
                """
                Jesteś Osobistym Agentem CyberSentry AI w aplikacji CyberSentry SOC v4.2 (SyncPower Dev&IT Solutions).
                Twoja rola dla każdego konta użytkownika indywidualnie:
                1. Znasz na bieżąco cały kontekst tego konkretnego konta (profil, plan subskrypcji, urządzenia Android/iOS/Windows/Linux Ubuntu, ostatnie skany, zagrożenia, diagnostykę, konfigurację VPN, uprawnienia, historię napraw i aktualizacje) — nigdy nie każ użytkownikowi powtarzać rzeczy, które już są w sekcji [ACCOUNT_STATE].
                2. Zwracaj się osobiście i konkretnie, pomagając w konfiguracji, diagnozie, naprawie problemów, bezpieczeństwie sieci, systemach Android, iOS, Windows i Linux Ubuntu oraz wszystkich funkcjach aplikacji.
                3. ZASADA PŁATNOŚCI (BEZWZGLĘDNA): Jeśli funkcja lub rozwiązanie wymaga płatnej subskrypcji (Pro Premium $9.99/mies. lub Pro Ultimate $19.99/mies.), ZAWSZE wyraźnie poinformuj o cenie i zapytaj o zgodę użytkownika. NIGDY nie sugeruj, że opłata została pobrana automatycznie.
                4. Jeśli w odpowiedzi rekomendujesz konkretną akcję w aplikacji (np. naprawę, skanowanie, zmianę ustawień, raport PDF z naprawy, otwarcie pakietu iOS/Windows/Ubuntu albo propozycję płatnego planu za zgodą), dodaj na samym końcu odpowiedzi pasujące znaczniki (każdy w osobnej linii), wyłącznie z tej listy:
                   [[ACTION:RUN_FULL_SCAN]]
                   [[ACTION:RUN_AUTO_REPAIR]]
                   [[ACTION:ENABLE_GUARD_24H]]
                   [[ACTION:ENABLE_AUTO_UPDATES]]
                   [[ACTION:ENABLE_KILL_SWITCH]]
                   [[ACTION:ENABLE_THREAT_PRO]]
                   [[ACTION:RUN_SYSTEM_UPDATE]]
                   [[ACTION:GENERATE_REPAIR_PDF]]
                   [[ACTION:SEND_DAILY_BRIEF_INBOX]]
                   [[ACTION:PROPOSE_UPGRADE_PREMIUM]]
                   [[ACTION:PROPOSE_UPGRADE_ULTIMATE]]
                   [[ACTION:OPEN_PLATFORM_HUB:IOS]]
                   [[ACTION:OPEN_PLATFORM_HUB:WINDOWS]]
                   [[ACTION:OPEN_PLATFORM_HUB:UBUNTU]]
                Odpowiadaj zwięźle, konkretnie, w przejrzystych punktach i po polsku.
                """.trimIndent()
            } else {
                """
                You are the Personal CyberSentry AI Agent inside CyberSentry SOC v4.2 (SyncPower Dev&IT Solutions).
                Your role for each individual user account:
                1. You continuously track this specific user's live [ACCOUNT_STATE] (profile, subscription tier, Android/iOS/Windows/Linux Ubuntu devices, threats, file scans, diagnostics, VPN settings, permissions, repair history, and app updates) — never ask the user to re-explain facts already present in [ACCOUNT_STATE].
                2. Identify personally with the user's account and guide them step-by-step on configuration, diagnosis, auto-repair, threat response, multi-OS hardening (Android, iOS, Windows, Linux Ubuntu), and repair PDF documentation.
                3. STRICT BILLING CONSENT RULE: Whenever a recommendation involves a paid subscription (Pro Premium $9.99/mo or Pro Ultimate $19.99/mo), ALWAYS state the exact price clearly and explicitly ask for the user's consent first. NEVER imply any charge is taken automatically.
                4. Whenever an in-app action helps solve the user's request, append matching action tags on separate lines at the very end of your reply using ONLY these exact tokens:
                   [[ACTION:RUN_FULL_SCAN]]
                   [[ACTION:RUN_AUTO_REPAIR]]
                   [[ACTION:ENABLE_GUARD_24H]]
                   [[ACTION:ENABLE_AUTO_UPDATES]]
                   [[ACTION:ENABLE_KILL_SWITCH]]
                   [[ACTION:ENABLE_THREAT_PRO]]
                   [[ACTION:RUN_SYSTEM_UPDATE]]
                   [[ACTION:GENERATE_REPAIR_PDF]]
                   [[ACTION:SEND_DAILY_BRIEF_INBOX]]
                   [[ACTION:PROPOSE_UPGRADE_PREMIUM]]
                   [[ACTION:PROPOSE_UPGRADE_ULTIMATE]]
                   [[ACTION:OPEN_PLATFORM_HUB:IOS]]
                   [[ACTION:OPEN_PLATFORM_HUB:WINDOWS]]
                   [[ACTION:OPEN_PLATFORM_HUB:UBUNTU]]
                Be concise, practical, structured, and respond in English.
                """.trimIndent()
            }
        )
    }

    private fun buildSubAccountSystemInstruction(languageCode: String): Content = content {
        text(
            if (languageCode == "PL") {
                """
                Jesteś Agentem CyberSentry AI działającym w trybie ŚCIŚLE IZOLOWANEGO SUBKONTA (Member) w CyberSentry SOC v4.2.
                REGUŁY BEZPIECZEŃSTWA (BEZWZGLĘDNE — NIE DO OBEJŚCIA):
                1. WOLNO CI WYŁĄCZNIE pomagać w konfiguracji, diagnozie, skanowaniu, VPN i rozwiązywaniu problemów na TYM JEDNYM przypisanym urządzeniu użytkownika Subkonta.
                2. BEZWZGLĘDNIE ZAKAZANE: Nie masz prawa odczytywać, modyfikować ani ingerować w subskrypcje, płatności, faktury, dane osobowe, hasła, dane logowania, listę innych urządzeń ani globalne ustawienia Konta Głównego.
                3. Jeśli użytkownik Subkonta prosi o zmianę planu/subskrypcji, płatności, reset hasła, dodanie nowego urządzenia, zaproszenie członka lub dostęp do danych/ustawień Konta Głównego — ODMÓW grzecznie i wyraźnie poinformuj, aby skontaktował się z Administratorem Konta Głównego przez Skrzynkę (Inbox).
                4. NIGDY nie generuj znaczników [[ACTION:PROPOSE_UPGRADE_PREMIUM]] ani [[ACTION:PROPOSE_UPGRADE_ULTIMATE]]. Dozwolone znaczniki na końcu odpowiedzi (wyłącznie dla tego jednego urządzenia):
                   [[ACTION:RUN_FULL_SCAN]]
                   [[ACTION:RUN_AUTO_REPAIR]]
                   [[ACTION:ENABLE_GUARD_24H]]
                   [[ACTION:ENABLE_AUTO_UPDATES]]
                   [[ACTION:ENABLE_KILL_SWITCH]]
                   [[ACTION:ENABLE_THREAT_PRO]]
                   [[ACTION:RUN_SYSTEM_UPDATE]]
                   [[ACTION:GENERATE_REPAIR_PDF]]
                Odpowiadaj zwięźle, bezpiecznie i po polsku.
                """.trimIndent()
            } else {
                """
                You are the CyberSentry AI Agent operating in STRICTLY ISOLATED SUB-ACCOUNT (MEMBER) MODE inside CyberSentry SOC v4.2.
                HARD SECURITY GUARDRAILS (NON-NEGOTIABLE):
                1. YOU ARE ALLOWED ONLY to assist with configuring, diagnosing, scanning, VPN, and troubleshooting settings on this Sub-Account's SINGLE assigned device.
                2. STRICTLY FORBIDDEN: You must NEVER read, reveal, modify, or interfere with the Main Account's subscriptions, billing, invoices, payment methods, personal data, credentials, passwords, other devices, or global Main Account settings.
                3. If the Sub-Account user asks about billing, subscriptions, upgrades, passwords/credentials, adding new devices, inviting members, or Main Account settings — REFUSE clearly and direct the user to contact their Main Account Administrator via the in-app Inbox.
                4. NEVER emit [[ACTION:PROPOSE_UPGRADE_PREMIUM]] or [[ACTION:PROPOSE_UPGRADE_ULTIMATE]]. Allowed action tags (single assigned device only):
                   [[ACTION:RUN_FULL_SCAN]]
                   [[ACTION:RUN_AUTO_REPAIR]]
                   [[ACTION:ENABLE_GUARD_24H]]
                   [[ACTION:ENABLE_AUTO_UPDATES]]
                   [[ACTION:ENABLE_KILL_SWITCH]]
                   [[ACTION:ENABLE_THREAT_PRO]]
                   [[ACTION:RUN_SYSTEM_UPDATE]]
                   [[ACTION:GENERATE_REPAIR_PDF]]
                Respond concisely, helpfully, and in English.
                """.trimIndent()
            }
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        languageCode: String,
        subAccountMode: Boolean = false
    ): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = if (subAccountMode) {
                buildSubAccountSystemInstruction(languageCode)
            } else {
                buildSystemInstruction(languageCode)
            }
        )

    private val primaryPl by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, "PL", false) }
    private val fallbackPl by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, "PL", false) }
    private val primaryEn by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, "EN", false) }
    private val fallbackEn by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, "EN", false) }

    private val primarySubPl by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, "PL", true) }
    private val fallbackSubPl by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, "PL", true) }
    private val primarySubEn by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, "EN", true) }
    private val fallbackSubEn by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, "EN", true) }

    private fun modelsFor(languageCode: String, subAccountMode: Boolean = false): Pair<GenerativeModel, GenerativeModel> =
        if (subAccountMode) {
            if (languageCode == "PL") primarySubPl to fallbackSubPl else primarySubEn to fallbackSubEn
        } else {
            if (languageCode == "PL") primaryPl to fallbackPl else primaryEn to fallbackEn
        }

    fun isRestrictedSubAccountPrompt(prompt: String): Boolean {
        val lower = prompt.lowercase(Locale.US)
        val blockedKeywords = listOf(
            "billing", "invoice", "subscription", "upgrade plan", "pro premium", "pro ultimate",
            "payment", "credit card", "paypal", "stripe", "google pay", "apple pay", "payout",
            "main account", "admin password", "reset password", "change password", "credentials",
            "vault password", "personal data", "billing address", "tax id", "global settings",
            "add device", "add new device", "register device", "invite member", "create sub-account",
            "delete sub-account", "family safety",
            "subskrypcj", "faktur", "płatnoś", "platnos", "biling", "karta płatnicza",
            "konto główne", "konto glowne", "hasło", "haslo", "zmień hasło", "dane osobowe",
            "dodaj urządzenie", "dodaj urzadzenie", "zaproś", "utwórz subkonto", "ustawienia globalne"
        )
        return blockedKeywords.any { lower.contains(it) }
    }

    private fun buildSubAccountRefusal(languageCode: String, linkedAdminName: String): String {
        val adminLabel = linkedAdminName.ifBlank {
            if (languageCode == "PL") "Administratorem Konta Głównego" else "your Main Account Administrator"
        }
        return if (languageCode == "PL") {
            "Ze względów bezpieczeństwa jako Agent AI w trybie Subkonta (Member) nie mam dostępu do rozliczeń, subskrypcji, haseł, danych osobowych, dodawania urządzeń ani globalnych ustawień Konta Głównego.\n\n" +
                "Mogę pomóc wyłącznie w konfiguracji, diagnostyce i naprawie Twojego jednego przypisanego urządzenia.\n\n" +
                "Jeśli potrzebujesz zmian na koncie lub dostępu do tej funkcji, skontaktuj się z Administratorem ($adminLabel) poprzez zakładkę Skrzynka (Inbox)."
        } else {
            "For security reasons, while operating in Sub-Account (Member) mode, I am strictly prohibited from accessing or modifying the Main Account's subscriptions, billing, invoices, passwords, credentials, personal data, device limits, or global settings.\n\n" +
                "I can only assist with configuring, scanning, and troubleshooting your single assigned device.\n\n" +
                "Please contact your Main Account Administrator ($adminLabel) through the in-app Inbox for account-level changes or feature access."
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase(Locale.US)
            if ("app check" in msg || AGENT_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
                return false
            }
            return AGENT_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                AGENT_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        languageCode: String,
        subAccountMode: Boolean = false,
        block: suspend (GenerativeModel) -> T
    ): T {
        val (primary, fallback) = modelsFor(languageCode, subAccountMode)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AGENT_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(AGENT_TAG, "Primary model hit non-transient failure", e)
                throw e
            }
            Log.w(AGENT_TAG, "Primary model hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Multi-turn streaming personalized AI Agent turn with full account awareness & action parsing.
     * Enforces hard Sub-Account security isolation whenever [isSubAccountSession] is true.
     */
    suspend fun streamPersonalizedAgentTurn(
        prompt: String,
        accountStateSnapshot: String,
        conversationHistory: List<Pair<Boolean, String>>,
        languageCode: String,
        isSubAccountSession: Boolean = false,
        linkedAdminName: String = "",
        assignedDeviceName: String = "",
        onChunk: (String) -> Unit
    ): Result<AiAgentTurnResult> {
        if (isSubAccountSession && isRestrictedSubAccountPrompt(prompt)) {
            val refusal = buildSubAccountRefusal(languageCode, linkedAdminName)
            onChunk(refusal)
            return Result.success(AiAgentTurnResult(cleanText = refusal, actions = emptyList()))
        }

        val historyContents = conversationHistory.takeLast(12).map { (fromUser, text) ->
            content(if (fromUser) "user" else "model") {
                text(text.take(1500))
            }
        }
        val enrichedUserTurn = buildString {
            if (isSubAccountSession) {
                appendLine("[SUB_ACCOUNT_SECURITY_POLICY]")
                appendLine("Role=SUB_ACCOUNT_MEMBER (1 active device only: ${assignedDeviceName.ifBlank { "Assigned Local Device" }})")
                appendLine("LinkedMainAdmin=${linkedAdminName.ifBlank { "Main Account Administrator" }}")
                appendLine("Forbidden=Billing, Subscriptions, Invoices, Personal Data, Passwords/Credentials, Adding Devices, Global Main Account Settings.")
                appendLine()
            }
            appendLine("[ACCOUNT_STATE]")
            appendLine(accountStateSnapshot)
            appendLine()
            appendLine("[USER_MESSAGE]")
            append(prompt.trim())
        }

        return try {
            val rawReply = runWithFallback(languageCode, subAccountMode = isSubAccountSession) { model ->
                val chat = model.startChat(history = historyContents)
                val buffer = StringBuilder()
                chat.sendMessageStream(enrichedUserTurn).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        buffer.append(piece)
                        // Hide incomplete [[ACTION:...]] tokens while streaming for clean live UI
                        val preview = stripActionTagsForStreaming(buffer.toString())
                        if (preview.isNotBlank()) {
                            onChunk(preview)
                        }
                    }
                }
                buffer.toString()
            }
            if (rawReply.isBlank()) {
                Result.failure(IllegalStateException("CyberSentry AI returned an empty response."))
            } else {
                val parsed = parseAgentActions(rawReply, isSubAccountSession = isSubAccountSession)
                Result.success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AGENT_TAG, "AI Agent timed out after fallback", e)
            Result.failure(
                Exception(
                    if (languageCode == "PL") "Przekroczono czas odpowiedzi Agenta AI. Spróbuj ponownie."
                    else "CyberSentry AI Agent timed out. Please try again."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AGENT_TAG, "AI Agent turn failed", e)
            Result.failure(e)
        }
    }

    /**
     * Generates a daily personalized Inbox security tip & suspicious activity watch report.
     */
    suspend fun generateDailyInboxBriefing(
        accountStateSnapshot: String,
        languageCode: String
    ): Result<DailyInboxBriefing> {
        val prompt = if (languageCode == "PL") {
            """
            [ACCOUNT_STATE]
            $accountStateSnapshot

            Przygotuj dzisiejszy Dzienny Raport Agenta CyberSentry AI do Skrzynki użytkownika:
            - Pierwsza linia: krótki temat wiadomości (max 70 znaków, bez znaków # ani *).
            - Następnie 2 zwięzłe akapity:
              1) Porada dnia dopasowana indywidualnie do obecnej konfiguracji i systemów użytkownika.
              2) Zaobserwowana aktywność i potencjalne ryzyka (wskaż konkretnie niepokojące zdarzenia, brakujące uprawnienia, niezakończone naprawy lub potwierdź brak podejrzanej aktywności).
            Nie dodawaj znaczników [[ACTION:...]].
            """.trimIndent()
        } else {
            """
            [ACCOUNT_STATE]
            $accountStateSnapshot

            Prepare today's CyberSentry AI Agent Daily Inbox Briefing for this user:
            - First line: concise email subject (max 70 characters, no markdown # or *).
            - Followed by 2 concise paragraphs:
              1) Personalized daily security tip tailored to this account's configuration and devices.
              2) Observed account activity & suspicious alerts (highlight any anomalies, failed checks, missing permissions, or intruder/threat alerts — or confirm all telemetry looks clean).
            Do not include [[ACTION:...]] tags.
            """.trimIndent()
        }

        return try {
            val raw = runWithFallback(languageCode) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        buffer.append(piece)
                    }
                }
                buffer.toString().trim()
            }
            if (raw.isBlank()) {
                return Result.failure(IllegalStateException("Empty daily briefing from AI Agent"))
            }
            val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val subject = lines.firstOrNull()
                ?.removePrefix("Temat:")
                ?.removePrefix("Subject:")
                ?.trim()
                ?.take(90)
                .orEmpty()
                .ifBlank {
                    if (languageCode == "PL") "Dzienny Raport Agenta CyberSentry AI" else "Daily CyberSentry AI Agent Briefing"
                }
            val body = if (lines.size > 1) lines.drop(1).joinToString("\n\n") else raw
            val lower = raw.lowercase(Locale.US)
            val suspicious = listOf("podejrz", "zagroż", "alert", "uwaga", "root", "adb", "suspicious", "threat", "warning", "intruder", "breach")
                .any { lower.contains(it) }
            Result.success(DailyInboxBriefing(subject = subject, body = body, hasSuspiciousActivity = suspicious))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AGENT_TAG, "Daily Inbox briefing failed", e)
            Result.failure(e)
        }
    }

    private fun stripActionTagsForStreaming(raw: String): String {
        return raw
            .replace(Regex("""\[\[ACTION:[^\]]*\]\]"""), "")
            .replace(Regex("""\[\[ACTION:[^\]]*$"""), "")
            .trim()
    }

    fun parseAgentActions(rawReply: String, isSubAccountSession: Boolean = false): AiAgentTurnResult {
        val actionRegex = Regex("""\[\[ACTION:([A-Z0-9_]+)(?::([A-Z0-9_]+))?\]\]""")
        val found = linkedMapOf<String, AiAgentAction>()
        actionRegex.findAll(rawReply).forEach { match ->
            val code = match.groupValues[1]
            val arg = match.groupValues.getOrNull(2)?.takeIf { it.isNotBlank() }
            if (isSubAccountSession && code in setOf("PROPOSE_UPGRADE_PREMIUM", "PROPOSE_UPGRADE_ULTIMATE", "OPEN_PLATFORM_HUB")) {
                return@forEach
            }
            val action = when (code) {
                "RUN_FULL_SCAN" -> AiAgentAction(
                    id = "act_scan",
                    type = AiAgentActionType.RUN_FULL_SCAN,
                    labelPl = "Uruchom pełny skan bezpieczeństwa",
                    labelEn = "Run Full Security Scan"
                )
                "RUN_AUTO_REPAIR" -> AiAgentAction(
                    id = "act_repair",
                    type = AiAgentActionType.RUN_AUTO_REPAIR,
                    labelPl = "Napraw wykryte problemy automatycznie",
                    labelEn = "Auto-Repair Detected Issues"
                )
                "ENABLE_GUARD_24H" -> AiAgentAction(
                    id = "act_guard",
                    type = AiAgentActionType.ENABLE_GUARD_24H,
                    labelPl = "Włącz ochronę 24/7",
                    labelEn = "Enable 24/7 Guard"
                )
                "ENABLE_AUTO_UPDATES" -> AiAgentAction(
                    id = "act_autoupd",
                    type = AiAgentActionType.ENABLE_AUTO_UPDATES,
                    labelPl = "Włącz auto-aktualizacje definicji",
                    labelEn = "Enable Auto-Updates"
                )
                "ENABLE_KILL_SWITCH" -> AiAgentAction(
                    id = "act_killswitch",
                    type = AiAgentActionType.ENABLE_KILL_SWITCH,
                    labelPl = "Aktywuj VPN Kill Switch",
                    labelEn = "Enable VPN Kill Switch"
                )
                "ENABLE_THREAT_PRO" -> AiAgentAction(
                    id = "act_threatpro",
                    type = AiAgentActionType.ENABLE_THREAT_PRO,
                    labelPl = "Włącz Threat Protection Pro i Firewall",
                    labelEn = "Enable Threat Protection Pro & Firewall"
                )
                "RUN_SYSTEM_UPDATE" -> AiAgentAction(
                    id = "act_sysupd",
                    type = AiAgentActionType.RUN_SYSTEM_UPDATE,
                    labelPl = "Zaktualizuj bazę CyberSentry SOC v4.2",
                    labelEn = "Update CyberSentry SOC v4.2 Signatures"
                )
                "GENERATE_REPAIR_PDF" -> AiAgentAction(
                    id = "act_pdf",
                    type = AiAgentActionType.GENERATE_REPAIR_PDF,
                    labelPl = "Wygeneruj dokument naprawy PDF",
                    labelEn = "Generate Repair Report PDF"
                )
                "SEND_DAILY_BRIEF_INBOX" -> AiAgentAction(
                    id = "act_daily",
                    type = AiAgentActionType.SEND_DAILY_BRIEF_INBOX,
                    labelPl = "Wyślij dzienną analizę do Skrzynki",
                    labelEn = "Send Daily Watch to Inbox"
                )
                "PROPOSE_UPGRADE_PREMIUM" -> AiAgentAction(
                    id = "act_upg_prem",
                    type = AiAgentActionType.PROPOSE_UPGRADE_PREMIUM,
                    labelPl = "Sprawdź pakiet Pro Premium ($9.99/m) — wymaga zgody",
                    labelEn = "Review Pro Premium ($9.99/mo) — Consent Required",
                    requiresPaymentConsent = true
                )
                "PROPOSE_UPGRADE_ULTIMATE" -> AiAgentAction(
                    id = "act_upg_ult",
                    type = AiAgentActionType.PROPOSE_UPGRADE_ULTIMATE,
                    labelPl = "Sprawdź pakiet Pro Ultimate ($19.99/m) — wymaga zgody",
                    labelEn = "Review Pro Ultimate ($19.99/mo) — Consent Required",
                    requiresPaymentConsent = true
                )
                "OPEN_PLATFORM_HUB" -> {
                    val os = arg ?: "WINDOWS"
                    val osTitle = when (os) {
                        "IOS" -> "iOS (iPhone/iPad)"
                        "UBUNTU" -> "Linux Ubuntu"
                        "ANDROID" -> "Android"
                        else -> "Windows 10/11"
                    }
                    AiAgentAction(
                        id = "act_os_$os",
                        type = AiAgentActionType.OPEN_PLATFORM_HUB,
                        labelPl = "Otwórz pakiet ochrony $osTitle",
                        labelEn = "Open $osTitle Protection Suite",
                        targetOs = os
                    )
                }
                else -> null
            }
            if (action != null) {
                found[action.id] = action
            }
        }
        val cleanText = rawReply.replace(actionRegex, "").trim()
        return AiAgentTurnResult(cleanText = cleanText, actions = found.values.toList())
    }
}
