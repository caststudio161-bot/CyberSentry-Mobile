package com.example.security

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.BillingInvoice
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InvoiceGenerator(private val context: Context) {

    suspend fun generatePdfInvoice(
        invoice: BillingInvoice,
        payoutMerchantPayPal: String = CYBERSENTRY_SUPPORT_EMAIL
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val bgPaint = Paint().apply { color = Color.parseColor("#FFFFFF") }
            canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

            val headerBg = Paint().apply { color = Color.parseColor("#0D1526") }
            canvas.drawRect(0f, 0f, 569f, 146f, headerBg)

            val accentPaint = Paint().apply { color = Color.parseColor("#00E5FF") }
            canvas.drawRect(0f, 142f, 569f, 146f, accentPaint)

            val brandPaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subBrandPaint = Paint().apply {
                color = Color.parseColor("#00E5FF")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val metaBrandPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 9.5f
            }
            val rightTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 19f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val rightSubPaint = Paint().apply {
                color = Color.parseColor("#B0C4DE")
                textSize = 10.5f
                textAlign = Paint.Align.RIGHT
            }

            canvas.drawText(CYBERSENTRY_COMPANY_NAME, 36f, 44f, brandPaint)
            canvas.drawText(CYBERSENTRY_PRODUCT_BRAND, 36f, 64f, subBrandPaint)
            canvas.drawText(CYBERSENTRY_POSTAL_ADDRESS, 36f, 82f, metaBrandPaint)
            canvas.drawText("Email: $CYBERSENTRY_SUPPORT_EMAIL", 36f, 98f, metaBrandPaint)
            canvas.drawText("3-D Secure Protected Merchant Settlement • PayPal Payout Route", 36f, 116f, metaBrandPaint)

            val dateStr = invoice.createdAt?.toDate()?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it)
            } ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            canvas.drawText("TAX INVOICE", 552f, 46f, rightTitlePaint)
            canvas.drawText("No: ${invoice.invoiceNumber}", 552f, 68f, rightSubPaint)
            canvas.drawText("Issued: $dateStr", 552f, 86f, rightSubPaint)
            canvas.drawText("Status: ${invoice.status}", 552f, 104f, rightSubPaint)

            val labelPaint = Paint().apply {
                color = Color.parseColor("#546E7A")
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val textPaint = Paint().apply {
                color = Color.parseColor("#111827")
                textSize = 11.5f
            }
            val boldTextPaint = Paint().apply {
                color = Color.parseColor("#111827")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            // Bill To & Payment Meta
            canvas.drawText("BILL TO", 36f, 178f, labelPaint)
            canvas.drawText(invoice.customerName.ifBlank { "CyberSentry Customer" }, 36f, 198f, boldTextPaint)
            canvas.drawText(invoice.customerEmail.ifBlank { "account@cybersentry.app" }, 36f, 216f, textPaint)
            canvas.drawText(invoice.customerAddress.ifBlank { "Verified Billing Address" }, 36f, 234f, textPaint)
            if (invoice.taxId.isNotBlank()) {
                canvas.drawText("Tax ID / VAT / NIP: ${invoice.taxId}", 36f, 252f, textPaint)
            }

            canvas.drawText("PAYMENT & 3DS SETTLEMENT", 320f, 178f, labelPaint)
            canvas.drawText("Method: ${invoice.paymentEnum().displayName}", 320f, 198f, boldTextPaint)
            canvas.drawText("Reference: ${invoice.transactionRef}", 320f, 216f, textPaint)
            canvas.drawText("Payee Route: PayPal ($payoutMerchantPayPal)", 320f, 234f, Paint().apply {
                color = Color.parseColor("#334155")
                textSize = 10f
            })
            canvas.drawText("3-D Secure: VERIFIED • ${invoice.status}", 320f, 252f, Paint().apply {
                color = Color.parseColor("#00894B")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            })

            // Line items table header
            val tableHeaderBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
            canvas.drawRect(36f, 290f, 552f, 320f, tableHeaderBg)
            canvas.drawText("DESCRIPTION", 48f, 309f, labelPaint)
            canvas.drawText("CYCLE", 340f, 309f, labelPaint)
            canvas.drawText("AMOUNT", 540f, 309f, Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT })

            val planTitle = "CyberSentry ${invoice.planTier} Security & Network Suite"
            canvas.drawText(planTitle, 48f, 346f, boldTextPaint)
            canvas.drawText(invoice.billingCycle, 340f, 346f, textPaint)
            canvas.drawText(
                String.format(Locale.US, "$%.2f", invoice.amountUsd),
                540f,
                346f,
                Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
            )

            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }
            canvas.drawLine(36f, 372f, 552f, 372f, linePaint)

            // Totals
            canvas.drawText("Net Subtotal", 370f, 406f, textPaint)
            canvas.drawText(
                String.format(Locale.US, "$%.2f", invoice.amountUsd),
                540f,
                406f,
                Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
            )

            canvas.drawText("VAT / Tax (23%)", 370f, 428f, textPaint)
            canvas.drawText(
                String.format(Locale.US, "$%.2f", invoice.taxUsd),
                540f,
                428f,
                Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
            )

            canvas.drawRect(355f, 444f, 552f, 480f, headerBg)
            canvas.drawText("TOTAL PAID", 370f, 467f, Paint().apply {
                color = Color.WHITE
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            })
            canvas.drawText(
                String.format(Locale.US, "$%.2f USD", invoice.totalUsd),
                540f,
                467f,
                Paint().apply {
                    color = Color.parseColor("#00E5FF")
                    textSize = 14f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
            )

            // Official merchant footer notice
            canvas.drawLine(36f, 650f, 552f, 650f, linePaint)
            canvas.drawText(
                "$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_PRODUCT_BRAND",
                36f,
                670f,
                Paint().apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 9.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
            canvas.drawText(
                "$CYBERSENTRY_POSTAL_ADDRESS • Support: $CYBERSENTRY_SUPPORT_EMAIL",
                36f,
                686f,
                Paint().apply {
                    color = Color.parseColor("#64748B")
                    textSize = 9f
                }
            )

            PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                context = context,
                canvas = canvas,
                documentSeed = "${invoice.invoiceNumber}|${invoice.transactionRef}|${invoice.totalUsd}",
                darkBackground = false
            )

            doc.finishPage(page)

            val fileName = "${invoice.invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { out ->
                doc.writeTo(out)
            }
            copyToDownloads(cacheFile, fileName, "CyberSentry_Invoices")
            doc.close()

            Result.success(
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Automatically generates the official Signed Subscription Service Contract PDF upon successful payment.
     */
    suspend fun generateSubscriptionContractPdf(
        invoice: BillingInvoice,
        membershipKey: String,
        countryCode: String,
        isPl: Boolean
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawColor(Color.parseColor("#FFFFFF"))

            val headerBg = Paint().apply { color = Color.parseColor("#081020") }
            canvas.drawRect(0f, 0f, 569f, 136f, headerBg)
            canvas.drawRect(0f, 132f, 569f, 136f, Paint().apply { color = Color.parseColor("#00E676") })

            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#00E5FF")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val metaPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 9.5f
            }

            canvas.drawText(
                if (isPl) "UMOWA SUBSKRYPCJI USŁUG CYBERSENTRY" else "CYBERSENTRY SUBSCRIPTION SERVICE CONTRACT",
                36f,
                40f,
                titlePaint
            )
            canvas.drawText("$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_PRODUCT_BRAND", 36f, 62f, subPaint)
            canvas.drawText(CYBERSENTRY_POSTAL_ADDRESS, 36f, 80f, metaPaint)
            canvas.drawText("Contract Ref: CTR-${invoice.invoiceNumber}  •  Membership Key: $membershipKey", 36f, 98f, metaPaint)
            canvas.drawText("Support & Legal: $CYBERSENTRY_SUPPORT_EMAIL", 36f, 114f, metaPaint)

            val sectionPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 9.5f
            }

            val countryProfile = InternationalComplianceAndOsEngine.resolveCountryProfile(countryCode)
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).format(Date())

            var y = 166f
            val sections = if (isPl) {
                listOf(
                    "1. STRONY UMOWY" to listOf(
                        "Usługodawca: $CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_PRODUCT_BRAND, $CYBERSENTRY_POSTAL_ADDRESS, e-mail: $CYBERSENTRY_SUPPORT_EMAIL.",
                        "Klient (Key Holder): ${invoice.customerName.ifBlank { invoice.customerEmail }} (${invoice.customerEmail}), Adres: ${invoice.customerAddress.ifBlank { countryProfile.countryNamePl }}, NIP/Tax ID: ${invoice.taxId.ifBlank { "N/A" }}."
                    ),
                    "2. ZAKRES PAKIETU I POTWIERDZENIE PŁATNOŚCI 3-D SECURE" to listOf(
                        "Aktywowany pakiet: CyberSentry ${invoice.planTier} (${invoice.billingCycle}) • Klucz członkowski: $membershipKey.",
                        "Opłacona kwota: ${String.format(Locale.US, "$%.2f USD", invoice.totalUsd)} (Faktura ${invoice.invoiceNumber}, Metoda: ${invoice.paymentEnum().displayName}, Ref: ${invoice.transactionRef}, Data: $dateStr)."
                    ),
                    "3. ZASADA ZERO-TRUST, ZGODNOŚĆ SYSTEMÓW I PRAWO MIĘDZYNARODOWE" to listOf(
                        "CyberSentry nie daje 100% gwarancji ochrony. Klient zobowiązuje się do bezpiecznego korzystania z urządzeń i nadania wymaganych uprawnień systemowych. Część funkcji może nie działać na innych systemach operacyjnych (iOS, Windows, Linux Ubuntu).",
                        "Jurysdykcja klienta (${countryProfile.countryNamePl}): ${countryProfile.governingLawPl}. Funkcje niezgodne z prawem lokalnym są automatycznie ograniczane.",
                        "Niniejsza umowa została zawarta elektronicznie po pozytywnej autoryzacji płatności 3-D Secure."
                    )
                )
            } else {
                listOf(
                    "1. CONTRACTING PARTIES" to listOf(
                        "Provider: $CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_PRODUCT_BRAND, $CYBERSENTRY_POSTAL_ADDRESS, Email: $CYBERSENTRY_SUPPORT_EMAIL.",
                        "Subscriber (Key Holder): ${invoice.customerName.ifBlank { invoice.customerEmail }} (${invoice.customerEmail}), Address: ${invoice.customerAddress.ifBlank { countryProfile.countryNameEn }}, Tax ID: ${invoice.taxId.ifBlank { "N/A" }}."
                    ),
                    "2. SUBSCRIPTION SCOPE & 3-D SECURE PAYMENT VERIFICATION" to listOf(
                        "Activated Tier: CyberSentry ${invoice.planTier} (${invoice.billingCycle}) • Membership Key: $membershipKey.",
                        "Verified Settlement: ${String.format(Locale.US, "$%.2f USD", invoice.totalUsd)} (Invoice ${invoice.invoiceNumber}, Gateway: ${invoice.paymentEnum().displayName}, Ref: ${invoice.transactionRef}, Timestamp: $dateStr)."
                    ),
                    "3. ZERO-TRUST, MULTI-OS COMPATIBILITY & INTERNATIONAL LAW" to listOf(
                        "CyberSentry does not guarantee 100% protection. Subscriber agrees to operate devices safely and maintain necessary OS permissions. Certain features may be limited or incompatible on non-Android operating systems (iOS, Windows, Linux Ubuntu).",
                        "Applicable Jurisdiction (${countryProfile.countryNameEn}): ${countryProfile.governingLawEn}. Features restricted by local law in the subscriber's country are automatically limited.",
                        "This Service Contract is electronically executed upon verified 3-D Secure payment confirmation."
                    )
                )
            }

            val maxWidth = 510f
            sections.forEach { (heading, bullets) ->
                canvas.drawText(heading, 36f, y, sectionPaint)
                y += 16f
                bullets.forEach { para ->
                    wrapText(para, bodyPaint, maxWidth).forEach { line ->
                        if (y < pageHeight - 170f) {
                            canvas.drawText(line, 36f, y, bodyPaint)
                            y += 14f
                        }
                    }
                    y += 6f
                }
                y += 8f
            }

            PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                context = context,
                canvas = canvas,
                documentSeed = "CTR-${invoice.invoiceNumber}|$membershipKey|${invoice.transactionRef}",
                darkBackground = false
            )

            doc.finishPage(page)

            val fileName = "Contract_${invoice.invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { out -> doc.writeTo(out) }
            copyToDownloads(cacheFile, fileName, "CyberSentry_Contracts")
            doc.close()

            Result.success(
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun copyToDownloads(cacheFile: File, fileName: String, folderName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$folderName")
                }
                context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { dlUri ->
                    context.contentResolver.openOutputStream(dlUri)?.use { out ->
                        cacheFile.inputStream().use { it.copyTo(out) }
                    }
                }
            }
        }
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

    fun buildSharePdfIntent(uri: Uri, invoiceNumber: String, customerEmail: String = ""): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            val recipients = buildList {
                add(CYBERSENTRY_SUPPORT_EMAIL)
                if (customerEmail.isNotBlank() && !customerEmail.equals(CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                    add(customerEmail.trim())
                }
            }.toTypedArray()
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CyberSentry Subscription Invoice $invoiceNumber")
            putExtra(
                Intent.EXTRA_TEXT,
                "Attached is CyberSentry SOC v6.0 Subscription Invoice $invoiceNumber.\n" +
                    "$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_PRODUCT_BRAND\n" +
                    "$CYBERSENTRY_POSTAL_ADDRESS\n" +
                    "Account Email: ${customerEmail.ifBlank { "Account Holder" }}\n" +
                    "Billing & Support: $CYBERSENTRY_SUPPORT_EMAIL"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    fun buildShareInvoiceAndContractIntent(
        uris: ArrayList<Uri>,
        invoiceNumber: String,
        customerEmail: String = ""
    ): Intent {
        if (uris.size <= 1) {
            return buildSharePdfIntent(uris.first(), invoiceNumber, customerEmail)
        }
        val recipients = buildList {
            add(CYBERSENTRY_SUPPORT_EMAIL)
            if (customerEmail.isNotBlank() && !customerEmail.equals(CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                add(customerEmail.trim())
            }
        }.toTypedArray()
        return Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            putExtra(Intent.EXTRA_SUBJECT, "CyberSentry Invoice & Signed Contract — $invoiceNumber")
            putExtra(
                Intent.EXTRA_TEXT,
                "Attached are your automatically generated CyberSentry Tax Invoice and Subscription Service Contract ($invoiceNumber).\n\n" +
                    "$CYBERSENTRY_COMPANY_NAME\n" +
                    "$CYBERSENTRY_PRODUCT_BRAND\n" +
                    "$CYBERSENTRY_POSTAL_ADDRESS\n" +
                    "Email: $CYBERSENTRY_SUPPORT_EMAIL"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
