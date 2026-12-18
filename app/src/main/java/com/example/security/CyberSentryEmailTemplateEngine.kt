package com.example.security

import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.EmailCustomerContext
import com.example.data.model.EmailTemplateType
import com.example.data.model.RenderedEmailPayload

/**
 * Modular HTML + Plain-Text email template engine for:
 * CyberSentry Devices Protection (Security&Network) — SyncPower Dev&IT Solutions.
 *
 * Guarantees:
 * - Strict required-field validation before rendering (never emits broken {{undefined}} placeholders)
 * - Full HTML entity escaping on all dynamic customer/device/billing fields (XSS safe)
 * - Responsive cybersecurity-styled HTML + Plain-Text fallback in English (EN) and Polish (PL)
 */
object CyberSentryEmailTemplateEngine {

    private const val BRAND_TITLE = "CyberSentry Devices Protection (Security&Network)"
    private const val BRAND_COMPANY = "SyncPower Dev&IT Solutions"
    private const val BRAND_ADDRESS = "Llanelli, Swansea, Wales, United Kingdom (Post Only)"

    fun validateRequiredFields(
        templateType: EmailTemplateType,
        context: EmailCustomerContext
    ): List<String> {
        val missing = mutableListOf<String>()
        if (context.customerName.isBlank()) missing.add("customer_name")
        if (context.customerEmail.isBlank() || !context.customerEmail.contains("@")) missing.add("customer_email")
        if (context.accountId.isBlank()) missing.add("account_id")

        when (templateType) {
            EmailTemplateType.VERIFICATION -> {
                if (context.verificationCode.isBlank()) missing.add("verification_code")
                if (context.deviceName.isBlank()) missing.add("device_name")
            }
            EmailTemplateType.SCAN_REPORT -> {
                if (context.deviceName.isBlank()) missing.add("device_name")
                if (context.lastScanDate.isBlank()) missing.add("last_scan_date")
            }
            EmailTemplateType.DIAGNOSTIC_REPORT -> {
                if (context.deviceName.isBlank()) missing.add("device_name")
                if (context.osVersion.isBlank()) missing.add("os_version")
                if (context.diagnosticSummary.isBlank()) missing.add("diagnostic_summary")
            }
            EmailTemplateType.SECURITY_ALERT -> {
                if (context.deviceName.isBlank()) missing.add("device_name")
                if (context.alertTitle.isBlank()) missing.add("alert_title")
            }
            EmailTemplateType.INVOICE -> {
                if (context.invoiceNumber.isBlank()) missing.add("invoice_number")
                if (context.invoiceAmount.isBlank()) missing.add("invoice_amount")
                if (context.dueDate.isBlank()) missing.add("due_date")
            }
            EmailTemplateType.CONTRACT -> {
                if (context.contractId.isBlank()) missing.add("contract_id")
                if (context.contractStartDate.isBlank()) missing.add("contract_start_date")
                if (context.contractEndDate.isBlank()) missing.add("contract_end_date")
            }
            EmailTemplateType.SUBSCRIPTION -> {
                if (context.planName.isBlank()) missing.add("plan_name")
                if (context.subscriptionStatus.isBlank()) missing.add("subscription_status")
                if (context.renewalDate.isBlank()) missing.add("renewal_date")
            }
            EmailTemplateType.SUBACCOUNT_CREDENTIALS -> {
                if (context.mainOwnerName.isBlank()) missing.add("main_owner_name")
                if (context.temporaryPassword.isBlank()) missing.add("temporary_password")
            }
            EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> {
                if (context.messagePreview.isBlank()) missing.add("message_preview")
                if (context.senderDetails.isBlank()) missing.add("sender_details")
            }
            EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> {
                if (context.mainOwnerName.isBlank()) missing.add("main_owner_name")
                if (context.messagePreview.isBlank()) missing.add("message_preview")
            }
        }
        return missing
    }

    fun render(
        templateType: EmailTemplateType,
        context: EmailCustomerContext,
        language: String = "en",
        senderEmail: String = CYBERSENTRY_SUPPORT_EMAIL
    ): RenderedEmailPayload {
        val isPl = language.lowercase().startsWith("pl")
        val langCode = if (isPl) "pl" else "en"
        val missing = validateRequiredFields(templateType, context)

        val subject = buildSubject(templateType, context, isPl)
        val badgeText = buildBadge(templateType, isPl)
        val accentHex = buildAccentColor(templateType)
        val bodyHtml = buildInnerHtml(templateType, context, isPl)
        val plainText = buildPlainText(templateType, context, isPl, subject)
        val fullHtml = wrapHtmlLayout(
            title = subject,
            badgeText = badgeText,
            accentHex = accentHex,
            innerHtml = bodyHtml,
            isPl = isPl,
            senderEmail = senderEmail
        )

        return RenderedEmailPayload(
            templateType = templateType,
            language = langCode,
            senderEmail = senderEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL },
            recipientEmail = context.customerEmail.trim(),
            subject = subject,
            htmlBody = fullHtml,
            plainTextBody = plainText,
            missingRequiredFields = missing
        )
    }

    private fun buildSubject(
        type: EmailTemplateType,
        c: EmailCustomerContext,
        isPl: Boolean
    ): String = when (type) {
        EmailTemplateType.VERIFICATION -> if (isPl) {
            "[CyberSentry] Weryfikacja konta i urządzenia (${c.deviceName.ifBlank { "Urządzenie" }})"
        } else {
            "[CyberSentry] Account & Device Verification (${c.deviceName.ifBlank { "Device" }})"
        }
        EmailTemplateType.SCAN_REPORT -> if (isPl) {
            "[CyberSentry] Raport skanowania bezpieczeństwa — Wynik ${c.securityScore}/100"
        } else {
            "[CyberSentry] Security Scan Report — Score ${c.securityScore}/100"
        }
        EmailTemplateType.DIAGNOSTIC_REPORT -> if (isPl) {
            "[CyberSentry] Raport diagnostyki urządzenia i sieci (${c.deviceName.ifBlank { "Endpoint" }})"
        } else {
            "[CyberSentry] Device & Network Diagnostic Report (${c.deviceName.ifBlank { "Endpoint" }})"
        }
        EmailTemplateType.SECURITY_ALERT -> if (isPl) {
            "[PILNY ALERT] CyberSentry wykrył zagrożenie (${c.alertSeverity}): ${c.alertTitle.ifBlank { "Anomalia" }}"
        } else {
            "[URGENT ALERT] CyberSentry Security Anomaly (${c.alertSeverity}): ${c.alertTitle.ifBlank { "Threat" }}"
        }
        EmailTemplateType.INVOICE -> if (isPl) {
            "[CyberSentry] Faktura VAT ${c.invoiceNumber.ifBlank { "INV" }} (${c.invoiceAmount} ${c.currency})"
        } else {
            "[CyberSentry] Tax Invoice ${c.invoiceNumber.ifBlank { "INV" }} (${c.invoiceAmount} ${c.currency})"
        }
        EmailTemplateType.CONTRACT -> if (isPl) {
            "[CyberSentry] Umowa subskrypcyjna ${c.contractId.ifBlank { "CTR" }} — Potwierdzenie"
        } else {
            "[CyberSentry] Service Contract ${c.contractId.ifBlank { "CTR" }} — Confirmation"
        }
        EmailTemplateType.SUBSCRIPTION -> if (isPl) {
            "[CyberSentry] Status subskrypcji ${c.planName}: ${c.subscriptionEvent}"
        } else {
            "[CyberSentry] Subscription Update (${c.planName}): ${c.subscriptionEvent}"
        }
        EmailTemplateType.SUBACCOUNT_CREDENTIALS -> {
            val owner = c.mainOwnerName.ifBlank { "Main Account Administrator" }
            if (isPl) {
                "Twoje dane logowania Subkonta — Połączone z $owner"
            } else {
                "Your Sub-Account Access Credentials — Linked to $owner"
            }
        }
        EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> {
            val memberName = c.alertTitle.ifBlank {
                c.senderDetails.substringBefore(" (").ifBlank { "Member" }
            }
            if (isPl) {
                "Nowe zgłoszenie z Subkonta: $memberName"
            } else {
                "New Request from Sub-Account: $memberName"
            }
        }
        EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> {
            val owner = c.mainOwnerName.ifBlank { "Account Administrator" }
            if (isPl) {
                "Nowa odpowiedź od Administratora ($owner)"
            } else {
                "New Reply from Administrator ($owner)"
            }
        }
    }

    private fun buildBadge(type: EmailTemplateType, isPl: Boolean): String = when (type) {
        EmailTemplateType.VERIFICATION -> if (isPl) "WERYFIKACJA KONTA" else "ACCOUNT VERIFICATION"
        EmailTemplateType.SCAN_REPORT -> if (isPl) "RAPORT SKANOWANIA" else "SECURITY SCAN REPORT"
        EmailTemplateType.DIAGNOSTIC_REPORT -> if (isPl) "DIAGNOSTYKA SOC" else "SOC DIAGNOSTIC REPORT"
        EmailTemplateType.SECURITY_ALERT -> if (isPl) "ALERT BEZPIECZEŃSTWA" else "CRITICAL SECURITY ALERT"
        EmailTemplateType.INVOICE -> if (isPl) "FAKTURA ROZLICZENIOWA" else "OFFICIAL BILLING INVOICE"
        EmailTemplateType.CONTRACT -> if (isPl) "UMOWA LICENCYJNA" else "SUBSCRIPTION CONTRACT"
        EmailTemplateType.SUBSCRIPTION -> if (isPl) "STATUS SUBSKRYPCJI" else "SUBSCRIPTION LIFECYCLE"
        EmailTemplateType.SUBACCOUNT_CREDENTIALS -> if (isPl) "DOSTĘP SUBKONTA" else "SUB-ACCOUNT CREDENTIALS"
        EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> if (isPl) "ZGŁOSZENIE CZŁONKA" else "MEMBER SUPPORT REQUEST"
        EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> if (isPl) "ODPOWIEDŹ ADMINISTRATORA" else "ADMINISTRATOR REPLY"
    }

    private fun buildAccentColor(type: EmailTemplateType): String = when (type) {
        EmailTemplateType.VERIFICATION -> "#10B981"
        EmailTemplateType.SCAN_REPORT -> "#00E5FF"
        EmailTemplateType.DIAGNOSTIC_REPORT -> "#38BDF8"
        EmailTemplateType.SECURITY_ALERT -> "#EF4444"
        EmailTemplateType.INVOICE -> "#F59E0B"
        EmailTemplateType.CONTRACT -> "#8B5CF6"
        EmailTemplateType.SUBSCRIPTION -> "#06B6D4"
        EmailTemplateType.SUBACCOUNT_CREDENTIALS -> "#22D3EE"
        EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> "#F97316"
        EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> "#10B981"
    }

    private fun buildInnerHtml(type: EmailTemplateType, c: EmailCustomerContext, isPl: Boolean): String {
        val greeting = if (isPl) "Witaj ${esc(c.customerName)}," else "Hello ${esc(c.customerName)},"
        val companyRow = if (c.companyName.isNotBlank()) {
            tableRow(if (isPl) "Firma / Organizacja" else "Company", c.companyName)
        } else ""

        return when (type) {
            EmailTemplateType.VERIFICATION -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Potwierdź adres e-mail i aktywuj ochronę urządzenia w systemie <strong>CyberSentry Devices Protection</strong>." else "Confirm your email address and activate device enrollment in <strong>CyberSentry Devices Protection</strong>."}</p>
                <div style="background:#0B1220;border:1px solid #10B981;border-radius:10px;padding:18px;text-align:center;margin:16px 0;">
                  <div style="font-size:11px;letter-spacing:1.4px;color:#94A3B8;text-transform:uppercase;">${if (isPl) "Kod weryfikacyjny" else "Verification Code"}</div>
                  <div style="font-size:28px;font-weight:700;letter-spacing:6px;color:#10B981;margin:8px 0;">${esc(c.verificationCode)}</div>
                  <div style="font-size:12px;color:#CBD5E1;">${if (isPl) "Ważny przez ${c.verificationExpiresMinutes} minut" else "Valid for ${c.verificationExpiresMinutes} minutes"}</div>
                </div>
                ${infoTable(
                    tableRow(if (isPl) "ID Konta" else "Account ID", c.accountId) +
                    companyRow +
                    tableRow(if (isPl) "Pakiet" else "Plan Tier", c.planName) +
                    tableRow(if (isPl) "Urządzenie" else "Enrolled Device", "${c.deviceName} (${c.osVersion})") +
                    tableRow("Device ID", c.deviceId)
                )}
                ${ctaButton(if (isPl) "Aktywuj w portalu CyberSentry" else "Verify & Open CyberSentry Portal", c.portalUrl, "#10B981")}
            """.trimIndent()

            EmailTemplateType.SCAN_REPORT -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Zakończono automatyczne skanowanie bezpieczeństwa urządzenia. Poniżej znajduje się podsumowanie wyników." else "Your automated CyberSentry endpoint security scan has completed. Below is your verified summary."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Urządzenie" else "Device", "${c.deviceName} (${c.osVersion})") +
                    tableRow("Device ID / IP", "${c.deviceId} • ${c.ipAddress.ifBlank { "Private LAN" }}") +
                    tableRow(if (isPl) "Data skanowania" else "Last Scan Date", c.lastScanDate) +
                    tableRow(if (isPl) "Wynik bezpieczeństwa" else "Security Score", "${c.securityScore} / 100") +
                    tableRow(if (isPl) "Wykryte zagrożenia" else "Detected Threats", "${c.threatCount}") +
                    tableRow(if (isPl) "Zneutralizowane" else "Resolved Threats", "${c.resolvedThreatCount}") +
                    tableRow(if (isPl) "Pakiet" else "Plan Tier", c.planName)
                )}
                <p style="margin:14px 0 0 0;color:#CBD5E1;font-size:13px;"><strong>${if (isPl) "Podsumowanie i zalecenia:" else "Summary & Recommended Actions:"}</strong><br/>${esc(c.diagnosticSummary.ifBlank { if (isPl) "Utrzymuj aktywną Tarczę 24/7 i regularne aktualizacje systemu." else "Keep 24/7 Guard active and install official OS security patches promptly." })}</p>
                ${ctaButton(if (isPl) "Otwórz pełny raport skanowania" else "View Full Scan Report", c.reportUrl, "#00E5FF")}
            """.trimIndent()

            EmailTemplateType.DIAGNOSTIC_REPORT -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Wygenerowano szczegółowy raport diagnostyki sprzętowej i sieciowej CyberSentry SOC." else "Your detailed CyberSentry SOC hardware and network diagnostic report is ready."}</p>
                ${infoTable(
                    tableRow(if (isPl) "ID Konta" else "Account ID", c.accountId) +
                    companyRow +
                    tableRow(if (isPl) "Urządzenie" else "Device", c.deviceName) +
                    tableRow(if (isPl) "System operacyjny" else "OS Version", c.osVersion) +
                    tableRow(if (isPl) "Adres sieciowy" else "IP Address", c.ipAddress.ifBlank { "Verified Local Interface" }) +
                    tableRow(if (isPl) "Ocena kondycji" else "Health Score", "${c.securityScore} / 100") +
                    tableRow(if (isPl) "Data audytu" else "Audit Timestamp", c.lastScanDate)
                )}
                <div style="background:#0B1220;border-left:4px solid #38BDF8;padding:12px 14px;border-radius:6px;margin:14px 0;font-size:13px;color:#E2E8F0;">
                  ${esc(c.diagnosticSummary)}
                </div>
                ${ctaButton(if (isPl) "Pobierz raport diagnostyczny" else "Open Diagnostic Report", c.reportUrl, "#38BDF8")}
            """.trimIndent()

            EmailTemplateType.SECURITY_ALERT -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <div style="background:#2A0D14;border:1px solid #EF4444;border-radius:10px;padding:14px;margin:0 0 16px 0;">
                  <div style="font-size:12px;font-weight:700;color:#FCA5A5;text-transform:uppercase;">${if (isPl) "Poziom zagrożenia" else "Severity"}: ${esc(c.alertSeverity)}</div>
                  <div style="font-size:16px;font-weight:700;color:#FFFFFF;margin-top:4px;">${esc(c.alertTitle)}</div>
                </div>
                ${infoTable(
                    tableRow(if (isPl) "Urządzenie" else "Affected Device", "${c.deviceName} (${c.osVersion})") +
                    tableRow("Device ID / IP", "${c.deviceId} • ${c.ipAddress.ifBlank { "Protected Endpoint" }}") +
                    tableRow(if (isPl) "Czas zdarzenia" else "Detected At", c.lastScanDate) +
                    tableRow(if (isPl) "Liczba zagrożeń" else "Active Alerts", "${c.threatCount}") +
                    tableRow(if (isPl) "Szczegóły" else "Details", c.diagnosticSummary.ifBlank { if (isPl) "Wykryto podejrzaną aktywność. Zweryfikuj urządzenie w aplikacji CyberSentry." else "Suspicious security activity detected. Review immediately in CyberSentry." })
                )}
                ${ctaButton(if (isPl) "Sprawdź alert w CyberSentry" else "Inspect Security Alert", c.portalUrl, "#EF4444")}
            """.trimIndent()

            EmailTemplateType.INVOICE -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Dziękujemy za korzystanie z CyberSentry. Poniżej znajdują się dane Twojej oficjalnej faktury rozliczeniowej." else "Thank you for using CyberSentry. Below are the details of your official billing invoice."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Numer faktury" else "Invoice Number", c.invoiceNumber) +
                    tableRow(if (isPl) "Kwota do zapłaty / opłacona" else "Invoice Amount", "${c.invoiceAmount} ${c.currency}") +
                    tableRow(if (isPl) "Termin / Data rozliczenia" else "Due Date", c.dueDate) +
                    tableRow(if (isPl) "Okres rozliczeniowy" else "Billing Period", c.billingPeriod) +
                    tableRow(if (isPl) "Pakiet" else "Plan Tier", c.planName) +
                    tableRow(if (isPl) "ID Konta" else "Account ID", c.accountId) +
                    companyRow
                )}
                ${ctaButton(if (isPl) "Otwórz fakturę i płatności" else "View Invoice & Billing Portal", c.portalUrl, "#F59E0B")}
            """.trimIndent()

            EmailTemplateType.CONTRACT -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Potwierdzamy wystawienie i rejestrację Twojej umowy świadczenia usług bezpieczeństwa CyberSentry." else "We confirm the issuance and registration of your CyberSentry security service contract."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Numer umowy" else "Contract ID", c.contractId) +
                    tableRow(if (isPl) "Pakiet licencyjny" else "License Tier", c.planName) +
                    tableRow(if (isPl) "Data rozpoczęcia" else "Effective Start Date", c.contractStartDate) +
                    tableRow(if (isPl) "Data wygaśnięcia" else "Effective End Date", c.contractEndDate) +
                    tableRow(if (isPl) "Wystawca" else "Service Provider", "$BRAND_COMPANY — $BRAND_ADDRESS") +
                    tableRow(if (isPl) "ID Konta" else "Account ID", c.accountId) +
                    companyRow
                )}
                ${ctaButton(if (isPl) "Zobacz umowę i warunki" else "Review Contract & Terms", c.portalUrl, "#8B5CF6")}
            """.trimIndent()

            EmailTemplateType.SUBSCRIPTION -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Informujemy o aktualizacji statusu Twojej subskrypcji w aplikacji CyberSentry Devices Protection." else "This is an automated update regarding your CyberSentry Devices Protection subscription."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Zdarzenie" else "Lifecycle Event", c.subscriptionEvent) +
                    tableRow(if (isPl) "Aktywny pakiet" else "Plan Tier", c.planName) +
                    tableRow(if (isPl) "Status subskrypcji" else "Subscription Status", c.subscriptionStatus) +
                    tableRow(if (isPl) "Data odnowienia / wygaśnięcia" else "Renewal / Expiry Date", c.renewalDate) +
                    tableRow(if (isPl) "Kwota rozliczeniowa" else "Recurring Amount", if (c.invoiceAmount.isNotBlank()) "${c.invoiceAmount} ${c.currency}" else "0.00 ${c.currency}") +
                    tableRow(if (isPl) "ID Konta" else "Account ID", c.accountId) +
                    companyRow
                )}
                ${ctaButton(if (isPl) "Zarządzaj subskrypcją" else "Manage Subscription", c.portalUrl, "#06B6D4")}
            """.trimIndent()

            EmailTemplateType.SUBACCOUNT_CREDENTIALS -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Zostałeś zaproszony jako <strong>Członek (Subkonto)</strong> w profilu zarządzanym przez <strong>${esc(c.mainOwnerName)}</strong>." else "You have been invited as a <strong>Member (Sub-Account)</strong> under <strong>${esc(c.mainOwnerName)}</strong>."}</p>
                <div style="background:#0B1220;border:1px solid #22D3EE;border-radius:10px;padding:16px;margin:16px 0;">
                  <div style="font-size:11px;letter-spacing:1.2px;color:#22D3EE;text-transform:uppercase;font-weight:700;margin-bottom:10px;">${if (isPl) "Dane logowania do zakładki Sub-Account Login" else "Sub-Account Login Credentials"}</div>
                  ${infoTable(
                      tableRow(if (isPl) "Adres e-mail logowania" else "Login Email", c.customerEmail) +
                      tableRow(if (isPl) "Hasło tymczasowe / wygenerowane" else "Temporary / Generated Password", c.temporaryPassword) +
                      tableRow(if (isPl) "Połączone z kontem głównym" else "Linked Main Account", c.mainOwnerName) +
                      tableRow(if (isPl) "Limit urządzeń" else "Device Limit", if (isPl) "1 aktywne urządzenie" else "1 active device")
                  )}
                </div>
                <div style="background:#111827;border-left:4px solid #F59E0B;padding:12px 14px;border-radius:6px;margin:14px 0;font-size:12px;color:#FDE68A;">
                  ${if (isPl) "Przypomnienie bezpieczeństwa: To konto jest ograniczone do 1 aktywnego urządzenia i zarządzane przez Administratora Konta Głównego. Jeśli potrzebujesz dodatkowych uprawnień lub zmiany urządzenia, skontaktuj się z Administratorem przez Skrzynkę (Inbox)." else "Security Reminder: This account is restricted to 1 active device and managed by the Main Account Administrator. Contact your Administrator via the in-app Inbox if you need device reassignment or access help."}
                </div>
                ${ctaButton(if (isPl) "Przejdź do logowania Subkonta" else "Open Sub-Account Login", c.loginPortalUrl, "#22D3EE")}
            """.trimIndent()

            EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Otrzymałeś nową wiadomość / zgłoszenie wsparcia od powiązanego Subkonta w Twojej Skrzynce Administratora." else "You received a new support or access request from a linked Sub-Account in your CyberSentry Admin Inbox."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Nadawca (Subkonto)" else "Sender Details", c.senderDetails) +
                    tableRow(if (isPl) "Temat zgłoszenia" else "Request Subject", c.alertTitle.ifBlank { "Member Support Request" }) +
                    tableRow(if (isPl) "Czas wysłania" else "Timestamp", c.lastScanDate) +
                    tableRow(if (isPl) "ID Konta Głównego" else "Main Account ID", c.accountId)
                )}
                <div style="background:#0B1220;border-left:4px solid #F97316;padding:14px;border-radius:6px;margin:14px 0;font-size:13px;color:#F8FAFC;">
                  <div style="font-size:11px;color:#FDBA74;text-transform:uppercase;margin-bottom:6px;font-weight:700;">${if (isPl) "Podgląd wiadomości" else "Message Preview"}</div>
                  ${esc(c.messagePreview)}
                </div>
                ${ctaButton(if (isPl) "Otwórz Skrzynkę Administratora" else "Open Admin Inbox", c.loginPortalUrl, "#F97316")}
            """.trimIndent()

            EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> """
                <p style="margin:0 0 12px 0;">$greeting</p>
                <p style="margin:0 0 16px 0;">${if (isPl) "Administrator Twojego konta głównego (<strong>${esc(c.mainOwnerName)}</strong>) odpowiedział na Twoje zgłoszenie w Skrzynce CyberSentry." else "Your Main Account Administrator (<strong>${esc(c.mainOwnerName)}</strong>) has replied to your CyberSentry Inbox request."}</p>
                ${infoTable(
                    tableRow(if (isPl) "Administrator" else "Administrator", c.mainOwnerName) +
                    tableRow(if (isPl) "Dotyczy wątku" else "Thread", c.alertTitle.ifBlank { "Member Support" }) +
                    tableRow(if (isPl) "Czas odpowiedzi" else "Replied At", c.lastScanDate)
                )}
                <div style="background:#0B1220;border-left:4px solid #10B981;padding:14px;border-radius:6px;margin:14px 0;font-size:13px;color:#F8FAFC;">
                  <div style="font-size:11px;color:#6EE7B7;text-transform:uppercase;margin-bottom:6px;font-weight:700;">${if (isPl) "Odpowiedź Administratora" else "Administrator Reply Preview"}</div>
                  ${esc(c.messagePreview)}
                </div>
                ${ctaButton(if (isPl) "Otwórz Skrzynkę Subkonta" else "Open Sub-Account Inbox", c.loginPortalUrl, "#10B981")}
            """.trimIndent()
        }
    }

    private fun buildPlainText(
        type: EmailTemplateType,
        c: EmailCustomerContext,
        isPl: Boolean,
        subject: String
    ): String = buildString {
        appendLine(subject)
        appendLine("=".repeat(56))
        appendLine(if (isPl) "Witaj ${c.customerName}," else "Hello ${c.customerName},")
        appendLine()
        appendLine("${if (isPl) "Konto" else "Account ID"}: ${c.accountId} | ${if (isPl) "Pakiet" else "Plan"}: ${c.planName}")
        if (c.companyName.isNotBlank()) appendLine("${if (isPl) "Firma" else "Company"}: ${c.companyName}")
        when (type) {
            EmailTemplateType.VERIFICATION -> {
                appendLine("${if (isPl) "Kod weryfikacyjny" else "Verification Code"}: ${c.verificationCode} (${c.verificationExpiresMinutes} min)")
                appendLine("${if (isPl) "Urządzenie" else "Device"}: ${c.deviceName} (${c.osVersion}) [${c.deviceId}]")
            }
            EmailTemplateType.SCAN_REPORT -> {
                appendLine("${if (isPl) "Urządzenie" else "Device"}: ${c.deviceName} (${c.osVersion})")
                appendLine("${if (isPl) "Data skanu" else "Scan Date"}: ${c.lastScanDate}")
                appendLine("${if (isPl) "Wynik" else "Score"}: ${c.securityScore}/100 | ${if (isPl) "Zagrożenia" else "Threats"}: ${c.threatCount} | ${if (isPl) "Naprawione" else "Resolved"}: ${c.resolvedThreatCount}")
                appendLine("${if (isPl) "Raport" else "Report URL"}: ${c.reportUrl}")
            }
            EmailTemplateType.DIAGNOSTIC_REPORT -> {
                appendLine("${if (isPl) "Urządzenie" else "Device"}: ${c.deviceName} (${c.osVersion}) | IP: ${c.ipAddress}")
                appendLine("${if (isPl) "Wynik" else "Health Score"}: ${c.securityScore}/100 | ${c.lastScanDate}")
                appendLine("${if (isPl) "Diagnoza" else "Diagnostic Summary"}: ${c.diagnosticSummary}")
                appendLine("${if (isPl) "Raport" else "Report URL"}: ${c.reportUrl}")
            }
            EmailTemplateType.SECURITY_ALERT -> {
                appendLine("[${c.alertSeverity}] ${c.alertTitle}")
                appendLine("${if (isPl) "Urządzenie" else "Device"}: ${c.deviceName} (${c.osVersion}) [${c.deviceId}]")
                appendLine("${if (isPl) "Szczegóły" else "Details"}: ${c.diagnosticSummary}")
            }
            EmailTemplateType.INVOICE -> {
                appendLine("${if (isPl) "Faktura" else "Invoice"}: ${c.invoiceNumber}")
                appendLine("${if (isPl) "Kwota" else "Amount"}: ${c.invoiceAmount} ${c.currency} | ${if (isPl) "Termin" else "Due Date"}: ${c.dueDate} (${c.billingPeriod})")
            }
            EmailTemplateType.CONTRACT -> {
                appendLine("${if (isPl) "Umowa" else "Contract ID"}: ${c.contractId}")
                appendLine("${if (isPl) "Okres obowiązywania" else "Validity"}: ${c.contractStartDate} -> ${c.contractEndDate}")
            }
            EmailTemplateType.SUBSCRIPTION -> {
                appendLine("${if (isPl) "Zdarzenie" else "Event"}: ${c.subscriptionEvent} | Status: ${c.subscriptionStatus}")
                appendLine("${if (isPl) "Odnowienie" else "Renewal Date"}: ${c.renewalDate}")
            }
            EmailTemplateType.SUBACCOUNT_CREDENTIALS -> {
                appendLine(
                    if (isPl) "Zostałeś zaproszony jako Członek (Subkonto) pod kontem: ${c.mainOwnerName}."
                    else "You have been invited as a Member (Sub-Account) under ${c.mainOwnerName}."
                )
                appendLine("${if (isPl) "E-mail logowania" else "Login Email"}: ${c.customerEmail}")
                appendLine("${if (isPl) "Hasło tymczasowe" else "Temporary Password"}: ${c.temporaryPassword}")
                appendLine("${if (isPl) "Logowanie Subkonta" else "Sub-Account Login"}: ${c.loginPortalUrl}")
                appendLine(
                    if (isPl) "Ograniczenie: 1 aktywne urządzenie, zarządzane przez Administratora Konta Głównego."
                    else "Security Reminder: Restricted to 1 active device and managed by the Main Account Administrator."
                )
            }
            EmailTemplateType.SUBACCOUNT_INBOX_TO_ADMIN -> {
                appendLine("${if (isPl) "Nadawca" else "Sender"}: ${c.senderDetails}")
                appendLine("${if (isPl) "Podgląd" else "Preview"}: ${c.messagePreview}")
                appendLine("${if (isPl) "Skrzynka Admina" else "Admin Inbox"}: ${c.loginPortalUrl}")
            }
            EmailTemplateType.ADMIN_REPLY_TO_SUBACCOUNT -> {
                appendLine("${if (isPl) "Administrator" else "Administrator"}: ${c.mainOwnerName}")
                appendLine("${if (isPl) "Odpowiedź" else "Reply"}: ${c.messagePreview}")
                appendLine("${if (isPl) "Skrzynka Subkonta" else "Sub-Account Inbox"}: ${c.loginPortalUrl}")
            }
        }
        appendLine()
        appendLine("Portal: ${c.portalUrl}")
        appendLine("-".repeat(56))
        appendLine("$BRAND_TITLE — $BRAND_COMPANY")
        appendLine(BRAND_ADDRESS)
        appendLine("Support: $CYBERSENTRY_SUPPORT_EMAIL")
        appendLine(
            if (isPl) {
                "UWAGA BEZPIECZEŃSTWA: Zespół CyberSentry nigdy nie prosi o podanie hasła, kodu PIN ani klucza Sejfu w wiadomości e-mail."
            } else {
                "SECURITY DISCLAIMER: CyberSentry will never ask for your password, PIN, or Vault master key via email."
            }
        )
    }

    private fun wrapHtmlLayout(
        title: String,
        badgeText: String,
        accentHex: String,
        innerHtml: String,
        isPl: Boolean,
        senderEmail: String
    ): String {
        val securityNotice = if (isPl) {
            "Ostrzeżenie bezpieczeństwa: CyberSentry i SyncPower Dev&IT Solutions NIGDY nie proszą użytkowników o podanie hasła, PIN-u ani klucza głównego Sejfu przez e-mail."
        } else {
            "Security Notice: CyberSentry and SyncPower Dev&IT Solutions will NEVER ask you for your password, PIN, or Vault passphrase via email."
        }
        return """
            <!DOCTYPE html>
            <html lang="${if (isPl) "pl" else "en"}">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>${esc(title)}</title>
            </head>
            <body style="margin:0;padding:0;background-color:#070B14;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#E2E8F0;">
              <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color:#070B14;padding:20px 10px;">
                <tr>
                  <td align="center">
                    <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="max-width:600px;background-color:#0F172A;border:1px solid #1E293B;border-radius:14px;overflow:hidden;">
                      <tr>
                        <td style="background:#0B1220;padding:20px 24px;border-bottom:2px solid $accentHex;">
                          <div style="font-size:11px;font-weight:700;letter-spacing:1.4px;color:$accentHex;text-transform:uppercase;">${esc(badgeText)}</div>
                          <div style="font-size:19px;font-weight:700;color:#F8FAFC;margin-top:6px;">$BRAND_TITLE</div>
                          <div style="font-size:12px;color:#94A3B8;margin-top:2px;">$BRAND_COMPANY</div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:22px 24px;font-size:14px;line-height:1.6;color:#E2E8F0;">
                          $innerHtml
                        </td>
                      </tr>
                      <tr>
                        <td style="background:#0B1220;padding:16px 24px;border-top:1px solid #1E293B;font-size:11px;line-height:1.5;color:#94A3B8;">
                          <div style="font-weight:700;color:#CBD5E1;">$BRAND_TITLE — $BRAND_COMPANY</div>
                          <div>$BRAND_ADDRESS</div>
                          <div style="margin-top:4px;">Support: <a href="mailto:${esc(senderEmail)}" style="color:#38BDF8;text-decoration:none;">${esc(senderEmail)}</a></div>
                          <div style="margin-top:10px;padding:8px 10px;background:#111827;border:1px solid #334155;border-radius:6px;color:#FBBF24;">
                            ${esc(securityNotice)}
                          </div>
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
            </html>
        """.trimIndent()
    }

    private fun infoTable(rowsHtml: String): String = """
        <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="width:100%;border-collapse:collapse;background:#0B1220;border:1px solid #1E293B;border-radius:8px;overflow:hidden;margin:12px 0;">
          $rowsHtml
        </table>
    """.trimIndent()

    private fun tableRow(label: String, value: String): String = """
        <tr>
          <td style="padding:8px 12px;border-bottom:1px solid #1E293B;font-size:12px;color:#94A3B8;width:42%;">${esc(label)}</td>
          <td style="padding:8px 12px;border-bottom:1px solid #1E293B;font-size:12px;font-weight:600;color:#F8FAFC;">${esc(value)}</td>
        </tr>
    """.trimIndent()

    private fun ctaButton(label: String, url: String, bgHex: String): String {
        val safeUrl = if (url.startsWith("https://")) url else "https://cybersentry.syncpower.uk/portal"
        return """
            <div style="margin:20px 0 6px 0;text-align:center;">
              <a href="${esc(safeUrl)}" style="display:inline-block;background:$bgHex;color:#070B14;font-weight:700;font-size:13px;padding:11px 22px;border-radius:8px;text-decoration:none;">${esc(label)}</a>
            </div>
        """.trimIndent()
    }

    private fun esc(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}
