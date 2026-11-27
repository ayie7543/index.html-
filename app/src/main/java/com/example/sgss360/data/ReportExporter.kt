package com.example.sgss360.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private val json = Json { prettyPrint = true }

    fun generateCsvContent(records: List<FloatRecord>): String {
        val headers = listOf(
            "No",
            "SDC Bank",
            "Customer ID",
            "Location ID",
            "Location Name",
            "Status Pengesahan",
            "Masa Disahkan"
        )
        val rows = records.map { r ->
            val safeName = "\"${r.locationName.replace("\"", "\"\"")}\""
            val status = if (r.verified) "BETUL" else "BELUM"
            val time = r.verifiedAt ?: "-"
            listOf(r.no.toString(), r.bank, r.customerId, r.locationId, safeName, status, time).joinToString(",")
        }
        return (listOf(headers.joinToString(",")) + rows).joinToString("\n")
    }

    fun generateJsonBackup(records: List<FloatRecord>): String {
        return json.encodeToString(records)
    }

    fun defaultCsvFileName(): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "SGSS_360_Laporan_$dateStr.csv"
    }

    fun defaultJsonFileName(): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "SGSS_360_Backup_$dateStr.json"
    }

    suspend fun writeToUri(context: Context, uri: Uri, content: String) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
            os.write(content.toByteArray(Charsets.UTF_8))
            os.flush()
        } ?: throw IllegalStateException("Gagal menulis ke lokasi fail yang dipilih.")
    }

    suspend fun createShareCsvIntent(context: Context, records: List<FloatRecord>): Intent =
        withContext(Dispatchers.IO) {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(reportsDir, defaultCsvFileName())
            file.writeText(generateCsvContent(records), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val verifiedCount = records.count { it.verified }
            val total = records.size
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Pengesahan SGSS 360 FLOAT")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Sila lihat lampiran laporan pengesahan SGSS 360 FLOAT ($verifiedCount/$total disahkan)."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(shareIntent, "Kongsi Laporan SGSS 360")
        }
}
