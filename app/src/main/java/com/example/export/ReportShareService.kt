package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.catalog.ReportCatalog
import com.example.data.local.LegalReportEntity
import java.io.File
import java.io.FileOutputStream

object ReportShareService {
    private const val PAGE_WIDTH = 595 // A4 width in PostScript points
    private const val PAGE_HEIGHT = 842 // A4 height in PostScript points
    private const val MARGIN_H = 44f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN_H * 2).toInt()
    private const val HEADER_Y = 34f
    private const val CONTENT_TOP = 64f
    private const val CONTENT_BOTTOM = 776f

    private fun createPageContent(
        judul: String,
        praktisi: String,
        klien: String?,
        nomorPerkara: String?,
        tanggal: String,
        versi: Int,
        konten: String,
        sitasi: List<String>,
        firma: String,
        disclaimer: String
    ): PdfDocument {
        val doc = PdfDocument()
        val watermarkText = "by.wahyu • $firma"

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(82, 96, 116)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(184, 138, 56) // Burnished gold accent
            strokeWidth = 1.2f
        }
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(18, 15, 30, 54)
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 30, 54)
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val metaBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 242, 234)
        }
        val metaTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(36, 48, 66)
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(26, 49, 84)
            textSize = 12f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(23, 33, 48)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 112, 128)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val fullBodyBuilder = StringBuilder()
        fullBodyBuilder.append(konten.trim())
        if (sitasi.isNotEmpty()) {
            fullBodyBuilder.append("\n\nRUJUKAN PASAL & YURISPRUDENSI:\n")
            sitasi.forEach { s ->
                fullBodyBuilder.append("• ").append(s).append('\n')
            }
        }
        fullBodyBuilder.append("\n\n").append(disclaimer)

        val bodyLayout = StaticLayout.Builder
            .obtain(fullBodyBuilder.toString(), 0, fullBodyBuilder.length, bodyPaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(3.5f, 1.15f)
            .setIncludePad(false)
            .build()

        // First page header measurements
        val titleLayout = StaticLayout.Builder
            .obtain(judul, 0, judul.length, titlePaint, CONTENT_WIDTH)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.05f)
            .build()

        val metaLines = buildList {
            add("Praktisi: ${ReportCatalog.praktisiName(praktisi)}   |   Versi: v$versi")
            if (!klien.isNullOrBlank()) add("Klien: $klien")
            if (!nomorPerkara.isNullOrBlank()) add("No. Perkara / Ref: $nomorPerkara")
            add("Tanggal: $tanggal   |   Disusun dengan Legal Assistant by.wahyu")
        }.joinToString("\n")
        val metaLayout = StaticLayout.Builder
            .obtain(metaLines, 0, metaLines.length, metaTextPaint, CONTENT_WIDTH - 24)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2.5f, 1.15f)
            .build()

        var lineIdx = 0
        var pageNum = 1
        val totalLines = bodyLayout.lineCount
        val pageCanvasData = mutableListOf<Triple<Int, Int, Boolean>>() // startLine, endLine, isFirst

        val firstPageHeaderExtra = titleLayout.height + 10f + (metaLayout.height + 18f) + 16f + 18f

        while (lineIdx < totalLines || pageNum == 1) {
            val isFirst = pageNum == 1
            var availableHeight = CONTENT_BOTTOM - CONTENT_TOP
            if (isFirst) {
                availableHeight -= firstPageHeaderExtra
            }
            val startY = if (lineIdx < totalLines) bodyLayout.getLineTop(lineIdx) else 0
            var endLine = lineIdx
            while (endLine < totalLines && (bodyLayout.getLineBottom(endLine) - startY) <= availableHeight) {
                endLine++
            }
            if (endLine == lineIdx && lineIdx < totalLines) {
                endLine++
            }
            pageCanvasData.add(Triple(lineIdx, endLine, isFirst))
            lineIdx = endLine
            pageNum++
            if (lineIdx >= totalLines) break
        }

        val totalPages = pageCanvasData.size

        pageCanvasData.forEachIndexed { idx, (startLine, endLine, isFirst) ->
            val currentPage = idx + 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            drawWatermark(canvas, watermarkText, watermarkPaint)

            // Header
            val rightLabel = "Legal Assistant v7.0 • by.wahyu"
            val rightWidth = headerPaint.measureText(rightLabel)
            val maxFirmaWidth = (PAGE_WIDTH - MARGIN_H * 2) - rightWidth - 16f
            var firmHeader = firma.uppercase()
            if (headerPaint.measureText(firmHeader) > maxFirmaWidth && maxFirmaWidth > 0f) {
                val count = headerPaint.breakText(firmHeader, true, maxFirmaWidth - 12f, null)
                firmHeader = firmHeader.take(count).trimEnd() + "…"
            }
            canvas.drawText(firmHeader, MARGIN_H, HEADER_Y, headerPaint)
            canvas.drawText(rightLabel, PAGE_WIDTH - MARGIN_H - rightWidth, HEADER_Y, headerPaint)
            canvas.drawLine(MARGIN_H, HEADER_Y + 8f, PAGE_WIDTH - MARGIN_H, HEADER_Y + 8f, rulePaint)

            var y = CONTENT_TOP
            if (isFirst) {
                canvas.save()
                canvas.translate(MARGIN_H, y)
                titleLayout.draw(canvas)
                canvas.restore()
                y += titleLayout.height + 10f

                val boxHeight = metaLayout.height + 18f
                canvas.drawRoundRect(
                    RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + boxHeight),
                    6f, 6f, metaBgPaint
                )
                canvas.drawLine(MARGIN_H, y, MARGIN_H, y + boxHeight, rulePaint.apply { strokeWidth = 3f })
                rulePaint.strokeWidth = 1.2f
                canvas.save()
                canvas.translate(MARGIN_H + 12f, y + 9f)
                metaLayout.draw(canvas)
                canvas.restore()
                y += boxHeight + 16f

                canvas.drawText("URAIAN LAPORAN HUKUM", MARGIN_H, y + 10f, sectionTitlePaint)
                y += 18f
            }

            // Body slice
            if (endLine > startLine && startLine < totalLines) {
                val sliceTop = bodyLayout.getLineTop(startLine)
                val sliceBottom = bodyLayout.getLineBottom(endLine - 1)
                canvas.save()
                canvas.clipRect(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + (sliceBottom - sliceTop))
                canvas.translate(MARGIN_H, y - sliceTop)
                bodyLayout.draw(canvas)
                canvas.restore()
            }

            // Footer
            canvas.drawLine(MARGIN_H, 800f, PAGE_WIDTH - MARGIN_H, 800f, rulePaint)
            val pageFooter = "Halaman $currentPage dari $totalPages  •  by.wahyu"
            val footerWidth = footerPaint.measureText(pageFooter)
            canvas.drawText(pageFooter, (PAGE_WIDTH - footerWidth) / 2f, 816f, footerPaint)

            doc.finishPage(page)
        }
        return doc
    }

    private fun drawWatermark(canvas: Canvas, text: String, paint: Paint) {
        canvas.save()
        canvas.translate(PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f)
        canvas.rotate(-35f)
        canvas.drawText(text, 0f, 0f, paint)
        canvas.restore()
    }

    fun exportAndSharePdf(
        context: Context,
        judul: String,
        praktisi: String,
        klien: String?,
        nomorPerkara: String?,
        tanggal: String,
        versi: Int,
        konten: String,
        sitasi: List<String>,
        firma: String
    ): Result<Unit> = runCatching {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = judul.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(45).ifBlank { "laporan_hukum" }
        val pdfFile = File(reportsDir, "${safeName}_v${versi}.pdf")
        val disclaimer = context.getString(R.string.pdf_disclaimer)

        val document = createPageContent(
            judul = judul,
            praktisi = praktisi,
            klien = klien,
            nomorPerkara = nomorPerkara,
            tanggal = tanggal,
            versi = versi,
            konten = konten,
            sitasi = sitasi,
            firma = firma,
            disclaimer = disclaimer
        )
        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, judul)
            putExtra(Intent.EXTRA_TEXT, "$judul — dibuat dengan Legal Assistant v7.0 (by.wahyu)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Bagikan Laporan PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareReportPdf(context: Context, report: LegalReportEntity, firma: String): Result<Unit> =
        exportAndSharePdf(
            context = context,
            judul = report.judul,
            praktisi = report.praktisi,
            klien = report.klien,
            nomorPerkara = report.nomorPerkara,
            tanggal = report.createdAt,
            versi = report.currentVersion,
            konten = report.konten,
            sitasi = report.citationList(),
            firma = firma
        )

    fun shareText(context: Context, judul: String, praktisi: String, konten: String, sitasi: List<String>): Result<Unit> = runCatching {
        val text = buildString {
            appendLine(judul)
            appendLine("Praktisi: ${ReportCatalog.praktisiName(praktisi)}")
            appendLine("--------------------------------")
            appendLine()
            appendLine(konten)
            if (sitasi.isNotEmpty()) {
                appendLine()
                appendLine("Rujukan Pasal:")
                sitasi.forEach { appendLine("• $it") }
            }
            appendLine()
            appendLine("— Dibuat dengan Legal Assistant v7.0 (by.wahyu)")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, judul)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Bagikan Laporan Teks").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
