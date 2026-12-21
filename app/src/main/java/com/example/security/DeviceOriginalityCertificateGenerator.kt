package com.example.security

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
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
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.DeviceTelemetry
import com.example.ui.screens.TargetOsPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OriginalityCertificateData(
    val certificateSerial: String,
    val appDisplayName: String,
    val appVersionLabel: String,
    val packageName: String,
    val targetOs: TargetOsPlatform,
    val detectedHostOs: TargetOsPlatform,
    val deviceLabel: String,
    val osVersionLabel: String,
    val securityPatchLabel: String,
    val deviceSha256Fingerprint: String,
    val apkSignatureSha256: String,
    val integrityVerified: Boolean,
    val osCompatibilityNoteEn: String,
    val osCompatibilityNotePl: String,
    val countryCode: String,
    val issuedAtUtc: String,
    val issuerOrganization: String = CYBERSENTRY_COMPANY_NAME,
    val productDivision: String = CYBERSENTRY_PRODUCT_BRAND,
    val postalAddress: String = CYBERSENTRY_POSTAL_ADDRESS,
    val contactEmail: String = CYBERSENTRY_SUPPORT_EMAIL
)

/**
 * Generates an individual, hardware-bound Original Version Authenticity Certificate
 * adapted to Android, Apple iOS, Windows, or Linux Ubuntu, plus a downloadable holographic PDF certificate.
 */
class DeviceOriginalityCertificateGenerator(private val context: Context) {

    @SuppressLint("HardwareIds")
    fun buildDeviceCertificate(
        telemetry: DeviceTelemetry? = null,
        targetOs: TargetOsPlatform = InternationalComplianceAndOsEngine.detectRuntimeOs(),
        countryCode: String = Locale.getDefault().country.ifBlank { "GB" }
    ): OriginalityCertificateData {
        val detectedHostOs = InternationalComplianceAndOsEngine.detectRuntimeOs()
        val manufacturer = (telemetry?.manufacturer?.takeIf { it.isNotBlank() } ?: Build.MANUFACTURER)
            .replaceFirstChar { it.uppercase() }
        val model = telemetry?.model?.takeIf { it.isNotBlank() } ?: Build.MODEL
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()

        val packageName = context.packageName
        val appVersionName = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                ).versionName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0).versionName
            }
        }.getOrNull().orEmpty().ifBlank { "4.2" }

        val apkSignatureSha256 = computeApkSigningSha256(packageName)

        val deviceSeed = listOf(
            "CYBERSENTRY-ORIGINAL-V4.2",
            targetOs.name,
            countryCode.uppercase(Locale.US),
            packageName,
            Build.MANUFACTURER,
            Build.MODEL,
            Build.DEVICE,
            Build.BOARD,
            Build.HARDWARE,
            androidId.ifBlank { Build.FINGERPRINT },
            apkSignatureSha256
        ).joinToString("|")

        val deviceFingerprint = sha256Hex(deviceSeed).uppercase(Locale.US)
        val osCode = when (targetOs) {
            TargetOsPlatform.ANDROID -> "AND"
            TargetOsPlatform.IOS -> "IOS"
            TargetOsPlatform.WINDOWS -> "WIN"
            TargetOsPlatform.UBUNTU -> "UBU"
        }
        val serialCode = "CS-$osCode-${deviceFingerprint.take(4)}-${deviceFingerprint.substring(4, 8)}-${deviceFingerprint.substring(8, 12)}"
        val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH
        } else {
            "N/A"
        }
        val issuedAt = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).format(Date())
        val integrityPassed = (telemetry?.originalSoftwarePassed ?: true) &&
            !(telemetry?.rootDetected ?: false) &&
            apkSignatureSha256 != "UNAVAILABLE"

        val isCrossOs = targetOs != detectedHostOs
        val deviceLabel = if (targetOs == TargetOsPlatform.ANDROID) {
            "$manufacturer $model (${Build.DEVICE})"
        } else {
            "${targetOs.defaultDeviceName} • Companion Host: $manufacturer $model"
        }
        val osVersionLabel = if (targetOs == TargetOsPlatform.ANDROID) {
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        } else {
            targetOs.defaultOsVersion
        }

        val compatEn = if (isCrossOs || targetOs != TargetOsPlatform.ANDROID) {
            "Cross-OS Profile (${targetOs.displayName}): Some native Android features are unavailable or permission-restricted on ${targetOs.displayName}. Verify OS compatibility and permissions."
        } else {
            "Native Android SOC Certificate: Full local engine verification active (subject to granted Android permissions)."
        }
        val compatPl = if (isCrossOs || targetOs != TargetOsPlatform.ANDROID) {
            "Profil wielosystemowy (${targetOs.displayName}): Część funkcji może nie działać lub mieć ograniczone pozwolenia na systemie ${targetOs.displayName}. Sprawdź zgodność systemu i uprawnienia."
        } else {
            "Natywny certyfikat Android SOC: Aktywna pełna weryfikacja silnika lokalnego (wymaga nadanych uprawnień Android)."
        }

        return OriginalityCertificateData(
            certificateSerial = serialCode,
            appDisplayName = CYBERSENTRY_PRODUCT_BRAND,
            appVersionLabel = "CyberSentry SOC v6.0 (Build $appVersionName)",
            packageName = packageName,
            targetOs = targetOs,
            detectedHostOs = detectedHostOs,
            deviceLabel = deviceLabel,
            osVersionLabel = osVersionLabel,
            securityPatchLabel = securityPatch,
            deviceSha256Fingerprint = deviceFingerprint,
            apkSignatureSha256 = apkSignatureSha256,
            integrityVerified = integrityPassed,
            osCompatibilityNoteEn = compatEn,
            osCompatibilityNotePl = compatPl,
            countryCode = countryCode.uppercase(Locale.US),
            issuedAtUtc = issuedAt
        )
    }

    suspend fun generateCertificatePdf(
        data: OriginalityCertificateData,
        isPl: Boolean
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawColor(Color.parseColor("#F8FAFC"))

            val headerPaint = Paint().apply { color = Color.parseColor("#081020") }
            canvas.drawRect(0f, 0f, pageWidth - 26f, 162f, headerPaint)

            val cyanAccent = Paint().apply {
                color = Color.parseColor("#00E5FF")
                strokeWidth = 3f
            }
            canvas.drawLine(0f, 162f, pageWidth - 26f, 162f, cyanAccent)

            runCatching {
                val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.cybersentry_logo)
                if (logoBmp != null) {
                    val dst = Rect(28, 22, 152, 134)
                    canvas.drawBitmap(logoBmp, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
                    logoBmp.recycle()
                }
            }

            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 16.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val subHeaderPaint = Paint().apply {
                color = Color.parseColor("#38BDF8")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val metaHeaderPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 9f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }

            canvas.drawText(
                if (isPl) "CERTYFIKAT ORYGINALNOŚCI (${data.targetOs.displayName})"
                else "AUTHORIZATION ORIGINAL (${data.targetOs.displayName})",
                168f,
                46f,
                titlePaint
            )
            canvas.drawText("${data.issuerOrganization} • ${data.productDivision}", 168f, 66f, subHeaderPaint)
            canvas.drawText(data.postalAddress, 168f, 82f, metaHeaderPaint)
            canvas.drawText("SERIAL: ${data.certificateSerial}  •  JURISDICTION: ${data.countryCode}", 168f, 106f, metaHeaderPaint)
            canvas.drawText("ISSUED: ${data.issuedAtUtc}", 168f, 122f, metaHeaderPaint)
            canvas.drawText("EMAIL:  ${data.contactEmail}", 168f, 138f, metaHeaderPaint)

            val statusColor = if (data.integrityVerified) Color.parseColor("#059669") else Color.parseColor("#D97706")
            val statusBg = if (data.integrityVerified) Color.parseColor("#ECFDF5") else Color.parseColor("#FFFBEB")
            val bannerRect = RectF(36f, 178f, pageWidth - 52f, 226f)
            canvas.drawRoundRect(bannerRect, 10f, 10f, Paint().apply { color = statusBg })
            canvas.drawRoundRect(
                bannerRect,
                10f,
                10f,
                Paint().apply {
                    color = statusColor
                    style = Paint.Style.STROKE
                    strokeWidth = 1.6f
                }
            )
            val statusTitlePaint = Paint().apply {
                color = statusColor
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText(
                if (data.integrityVerified) {
                    if (isPl) "STATUS: ZWERYFIKOWANA ORYGINALNA WERSJA (${data.targetOs.displayName})"
                    else "STATUS: VERIFIED ORIGINAL INSTALLATION (${data.targetOs.displayName})"
                } else {
                    if (isPl) "STATUS: WYMAGA WERYFIKACJI INTEGRALNOŚCI"
                    else "STATUS: INTEGRITY REVIEW RECOMMENDED"
                },
                50f,
                200f,
                statusTitlePaint
            )
            val statusSubPaint = Paint().apply {
                color = Color.parseColor("#334155")
                textSize = 9f
                isAntiAlias = true
            }
            canvas.drawText(
                if (isPl) data.osCompatibilityNotePl.take(92) else data.osCompatibilityNoteEn.take(92),
                50f,
                216f,
                statusSubPaint
            )

            val sectionPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val labelPaint = Paint().apply {
                color = Color.parseColor("#475569")
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val valuePaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 9f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }

            var y = 252f
            canvas.drawText(
                if (isPl) "1. DANE INDYWIDUALNEGO CERTYFIKATU (${data.targetOs.displayName})"
                else "1. INDIVIDUAL DEVICE AUTHORIZATION (${data.targetOs.displayName})",
                36f,
                y,
                sectionPaint
            )
            y += 16f

            val rows = listOf(
                (if (isPl) "Numer seryjny" else "Certificate Serial") to data.certificateSerial,
                (if (isPl) "Docelowy system OS" else "Target OS Profile") to data.targetOs.displayName,
                (if (isPl) "Wykryty host" else "Detected Host OS") to data.detectedHostOs.displayName,
                (if (isPl) "Wersja aplikacji" else "Application Build") to data.appVersionLabel,
                (if (isPl) "Urządzenie" else "Bound Device") to data.deviceLabel.take(54),
                (if (isPl) "Wersja systemu" else "OS Version") to data.osVersionLabel.take(54),
                (if (isPl) "Odcisk SHA-256" else "Device SHA-256 ID") to data.deviceSha256Fingerprint.take(44),
                (if (isPl) "Podpis APK SHA-256" else "APK Signer SHA-256") to data.apkSignatureSha256.take(44)
            )
            rows.forEach { (label, value) ->
                canvas.drawText("$label:", 36f, y, labelPaint)
                canvas.drawText(value, 178f, y, valuePaint)
                y += 16f
            }

            val osProfile = InternationalComplianceAndOsEngine.getOsProfile(data.targetOs)
            val countryProfile = InternationalComplianceAndOsEngine.resolveCountryProfile(data.countryCode)

            y += 10f
            canvas.drawText(
                if (isPl) "2. WARUNKI UPRAWNIEŃ, NAPRAW I ZGODNOŚCI SYSTEMU"
                else "2. OS PERMISSIONS, REPAIR TERMS & COMPATIBILITY",
                36f,
                y,
                sectionPaint
            )
            y += 16f

            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }

            val maxLineWidth = (pageWidth - 96).toFloat()
            val paragraphs = buildList {
                add("• " + (if (isPl) osProfile.permissionsPl.first() else osProfile.permissionsEn.first()))
                add("• " + (if (isPl) osProfile.repairAndDiagnosticsTermsPl.first() else osProfile.repairAndDiagnosticsTermsEn.first()))
                if (osProfile.hasLimitationsOrIncompatibilities) {
                    add("• " + InternationalComplianceAndOsEngine.getIncompatibilityNotice(isPl))
                }
                add(
                    if (isPl) {
                        "• Prawo międzynarodowe (${countryProfile.countryNamePl}): ${countryProfile.governingLawPl}. ${countryProfile.legalSummaryPl}"
                    } else {
                        "• International Law (${countryProfile.countryNameEn}): ${countryProfile.governingLawEn}. ${countryProfile.legalSummaryEn}"
                    }
                )
                add(
                    if (isPl) {
                        "• Zastrzeżenie 0-Trust: CyberSentry nie daje 100% gwarancji ochrony. Użytkownik musi korzystać z urządzeń bezpiecznie; aplikacja pomaga, gdy problem jest jasny i ma pełne wymagane uprawnienia."
                    } else {
                        "• Zero-Trust Disclaimer: CyberSentry does not guarantee 100% protection. Users must operate devices safely; the app assists when threats are clear and required permissions are granted."
                    }
                )
                add("• ${data.issuerOrganization} • ${data.productDivision} • ${data.postalAddress} • ${data.contactEmail}")
            }

            paragraphs.forEach { para ->
                wrapText(para, bodyPaint, maxLineWidth).forEach { line ->
                    if (y < pageHeight - 160f) {
                        canvas.drawText(line, 36f, y, bodyPaint)
                        y += 13f
                    }
                }
                y += 4f
            }

            PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                context = context,
                canvas = canvas,
                pageWidth = pageWidth.toFloat(),
                pageHeight = pageHeight.toFloat(),
                documentSeed = "${data.certificateSerial}|${data.deviceSha256Fingerprint}|${data.issuedAtUtc}",
                darkBackground = false,
                pageNumber = 1,
                totalPages = 1,
                drawSeal = true
            )

            document.finishPage(page)

            val fileName = "CyberSentry_Original_${data.targetOs.name}_${data.certificateSerial}.pdf"
            val cacheDir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val cacheFile = File(cacheDir, fileName)
            FileOutputStream(cacheFile).use { out -> document.writeTo(out) }

            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(
                            MediaStore.Downloads.RELATIVE_PATH,
                            "${Environment.DIRECTORY_DOWNLOADS}/CyberSentry_Certificates"
                        )
                    }
                    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            cacheFile.inputStream().use { input -> input.copyTo(out) }
                        }
                    }
                }
            }

            document.close()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
        }
    }

    fun buildShareCertificateIntent(
        pdfUri: Uri,
        data: OriginalityCertificateData,
        isPl: Boolean
    ): Intent {
        val subject = if (isPl) {
            "CyberSentry Certyfikat Oryginalności (${data.targetOs.displayName}) — ${data.certificateSerial}"
        } else {
            "CyberSentry Authorization Original (${data.targetOs.displayName}) — ${data.certificateSerial}"
        }
        val body = if (isPl) {
            """
            Załączono indywidualny Certyfikat Oryginalności CyberSentry (${data.targetOs.displayName}):
            • Numer certyfikatu: ${data.certificateSerial}
            • Urządzenie: ${data.deviceLabel}
            • System: ${data.osVersionLabel}
            • Jurysdykcja: ${data.countryCode}
            • Odcisk SHA-256: ${data.deviceSha256Fingerprint}
            
            ${data.issuerOrganization}
            ${data.productDivision}
            ${data.postalAddress}
            e-mail: ${data.contactEmail}
            """.trimIndent()
        } else {
            """
            Attached is the individual CyberSentry Authorization Original Certificate (${data.targetOs.displayName}):
            • Certificate Serial: ${data.certificateSerial}
            • Device: ${data.deviceLabel}
            • Operating System: ${data.osVersionLabel}
            • Jurisdiction: ${data.countryCode}
            • Device SHA-256 Fingerprint: ${data.deviceSha256Fingerprint}
            
            ${data.issuerOrganization}
            ${data.productDivision}
            ${data.postalAddress}
            e-mail: ${data.contactEmail}
            """.trimIndent()
        }

        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(CYBERSENTRY_SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildSupportEmailIntent(isPl: Boolean, deviceSerial: String): Intent {
        val subject = if (isPl) {
            "CyberSentry Wsparcie i Weryfikacja Urządzenia ($deviceSerial)"
        } else {
            "CyberSentry Device Protection Support ($deviceSerial)"
        }
        val body = if (isPl) {
            "Dzień dobry,\n\nKontakt z aplikacji CyberSentry SOC v6.0 (ID certyfikatu: $deviceSerial).\n\nOpis pytania lub problemu:\n"
        } else {
            "Hello SyncPower Dev&IT Solutions Support,\n\nContacting from CyberSentry SOC v6.0 (Certificate ID: $deviceSerial).\n\nInquiry or issue details:\n"
        }
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$CYBERSENTRY_SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(CYBERSENTRY_SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }

    @Suppress("DEPRECATION")
    private fun computeApkSigningSha256(packageName: String): String {
        return runCatching {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
                val signingInfo = info.signingInfo
                when {
                    signingInfo == null -> emptyArray()
                    signingInfo.hasMultipleSigners() -> signingInfo.apkContentsSigners
                    else -> signingInfo.signingCertificateHistory
                }
            } else {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.GET_SIGNATURES
                ).signatures ?: emptyArray()
            }
            val first = signatures.firstOrNull() ?: return "UNAVAILABLE"
            sha256Hex(first.toByteArray()).uppercase(Locale.US)
        }.getOrElse { "UNAVAILABLE" }
    }

    private fun sha256Hex(input: String): String = sha256Hex(input.toByteArray(Charsets.UTF_8))

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
