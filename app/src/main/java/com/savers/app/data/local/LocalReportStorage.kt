package com.savers.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.savers.app.data.remote.ReportSummaryDto
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class LocalReportFile(
    val fileName: String,
    val format: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val isCorruptedOrEmpty: Boolean,
)

object ReportCsvFormatter {
    private val FORMULA_TRIGGERS = setOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCell(raw: String?, isNumeric: Boolean = false): String {
        val value = raw.orEmpty()
        val safe = if (!isNumeric && value.isNotEmpty() && (value.first() in FORMULA_TRIGGERS || value.trimStart().firstOrNull() in FORMULA_TRIGGERS)) {
            "'$value"
        } else {
            value
        }
        val escaped = safe.replace("\"", "\"\"")
        return if (escaped.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"$escaped\""
        } else {
            escaped
        }
    }

    fun format(report: ReportSummaryDto): String = buildString {
        appendLine("Ringkasan Laporan Savers")
        appendLine("Periode,${sanitizeCell(report.from)},${sanitizeCell(report.to)}")
        appendLine("Zona Waktu,${sanitizeCell(report.timezone)}")
        appendLine()
        appendLine("Metrik,Nominal (IDR)")
        appendLine("Total Pemasukan,${sanitizeCell(report.summary.incomeTotal, isNumeric = true)}")
        appendLine("Total Pengeluaran,${sanitizeCell(report.summary.expenseTotal, isNumeric = true)}")
        appendLine("Arus Kas Bersih,${sanitizeCell(report.summary.netCashFlow, isNumeric = true)}")
        appendLine("Total Setoran Target,${sanitizeCell(report.summary.depositTotal, isNumeric = true)}")
        appendLine()
        appendLine("Saldo Historis Target per Akhir ${report.to}")
        appendLine("ID Target,Judul Target,Saldo Historis,Nominal Target,Status")
        report.targetBalancesAsOfTo.forEach { target ->
            appendLine(
                listOf(
                    sanitizeCell(target.targetId),
                    sanitizeCell(target.title),
                    sanitizeCell(target.balance, isNumeric = true),
                    sanitizeCell(target.targetAmount, isNumeric = true),
                    sanitizeCell(target.status),
                ).joinToString(","),
            )
        }
        appendLine()
        appendLine("Rincian Transaksi")
        appendLine("Tanggal,Tipe,Kategori,Target,Nominal,Catatan")
        report.transactions.forEach { tx ->
            appendLine(
                listOf(
                    sanitizeCell(tx.transactionDate),
                    sanitizeCell(tx.type),
                    sanitizeCell(tx.categoryName),
                    sanitizeCell(tx.targetTitle),
                    sanitizeCell(tx.amount, isNumeric = true),
                    sanitizeCell(tx.note),
                ).joinToString(","),
            )
        }
    }
}

object SafeReportFileName {
    private val SAFE_NAME_PATTERN = Regex("^[A-Za-z0-9._-]+\\.(csv|pdf)$")
    private val DATE_CLEAN_PATTERN = Regex("[^0-9-]")
    private val TS_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)
        .withZone(ZoneId.of("Asia/Jakarta"))

    fun build(from: String, to: String, format: String, now: Instant = Instant.now()): String {
        val cleanFrom = DATE_CLEAN_PATTERN.replace(from, "")
        val cleanTo = DATE_CLEAN_PATTERN.replace(to, "")
        val ext = if (format.lowercase(Locale.US) == "pdf") "pdf" else "csv"
        val ts = TS_FORMATTER.format(now)
        return "savers_${cleanFrom}_${cleanTo}_${ts}.$ext"
    }

    fun isValid(fileName: String): Boolean =
        SAFE_NAME_PATTERN.matches(fileName) && !fileName.contains("..")
}

class LocalReportStorage(private val context: Context) {
    private val reportsDir: File
        get() = File(context.filesDir, "reports").apply {
            if (!exists()) mkdirs()
        }

    fun saveCsvAtomic(report: ReportSummaryDto): LocalReportFile {
        val content = ReportCsvFormatter.format(report)
        val bytes = content.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_FILE_BYTES) {
            throw IOException("Ukuran file CSV melebihi batas maksimal 10 MB. Persempit rentang tanggal.")
        }
        val fileName = SafeReportFileName.build(report.from, report.to, "csv")
        return writeAtomic(fileName) { out ->
            out.write(bytes)
        }
    }

    fun savePdfAtomic(report: ReportSummaryDto): LocalReportFile {
        val fileName = SafeReportFileName.build(report.from, report.to, "pdf")
        return writeAtomic(fileName) { out ->
            renderPdfDocument(report, out)
        }
    }

    fun listFiles(): List<LocalReportFile> {
        val dir = reportsDir
        val files = dir.listFiles().orEmpty()
        return files
            .filter { it.isFile && SafeReportFileName.isValid(it.name) }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                val ext = file.extension.uppercase(Locale.US)
                LocalReportFile(
                    fileName = file.name,
                    format = ext,
                    sizeBytes = file.length(),
                    lastModifiedMillis = file.lastModified(),
                    isCorruptedOrEmpty = file.length() <= 0L,
                )
            }
    }

    fun readCsvPreview(fileName: String): String {
        val file = resolveSafeFile(fileName)
        if (!file.exists() || !file.isFile) throw IOException("File arsip tidak ditemukan.")
        if (file.length() <= 0L) throw IOException("File arsip CSV kosong atau rusak.")
        if (file.length() > MAX_FILE_BYTES) throw IOException("File arsip melebihi batas ukuran yang dapat dibaca.")
        return file.readText(Charsets.UTF_8)
    }

    fun renderPdfPreview(fileName: String, maxPages: Int = 8): List<Bitmap> {
        val file = resolveSafeFile(fileName)
        if (!file.exists() || !file.isFile) throw IOException("File arsip PDF tidak ditemukan.")
        if (file.length() <= 0L) throw IOException("File arsip PDF kosong atau rusak.")

        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val bitmaps = mutableListOf<Bitmap>()
        try {
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount <= 0) {
                    throw IOException("File PDF tidak memiliki halaman yang valid.")
                }
                val limit = renderer.pageCount.coerceAtMost(maxPages)
                for (i in 0 until limit) {
                    renderer.openPage(i).use { page ->
                        val width = (page.width * 1.5f).toInt().coerceAtLeast(1)
                        val height = (page.height * 1.5f).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmaps.add(bmp)
                    }
                }
            }
        } catch (e: SecurityException) {
            bitmaps.forEach { it.recycle() }
            throw IOException("File PDF tidak dapat dibuka karena terproteksi atau rusak.", e)
        } catch (e: IOException) {
            bitmaps.forEach { it.recycle() }
            throw IOException("File PDF kosong atau rusak.", e)
        } finally {
            pfd.close()
        }
        return bitmaps
    }

    fun deleteFile(fileName: String): Boolean {
        val file = resolveSafeFile(fileName)
        if (!file.exists()) return true
        return file.delete()
    }

    private fun resolveSafeFile(fileName: String): File {
        if (!SafeReportFileName.isValid(fileName)) {
            throw IOException("Nama file arsip tidak valid.")
        }
        val dir = reportsDir.canonicalFile
        val target = File(dir, fileName).canonicalFile
        if (target.parentFile != dir) {
            throw IOException("Akses file di luar direktori laporan ditolak.")
        }
        return target
    }

    private fun writeAtomic(fileName: String, writer: (FileOutputStream) -> Unit): LocalReportFile {
        val dir = reportsDir
        val tempFile = File(dir, "$fileName.tmp")
        val finalFile = resolveSafeFile(fileName)
        try {
            FileOutputStream(tempFile).use { fos ->
                writer(fos)
                fos.flush()
                fos.fd.sync()
            }
            if (tempFile.length() <= 0L) {
                throw IOException("File laporan yang dihasilkan kosong.")
            }
            if (tempFile.length() > MAX_FILE_BYTES) {
                throw IOException("Ukuran file laporan melebihi batas maksimal 10 MB. Persempit rentang tanggal.")
            }
            if (finalFile.exists()) {
                finalFile.delete()
            }
            if (!tempFile.renameTo(finalFile)) {
                throw IOException("Gagal menyimpan file laporan secara atomik.")
            }
            return LocalReportFile(
                fileName = finalFile.name,
                format = finalFile.extension.uppercase(Locale.US),
                sizeBytes = finalFile.length(),
                lastModifiedMillis = finalFile.lastModified(),
                isCorruptedOrEmpty = false,
            )
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        }
    }

    private fun renderPdfDocument(report: ReportSummaryDto, out: FileOutputStream) {
        val document = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val marginX = 40f
            val bottomLimit = 795f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 118, 110)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(24, 24, 27)
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(39, 39, 42)
                textSize = 10f
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(113, 113, 122)
                textSize = 9f
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = 48f

            fun ensureSpace(needed: Float) {
                if (y + needed > bottomLimit) {
                    canvas.drawText("Halaman $pageNumber · Savers", marginX, 820f, mutedPaint)
                    document.finishPage(page)
                    pageNumber += 1
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 48f
                }
            }

            canvas.drawText("Laporan Keuangan Savers", marginX, y, titlePaint)
            y += 20f
            canvas.drawText("Periode: ${report.from} s/d ${report.to} (${report.timezone})", marginX, y, mutedPaint)
            y += 24f

            canvas.drawText("Ringkasan Periode", marginX, y, headingPaint)
            y += 16f
            canvas.drawText("Total Pemasukan      : Rp ${report.summary.incomeTotal}", marginX, y, bodyPaint); y += 14f
            canvas.drawText("Total Pengeluaran    : Rp ${report.summary.expenseTotal}", marginX, y, bodyPaint); y += 14f
            canvas.drawText("Arus Kas Bersih      : Rp ${report.summary.netCashFlow}", marginX, y, bodyPaint); y += 14f
            canvas.drawText("Total Setoran Target : Rp ${report.summary.depositTotal}", marginX, y, bodyPaint); y += 22f

            ensureSpace(32f)
            canvas.drawText("Saldo Historis Target per Akhir ${report.to}", marginX, y, headingPaint)
            y += 16f
            if (report.targetBalancesAsOfTo.isEmpty()) {
                canvas.drawText("Belum ada target tabungan.", marginX, y, mutedPaint)
                y += 16f
            } else {
                report.targetBalancesAsOfTo.forEach { target ->
                    ensureSpace(16f)
                    val line = "${target.title.take(28)} | Saldo: Rp ${target.balance} / Rp ${target.targetAmount} (${target.status})"
                    canvas.drawText(line, marginX, y, bodyPaint)
                    y += 14f
                }
            }

            y += 10f
            ensureSpace(32f)
            canvas.drawText("Rincian Transaksi (${report.transactions.size})", marginX, y, headingPaint)
            y += 16f
            if (report.transactions.isEmpty()) {
                canvas.drawText("Tidak ada transaksi pada periode ini.", marginX, y, mutedPaint)
                y += 14f
            } else {
                report.transactions.forEach { tx ->
                    ensureSpace(16f)
                    val datePart = tx.transactionDate.take(10)
                    val notePart = tx.note?.take(24)?.let { " · $it" }.orEmpty()
                    val line = "$datePart | ${tx.type} | ${tx.categoryName.take(16)} | Rp ${tx.amount}$notePart"
                    canvas.drawText(line, marginX, y, bodyPaint)
                    y += 14f
                }
            }

            canvas.drawText("Halaman $pageNumber · Savers", marginX, 820f, mutedPaint)
            document.finishPage(page)
            document.writeTo(out)
        } finally {
            document.close()
        }
    }

    private companion object {
        const val MAX_FILE_BYTES = 10 * 1024 * 1024
    }
}
