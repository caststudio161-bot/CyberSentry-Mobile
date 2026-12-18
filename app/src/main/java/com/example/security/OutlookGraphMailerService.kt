package com.example.security

import android.util.Base64
import com.example.BuildConfig
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.EmailDeliveryStatus
import com.example.data.model.EmailTransportMode
import com.example.data.model.GraphHealthCheckResult
import com.example.data.model.RenderedEmailPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

data class MailDispatchOutcome(
    val status: EmailDeliveryStatus,
    val transport: EmailTransportMode,
    val messageId: String,
    val errorMessage: String,
    val retryCount: Int
)

/**
 * Microsoft Outlook / Microsoft Graph API, Native STARTTLS SMTP (port 587) & Cloud Work Relay Mailer.
 *
 * Security & Transport priority:
 * 1. CLOUD_RELAY (OUTLOOK_CLOUD_RELAY_URL + OUTLOOK_CLOUD_RELAY_TOKEN) — keeps secrets server-side.
 * 2. MICROSOFT_GRAPH — supports BOTH:
 *    - Delegated OAuth2 Refresh Token (`OUTLOOK_CLIENT_ID` + `OUTLOOK_REFRESH_TOKEN`) for personal `@outlook.com` (`POST /v1.0/me/sendMail`), AND
 *    - App-Only Client Credentials (`OUTLOOK_TENANT_ID` + `OUTLOOK_CLIENT_ID` + `OUTLOOK_CLIENT_SECRET`) for Microsoft 365 Work/School (`POST /v1.0/users/{sender}/sendMail`).
 * 3. SMTP_STARTTLS — native TLS-upgraded SMTP (`smtp-mail.outlook.com:587`) using `OUTLOOK_SENDER_EMAIL` + `OUTLOOK_SMTP_APP_PASSWORD` (ideal for personal `cybersentry-it@outlook.com`).
 * 4. LOCAL_INTENT_FALLBACK — renders, audits, and instructs setup in AI Studio Secrets panel.
 */
class OutlookGraphMailerService {

    val senderEmail: String
        get() = BuildConfig.OUTLOOK_SENDER_EMAIL.trim()
            .takeIf { it.contains("@") && !it.contains("PLACEHOLDER", ignoreCase = true) }
            ?: CYBERSENTRY_SUPPORT_EMAIL

    private val cloudRelayUrl: String
        get() = BuildConfig.OUTLOOK_CLOUD_RELAY_URL.trim()
            .takeIf { it.startsWith("https://") && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val cloudRelayToken: String
        get() = BuildConfig.OUTLOOK_CLOUD_RELAY_TOKEN.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val tenantId: String
        get() = BuildConfig.OUTLOOK_TENANT_ID.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val clientId: String
        get() = BuildConfig.OUTLOOK_CLIENT_ID.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val clientSecret: String
        get() = BuildConfig.OUTLOOK_CLIENT_SECRET.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val refreshToken: String
        get() = BuildConfig.OUTLOOK_REFRESH_TOKEN.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private val smtpHost: String
        get() = BuildConfig.OUTLOOK_SMTP_HOST.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            ?: "smtp-mail.outlook.com"

    private val smtpPort: Int
        get() = BuildConfig.OUTLOOK_SMTP_PORT.trim().toIntOrNull()?.takeIf { it in 25..65535 } ?: 587

    private val smtpAppPassword: String
        get() = BuildConfig.OUTLOOK_SMTP_APP_PASSWORD.trim()
            .takeIf { it.isNotBlank() && !it.contains("PLACEHOLDER", ignoreCase = true) }
            .orEmpty()

    private fun hasDelegatedGraphConfig(): Boolean = clientId.isNotBlank() && refreshToken.isNotBlank()
    private fun hasAppOnlyGraphConfig(): Boolean = tenantId.isNotBlank() && clientId.isNotBlank() && clientSecret.isNotBlank()
    private fun hasSmtpStartTlsConfig(): Boolean = smtpAppPassword.isNotBlank()

    fun activeTransportMode(): EmailTransportMode = when {
        cloudRelayUrl.isNotBlank() -> EmailTransportMode.CLOUD_RELAY
        hasDelegatedGraphConfig() || hasAppOnlyGraphConfig() -> EmailTransportMode.MICROSOFT_GRAPH
        hasSmtpStartTlsConfig() -> EmailTransportMode.SMTP_STARTTLS
        else -> EmailTransportMode.LOCAL_INTENT_FALLBACK
    }

    suspend fun checkConnectionHealth(): GraphHealthCheckResult = withContext(Dispatchers.IO) {
        val checkedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        when (val mode = activeTransportMode()) {
            EmailTransportMode.CLOUD_RELAY -> {
                val healthEndpoint = "${cloudRelayUrl.trimEnd('/')}/health"
                val result = runCatching {
                    val conn = (URL(healthEndpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                        if (cloudRelayToken.isNotBlank()) {
                            setRequestProperty("Authorization", "Bearer $cloudRelayToken")
                        }
                    }
                    val code = conn.responseCode
                    conn.disconnect()
                    code in 200..299
                }.getOrElse { false }

                if (result) {
                    GraphHealthCheckResult(
                        healthy = true,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = "Cloud Work Outlook Relay: ONLINE",
                        statusTitlePl = "Cloud Work Outlook Relay: AKTYWNY",
                        detailsEn = "Connected to HTTPS Cloud Work endpoint for $senderEmail.",
                        detailsPl = "Połączono z bezpiecznym endpointem Cloud Work dla $senderEmail.",
                        checkedAtLabel = checkedAt
                    )
                } else {
                    GraphHealthCheckResult(
                        healthy = false,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = "Cloud Work Relay Unreachable",
                        statusTitlePl = "Brak odpowiedzi Cloud Work Relay",
                        detailsEn = "Verify OUTLOOK_CLOUD_RELAY_URL and OUTLOOK_CLOUD_RELAY_TOKEN in AI Studio Secrets.",
                        detailsPl = "Sprawdź OUTLOOK_CLOUD_RELAY_URL oraz OUTLOOK_CLOUD_RELAY_TOKEN w panelu Secrets.",
                        checkedAtLabel = checkedAt
                    )
                }
            }

            EmailTransportMode.MICROSOFT_GRAPH -> {
                val delegated = hasDelegatedGraphConfig()
                val tokenResult = if (delegated) acquireDelegatedGraphToken() else acquireAppOnlyGraphToken()
                if (tokenResult.isSuccess) {
                    GraphHealthCheckResult(
                        healthy = true,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = if (delegated) "Microsoft Graph Delegated OAuth2: CONNECTED" else "Microsoft Graph App-Only OAuth2: CONNECTED",
                        statusTitlePl = if (delegated) "Microsoft Graph Delegated OAuth2: POŁĄCZONO" else "Microsoft Graph App-Only OAuth2: POŁĄCZONO",
                        detailsEn = if (delegated) {
                            "Personal Outlook.com OAuth2 token verified for $senderEmail (POST /v1.0/me/sendMail)."
                        } else {
                            "Entra ID token verified for $senderEmail (POST /v1.0/users/$senderEmail/sendMail)."
                        },
                        detailsPl = if (delegated) {
                            "Zweryfikowano token OAuth2 konta osobistego $senderEmail (POST /v1.0/me/sendMail)."
                        } else {
                            "Zweryfikowano token Entra ID dla $senderEmail (POST /v1.0/users/$senderEmail/sendMail)."
                        },
                        checkedAtLabel = checkedAt
                    )
                } else {
                    GraphHealthCheckResult(
                        healthy = false,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = "Microsoft Graph Auth Error",
                        statusTitlePl = "Błąd autoryzacji Microsoft Graph",
                        detailsEn = tokenResult.exceptionOrNull()?.message?.take(180)
                            ?: "Check OUTLOOK_CLIENT_ID + OUTLOOK_REFRESH_TOKEN (for @outlook.com) or Entra ID secrets.",
                        detailsPl = tokenResult.exceptionOrNull()?.message?.take(180)
                            ?: "Sprawdź OUTLOOK_CLIENT_ID + OUTLOOK_REFRESH_TOKEN (dla @outlook.com) lub klucze Entra ID.",
                        checkedAtLabel = checkedAt
                    )
                }
            }

            EmailTransportMode.SMTP_STARTTLS -> {
                val probe = verifySmtpStartTlsAuth()
                if (probe.isSuccess) {
                    GraphHealthCheckResult(
                        healthy = true,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = "Outlook SMTP STARTTLS ($smtpHost:$smtpPort): CONNECTED",
                        statusTitlePl = "Outlook SMTP STARTTLS ($smtpHost:$smtpPort): POŁĄCZONO",
                        detailsEn = "TLS handshake & AUTH LOGIN verified for $senderEmail. Live verification & alert emails ready.",
                        detailsPl = "Połączenie TLS i logowanie AUTH LOGIN zweryfikowane dla $senderEmail. Wysyłka maili aktywna.",
                        checkedAtLabel = checkedAt
                    )
                } else {
                    GraphHealthCheckResult(
                        healthy = false,
                        transportMode = mode,
                        senderEmail = senderEmail,
                        statusTitleEn = "Outlook SMTP STARTTLS Auth Error",
                        statusTitlePl = "Błąd logowania Outlook SMTP STARTTLS",
                        detailsEn = probe.exceptionOrNull()?.message?.take(180)
                            ?: "Verify OUTLOOK_SMTP_APP_PASSWORD (Microsoft App Password) in AI Studio Secrets.",
                        detailsPl = probe.exceptionOrNull()?.message?.take(180)
                            ?: "Sprawdź OUTLOOK_SMTP_APP_PASSWORD (hasło aplikacji Microsoft) w panelu Secrets.",
                        checkedAtLabel = checkedAt
                    )
                }
            }

            EmailTransportMode.LOCAL_INTENT_FALLBACK -> {
                GraphHealthCheckResult(
                    healthy = false,
                    transportMode = mode,
                    senderEmail = senderEmail,
                    statusTitleEn = "Secrets Setup Required (Preview & Queue Ready)",
                    statusTitlePl = "Wymagana konfiguracja Secrets (Podgląd i kolejka gotowe)",
                    detailsEn = "For $senderEmail, add OUTLOOK_SMTP_APP_PASSWORD (easiest for personal @outlook.com), OR OUTLOOK_CLIENT_ID + OUTLOOK_REFRESH_TOKEN, OR OUTLOOK_CLOUD_RELAY_URL in AI Studio Secrets.",
                    detailsPl = "Dla konta $senderEmail dodaj w panelu Secrets AI Studio: OUTLOOK_SMTP_APP_PASSWORD (hasło aplikacji Outlook) LUB OUTLOOK_CLIENT_ID + OUTLOOK_REFRESH_TOKEN LUB OUTLOOK_CLOUD_RELAY_URL.",
                    checkedAtLabel = checkedAt
                )
            }
        }
    }

    suspend fun sendEmailWithRetry(
        payload: RenderedEmailPayload,
        maxAttempts: Int = 3
    ): MailDispatchOutcome = withContext(Dispatchers.IO) {
        if (!payload.isValid) {
            return@withContext MailDispatchOutcome(
                status = EmailDeliveryStatus.FAILED,
                transport = activeTransportMode(),
                messageId = "",
                errorMessage = "Missing required template fields: ${payload.missingRequiredFields.joinToString(", ")}",
                retryCount = 0
            )
        }

        val mode = activeTransportMode()
        if (mode == EmailTransportMode.LOCAL_INTENT_FALLBACK) {
            return@withContext MailDispatchOutcome(
                status = EmailDeliveryStatus.CONFIG_REQUIRED,
                transport = mode,
                messageId = "queued-${UUID.randomUUID().toString().take(10)}",
                errorMessage = "Configure OUTLOOK_SMTP_APP_PASSWORD or Outlook Graph/Relay secrets in AI Studio Secrets panel; email rendered & queued.",
                retryCount = 0
            )
        }

        var attempt = 0
        var lastError = ""
        val backoffMs = longArrayOf(600L, 1500L, 3000L)

        while (attempt < maxAttempts) {
            attempt++
            val sendRes = when (mode) {
                EmailTransportMode.CLOUD_RELAY -> sendViaCloudRelay(payload)
                EmailTransportMode.MICROSOFT_GRAPH -> sendViaMicrosoftGraph(payload)
                EmailTransportMode.SMTP_STARTTLS -> sendViaSmtpStartTls(payload)
                EmailTransportMode.LOCAL_INTENT_FALLBACK -> Result.failure(IllegalStateException("Unconfigured"))
            }

            if (sendRes.isSuccess) {
                val deliveredStatus = when (mode) {
                    EmailTransportMode.CLOUD_RELAY -> EmailDeliveryStatus.SENT_RELAY
                    EmailTransportMode.MICROSOFT_GRAPH -> EmailDeliveryStatus.SENT_GRAPH
                    EmailTransportMode.SMTP_STARTTLS -> EmailDeliveryStatus.SENT_SMTP
                    EmailTransportMode.LOCAL_INTENT_FALLBACK -> EmailDeliveryStatus.CONFIG_REQUIRED
                }
                return@withContext MailDispatchOutcome(
                    status = deliveredStatus,
                    transport = mode,
                    messageId = sendRes.getOrDefault("msg-${UUID.randomUUID().toString().take(10)}"),
                    errorMessage = "",
                    retryCount = attempt - 1
                )
            }

            val err = sendRes.exceptionOrNull()
            lastError = err?.message?.take(220) ?: "Unknown Outlook mail error"
            val transient = lastError.contains("429") ||
                lastError.contains("500") ||
                lastError.contains("502") ||
                lastError.contains("503") ||
                lastError.contains("504") ||
                lastError.contains("421") ||
                lastError.contains("timeout", ignoreCase = true) ||
                lastError.contains("Connect", ignoreCase = true)

            if (!transient || attempt >= maxAttempts) {
                break
            }
            delay(backoffMs.getOrElse(attempt - 1) { 2000L })
        }

        // Automatic fallback to SMTP_STARTTLS if Graph failed and SMTP App Password is also present
        if (mode == EmailTransportMode.MICROSOFT_GRAPH && hasSmtpStartTlsConfig()) {
            val smtpFallback = sendViaSmtpStartTls(payload)
            if (smtpFallback.isSuccess) {
                return@withContext MailDispatchOutcome(
                    status = EmailDeliveryStatus.SENT_SMTP,
                    transport = EmailTransportMode.SMTP_STARTTLS,
                    messageId = smtpFallback.getOrDefault("smtp-${UUID.randomUUID().toString().take(10)}"),
                    errorMessage = "",
                    retryCount = attempt
                )
            }
        }

        MailDispatchOutcome(
            status = EmailDeliveryStatus.FAILED,
            transport = mode,
            messageId = "",
            errorMessage = lastError,
            retryCount = (attempt - 1).coerceAtLeast(0)
        )
    }

    private fun sendViaCloudRelay(payload: RenderedEmailPayload): Result<String> = runCatching {
        val endpoint = "${cloudRelayUrl.trimEnd('/')}/api/email/send"
        val bodyJson = JSONObject().apply {
            put("senderEmail", payload.senderEmail)
            put("recipientEmail", payload.recipientEmail)
            put("templateType", payload.templateType.code)
            put("language", payload.language)
            put("subject", payload.subject)
            put("htmlBody", payload.htmlBody)
            put("plainTextBody", payload.plainTextBody)
        }.toString()

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            if (cloudRelayToken.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer $cloudRelayToken")
            }
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(bodyJson) }

        val code = conn.responseCode
        val respText = readResponseBody(conn, code)
        conn.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("Cloud Relay HTTP $code: ${respText.take(160)}")
        }
        val parsedId = runCatching { JSONObject(respText).optString("messageId", "") }.getOrDefault("")
        parsedId.ifBlank { "relay-${UUID.randomUUID().toString().take(12)}" }
    }

    private fun sendViaMicrosoftGraph(payload: RenderedEmailPayload): Result<String> = runCatching {
        val delegated = hasDelegatedGraphConfig()
        val accessToken = if (delegated) {
            acquireDelegatedGraphToken().getOrThrow()
        } else {
            acquireAppOnlyGraphToken().getOrThrow()
        }
        val endpoint = if (delegated) {
            "https://graph.microsoft.com/v1.0/me/sendMail"
        } else {
            val encodedSender = URLEncoder.encode(payload.senderEmail, "UTF-8")
            "https://graph.microsoft.com/v1.0/users/$encodedSender/sendMail"
        }
        val requestId = "cs-graph-${UUID.randomUUID().toString().take(12)}"

        val graphBody = JSONObject().apply {
            put(
                "message",
                JSONObject().apply {
                    put("subject", payload.subject)
                    put(
                        "body",
                        JSONObject().apply {
                            put("contentType", "HTML")
                            put("content", payload.htmlBody)
                        }
                    )
                    put(
                        "toRecipients",
                        JSONArray().put(
                            JSONObject().put(
                                "emailAddress",
                                JSONObject().put("address", payload.recipientEmail)
                            )
                        )
                    )
                    put(
                        "internetMessageHeaders",
                        JSONArray().put(
                            JSONObject().apply {
                                put("name", "x-cybersentry-template")
                                put("value", payload.templateType.code)
                            }
                        )
                    )
                }
            )
            put("saveToSentItems", true)
        }.toString()

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("client-request-id", requestId)
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(graphBody) }

        val code = conn.responseCode
        val respText = readResponseBody(conn, code)
        val serverReqId = conn.getHeaderField("request-id").orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("Microsoft Graph HTTP $code: ${respText.take(180)}")
        }
        serverReqId.ifBlank { requestId }
    }

    private fun acquireDelegatedGraphToken(): Result<String> = runCatching {
        val tokenEndpoint = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token"
        val formBody = buildString {
            append("client_id=").append(URLEncoder.encode(clientId, "UTF-8"))
            append("&scope=").append(URLEncoder.encode("offline_access https://graph.microsoft.com/Mail.Send", "UTF-8"))
            append("&refresh_token=").append(URLEncoder.encode(refreshToken, "UTF-8"))
            append("&grant_type=refresh_token")
            if (clientSecret.isNotBlank()) {
                append("&client_secret=").append(URLEncoder.encode(clientSecret, "UTF-8"))
            }
        }
        postOAuthTokenRequest(tokenEndpoint, formBody)
    }

    private fun acquireAppOnlyGraphToken(): Result<String> = runCatching {
        val tokenEndpoint = "https://login.microsoftonline.com/${URLEncoder.encode(tenantId, "UTF-8")}/oauth2/v2.0/token"
        val formBody = buildString {
            append("client_id=").append(URLEncoder.encode(clientId, "UTF-8"))
            append("&scope=").append(URLEncoder.encode("https://graph.microsoft.com/.default", "UTF-8"))
            append("&client_secret=").append(URLEncoder.encode(clientSecret, "UTF-8"))
            append("&grant_type=client_credentials")
        }
        postOAuthTokenRequest(tokenEndpoint, formBody)
    }

    private fun postOAuthTokenRequest(tokenEndpoint: String, formBody: String): String {
        val conn = (URL(tokenEndpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(formBody) }

        val code = conn.responseCode
        val respText = readResponseBody(conn, code)
        conn.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("Microsoft OAuth2 HTTP $code: ${respText.take(160)}")
        }
        val token = JSONObject(respText).optString("access_token", "")
        if (token.isBlank()) throw IllegalStateException("Microsoft OAuth2 returned empty access_token")
        return token
    }

    // -------------------------------------------------------------------------
    // Native Outlook SMTP STARTTLS (smtp-mail.outlook.com:587)
    // -------------------------------------------------------------------------

    private fun verifySmtpStartTlsAuth(): Result<Unit> = runCatching {
        openAuthenticatedSmtpSession { _, writer, reader ->
            smtpSend(writer, "QUIT")
            readSmtpReply(reader)
        }
    }

    private fun sendViaSmtpStartTls(payload: RenderedEmailPayload): Result<String> = runCatching {
        val messageId = "cs-smtp-${UUID.randomUUID().toString().take(12)}@cybersentry.syncpower.uk"
        openAuthenticatedSmtpSession { _, writer, reader ->
            val fromAddr = sanitizeHeaderValue(payload.senderEmail)
            val toAddr = sanitizeHeaderValue(payload.recipientEmail)
            smtpCommand(writer, reader, "MAIL FROM:<$fromAddr>", expectedPrefix = "250")
            smtpCommand(writer, reader, "RCPT TO:<$toAddr>", expectedPrefix = "250")
            smtpCommand(writer, reader, "DATA", expectedPrefix = "354")

            val boundary = "CyberSentryBoundary_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val encodedSubject = "=?UTF-8?B?${Base64.encodeToString(payload.subject.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)}?="
            val plainB64 = Base64.encodeToString(payload.plainTextBody.toByteArray(Charsets.UTF_8), Base64.CRLF)
            val htmlB64 = Base64.encodeToString(payload.htmlBody.toByteArray(Charsets.UTF_8), Base64.CRLF)
            val rfcDate = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US).format(Date())

            val mimeMessage = buildString {
                append("From: CyberSentry Security <").append(fromAddr).append(">\r\n")
                append("To: <").append(toAddr).append(">\r\n")
                append("Subject: ").append(encodedSubject).append("\r\n")
                append("Date: ").append(rfcDate).append("\r\n")
                append("Message-ID: <").append(messageId).append(">\r\n")
                append("MIME-Version: 1.0\r\n")
                append("X-CyberSentry-Template: ").append(sanitizeHeaderValue(payload.templateType.code)).append("\r\n")
                append("Content-Type: multipart/alternative; boundary=\"").append(boundary).append("\"\r\n\r\n")
                append("--").append(boundary).append("\r\n")
                append("Content-Type: text/plain; charset=UTF-8\r\n")
                append("Content-Transfer-Encoding: base64\r\n\r\n")
                append(plainB64).append("\r\n")
                append("--").append(boundary).append("\r\n")
                append("Content-Type: text/html; charset=UTF-8\r\n")
                append("Content-Transfer-Encoding: base64\r\n\r\n")
                append(htmlB64).append("\r\n")
                append("--").append(boundary).append("--\r\n")
                append(".\r\n")
            }

            writer.write(mimeMessage)
            writer.flush()
            val dataReply = readSmtpReply(reader)
            if (!dataReply.startsWith("250")) {
                throw IllegalStateException("SMTP DATA rejected: $dataReply")
            }
            smtpSend(writer, "QUIT")
            runCatching { readSmtpReply(reader) }
        }
        messageId
    }

    private fun openAuthenticatedSmtpSession(
        block: (SSLSocket, BufferedWriter, BufferedReader) -> Unit
    ) {
        val rawSocket = Socket()
        rawSocket.connect(InetSocketAddress(smtpHost, smtpPort), 10_000)
        rawSocket.soTimeout = 15_000

        val rawReader = BufferedReader(InputStreamReader(rawSocket.getInputStream(), Charsets.UTF_8))
        val rawWriter = BufferedWriter(OutputStreamWriter(rawSocket.getOutputStream(), Charsets.UTF_8))

        val greeting = readSmtpReply(rawReader)
        if (!greeting.startsWith("220")) {
            rawSocket.close()
            throw IllegalStateException("SMTP greeting error: $greeting")
        }

        smtpCommand(rawWriter, rawReader, "EHLO cybersentry.local", expectedPrefix = "250")
        smtpCommand(rawWriter, rawReader, "STARTTLS", expectedPrefix = "220")

        val sslFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val tlsSocket = (sslFactory.createSocket(rawSocket, smtpHost, smtpPort, true) as SSLSocket).apply {
            soTimeout = 15_000
            startHandshake()
        }

        tlsSocket.use { ssl ->
            val reader = BufferedReader(InputStreamReader(ssl.inputStream, Charsets.UTF_8))
            val writer = BufferedWriter(OutputStreamWriter(ssl.outputStream, Charsets.UTF_8))
            smtpCommand(writer, reader, "EHLO cybersentry.local", expectedPrefix = "250")
            smtpCommand(writer, reader, "AUTH LOGIN", expectedPrefix = "334")
            val userB64 = Base64.encodeToString(senderEmail.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            smtpCommand(writer, reader, userB64, expectedPrefix = "334")
            val passB64 = Base64.encodeToString(smtpAppPassword.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            smtpCommand(writer, reader, passB64, expectedPrefix = "235")
            block(ssl, writer, reader)
        }
    }

    private fun smtpSend(writer: BufferedWriter, command: String) {
        writer.write(command)
        writer.write("\r\n")
        writer.flush()
    }

    private fun smtpCommand(
        writer: BufferedWriter,
        reader: BufferedReader,
        command: String,
        expectedPrefix: String
    ): String {
        smtpSend(writer, command)
        val reply = readSmtpReply(reader)
        if (!reply.startsWith(expectedPrefix)) {
            throw IllegalStateException("SMTP rejected (${reply.take(140)})")
        }
        return reply
    }

    private fun readSmtpReply(reader: BufferedReader): String {
        val sb = StringBuilder()
        while (true) {
            val line = reader.readLine() ?: break
            if (sb.isNotEmpty()) sb.append(" | ")
            sb.append(line)
            if (line.length >= 4 && line[3] == ' ') break
            if (line.length < 4) break
        }
        return sb.toString()
    }

    private fun sanitizeHeaderValue(value: String): String =
        value.replace("\r", "").replace("\n", "").trim()

    private fun readResponseBody(conn: HttpURLConnection, code: Int): String = runCatching {
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        if (stream == null) return@runCatching ""
        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }.getOrDefault("")
}
