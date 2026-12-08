package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.DesignEntity
import com.example.data.local.RateCardItemEntity
import com.example.data.local.StudioProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    private const val PAGE_WIDTH = 595 // A4 points
    private const val PAGE_HEIGHT = 842

    suspend fun exportRateCardPdf(
        context: Context,
        profile: StudioProfileEntity,
        items: List<RateCardItemEntity>
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val document = PdfDocument()
            val bgPaint = Paint().apply { color = Color.parseColor("#0A0A0C") }
            val cardPaint = Paint().apply { color = Color.parseColor("#141418") }
            val goldPaint = Paint().apply { color = Color.parseColor("#D4AF37") }
            val whiteTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val goldHeadingPaint = Paint().apply {
                color = Color.parseColor("#D4AF37")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyWhitePaint = Paint().apply {
                color = Color.parseColor("#FAFAFA")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyMutedPaint = Paint().apply {
                color = Color.parseColor("#B8B2A6")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val pricePaint = Paint().apply {
                color = Color.parseColor("#F3D578")
                textSize = 12f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas
            drawDarkHeader(canvas, profile, "OFFICIAL STUDIO RATE CARD (KES)", bgPaint, goldPaint, whiteTitlePaint, goldHeadingPaint, bodyMutedPaint)

            var y = 148f
            for (item in items.filter { it.isActive }) {
                if (y > PAGE_HEIGHT - 110f) {
                    drawFooter(canvas, profile, pageNumber, goldPaint, bodyMutedPaint)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
                    y = 56f
                }

                canvas.drawRoundRect(RectF(36f, y, PAGE_WIDTH - 36f, y + 78f), 8f, 8f, cardPaint)
                canvas.drawRect(36f, y, 40f, y + 78f, goldPaint)

                canvas.drawText(item.serviceTitle, 52f, y + 22f, bodyWhitePaint)
                val meta = buildString {
                    append(item.categoryName.uppercase())
                    append(" • ")
                    append(item.turnaroundTime)
                    if (item.isNegotiable) append(" • NEGOTIABLE")
                }
                canvas.drawText(meta, 52f, y + 37f, goldHeadingPaint)
                canvas.drawText(item.description.take(78), 52f, y + 54f, bodyMutedPaint)
                if (item.discountLabel.isNotBlank()) {
                    canvas.drawText("Offer: ${item.discountLabel}", 52f, y + 68f, goldHeadingPaint)
                }

                val effectivePrice = item.discountedPriceKes ?: item.priceKes
                val prefix = if (item.isStartingPrice) "From " else ""
                canvas.drawText("$prefix${SeoGenerator.formatKes(effectivePrice)}", PAGE_WIDTH - 48f, y + 26f, pricePaint)
                if (item.discountedPriceKes != null) {
                    canvas.drawText("Was ${SeoGenerator.formatKes(item.priceKes)}", PAGE_WIDTH - 48f, y + 43f, bodyMutedPaint.apply { textAlign = Paint.Align.RIGHT })
                    bodyMutedPaint.textAlign = Paint.Align.LEFT
                }

                y += 90f
            }

            drawFooter(canvas, profile, pageNumber, goldPaint, bodyMutedPaint)
            document.finishPage(page)

            val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(outDir, "Creative_Empire_Studios_Rate_Card.pdf")
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportPortfolioPdf(
        context: Context,
        profile: StudioProfileEntity,
        designs: List<DesignEntity>
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val document = PdfDocument()
            val bgPaint = Paint().apply { color = Color.parseColor("#0A0A0C") }
            val cardPaint = Paint().apply { color = Color.parseColor("#141418") }
            val goldPaint = Paint().apply { color = Color.parseColor("#D4AF37") }
            val whiteTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val goldHeadingPaint = Paint().apply {
                color = Color.parseColor("#D4AF37")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyWhitePaint = Paint().apply {
                color = Color.parseColor("#FAFAFA")
                textSize = 13f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val bodyMutedPaint = Paint().apply {
                color = Color.parseColor("#B8B2A6")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas
            drawDarkHeader(canvas, profile, "CURATED DESIGN PORTFOLIO", bgPaint, goldPaint, whiteTitlePaint, goldHeadingPaint, bodyMutedPaint)

            var y = 148f
            val published = designs.filter { it.isPublished }
            for (design in published) {
                if (y > PAGE_HEIGHT - 210f) {
                    drawFooter(canvas, profile, pageNumber, goldPaint, bodyMutedPaint)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
                    y = 56f
                }

                canvas.drawRoundRect(RectF(36f, y, PAGE_WIDTH - 36f, y + 170f), 10f, 10f, cardPaint)
                val firstImage = design.imageList().firstOrNull()
                if (firstImage != null) {
                    loadBitmapForPdf(context, firstImage)?.let { bmp ->
                        val dest = Rect(48, (y + 14).toInt(), 218, (y + 156).toInt())
                        canvas.drawBitmap(bmp, null, dest, null)
                        bmp.recycle()
                    }
                }

                canvas.drawText(design.categoryName.uppercase(), 234f, y + 28f, goldHeadingPaint)
                canvas.drawText(design.title.take(36), 234f, y + 50f, bodyWhitePaint)
                val desc = design.description
                val line1 = desc.take(54)
                val line2 = desc.drop(54).take(54)
                val line3 = desc.drop(108).take(54)
                canvas.drawText(line1, 234f, y + 74f, bodyMutedPaint)
                if (line2.isNotBlank()) canvas.drawText(line2, 234f, y + 90f, bodyMutedPaint)
                if (line3.isNotBlank()) canvas.drawText(line3, 234f, y + 106f, bodyMutedPaint)
                if (design.completionDate.isNotBlank()) {
                    canvas.drawText("Completed: ${design.completionDate}", 234f, y + 132f, goldHeadingPaint)
                }
                canvas.drawText("${profile.websiteDomain.trimEnd('/')}/portfolio/${design.slug}", 234f, y + 150f, bodyMutedPaint)

                y += 186f
            }

            drawFooter(canvas, profile, pageNumber, goldPaint, bodyMutedPaint)
            document.finishPage(page)

            val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(outDir, "Creative_Empire_Studios_Portfolio.pdf")
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawDarkHeader(
        canvas: Canvas,
        profile: StudioProfileEntity,
        subtitle: String,
        bgPaint: Paint,
        goldPaint: Paint,
        whiteTitlePaint: Paint,
        goldHeadingPaint: Paint,
        mutedPaint: Paint
    ) {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 4f, goldPaint)
        canvas.drawText(profile.studioName, 36f, 48f, whiteTitlePaint)
        canvas.drawText(subtitle, 36f, 68f, goldHeadingPaint)
        canvas.drawText("${profile.location} • ${profile.phone} • ${profile.email}", 36f, 90f, mutedPaint)
        canvas.drawText(profile.websiteDomain, 36f, 106f, mutedPaint)
        canvas.drawRect(36f, 122f, PAGE_WIDTH - 36f, 124f, goldPaint)
    }

    private fun drawFooter(
        canvas: Canvas,
        profile: StudioProfileEntity,
        pageNumber: Int,
        goldPaint: Paint,
        mutedPaint: Paint
    ) {
        canvas.drawRect(36f, PAGE_HEIGHT - 48f, PAGE_WIDTH - 36f, PAGE_HEIGHT - 47f, goldPaint)
        canvas.drawText("${profile.studioName} — WhatsApp: +${profile.whatsappNumber}", 36f, PAGE_HEIGHT - 28f, mutedPaint)
        val pPaint = Paint(mutedPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Page $pageNumber", PAGE_WIDTH - 36f, PAGE_HEIGHT - 28f, pPaint)
    }

    private fun loadBitmapForPdf(context: Context, uri: String): Bitmap? {
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        val resId = MediaStorageHelper.resolveDrawableRes(uri)
        return if (resId != null) {
            BitmapFactory.decodeResource(context.resources, resId, opts)
        } else {
            val file = File(uri)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath, opts) else null
        }
    }

    fun shareOrOpenFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, chooserTitle)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun viewPdfFile(context: Context, filePathOrRes: String) {
        val file = File(filePathOrRes)
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Open PDF")) }
    }
}
