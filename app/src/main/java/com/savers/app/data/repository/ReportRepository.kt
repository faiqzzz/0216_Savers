package com.savers.app.data.repository

import android.graphics.Bitmap
import com.savers.app.data.local.LocalReportFile
import com.savers.app.data.local.LocalReportStorage
import com.savers.app.data.remote.ApiErrorPayload
import com.savers.app.data.remote.ReportApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.util.Locale

sealed interface ReportResult<out T> {
    data class Success<T>(val data: T) : ReportResult<T>
    data class Failure(val error: AuthFailure) : ReportResult<Nothing>
}

class ReportRepository(
    private val api: ReportApi,
    private val localStorage: LocalReportStorage,
    private val json: Json,
) {
    suspend fun exportReport(from: String, to: String, format: String): ReportResult<LocalReportFile> = try {
        val normalizedFormat = format.lowercase(Locale.US)
        val response = api.getReportSummary(from = from, to = to, format = normalizedFormat)
        if (!response.isSuccessful) {
            ReportResult.Failure(parseFailure(response.code(), response.errorBody()?.string()))
        } else {
            val summary = response.body()?.data
                ?: return ReportResult.Failure(AuthFailure("INVALID_RESPONSE", "Respons ringkasan laporan tidak lengkap."))
            val savedFile = withContext(Dispatchers.IO) {
                if (normalizedFormat == "pdf") {
                    localStorage.savePdfAtomic(summary)
                } else {
                    localStorage.saveCsvAtomic(summary)
                }
            }
            ReportResult.Success(savedFile)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (io: IOException) {
        ReportResult.Failure(
            AuthFailure("IO_ERROR", io.message ?: "Gagal mengunduh atau menyimpan laporan. Periksa koneksi dan penyimpanan perangkat."),
        )
    } catch (_: SerializationException) {
        ReportResult.Failure(AuthFailure("INVALID_RESPONSE", "Format data laporan dari server tidak dapat dibaca."))
    } catch (_: Exception) {
        ReportResult.Failure(AuthFailure("UNEXPECTED_ERROR", "Terjadi kesalahan saat mengekspor laporan."))
    }

    suspend fun listArchives(): ReportResult<List<LocalReportFile>> = withContext(Dispatchers.IO) {
        try {
            ReportResult.Success(localStorage.listFiles())
        } catch (e: Exception) {
            ReportResult.Failure(AuthFailure("STORAGE_ERROR", e.message ?: "Gagal membaca daftar arsip laporan lokal."))
        }
    }

    suspend fun readCsvArchive(fileName: String): ReportResult<String> = withContext(Dispatchers.IO) {
        try {
            ReportResult.Success(localStorage.readCsvPreview(fileName))
        } catch (e: Exception) {
            ReportResult.Failure(AuthFailure("FILE_READ_ERROR", e.message ?: "File CSV tidak dapat dibuka."))
        }
    }

    suspend fun renderPdfArchive(fileName: String): ReportResult<List<Bitmap>> = withContext(Dispatchers.IO) {
        try {
            ReportResult.Success(localStorage.renderPdfPreview(fileName))
        } catch (e: Exception) {
            ReportResult.Failure(AuthFailure("FILE_READ_ERROR", e.message ?: "File PDF tidak dapat dibuka."))
        }
    }

    suspend fun deleteArchive(fileName: String): ReportResult<Boolean> = withContext(Dispatchers.IO) {
        try {
            val deleted = localStorage.deleteFile(fileName)
            if (deleted) {
                ReportResult.Success(true)
            } else {
                ReportResult.Failure(AuthFailure("FILE_DELETE_ERROR", "Gagal menghapus file arsip dari penyimpanan lokal."))
            }
        } catch (e: Exception) {
            ReportResult.Failure(AuthFailure("FILE_DELETE_ERROR", e.message ?: "Gagal menghapus file arsip."))
        }
    }

    private fun parseFailure(statusCode: Int, rawBody: String?): AuthFailure {
        val apiError = rawBody?.let { runCatching { json.decodeFromString<ApiErrorPayload>(it).error }.getOrNull() }
        return AuthFailure(
            code = apiError?.code ?: "HTTP_$statusCode",
            message = apiError?.message ?: when (statusCode) {
                401 -> "Sesi berakhir. Silakan masuk kembali."
                403 -> "Ekspor laporan PDF hanya tersedia untuk pengguna paket PRO."
                422 -> "Periksa rentang tanggal atau persempit periode laporan."
                else -> "Gagal memuat ringkasan laporan."
            },
            fields = apiError?.fields.orEmpty(),
        )
    }
}
