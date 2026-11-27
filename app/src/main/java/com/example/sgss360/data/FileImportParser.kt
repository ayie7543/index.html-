package com.example.sgss360.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

data class ImportedFileResult(
    val fileName: String,
    val records: List<FloatRecord>
)

object FileImportParser {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseUri(context: Context, uri: Uri): ImportedFileResult = withContext(Dispatchers.IO) {
        val fileName = resolveFileName(context, uri)
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)

        val records = context.contentResolver.openInputStream(uri)?.use { stream ->
            when (ext) {
                "json" -> parseJson(stream)
                "csv", "txt" -> parseCsv(stream)
                "xlsx" -> parseXlsx(stream)
                "pdf" -> parsePdf(context, stream)
                "xls" -> throw IllegalArgumentException(
                    "Format .xls lama tidak disokong terus. Sila simpan sebagai .xlsx, .csv, atau .pdf."
                )
                else -> {
                    val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
                    when {
                        mime.contains("pdf") -> parsePdf(context, stream)
                        mime.contains("json") -> parseJson(stream)
                        mime.contains("csv") || mime.contains("text") -> parseCsv(stream)
                        mime.contains("spreadsheetml") -> parseXlsx(stream)
                        else -> throw IllegalArgumentException("Format fail tidak disokong: .$ext")
                    }
                }
            }
        } ?: throw IllegalStateException("Tidak dapat membuka fail yang dipilih.")

        if (records.isEmpty()) {
            throw IllegalArgumentException("Tiada rekod sah dijumpai dalam fail ini.")
        }

        ImportedFileResult(fileName = fileName, records = records)
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = cursor.getString(idx)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "Fail_Harian"
    }

    private fun parseJson(stream: InputStream): List<FloatRecord> {
        val text = stream.bufferedReader(Charsets.UTF_8).readText()
        val element = json.parseToJsonElement(text)
        if (element !is JsonArray) return emptyList()

        return element.jsonArray.mapIndexedNotNull { idx, item ->
            if (item !is JsonObject) return@mapIndexedNotNull null
            val customerId = item["customerId"]?.jsonPrimitive?.contentOrNull?.trim()?.uppercase(Locale.ROOT).orEmpty()
            val locationId = item["locationId"]?.jsonPrimitive?.contentOrNull?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (customerId.isEmpty() && locationId.isEmpty()) return@mapIndexedNotNull null

            val no = item["no"]?.jsonPrimitive?.intOrNull ?: (idx + 1)
            val bank = item["bank"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty().ifEmpty { "MBB_InterBank" }
            val locationName = item["locationName"]?.jsonPrimitive?.contentOrNull?.trim()?.uppercase(Locale.ROOT).orEmpty()
                .ifEmpty { "$customerId - $locationId" }
            val verified = item["verified"]?.jsonPrimitive?.booleanOrNull ?: false
            val verifiedAt = item["verifiedAt"]?.jsonPrimitive?.contentOrNull

            FloatRecord(
                id = newId(),
                no = no,
                bank = bank,
                customerId = customerId,
                locationId = locationId,
                locationName = locationName,
                verified = verified,
                verifiedAt = verifiedAt,
                orderIndex = idx
            )
        }
    }

    private fun parseCsv(stream: InputStream): List<FloatRecord> {
        val lines = stream.bufferedReader(Charsets.UTF_8).readLines()
        val rows = lines.map { parseCsvLine(it) }
        return rowsToRecords(rows)
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == ',' && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun parseXlsx(stream: InputStream): List<FloatRecord> {
        var sharedStringsBytes: ByteArray? = null
        var firstSheetBytes: ByteArray? = null

        ZipInputStream(stream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val name = entry.name
                when {
                    name == "xl/sharedStrings.xml" -> sharedStringsBytes = zis.readBytes()
                    name == "xl/worksheets/sheet1.xml" -> firstSheetBytes = zis.readBytes()
                    firstSheetBytes == null && name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml") -> {
                        firstSheetBytes = zis.readBytes()
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sheetBytes = firstSheetBytes ?: return emptyList()
        val sharedStrings = sharedStringsBytes?.let { parseSharedStringsXml(it) } ?: emptyList()
        val rows = parseWorksheetXml(sheetBytes, sharedStrings)
        return rowsToRecords(rows)
    }

    private fun parseSharedStringsXml(bytes: ByteArray): List<String> {
        val strings = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var inSi = false
        var inT = false
        val sb = StringBuilder()
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "si" -> {
                            inSi = true
                            sb.clear()
                        }
                        "t" -> if (inSi) inT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inSi && inT) sb.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "t" -> inT = false
                        "si" -> {
                            inSi = false
                            strings.add(sb.toString())
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return strings
    }

    private fun parseWorksheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var currentRow = mutableListOf<String>()
        var currentCellColIndex = -1
        var currentCellType: String? = null
        var inValue = false
        var inInlineStr = false
        val valueBuilder = StringBuilder()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> currentRow = mutableListOf()
                        "c" -> {
                            val ref = parser.getAttributeValue(null, "r")
                            currentCellColIndex = ref?.let { columnRefToIndex(it) } ?: currentRow.size
                            currentCellType = parser.getAttributeValue(null, "t")
                            valueBuilder.clear()
                        }
                        "v" -> inValue = true
                        "t" -> if (currentCellType == "inlineStr") inInlineStr = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inValue || inInlineStr) {
                        valueBuilder.append(parser.text)
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "v" -> inValue = false
                        "t" -> inInlineStr = false
                        "c" -> {
                            val raw = valueBuilder.toString()
                            val cellValue = when (currentCellType) {
                                "s" -> raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) }.orEmpty()
                                else -> raw
                            }.trim()
                            while (currentRow.size < currentCellColIndex) {
                                currentRow.add("")
                            }
                            if (currentCellColIndex >= 0 && currentCellColIndex < currentRow.size) {
                                currentRow[currentCellColIndex] = cellValue
                            } else {
                                currentRow.add(cellValue)
                            }
                        }
                        "row" -> {
                            if (currentRow.any { it.isNotBlank() }) {
                                rows.add(currentRow)
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return rows
    }

    private fun columnRefToIndex(ref: String): Int {
        var col = 0
        for (ch in ref) {
            if (!ch.isLetter()) break
            col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun rowsToRecords(rows: List<List<String>>): List<FloatRecord> {
        val parsed = mutableListOf<FloatRecord>()
        rows.forEachIndexed { index, rawRow ->
            val row = rawRow.dropLastWhile { it.isBlank() }
            if (row.size < 3) return@forEachIndexed
            val joined = row.joinToString(" ").lowercase(Locale.ROOT)
            if (joined.contains("customer id") || joined.contains("location id")) return@forEachIndexed

            var no = index + 1
            var bank = "MBB_InterBank"
            var customerId = ""
            var locationId = ""
            var locationName = ""

            when {
                row.size >= 5 -> {
                    no = row[0].toDoubleOrNull()?.toInt() ?: (index + 1)
                    bank = row[1].trim().ifEmpty { "MBB_InterBank" }
                    customerId = row[2].trim().uppercase(Locale.ROOT)
                    locationId = row[3].trim().uppercase(Locale.ROOT)
                    locationName = row[4].trim().uppercase(Locale.ROOT)
                }
                row.size == 4 -> {
                    bank = row[0].trim().ifEmpty { "MBB_InterBank" }
                    customerId = row[1].trim().uppercase(Locale.ROOT)
                    locationId = row[2].trim().uppercase(Locale.ROOT)
                    locationName = row[3].trim().uppercase(Locale.ROOT)
                }
                row.size == 3 -> {
                    customerId = row[0].trim().uppercase(Locale.ROOT)
                    locationId = row[1].trim().uppercase(Locale.ROOT)
                    locationName = row[2].trim().uppercase(Locale.ROOT)
                }
            }

            if (customerId.isNotEmpty() || locationId.isNotEmpty()) {
                parsed.add(
                    FloatRecord(
                        id = newId(),
                        no = no,
                        bank = bank,
                        customerId = customerId,
                        locationId = locationId,
                        locationName = locationName.ifEmpty { "$customerId - $locationId" },
                        verified = false,
                        verifiedAt = null,
                        orderIndex = parsed.size
                    )
                )
            }
        }
        return parsed
    }

    private fun parsePdf(context: Context, stream: InputStream): List<FloatRecord> {
        PDFBoxResourceLoader.init(context.applicationContext)
        val fullText = PDDocument.load(stream).use { doc ->
            PDFTextStripper().apply {
                sortByPosition = true
            }.getText(doc)
        }

        val lines = fullText.split('\n')
        val extracted = mutableListOf<FloatRecord>()
        var counter = 1
        val sgssRegex = Regex(
            pattern = """^(?:(\d+)\s+)?(MBB[_\s]?InterBank)\s+([A-Z0-9]{2,12})\s+([A-Z0-9]{2,10})\s+(.+)$""",
            option = RegexOption.IGNORE_CASE
        )

        for (rawLine in lines) {
            val cleanLine = rawLine.replace(Regex("\\s+"), " ").trim()
            if (cleanLine.isEmpty() ||
                cleanLine.contains("Customer ID", ignoreCase = true) ||
                cleanLine.contains("SGSS 360 FLOAT", ignoreCase = true)
            ) {
                continue
            }
            val match = sgssRegex.find(cleanLine)
            if (match != null) {
                val parsedNo = match.groupValues[1].toIntOrNull() ?: counter++
                val bank = match.groupValues[2].replace(Regex("\\s+"), "_")
                val customerId = match.groupValues[3].uppercase(Locale.ROOT)
                val locationId = match.groupValues[4].uppercase(Locale.ROOT)
                val locationName = match.groupValues[5].uppercase(Locale.ROOT).trim()

                extracted.add(
                    FloatRecord(
                        id = newId(),
                        no = parsedNo,
                        bank = bank,
                        customerId = customerId,
                        locationId = locationId,
                        locationName = locationName,
                        verified = false,
                        verifiedAt = null,
                        orderIndex = extracted.size
                    )
                )
            }
        }
        return extracted
    }

    private fun newId(): String = "rec_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
}
