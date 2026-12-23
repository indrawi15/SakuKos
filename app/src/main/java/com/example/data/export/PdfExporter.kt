package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream

data class CategoryReportSummary(
    val category: FinanceCategory,
    val spent: Long,
    val limit: Long
)

object PdfExporter {

    suspend fun writePdfReport(
        outputStream: OutputStream,
        yearMonth: String,
        transactions: List<TransactionEntity>,
        categorySummaries: List<CategoryReportSummary>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val document = buildPdfDocument(yearMonth, transactions, categorySummaries)
            try {
                document.writeTo(outputStream)
                outputStream.flush()
            } finally {
                document.close()
            }
        }
    }

    suspend fun createCachedPdfFile(
        context: Context,
        yearMonth: String,
        transactions: List<TransactionEntity>,
        categorySummaries: List<CategoryReportSummary>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(BackupShareHelper.ensureExportDir(context), "SakuKos_Laporan_${yearMonth}.pdf")
            val document = buildPdfDocument(yearMonth, transactions, categorySummaries)
            try {
                file.outputStream().use { out ->
                    document.writeTo(out)
                    out.flush()
                }
            } finally {
                document.close()
            }
            file
        }
    }

    private fun buildPdfDocument(
        yearMonth: String,
        transactions: List<TransactionEntity>,
        categorySummaries: List<CategoryReportSummary>
    ): PdfDocument {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val contentWidth = pageWidth - margin * 2

        val document = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas

        val tealColor = Color.parseColor("#00434B")
        val greenColor = Color.parseColor("#15803D")
        val surfaceLowColor = Color.parseColor("#F2F4F4")
        val borderColor = Color.parseColor("#BFC8CA")
        val textPrimary = Color.parseColor("#191C1D")
        val textMuted = Color.parseColor("#3F484A")
        val amberColor = Color.parseColor("#D97706")

        val bgPaint = Paint().apply { style = Paint.Style.FILL }
        val strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            color = borderColor
            strokeWidth = 1f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#91D2DD")
            textSize = 11f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tealColor
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 10f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 9f
        }
        val boldAmountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        // Header banner
        bgPaint.color = tealColor
        canvas.drawRoundRect(RectF(margin, margin, pageWidth - margin, margin + 72f), 10f, 10f, bgPaint)
        canvas.drawText("SakuKos — Laporan Bulanan", margin + 18f, margin + 32f, titlePaint)
        canvas.drawText(
            "Periode: ${CurrencyFormatter.formatYearMonthFull(yearMonth)} • Dicetak lokal dari perangkat",
            margin + 18f,
            margin + 52f,
            subtitlePaint
        )

        val totalIncome = transactions.filter { it.txType == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.txType == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        var y = margin + 96f

        val cardGap = 10f
        val cardW = (contentWidth - cardGap * 2) / 3f
        val summaryItems = listOf(
            Triple("Pemasukan", "+${CurrencyFormatter.formatRupiah(totalIncome)}", greenColor),
            Triple("Pengeluaran", "-${CurrencyFormatter.formatRupiah(totalExpense)}", textPrimary),
            Triple("Saldo Bersih", CurrencyFormatter.formatRupiah(balance), tealColor)
        )
        summaryItems.forEachIndexed { index, (label, amountStr, color) ->
            val left = margin + index * (cardW + cardGap)
            bgPaint.color = surfaceLowColor
            canvas.drawRoundRect(RectF(left, y, left + cardW, y + 54f), 8f, 8f, bgPaint)
            canvas.drawRoundRect(RectF(left, y, left + cardW, y + 54f), 8f, 8f, strokePaint)
            canvas.drawText(label, left + 12f, y + 20f, mutedPaint)
            boldAmountPaint.color = color
            canvas.drawText(amountStr, left + 12f, y + 40f, boldAmountPaint)
        }
        y += 78f

        canvas.drawText("Ringkasan Anggaran Kategori", margin, y, sectionPaint)
        y += 14f
        categorySummaries.forEach { summary ->
            val ratio = if (summary.limit > 0) (summary.spent.toFloat() / summary.limit.toFloat()).coerceIn(0f, 1f) else 0f
            val over = summary.limit > 0 && summary.spent > summary.limit
            canvas.drawText(summary.category.label, margin, y + 10f, bodyPaint)
            val rightText = "${CurrencyFormatter.formatRupiah(summary.spent)} / ${CurrencyFormatter.formatRupiah(summary.limit)}"
            canvas.drawText(rightText, pageWidth - margin - mutedPaint.measureText(rightText), y + 10f, mutedPaint)

            val barTop = y + 16f
            bgPaint.color = Color.parseColor("#ECEEEE")
            canvas.drawRoundRect(RectF(margin, barTop, pageWidth - margin, barTop + 8f), 4f, 4f, bgPaint)
            bgPaint.color = if (over) Color.parseColor("#BA1A1A") else if (summary.category.isSecondaryTone) amberColor else tealColor
            if (ratio > 0f) {
                canvas.drawRoundRect(RectF(margin, barTop, margin + contentWidth * ratio, barTop + 8f), 4f, 4f, bgPaint)
            }
            y += 34f
        }
        y += 14f

        fun drawTableHeader(topY: Float) {
            bgPaint.color = surfaceLowColor
            canvas.drawRect(margin, topY, pageWidth - margin, topY + 22f, bgPaint)
            val headerPaint = Paint(mutedPaint).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText("Tanggal", margin + 6f, topY + 14f, headerPaint)
            canvas.drawText("Keterangan", margin + 88f, topY + 14f, headerPaint)
            canvas.drawText("Kategori", margin + 272f, topY + 14f, headerPaint)
            canvas.drawText("Metode", margin + 350f, topY + 14f, headerPaint)
            val amtHeader = "Nominal"
            canvas.drawText(amtHeader, pageWidth - margin - 6f - headerPaint.measureText(amtHeader), topY + 14f, headerPaint)
        }

        canvas.drawText("Rincian Transaksi (${transactions.size})", margin, y, sectionPaint)
        y += 10f
        drawTableHeader(y)
        y += 22f

        val rowHeight = 22f
        val linePaint = Paint().apply {
            color = Color.parseColor("#E1E3E3")
            strokeWidth = 0.8f
        }
        val rowAmtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        transactions.forEach { tx ->
            if (y + rowHeight > pageHeight - margin - 20f) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = margin
                drawTableHeader(y)
                y += 22f
            }

            canvas.drawText(tx.timeLabel.take(15), margin + 6f, y + 14f, mutedPaint)
            canvas.drawText(tx.title.take(28), margin + 88f, y + 14f, bodyPaint)
            canvas.drawText(tx.category.label.take(12), margin + 272f, y + 14f, mutedPaint)
            canvas.drawText(tx.paymentMethod.take(10), margin + 350f, y + 14f, mutedPaint)

            rowAmtPaint.color = if (tx.txType == TransactionType.INCOME) greenColor else textPrimary
            val formatted = CurrencyFormatter.formatSignedRupiah(tx.amount, tx.txType)
            canvas.drawText(formatted, pageWidth - margin - 6f - rowAmtPaint.measureText(formatted), y + 14f, rowAmtPaint)
            canvas.drawLine(margin, y + rowHeight, pageWidth - margin, y + rowHeight, linePaint)
            y += rowHeight
        }

        document.finishPage(page)
        return document
    }
}
