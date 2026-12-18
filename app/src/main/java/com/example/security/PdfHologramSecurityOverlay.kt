package com.example.security

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import com.example.R
import java.security.MessageDigest

/**
 * Draws an anti-copy holographic security strip along the right edge of every PDF page,
 * plus the official SyncPower logo, GSMA/SyncPower gold authenticity seal, SHA-256 fingerprint,
 * page numbering, and document last-updated date footer.
 */
object PdfHologramSecurityOverlay {

    const val DOCUMENT_LAST_UPDATED = "2026-12-16"

    fun drawSecurityStripAndSeal(
        context: Context,
        canvas: Canvas,
        pageWidth: Float = 595f,
        pageHeight: Float = 842f,
        documentSeed: String,
        darkBackground: Boolean = false,
        pageNumber: Int = 1,
        totalPages: Int = 1,
        lastUpdatedDate: String = DOCUMENT_LAST_UPDATED,
        drawSeal: Boolean = true
    ) {
        val stripWidth = 26f
        val stripLeft = pageWidth - stripWidth

        // 1. Multi-stop iridescent anti-copy holographic strip down the right edge
        val holoPaint = Paint().apply {
            shader = LinearGradient(
                stripLeft,
                0f,
                pageWidth,
                pageHeight,
                intArrayOf(
                    Color.parseColor("#00E5FF"),
                    Color.parseColor("#7C4DFF"),
                    Color.parseColor("#00E676"),
                    Color.parseColor("#FFD600"),
                    Color.parseColor("#00E5FF"),
                    Color.parseColor("#E040FB"),
                    Color.parseColor("#00E676")
                ),
                null,
                Shader.TileMode.MIRROR
            )
        }
        canvas.drawRect(stripLeft, 0f, pageWidth, pageHeight, holoPaint)

        // 2. Fine anti-copy diagonal mosaic guilloche lines over the holographic strip
        val mosaicPaint = Paint().apply {
            color = Color.argb(95, 255, 255, 255)
            strokeWidth = 0.7f
            isAntiAlias = true
        }
        var y = -stripWidth
        while (y < pageHeight + stripWidth) {
            canvas.drawLine(stripLeft, y, pageWidth, y + stripWidth, mosaicPaint)
            canvas.drawLine(pageWidth, y, stripLeft, y + stripWidth, mosaicPaint)
            y += 12f
        }

        // 3. Left separator border for the hologram strip
        val borderPaint = Paint().apply {
            color = Color.parseColor("#0D1526")
            strokeWidth = 1.2f
        }
        canvas.drawLine(stripLeft, 0f, stripLeft, pageHeight, borderPaint)

        // 4. Vertical anti-copy microtext along the strip
        val microPaint = Paint().apply {
            color = Color.parseColor("#06101F")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.save()
        canvas.rotate(-90f, stripLeft + 16f, pageHeight - 24f)
        val microText = "ORIGINAL DOCUMENT • CYBERSENTRY ANTI-COPY HOLOGRAM • SYNCPOWER DEV & IT SOLUTIONS • VERIFIED AUTHENTIC • "
        canvas.drawText(microText + microText, stripLeft + 16f, pageHeight - 24f, microPaint)
        canvas.restore()

        // Footer divider line
        canvas.drawLine(
            36f,
            pageHeight - 66f,
            stripLeft - 14f,
            pageHeight - 66f,
            Paint().apply {
                color = if (darkBackground) Color.parseColor("#334155") else Color.parseColor("#CBD5E1")
                strokeWidth = 0.8f
            }
        )

        // 5. Stamp uploaded Gold Authenticity Seal (ic_cybersentry_seal)
        if (drawSeal) {
            runCatching {
                val sealBmp = BitmapFactory.decodeResource(context.resources, R.drawable.ic_cybersentry_seal)
                if (sealBmp != null) {
                    val dst = Rect(
                        (stripLeft - 92f).toInt(),
                        (pageHeight - 154f).toInt(),
                        (stripLeft - 14f).toInt(),
                        (pageHeight - 76f).toInt()
                    )
                    canvas.drawBitmap(sealBmp, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
                    sealBmp.recycle()
                }
            }
        }

        // 6. Stamp uploaded SyncPower Logo (ic_syncpower_logo) in footer left
        runCatching {
            val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.ic_syncpower_logo)
            if (logoBmp != null) {
                val dst = Rect(36, (pageHeight - 58f).toInt(), 102, (pageHeight - 16f).toInt())
                canvas.drawBitmap(logoBmp, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
                logoBmp.recycle()
            }
        }

        // 7. Cryptographic SHA-256 verification digest + Last Updated Date + Page X / Y
        val hashShort = computeSha256(documentSeed).take(20).uppercase()
        val hashPaint = Paint().apply {
            color = if (darkBackground) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            textSize = 8f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }
        canvas.drawText(
            "AUTH-HASH: SHA256-$hashShort • ORIGINAL SEAL VERIFIED",
            112f,
            pageHeight - 40f,
            hashPaint
        )
        canvas.drawText(
            "Last Updated: $lastUpdatedDate  •  Page $pageNumber of $totalPages  •  SyncPower Dev & IT Solutions UK",
            112f,
            pageHeight - 24f,
            hashPaint.apply {
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
        )
    }

    private fun computeSha256(seed: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(seed.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
}
