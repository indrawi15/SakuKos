package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream

object CsvExporter {

    suspend fun writeCsvReport(
        outputStream: OutputStream,
        yearMonth: String,
        transactions: List<TransactionEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val csv = buildCsvContent(yearMonth, transactions)
            // UTF-8 BOM so Microsoft Excel and Google Sheets open Indonesian characters properly
            outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            outputStream.write(csv.toByteArray(Charsets.UTF_8))
            outputStream.flush()
        }
    }

    suspend fun createCachedCsvFile(
        context: Context,
        yearMonth: String,
        transactions: List<TransactionEntity>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(BackupShareHelper.ensureExportDir(context), "SakuKos_Laporan_${yearMonth}.csv")
            file.outputStream().use { out ->
                val csv = buildCsvContent(yearMonth, transactions)
                out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                out.write(csv.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            file
        }
    }

    private fun buildCsvContent(
        yearMonth: String,
        transactions: List<TransactionEntity>
    ): String {
        val totalIncome = transactions.filter { it.txType == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.txType == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        return buildString {
            appendLine("Laporan Keuangan SakuKos - ${CurrencyFormatter.formatYearMonthFull(yearMonth)}")
            appendLine("Ringkasan,Nominal (IDR)")
            appendLine("Total Pemasukan,$totalIncome")
            appendLine("Total Pengeluaran,$totalExpense")
            appendLine("Saldo Bersih,$balance")
            appendLine()
            appendLine("Tanggal,Label Waktu,Judul,Tipe,Kategori,Metode Pembayaran,Nominal (IDR),Catatan")
            transactions.forEach { tx ->
                val tipe = if (tx.txType == TransactionType.INCOME) "Pemasukan" else "Pengeluaran"
                val signedAmount = if (tx.txType == TransactionType.INCOME) tx.amount else -tx.amount
                append(CurrencyFormatter.formatCsvDate(tx.timestampMillis)).append(',')
                append(escapeCsv(tx.timeLabel)).append(',')
                append(escapeCsv(tx.title)).append(',')
                append(tipe).append(',')
                append(escapeCsv(tx.category.label)).append(',')
                append(escapeCsv(tx.paymentMethod)).append(',')
                append(signedAmount).append(',')
                appendLine(escapeCsv(tx.note))
            }
        }
    }

    private fun escapeCsv(value: String): String {
        val sanitized = value.replace("\"", "\"\"").replace("\n", " ")
        return if (sanitized.contains(",") || sanitized.contains("\"")) "\"$sanitized\"" else sanitized
    }
}
