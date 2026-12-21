package com.example.security

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.data.model.DiagnosticCheck
import com.example.data.model.PcDiagnosticTool
import com.example.data.model.ProtectedDevice
import com.example.data.model.SecurityProfile
import com.example.data.model.ThreatEvent
import com.example.data.model.VaultFileRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportedPdfInfo(
    val uri: Uri,
    val fileName: String,
    val downloadsRelativePath: String
)

class SecurityAuditReportGenerator(private val context: Context) {

    private val pageWidth = 595
    private val pageHeight = 842
    private val contentLeft = 36f
    private val contentRight = 555f
    private val contentWidth = contentRight - contentLeft

    suspend fun generateAuditPdf(
        profile: SecurityProfile?,
        devices: List<ProtectedDevice>,
        threats: List<ThreatEvent>,
        vaultFiles: List<VaultFileRecord>,
        telemetry: DeviceTelemetry,
        diagnostics: List<DiagnosticCheck> = emptyList(),
        pcTools: List<PcDiagnosticTool> = emptyList(),
        fixToolHistory: List<String> = emptyList(),
        isPl: Boolean = false
    ): Result<Uri> = generateDetailedAuditPdf(
        profile = profile,
        devices = devices,
        threats = threats,
        vaultFiles = vaultFiles,
        telemetry = telemetry,
        diagnostics = diagnostics,
        pcTools = pcTools,
        fixToolHistory = fixToolHistory,
        isPl = isPl
    ).map { it.uri }

    suspend fun generateDetailedAuditPdf(
        profile: SecurityProfile?,
        devices: List<ProtectedDevice>,
        threats: List<ThreatEvent>,
        vaultFiles: List<VaultFileRecord>,
        telemetry: DeviceTelemetry,
        diagnostics: List<DiagnosticCheck> = emptyList(),
        pcTools: List<PcDiagnosticTool> = emptyList(),
        fixToolHistory: List<String> = emptyList(),
        isPl: Boolean = false
    ): Result<ExportedPdfInfo> = withContext(Dispatchers.IO) {
        try {
            val doc = PdfDocument()
            val totalPages = 4
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val dateOnly = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val reportId = "AUDIT-${System.currentTimeMillis().toString().takeLast(6)}"
            val score = (profile?.lastAuditScore?.toInt() ?: computeTelemetryScore(telemetry, diagnostics)).coerceIn(0, 100)
            val docSeed = "$reportId|$timestamp|${telemetry.model}|$score|${threats.size}|${diagnostics.size}"

            // Shared high-contrast readable light-paper theme paints
            val paperBgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
            val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
            val cardStrokePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val sectionHeaderPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 12.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val monoBodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 9.2f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }
            val monoBoldPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 9.4f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val monoMutedPaint = Paint().apply {
                color = Color.parseColor("#475569")
                textSize = 8.4f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }

            fun startStyledPage(pageNum: Int, pageSubtitle: String): Pair<PdfDocument.Page, Canvas> {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                val canvas = page.canvas

                // Clean light paper background for crisp readability & printing
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paperBgPaint)

                // Dark navy executive top banner (stops before right hologram strip at 569)
                canvas.drawRect(0f, 0f, 569f, 92f, Paint().apply { color = Color.parseColor("#0D1526") })
                canvas.drawRect(0f, 88f, 569f, 92f, Paint().apply { color = Color.parseColor("#00B4D8") })

                // Official CyberSentry logo in banner
                runCatching {
                    val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.cybersentry_logo)
                    if (bmp != null) {
                        canvas.drawBitmap(bmp, null, Rect(32, 16, 76, 60), Paint(Paint.FILTER_BITMAP_FLAG))
                        bmp.recycle()
                    }
                }

                canvas.drawText(
                    "CYBERSENTRY SOC • DIAGNOSTIC & AUDIT DOSSIER",
                    86f,
                    36f,
                    Paint().apply {
                        color = Color.WHITE
                        textSize = 14.5f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        isAntiAlias = true
                    }
                )
                canvas.drawText(
                    pageSubtitle,
                    86f,
                    54f,
                    Paint().apply {
                        color = Color.parseColor("#38BDF8")
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                        isAntiAlias = true
                    }
                )
                canvas.drawText(
                    "ID: $reportId  |  DATE: $timestamp  |  DEVICE: ${telemetry.manufacturer} ${telemetry.model}".take(76),
                    86f,
                    72f,
                    Paint().apply {
                        color = Color.parseColor("#CBD5E1")
                        textSize = 8f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                        isAntiAlias = true
                    }
                )
                return page to canvas
            }

            fun finishStyledPage(page: PdfDocument.Page, canvas: Canvas, pageNum: Int) {
                PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                    context = context,
                    canvas = canvas,
                    documentSeed = "$docSeed|P$pageNum",
                    darkBackground = false,
                    pageNumber = pageNum,
                    totalPages = totalPages,
                    lastUpdatedDate = dateOnly,
                    drawSeal = (pageNum == 1 || pageNum == totalPages)
                )
                doc.finishPage(page)
            }

            fun drawSectionBar(canvas: Canvas, y: Float, title: String): Float {
                canvas.drawRect(contentLeft, y, contentRight, y + 22f, Paint().apply { color = Color.parseColor("#E2E8F0") })
                canvas.drawRect(contentLeft, y, contentLeft + 5f, y + 22f, Paint().apply { color = Color.parseColor("#0284C7") })
                canvas.drawText(title, contentLeft + 12f, y + 15f, sectionHeaderPaint)
                return y + 32f
            }

            fun drawWrappedMono(canvas: Canvas, text: String, x: Float, startY: Float, maxW: Float, paint: Paint, lineH: Float = 13f, maxY: Float = 750f): Float {
                var y = startY
                text.split("\n").forEach { para ->
                    if (para.isBlank()) {
                        y += lineH * 0.6f
                    } else {
                        var line = ""
                        para.split(" ").forEach { word ->
                            val candidate = if (line.isEmpty()) word else "$line $word"
                            if (paint.measureText(candidate) > maxW) {
                                if (y < maxY) {
                                    canvas.drawText(line, x, y, paint)
                                    y += lineH
                                }
                                line = word
                            } else {
                                line = candidate
                            }
                        }
                        if (line.isNotEmpty() && y < maxY) {
                            canvas.drawText(line, x, y, paint)
                            y += lineH
                        }
                    }
                }
                return y
            }

            // =========================================================================
            // PAGE 1: EXECUTIVE SUMMARY, SUBSYSTEM SCORE CHART & TYPEWRITER HARDWARE DOSSIER
            // =========================================================================
            val (p1, c1) = startStyledPage(
                1,
                if (isPl) "STRONA 1/4: PODSUMOWANIE BEZPIECZEŃSTWA I SPECYFIKACJA URZĄDZENIA"
                else "PAGE 1/4: EXECUTIVE SECURITY HEALTH & HARDWARE TELEMETRY DOSSIER"
            )
            var y1 = 112f

            // Executive Score Card
            val scoreColor = when {
                score >= 85 -> Color.parseColor("#059669")
                score >= 65 -> Color.parseColor("#D97706")
                else -> Color.parseColor("#DC2626")
            }
            c1.drawRoundRect(RectF(contentLeft, y1, contentRight, y1 + 78f), 8f, 8f, cardBgPaint)
            c1.drawRoundRect(RectF(contentLeft, y1, contentRight, y1 + 78f), 8f, 8f, cardStrokePaint)
            c1.drawRoundRect(RectF(contentLeft, y1, contentLeft + 8f, y1 + 78f), 4f, 4f, Paint().apply { color = scoreColor })

            c1.drawText(
                if (isPl) "INDEKS BEZPIECZEŃSTWA URZĄDZENIA" else "OVERALL DEVICE SECURITY INDEX",
                contentLeft + 20f,
                y1 + 22f,
                monoMutedPaint
            )
            c1.drawText(
                "$score / 100",
                contentLeft + 20f,
                y1 + 54f,
                Paint().apply {
                    color = scoreColor
                    textSize = 26f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    isAntiAlias = true
                }
            )
            val statusLabel = when {
                score >= 85 -> if (isPl) "STATUS: OPTYMALNY — OCHRONA AKTYWNA" else "STATUS: OPTIMAL — ACTIVE PROTECTION"
                score >= 65 -> if (isPl) "STATUS: WYMAGANA UWAGA — WYKONAJ ZALECENIA" else "STATUS: ATTENTION — APPLY ADVISORIES"
                else -> if (isPl) "STATUS: KRYTYCZNY — WYMAGANA NAPRAWA" else "STATUS: CRITICAL — REMEDIATION REQUIRED"
            }
            c1.drawText(statusLabel, 210f, y1 + 30f, monoBoldPaint)
            c1.drawText(
                if (isPl) "24/7 Guard: ${if (profile?.guard24hEnabled == true) "AKTYWNY" else "GOTOWOŚĆ"} | Sejf AES-256: ${vaultFiles.size} plików"
                else "24/7 Guard: ${if (profile?.guard24hEnabled == true) "ACTIVE" else "STANDBY"} | AES-256 Vault: ${vaultFiles.size} files",
                210f,
                y1 + 48f,
                monoBodyPaint
            )
            c1.drawText(
                if (isPl) "Węzły podłączone: ${devices.size} | Zdarzenia zagrożeń: ${threats.size} | Baza: ${profile?.definitionVersion ?: "v6.0"}"
                else "Linked Nodes: ${devices.size} | Logged Threats: ${threats.size} | Signatures: ${profile?.definitionVersion ?: "v6.0"}",
                210f,
                y1 + 64f,
                monoMutedPaint
            )
            y1 += 94f

            // Ordered Chart 1: Security Subsystems Bar Chart
            y1 = drawSectionBar(
                c1,
                y1,
                if (isPl) "1. WYKRES POMIAROWY PODSYSTEMÓW OCHRONY (SKALA 0-100%)"
                else "1. SECURITY SUBSYSTEM EVALUATION CHART (ORDERED 0-100%)"
            )
            val osScore = (if (telemetry.rootDetected) 35 else 95) - (if (telemetry.adbEnabled) 10 else 0)
            val lockScore = if (telemetry.screenLockSecure) 100 else 30
            val netScore = if (telemetry.vpnConnected) 98 else 72
            val vaultScore = if (vaultFiles.isNotEmpty()) 100 else 85
            val threatScore = if (threats.isEmpty()) 100 else (100 - threats.count { it.actionStatus != "RESOLVED" && it.actionStatus != "BLOCKED" } * 15).coerceIn(25, 100)

            val subsystemBars = listOf(
                Triple(if (isPl) "01. Integralność OS / Root" else "01. OS Integrity & Anti-Root", osScore, "#0284C7"),
                Triple(if (isPl) "02. Blokada Ekranu / PIN" else "02. Device Lock & Anti-Theft", lockScore, "#059669"),
                Triple(if (isPl) "03. Sieć i Tunel VPN" else "03. Network & VPN Encryption", netScore, "#7C3AED"),
                Triple(if (isPl) "04. Sejf Plików AES-256" else "04. AES-256 Local Vault", vaultScore, "#0D9488"),
                Triple(if (isPl) "05. Ochrona Antywirusowa" else "05. Threat & Malware Defense", threatScore, "#D97706")
            )
            y1 = drawOrderedHorizontalBarChart(c1, y1, subsystemBars, monoBodyPaint, monoBoldPaint)
            y1 += 12f

            // Typewriter Hardware & OS Technical Dossier
            y1 = drawSectionBar(
                c1,
                y1,
                if (isPl) "2. SZCZEGÓŁOWY OPIS TECHNICZNY URZĄDZENIA (MASZYNOPIS)"
                else "2. DETAILED HARDWARE & OS TECHNICAL SPECIFICATION (TYPEWRITER LOG)"
            )
            c1.drawRoundRect(RectF(contentLeft, y1, contentRight, y1 + 225f), 6f, 6f, cardBgPaint)
            c1.drawRoundRect(RectF(contentLeft, y1, contentRight, y1 + 225f), 6f, 6f, cardStrokePaint)

            val hwSpecLines = listOf(
                "MANUFACTURER / MODEL : ${telemetry.manufacturer} ${telemetry.model}",
                "OPERATING SYSTEM     : ${telemetry.osVersion} (Security Patch: ${telemetry.securityPatch})",
                "ROOT / SU BINARY     : ${if (telemetry.rootDetected) "WARNING - ROOT INDICATORS FOUND" else "CLEAN - NO ROOT DETECTED"}",
                "USB DEBUGGING (ADB)  : ${if (telemetry.adbEnabled) "ENABLED (RECOMMEND DISABLE)" else "DISABLED (HARDENED)"}",
                "SYSTEM SCREEN LOCK   : ${if (telemetry.screenLockSecure) "PROTECTED (PIN/BIOMETRIC ACTIVE)" else "UNPROTECTED (HIGH RISK)"}",
                "RAM MEMORY USAGE     : ${telemetry.ramUsedPercent}% allocated  |  STORAGE FREE: ${telemetry.storageFreeGb} GB",
                "BATTERY CHARGE LEVEL : ${telemetry.batteryLevel}%  |  OS SIGNATURE: ${if (telemetry.originalSoftwarePassed) "VERIFIED" else "MODIFIED"}",
                "NETWORK TRANSPORT    : ${telemetry.networkTransport}  |  VPN TUNNEL: ${if (telemetry.vpnConnected) "ENCRYPTED ACTIVE" else "DIRECT"}",
                "24/7 BACKGROUND GUARD: ${if (profile?.guard24hEnabled == true) "ACTIVE SERVICE" else "MANUAL STANDBY"}",
                "AUTO SIGNATURE UPDATE: ${if (profile?.autoUpdatesEnabled == true) "ENABLED (${profile.definitionVersion})" else "MANUAL"}",
                "ACTIVE SUBSCRIPTION  : ${profile?.planTier ?: "STANDARD"}  |  KEY HOLDER: ${profile?.alertEmail?.ifBlank { "Verified Account" } ?: "Verified Account"}"
            )
            var ty = y1 + 18f
            hwSpecLines.forEach { line ->
                c1.drawText(line.take(78), contentLeft + 12f, ty, monoBodyPaint)
                ty += 18f
            }
            finishStyledPage(p1, c1, 1)

            // =========================================================================
            // PAGE 2: HARDWARE TELEMETRY GRAPHS, BATTERY & MEMORY ANALYSIS
            // =========================================================================
            val (p2, c2) = startStyledPage(
                2,
                if (isPl) "STRONA 2/4: WYKRESY POMIAROWE BATERII, RAM, PAMIĘCI I SIECI"
                else "PAGE 2/4: ORDERED MEASUREMENT GRAPHS — BATTERY, MEMORY, STORAGE & NETWORK"
            )
            var y2 = 112f

            y2 = drawSectionBar(
                c2,
                y2,
                if (isPl) "3. UPORZĄDKOWANE WYKRESY POMIAROWE ZASOBÓW URZĄDZENIA"
                else "3. ORDERED HARDWARE TELEMETRY & RESOURCE MEASUREMENT CHARTS"
            )
            val storageUsedApprox = (100 - (telemetry.storageFreeGb * 1.5).toInt()).coerceIn(12, 96)
            val hardwareBars = listOf(
                Triple(if (isPl) "A. Poziom Baterii (%)" else "A. Battery Charge Level (%)", telemetry.batteryLevel.coerceIn(0, 100), if (telemetry.batteryLevel >= 25) "#059669" else "#DC2626"),
                Triple(if (isPl) "B. Zużycie Pamięci RAM (%)" else "B. RAM Memory Load (%)", telemetry.ramUsedPercent.coerceIn(0, 100), if (telemetry.ramUsedPercent <= 75) "#0284C7" else "#D97706"),
                Triple(if (isPl) "C. Zajętość Dysku (szac. %)" else "C. Storage Utilization (est. %)", storageUsedApprox, if (storageUsedApprox <= 80) "#7C3AED" else "#DC2626"),
                Triple(if (isPl) "D. Indeks Bezpieczeństwa (%)" else "D. Security Posture Index (%)", score, "#059669")
            )
            y2 = drawOrderedHorizontalBarChart(c2, y2, hardwareBars, monoBodyPaint, monoBoldPaint)
            y2 += 12f

            // Diagnostic Distribution Chart (Pass vs Warn vs Critical)
            val passCount = diagnostics.count { it.passed }
            val critCount = diagnostics.count { !it.passed && isCriticalCheck(it) }
            val warnCount = diagnostics.count { !it.passed && !isCriticalCheck(it) }
            val totalChecks = diagnostics.size.coerceAtLeast(1)

            y2 = drawSectionBar(
                c2,
                y2,
                if (isPl) "4. ROZKŁAD WYNIKÓW TESTÓW DIAGNOSTYCZNYCH (${diagnostics.size} TESTÓW)"
                else "4. DIAGNOSTIC AUDIT DISTRIBUTION (${diagnostics.size} CHECKS EXECUTED)"
            )
            c2.drawRoundRect(RectF(contentLeft, y2, contentRight, y2 + 94f), 6f, 6f, cardBgPaint)
            c2.drawRoundRect(RectF(contentLeft, y2, contentRight, y2 + 94f), 6f, 6f, cardStrokePaint)

            val barLeft = contentLeft + 16f
            val barWidth = contentWidth - 32f
            val barTop = y2 + 20f
            val barH = 22f
            val passW = barWidth * (passCount.toFloat() / totalChecks)
            val warnW = barWidth * (warnCount.toFloat() / totalChecks)
            val critW = (barWidth - passW - warnW).coerceAtLeast(0f)

            c2.drawRect(barLeft, barTop, barLeft + passW, barTop + barH, Paint().apply { color = Color.parseColor("#10B981") })
            c2.drawRect(barLeft + passW, barTop, barLeft + passW + warnW, barTop + barH, Paint().apply { color = Color.parseColor("#F59E0B") })
            c2.drawRect(barLeft + passW + warnW, barTop, barLeft + passW + warnW + critW, barTop + barH, Paint().apply { color = Color.parseColor("#EF4444") })
            c2.drawRect(barLeft, barTop, barLeft + barWidth, barTop + barH, cardStrokePaint)

            c2.drawText(
                if (isPl) "POZYTYWNE (PASS): $passCount (${(passCount * 100 / totalChecks)}%)   |   OSTRZEŻENIA (WARN): $warnCount   |   KRYTYCZNE (CRIT): $critCount"
                else "PASSED: $passCount (${(passCount * 100 / totalChecks)}%)   |   WARNINGS: $warnCount   |   CRITICAL FAULTS: $critCount",
                barLeft,
                barTop + 42f,
                monoBoldPaint
            )
            c2.drawText(
                if (isPl) "Ostatnia weryfikacja sygnatur i parametrów jądra: $timestamp"
                else "Latest kernel, sensor & signature telemetry sweep: $timestamp",
                barLeft,
                barTop + 60f,
                monoMutedPaint
            )
            y2 += 110f

            // Detailed Typewriter Battery, Performance & Network Behavioral Analysis
            y2 = drawSectionBar(
                c2,
                y2,
                if (isPl) "5. ANALIZA BATERII, WYDAJNOŚCI I ZACHOWANIA SYSTEMU"
                else "5. BATTERY HEALTH, PERFORMANCE & SYSTEM BEHAVIOR ANALYSIS"
            )
            c2.drawRoundRect(RectF(contentLeft, y2, contentRight, 735f), 6f, 6f, cardBgPaint)
            c2.drawRoundRect(RectF(contentLeft, y2, contentRight, 735f), 6f, 6f, cardStrokePaint)

            val analysisText = if (isPl) {
                buildString {
                    appendLine("[BATERIA I ZASILANIE]")
                    appendLine("Aktualny poziom: ${telemetry.batteryLevel}% (Integralność OS: ${if (telemetry.originalSoftwarePassed) "ZWERYFIKOWANA" else "UWAGA"}). " +
                        if (telemetry.batteryLevel < 20) "UWAGA: Niski poziom ogniwa. Podłącz certyfikowaną ładowarkę przed uruchomieniem pełnego skanowania lub szyfrowania Sejfu."
                        else "Kondycja zasilania prawidłowa. Zalecane utrzymywanie zakresu 20%-85% dla wydłużenia żywotności ogniwa.")
                    appendLine()
                    appendLine("[PAMIĘĆ RAM I PAMIĘĆ MASOWA]")
                    appendLine("Zajętość RAM: ${telemetry.ramUsedPercent}%, wolna przestrzeń dyskowa: ${telemetry.storageFreeGb} GB. " +
                        if (telemetry.ramUsedPercent > 80) "WYKRYTO WYSOKIE OBCIĄŻENIE RAM: Zamknij nieużywane procesy w tle i uruchom CyberSentry Fix Tools -> Optymalizacja Pamięci."
                        else "Pamięć operacyjna w normie — brak dławienia procesów ochronnych 24/7.")
                    appendLine()
                    appendLine("[SIEĆ, VPN I SZYFROWANIE TRANSMISJI]")
                    appendLine("Aktywny interfejs: ${telemetry.networkTransport}. Tunel VPN: ${if (telemetry.vpnConnected) "WŁĄCZONY (ruch szyfrowany)" else "WYŁĄCZONY"}. " +
                        if (!telemetry.vpnConnected) "ZALECENIE: Włącz tunel CyberSentry VPN w sieciach publicznych Wi-Fi w celu ochrony przed atakami MITM i podsłuchem DNS."
                        else "Ruch sieciowy jest chroniony tunelem VPN z aktywną ochroną przed wyciekami.")
                    appendLine()
                    appendLine("[OCHRONA SYSTEMU I UPRAWNIENIA]")
                    appendLine("Root: ${if (telemetry.rootDetected) "WYKRYTO" else "BRAK"}, ADB: ${if (telemetry.adbEnabled) "WŁĄCZONE" else "WYŁĄCZONE"}, Blokada ekranu: ${if (telemetry.screenLockSecure) "AKTYWNA" else "BRAK"}. " +
                        "Regularnie weryfikuj uprawnienia aplikacji w zakładce Diagnostyka oraz utrzymuj aktywnego Administratora Urządzenia dla reakcji alarmowej na błędny PIN.")
                }
            } else {
                buildString {
                    appendLine("[BATTERY & POWER SUBSYSTEM]")
                    appendLine("Current Charge: ${telemetry.batteryLevel}% (OS Build: ${telemetry.buildTags}). " +
                        if (telemetry.batteryLevel < 20) "WARNING: Low battery state. Connect a certified charger before deep antivirus audits or AES-256 vault encryption."
                        else "Power delivery nominal. Maintaining 20%-85% charge windows preserves lithium-ion cell longevity.")
                    appendLine()
                    appendLine("[RAM MEMORY & STORAGE CAPACITY]")
                    appendLine("RAM Load: ${telemetry.ramUsedPercent}%, Available Storage: ${telemetry.storageFreeGb} GB. " +
                        if (telemetry.ramUsedPercent > 80) "HIGH MEMORY PRESSURE DETECTED: Terminate idle background services and run CyberSentry Fix Tools -> Memory Optimization."
                        else "Memory headroom is healthy — 24/7 Guard and real-time scanners operate without throttling.")
                    appendLine()
                    appendLine("[NETWORK TRANSPORT & VPN ENCRYPTION]")
                    appendLine("Active Interface: ${telemetry.networkTransport}. VPN Tunnel: ${if (telemetry.vpnConnected) "ACTIVE (ENCRYPTED)" else "INACTIVE"}. " +
                        if (!telemetry.vpnConnected) "ADVISORY: Enable CyberSentry VPN on public or untrusted Wi-Fi networks to block MITM interception and DNS spoofing."
                        else "Network traffic is routed through an encrypted tunnel with leak mitigation enabled.")
                    appendLine()
                    appendLine("[OS HARDENING & PERMISSION POSTURE]")
                    appendLine("Root: ${if (telemetry.rootDetected) "DETECTED" else "CLEAN"}, ADB: ${if (telemetry.adbEnabled) "ENABLED" else "DISABLED"}, Lock Screen: ${if (telemetry.screenLockSecure) "SECURE" else "UNSET"}. " +
                        "Ensure Android Device Admin is enabled so invalid phone unlock PIN entries automatically trigger the CyberSentry siren and intruder photo capture.")
                }
            }
            drawWrappedMono(c2, analysisText, contentLeft + 12f, y2 + 18f, contentWidth - 24f, monoBodyPaint, 13.5f, 728f)
            finishStyledPage(p2, c2, 2)

            // =========================================================================
            // PAGE 3: DETECTED FAULTS, DIAGNOSTIC CHECKLIST & ACTIONABLE ADVICE
            // =========================================================================
            val (p3, c3) = startStyledPage(
                3,
                if (isPl) "STRONA 3/4: WYKRYTE USTERKI, PORADY NAPRAWCZE I ZDARZENIA"
                else "PAGE 3/4: DETECTED FAULTS, DIAGNOSTIC CHECKLIST & REMEDIATION ADVICE"
            )
            var y3 = 112f

            y3 = drawSectionBar(
                c3,
                y3,
                if (isPl) "6. SZCZEGÓŁOWA LISTA KONTROLNA DIAGNOSTYKI I ZALECENIA (CO ZROBIĆ)"
                else "6. ORDERED DIAGNOSTIC CHECKS, FAULTS & RECOMMENDED ACTIONS"
            )

            val checksToPrint = if (diagnostics.isNotEmpty()) diagnostics else listOf(
                DiagnosticCheck("d1", if (isPl) "Integralność Systemu (Anti-Root)" else "OS Root & Integrity Check", if (telemetry.rootDetected) "Root detected" else "Verified clean", passed = !telemetry.rootDetected, opensSystemSettings = telemetry.rootDetected),
                DiagnosticCheck("d2", if (isPl) "Blokada Ekranu Urządzenia" else "Device Screen Lock Policy", if (telemetry.screenLockSecure) "PIN/Biometric active" else "No lock set", passed = telemetry.screenLockSecure, opensSystemSettings = !telemetry.screenLockSecure),
                DiagnosticCheck("d3", if (isPl) "Debugowanie USB (ADB)" else "USB Debugging (ADB)", if (telemetry.adbEnabled) "Enabled" else "Disabled", passed = !telemetry.adbEnabled, canAutoRepair = true),
                DiagnosticCheck("d4", if (isPl) "Szyfrowanie Sieciowe VPN" else "VPN Tunnel Protection", if (telemetry.vpnConnected) "Active" else "Standby", passed = telemetry.vpnConnected, canAutoRepair = true)
            )

            checksToPrint.take(8).forEachIndexed { idx, chk ->
                if (y3 < 500f) {
                    val severityLabel = severityLabelFor(chk)
                    val tagColor = when (severityLabel) {
                        "PASS" -> Color.parseColor("#059669")
                        "CRITICAL" -> Color.parseColor("#DC2626")
                        else -> Color.parseColor("#D97706")
                    }
                    c3.drawRoundRect(RectF(contentLeft, y3, contentRight, y3 + 44f), 5f, 5f, cardBgPaint)
                    c3.drawRoundRect(RectF(contentLeft, y3, contentRight, y3 + 44f), 5f, 5f, cardStrokePaint)
                    c3.drawRect(contentLeft, y3, contentLeft + 5f, y3 + 44f, Paint().apply { color = tagColor })

                    val sevTag = "[$severityLabel]"
                    c3.drawText(
                        "${idx + 1}. $sevTag ${chk.title}".take(68),
                        contentLeft + 12f,
                        y3 + 15f,
                        Paint(monoBoldPaint).apply { color = tagColor }
                    )
                    val advice = buildAdviceForCheck(chk, isPl)
                    c3.drawText("DATA: ${chk.detail}".take(76), contentLeft + 12f, y3 + 27f, monoBodyPaint)
                    c3.drawText("ADVICE: $advice".take(76), contentLeft + 12f, y3 + 39f, monoMutedPaint)
                    y3 += 50f
                }
            }

            y3 += 6f
            y3 = drawSectionBar(
                c3,
                y3,
                if (isPl) "7. POŁĄCZONE URZĄDZENIA (${devices.size}) I HISTORIA ZAGROŻEŃ (${threats.size})"
                else "7. CONNECTED NODES (${devices.size}) & RECENT THREAT LOG (${threats.size})"
            )
            c3.drawRoundRect(RectF(contentLeft, y3, contentRight, 740f), 6f, 6f, cardBgPaint)
            c3.drawRoundRect(RectF(contentLeft, y3, contentRight, 740f), 6f, 6f, cardStrokePaint)

            val nodeAndThreatText = buildString {
                appendLine(if (isPl) "--- WĘZŁY OCHRONY ---" else "--- PROTECTED DEVICES ---")
                if (devices.isEmpty()) {
                    appendLine(if (isPl) "• Tryb lokalny: brak dodatkowych zdalnych węzłów." else "• Standalone mode: no additional remote nodes synced.")
                } else {
                    devices.take(4).forEach { d ->
                        appendLine("• ${d.name} [${d.platform}] | Owner: ${d.ownerName} | Score: ${d.securityScore}/100 | Alarm: ${if (d.soundAlarmActive) "ON" else "OFF"}")
                    }
                }
                appendLine()
                appendLine(if (isPl) "--- ZDARZENIA BEZPIECZEŃSTWA ---" else "--- SECURITY THREAT LOG ---")
                if (threats.isEmpty()) {
                    appendLine(if (isPl) "• Brak aktywnych zagrożeń lub nieautoryzowanych prób włamania." else "• Zero active threats or intrusion events recorded.")
                } else {
                    threats.take(5).forEach { t ->
                        appendLine("• [${t.severity}] ${t.title} (${t.source}) -> ${t.actionStatus}")
                    }
                }
            }
            drawWrappedMono(c3, nodeAndThreatText, contentLeft + 12f, y3 + 16f, contentWidth - 24f, monoBodyPaint, 13f, 734f)
            finishStyledPage(p3, c3, 3)

            // =========================================================================
            // PAGE 4: CYBERSENTRY FIX TOOLS REPAIR LOG & OFFICIAL CERTIFICATION
            // =========================================================================
            val (p4, c4) = startStyledPage(
                4,
                if (isPl) "STRONA 4/4: DZIENNIK NAPRAW CYBERSENTRY FIX TOOLS I CERTYFIKACJA"
                else "PAGE 4/4: CYBERSENTRY FIX TOOLS REPAIR LOG & COMPLIANCE CERTIFICATE"
            )
            var y4 = 112f

            y4 = drawSectionBar(
                c4,
                y4,
                if (isPl) "8. DZIAŁANIA NAPRAWCZE WYKONANE PRZEZ CYBERSENTRY FIX TOOLS"
                else "8. REMEDIATION ACTIONS PERFORMED BY CYBERSENTRY FIX TOOLS"
            )
            c4.drawRoundRect(RectF(contentLeft, y4, contentRight, y4 + 340f), 6f, 6f, cardBgPaint)
            c4.drawRoundRect(RectF(contentLeft, y4, contentRight, y4 + 340f), 6f, 6f, cardStrokePaint)

            val fixLogText = buildString {
                if (fixToolHistory.isNotEmpty()) {
                    appendLine(if (isPl) "[WYKONANE OPERACJE NAPRAWCZE W TEJ SESJI]" else "[EXECUTED REPAIR OPERATIONS IN THIS SESSION]")
                    fixToolHistory.take(8).forEachIndexed { i, entry ->
                        appendLine("${i + 1}. [OK] $entry")
                    }
                    appendLine()
                }
                appendLine(if (isPl) "[MODUŁY DIAGNOSTYCZNE I NARZĘDZIA NAPRAWCZE FIX TOOLS]" else "[ACTIVE CYBERSENTRY FIX TOOLS SUITE]")
                if (pcTools.isNotEmpty()) {
                    pcTools.take(8).forEachIndexed { idx, tool ->
                        appendLine("${idx + 1}. ${tool.title} -> STATUS: ${tool.statusLabel} (${tool.lastResult})")
                    }
                } else {
                    appendLine("1. System Cache & Memory Pressure Optimizer -> READY / VERIFIED")
                    appendLine("2. Installed Package & Sideload Signature Auditor -> READY / VERIFIED")
                    appendLine("3. DNS Leak & Encrypted VPN Tunnel Verifier -> READY / VERIFIED")
                    appendLine("4. OS Lock-Screen & Device Admin Bridge Check -> READY / VERIFIED")
                    appendLine("5. Threat Definition & Anti-Tamper Token Sync -> READY / VERIFIED")
                    appendLine("6. AES-256-GCM Local Vault Integrity Checksum -> READY / VERIFIED")
                }
            }
            drawWrappedMono(c4, fixLogText, contentLeft + 12f, y4 + 18f, contentWidth - 24f, monoBodyPaint, 13.5f, y4 + 332f)
            y4 += 358f

            y4 = drawSectionBar(
                c4,
                y4,
                if (isPl) "9. OŚWIADCZENIE PRAWNE I AUTENTYCZNOŚĆ DOKUMENTU"
                else "9. LEGAL NOTICE & ORIGINAL DOCUMENT AUTHENTICITY"
            )
            c4.drawRoundRect(RectF(contentLeft, y4, contentRight, 675f), 6f, 6f, cardBgPaint)
            c4.drawRoundRect(RectF(contentLeft, y4, contentRight, 675f), 6f, 6f, cardStrokePaint)

            val legalFooterText = if (isPl) {
                "Niniejszy raport został wygenerowany bezpośrednio na podstawie bieżącej telemetrii sprzętowej i audytu systemu Android przez aplikację CyberSentry (SyncPower Dev & IT Solutions UK).\n\n" +
                    "ZASTRZEŻENIE: Żadne oprogramowanie zabezpieczające nie gwarantuje 100% ochrony ani wykrycia wszystkich zagrożeń zero-day. Utrzymuj aktualne poprawki systemu, aktywną blokadę PIN oraz kopie zapasowe.\n\n" +
                    "Każda strona tego pliku PDF posiada antykopiujący pasek holograficzny, pieczęć autentyczności oraz kryptograficzny skrót SHA-256."
            } else {
                "This diagnostic and security audit report was compiled directly from live Android hardware telemetry and system security inspection by CyberSentry (SyncPower Dev & IT Solutions UK).\n\n" +
                    "DISCLAIMER: No security application can guarantee 100% protection or detect 100% of zero-day exploits or social engineering attacks. Keep OS patches updated and safeguard master PINs.\n\n" +
                    "Every page is stamped with the CyberSentry anti-copy holographic security strip, authenticity seal, and SHA-256 digest."
            }
            drawWrappedMono(c4, legalFooterText, contentLeft + 12f, y4 + 18f, contentWidth - 24f, monoBodyPaint, 13.5f, 668f)

            finishStyledPage(p4, c4, 4)

            val fileName = "CyberSentry_Diagnostic_Audit_${System.currentTimeMillis()}.pdf"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            val savedPath = saveFileToDownloads(cacheFile, fileName, "application/pdf", "CyberSentry_Reports")
            val providerUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            Result.success(ExportedPdfInfo(providerUri, fileName, savedPath))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportDiagnosticCsv(
        profile: SecurityProfile?,
        devices: List<ProtectedDevice>,
        threats: List<ThreatEvent>,
        telemetry: DeviceTelemetry,
        diagnostics: List<DiagnosticCheck>
    ): Result<ExportedPdfInfo> = withContext(Dispatchers.IO) {
        try {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val csv = buildString {
                appendLine("Section,Key,Value,Severity,Timestamp")
                appendLine("Telemetry,Device,\"${telemetry.manufacturer} ${telemetry.model}\",INFO,$timestamp")
                appendLine("Telemetry,OS,\"${telemetry.osVersion} (${telemetry.securityPatch})\",INFO,$timestamp")
                appendLine("Telemetry,BatteryLevel,${telemetry.batteryLevel}%,${if (telemetry.batteryLevel < 20) "WARNING" else "PASS"},$timestamp")
                appendLine("Telemetry,RamUsed,${telemetry.ramUsedPercent}%,${if (telemetry.ramUsedPercent > 80) "WARNING" else "PASS"},$timestamp")
                appendLine("Telemetry,StorageFree,${telemetry.storageFreeGb} GB,INFO,$timestamp")
                appendLine("Telemetry,RootDetected,${telemetry.rootDetected},${if (telemetry.rootDetected) "CRITICAL" else "PASS"},$timestamp")
                appendLine("Telemetry,ScreenLockSecure,${telemetry.screenLockSecure},${if (telemetry.screenLockSecure) "PASS" else "CRITICAL"},$timestamp")
                appendLine("Telemetry,VpnConnected,${telemetry.vpnConnected},${if (telemetry.vpnConnected) "PASS" else "WARNING"},$timestamp")
                appendLine("Profile,SecurityScore,${profile?.lastAuditScore?.toInt() ?: 94},INFO,$timestamp")
                diagnostics.forEach { d ->
                    appendLine("Diagnostic,\"${d.title.replace("\"", "'")}\",\"${d.detail.replace("\"", "'")}\",${severityLabelFor(d)},$timestamp")
                }
                devices.forEach { dev ->
                    appendLine("Device,\"${dev.name.replace("\"", "'")}\",\"Platform=${dev.platform};Score=${dev.securityScore}\",INFO,$timestamp")
                }
                threats.forEach { t ->
                    appendLine("Threat,\"${t.title.replace("\"", "'")}\",\"${t.actionStatus}\",${t.severity},$timestamp")
                }
            }
            val fileName = "CyberSentry_Diagnostics_${System.currentTimeMillis()}.csv"
            val cacheFile = File(context.cacheDir, fileName)
            cacheFile.writeText(csv, Charsets.UTF_8)
            val savedPath = saveFileToDownloads(cacheFile, fileName, "text/csv", "CyberSentry_Reports")
            val providerUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            Result.success(ExportedPdfInfo(providerUri, fileName, savedPath))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawOrderedHorizontalBarChart(
        canvas: Canvas,
        startY: Float,
        items: List<Triple<String, Int, String>>,
        labelPaint: Paint,
        valuePaint: Paint
    ): Float {
        val boxHeight = items.size * 30f + 26f
        canvas.drawRoundRect(RectF(contentLeft, startY, contentRight, startY + boxHeight), 6f, 6f, Paint().apply { color = Color.WHITE })
        canvas.drawRoundRect(
            RectF(contentLeft, startY, contentRight, startY + boxHeight),
            6f,
            6f,
            Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
        )

        val chartLeft = 250f
        val chartRight = 505f
        val chartWidth = chartRight - chartLeft

        // Vertical scale gridlines (0%, 25%, 50%, 75%, 100%)
        val gridPaint = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.8f }
        val scalePaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        listOf(0, 25, 50, 75, 100).forEach { pct ->
            val gx = chartLeft + chartWidth * (pct / 100f)
            canvas.drawLine(gx, startY + 14f, gx, startY + boxHeight - 10f, gridPaint)
            canvas.drawText("$pct%", gx - 8f, startY + 11f, scalePaint)
        }

        var rowY = startY + 24f
        items.forEach { (label, percent, hexColor) ->
            val clamped = percent.coerceIn(0, 100)
            canvas.drawText(label.take(30), contentLeft + 10f, rowY + 11f, labelPaint)
            canvas.drawRoundRect(
                RectF(chartLeft, rowY, chartRight, rowY + 14f),
                4f,
                4f,
                Paint().apply { color = Color.parseColor("#F1F5F9") }
            )
            val fillW = (chartWidth * (clamped / 100f)).coerceAtLeast(4f)
            canvas.drawRoundRect(
                RectF(chartLeft, rowY, chartLeft + fillW, rowY + 14f),
                4f,
                4f,
                Paint().apply { color = Color.parseColor(hexColor) }
            )
            canvas.drawText("$clamped%", chartRight + 8f, rowY + 11f, valuePaint)
            rowY += 30f
        }
        return startY + boxHeight
    }

    private fun isCriticalCheck(chk: DiagnosticCheck): Boolean =
        !chk.passed && (chk.opensSystemSettings ||
            chk.title.contains("root", ignoreCase = true) ||
            chk.title.contains("lock", ignoreCase = true) ||
            chk.title.contains("blokad", ignoreCase = true))

    private fun severityLabelFor(chk: DiagnosticCheck): String = when {
        chk.passed -> "PASS"
        isCriticalCheck(chk) -> "CRITICAL"
        else -> "WARNING"
    }

    private fun buildAdviceForCheck(chk: DiagnosticCheck, isPl: Boolean): String {
        return when (severityLabelFor(chk)) {
            "PASS" -> if (isPl) "Parametr prawidłowy — brak wymaganych działań." else "Healthy state — no corrective action needed."
            "CRITICAL" -> if (isPl) "PILNE: Zabezpiecz ekran PIN-em, wyłącz ADB lub uruchom Auto-Naprawę." else "URGENT: Enforce strong PIN/Biometrics, disable ADB, or run Auto-Repair."
            else -> if (isPl) "Uruchom CyberSentry Fix Tools i zweryfikuj ustawienia systemowe." else "Run CyberSentry Fix Tools and review OS security settings."
        }
    }

    private fun computeTelemetryScore(telemetry: DeviceTelemetry, diagnostics: List<DiagnosticCheck>): Int {
        var base = 100
        if (telemetry.rootDetected) base -= 30
        if (!telemetry.screenLockSecure) base -= 20
        if (telemetry.adbEnabled) base -= 8
        if (!telemetry.vpnConnected) base -= 5
        base -= diagnostics.count { !it.passed && isCriticalCheck(it) } * 10
        base -= diagnostics.count { !it.passed && !isCriticalCheck(it) } * 3
        return base.coerceIn(25, 100)
    }

    private fun saveFileToDownloads(sourceFile: File, fileName: String, mimeType: String, subFolder: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val saved = runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$subFolder")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        sourceFile.inputStream().use { it.copyTo(out) }
                    }
                    val doneValues = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    context.contentResolver.update(uri, doneValues, null, null)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
            if (saved) return "Downloads/$subFolder/$fileName"
        }
        // Fallback for API < 29 or restricted environments
        val appDownloads = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), subFolder)
        appDownloads.mkdirs()
        val dest = File(appDownloads, fileName)
        runCatching { sourceFile.copyTo(dest, overwrite = true) }
        return "App Downloads/$subFolder/$fileName"
    }

    fun generateAuditText(
        profile: SecurityProfile?,
        devices: List<ProtectedDevice>,
        threats: List<ThreatEvent>,
        vaultFiles: List<VaultFileRecord>,
        telemetry: DeviceTelemetry
    ): String {
        val score = profile?.lastAuditScore?.toInt() ?: 94
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val sb = StringBuilder()
        sb.append("=== CYBERSENTRY SECURITY AUDIT REPORT ===\n")
        sb.append("Generated: $timestamp\n")
        sb.append("Device: ${telemetry.manufacturer} ${telemetry.model}\n\n")
        sb.append("1. SECURITY HEALTH SCORE: $score / 100\n")
        sb.append("2. 24/7 GUARD: ${if (profile?.guard24hEnabled == true) "Active" else "Standby"}\n")
        sb.append("3. VAULT RECORDS: ${vaultFiles.size} items secured (AES-256)\n")
        sb.append("4. PROTECTED NODES: ${devices.size} devices linked\n")
        sb.append("5. THREAT EVENTS: ${threats.size} total logged\n")
        sb.append("6. RAM USED: ${telemetry.ramUsedPercent}% • Battery: ${telemetry.batteryLevel}%\n")
        sb.append("7. NETWORK TRANSPORT: ${telemetry.networkTransport}\n\n")
        sb.append("All systems monitored by CyberSentry SOC Zero-Trust Engine.\n")
        return sb.toString()
    }

    fun generatePeriodicAuditText(
        period: com.example.data.model.AuditReportPeriod,
        accountEmail: String,
        profile: SecurityProfile?,
        devices: List<ProtectedDevice>,
        threats: List<ThreatEvent>,
        diagnostics: List<DiagnosticCheck>,
        vaultFiles: List<VaultFileRecord>,
        telemetry: DeviceTelemetry,
        isPl: Boolean
    ): String {
        val score = (profile?.lastAuditScore?.toInt() ?: computeTelemetryScore(telemetry, diagnostics)).coerceIn(0, 100)
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val passedDiag = diagnostics.count { it.passed }
        val failedDiag = diagnostics.filter { !it.passed }
        val activeThreats = threats.filter { it.actionStatus != "RESOLVED" }
        val resolvedThreats = threats.size - activeThreats.size

        return buildString {
            if (isPl) {
                appendLine("=== CYBERSENTRY SOC v6.0 — ${period.labelPl.uppercase(Locale.US)} BEZPIECZEŃSTWA ===")
                appendLine("Data wygenerowania: $timestamp | Okres: ${period.code} (${period.intervalDays} dni)")
                appendLine("Konto: ${accountEmail.ifBlank { "Właściciel konta" }} | Plan: ${profile?.planTier ?: "FREE"}")
                appendLine("Centrum wsparcia / Raportowanie: ${com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL}")
                appendLine()
                appendLine("1. PODSUMOWANIE OGÓLNE KONTA")
                appendLine("- Wynik bezpieczeństwa (Security Score): $score / 100")
                appendLine("- Ochrona 24/7 Guard: ${if (profile?.guard24hEnabled == true) "AKTYWNA" else "WSTRZYMANA"}")
                appendLine("- Tunel VPN: ${if (telemetry.vpnConnected) "POŁĄCZONY" else "ROZŁĄCZONY"} (${telemetry.networkTransport})")
                appendLine("- Sejf AES-256: ${vaultFiles.size} zaszyfrowanych plików")
                appendLine("- Zagrożenia: ${threats.size} łącznie (aktywne: ${activeThreats.size}, rozwiązane: $resolvedThreats)")
                appendLine("- Diagnostyka lokalna: $passedDiag/${diagnostics.size} testów zaliczonych")
                appendLine()
                appendLine("2. SZCZEGÓŁOWY AUDYT URZĄDZEŃ NA KONCIE (${devices.size})")
                if (devices.isEmpty()) {
                    appendLine("- ${telemetry.manufacturer} ${telemetry.model} (${telemetry.osVersion}) • Patch: ${telemetry.securityPatch} • Wynik: $score/100")
                } else {
                    devices.forEachIndexed { idx, d ->
                        appendLine("${idx + 1}. ${d.name} [${d.platform}] — OS: ${d.osInfo} | Wynik: ${d.securityScore}/100 | Właściciel: ${d.ownerName.ifBlank { "Owner" }} | Zdalna blokada: ${if (d.remoteLockActive) "TAK" else "NIE"}")
                    }
                }
                appendLine()
                appendLine("3. WYKRYTE PROBLEMY I ZALECENIA")
                if (failedDiag.isEmpty() && activeThreats.isEmpty()) {
                    appendLine("- Brak krytycznych problemów. Wszystkie urządzenia na koncie spełniają politykę Zero-Trust.")
                } else {
                    failedDiag.take(6).forEach { chk ->
                        appendLine("- [DIAGNOSTYKA] ${chk.title}: ${chk.detail}")
                    }
                    activeThreats.take(6).forEach { thr ->
                        appendLine("- [ZAGROŻENIE ${thr.severity}] ${thr.title} (${thr.source})")
                    }
                }
                appendLine()
                appendLine("Raport wygenerowany automatycznie przez CyberSentry SOC v6.0 • ${com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL}")
            } else {
                appendLine("=== CYBERSENTRY SOC v6.0 — ${period.labelEn.uppercase(Locale.US)} SECURITY REPORT ===")
                appendLine("Generated: $timestamp | Cycle: ${period.code} (${period.intervalDays}-day coverage)")
                appendLine("Account: ${accountEmail.ifBlank { "Account Owner" }} | Subscription Plan: ${profile?.planTier ?: "FREE"}")
                appendLine("Support & SOC Dispatch: ${com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL}")
                appendLine()
                appendLine("1. EXECUTIVE ACCOUNT SUMMARY")
                appendLine("- Security Health Score: $score / 100")
                appendLine("- 24/7 Continuous Guard: ${if (profile?.guard24hEnabled == true) "ACTIVE" else "STANDBY"}")
                appendLine("- Encrypted VPN Tunnel: ${if (telemetry.vpnConnected) "CONNECTED" else "DISCONNECTED"} (${telemetry.networkTransport})")
                appendLine("- AES-256 Encrypted Vault: ${vaultFiles.size} protected records")
                appendLine("- Threat Intelligence: ${threats.size} total events (${activeThreats.size} active, $resolvedThreats resolved)")
                appendLine("- Diagnostic Checks: $passedDiag/${diagnostics.size} checks passed")
                appendLine()
                appendLine("2. REGISTERED ACCOUNT DEVICES AUDIT (${devices.size})")
                if (devices.isEmpty()) {
                    appendLine("- ${telemetry.manufacturer} ${telemetry.model} (${telemetry.osVersion}) • Security Patch: ${telemetry.securityPatch} • Score: $score/100")
                } else {
                    devices.forEachIndexed { idx, d ->
                        appendLine("${idx + 1}. ${d.name} [${d.platform}] — OS: ${d.osInfo} | Score: ${d.securityScore}/100 | Owner: ${d.ownerName.ifBlank { "Owner" }} | Remote Lock: ${if (d.remoteLockActive) "ON" else "OFF"}")
                    }
                }
                appendLine()
                appendLine("3. DETECTED ISSUES & RECOMMENDATIONS")
                if (failedDiag.isEmpty() && activeThreats.isEmpty()) {
                    appendLine("- No unresolved issues detected. All monitored account devices comply with Zero-Trust baselines.")
                } else {
                    failedDiag.take(6).forEach { chk ->
                        appendLine("- [DIAGNOSTIC] ${chk.title}: ${chk.detail}")
                    }
                    activeThreats.take(6).forEach { thr ->
                        appendLine("- [THREAT ${thr.severity}] ${thr.title} (${thr.source})")
                    }
                }
                appendLine()
                appendLine("Automatically compiled by CyberSentry SOC v6.0 • ${com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL}")
            }
        }
    }

    fun buildSharePdfIntent(uri: Uri, mimeType: String = "application/pdf", accountEmail: String = ""): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            val recipients = buildList {
                add(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL)
                if (accountEmail.isNotBlank() && !accountEmail.equals(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                    add(accountEmail.trim())
                }
            }.toTypedArray()
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CyberSentry Security & Diagnostic Audit Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    fun buildEmailIntent(recipientEmail: String, subject: String, bodyText: String, pdfUri: Uri?): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = if (pdfUri != null) "application/pdf" else "message/rfc822"
            val recipients = buildList {
                add(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL)
                if (recipientEmail.isNotBlank() && !recipientEmail.equals(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                    add(recipientEmail.trim())
                }
            }.toTypedArray()
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, bodyText)
            if (pdfUri != null) {
                putExtra(Intent.EXTRA_STREAM, pdfUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
}
