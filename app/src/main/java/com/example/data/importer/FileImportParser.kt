package com.example.data.importer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.Xml
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class ParsedImportTable(
    val fileName: String,
    val fileFormat: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val infoNote: String? = null,
    val requiresOcrFallback: Boolean = false
)

class FileImportParser(private val context: Context) {

    fun getDisplayFileName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "imported_file"
                }
            }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "imported_file"
    }

    suspend fun parseDocument(
        uri: Uri,
        forceOcrOnPdf: Boolean = false,
        onProgress: (Int, Int, String) -> Unit = { _, _, _ -> }
    ): ParsedImportTable = withContext(Dispatchers.IO) {
        val fileName = getDisplayFileName(uri)
        val lower = fileName.lowercase()
        val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()

        when {
            lower.endsWith(".xlsx") || mime.contains("spreadsheetml") -> {
                onProgress(1, 3, "Excel (.xlsx) ফাইল পড়া হচ্ছে...")
                parseXlsx(uri, fileName, onProgress)
            }
            lower.endsWith(".json") || mime.contains("json") -> {
                onProgress(1, 2, "JSON ব্যাকআপ ফাইল পড়া হচ্ছে...")
                parseJsonBackup(uri, fileName)
            }
            lower.endsWith(".pdf") || mime.contains("pdf") -> {
                if (forceOcrOnPdf) {
                    parsePdfWithOcr(uri, fileName, onProgress)
                } else {
                    parseSearchablePdf(uri, fileName, onProgress)
                }
            }
            mime.startsWith("image/") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> {
                parseImageWithOcr(uri, fileName, onProgress)
            }
            else -> {
                onProgress(1, 2, "CSV ফাইল পড়া হচ্ছে...")
                parseCsv(uri, fileName)
            }
        }
    }

    private fun parseCsv(uri: Uri, fileName: String): ParsedImportTable {
        val lines = mutableListOf<String>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                var rawText = reader.readText()
                if (rawText.startsWith("\uFEFF")) {
                    rawText = rawText.removePrefix("\uFEFF")
                }
                if (rawText.isBlank()) {
                    return ParsedImportTable(fileName, "CSV", emptyList(), emptyList(), "ফাইলটি খালি রয়েছে।")
                }
                val delimiter = detectDelimiter(rawText)
                val parsedRows = parseDelimitedText(rawText, delimiter)
                if (parsedRows.isEmpty()) {
                    return ParsedImportTable(fileName, "CSV", emptyList(), emptyList(), "কোনো সারি পাওয়া যায়নি।")
                }
                val headers = parsedRows.first().mapIndexed { idx, col ->
                    col.trim().ifBlank { "কলাম ${idx + 1}" }
                }
                val dataRows = parsedRows.drop(1).filter { row -> row.any { it.isNotBlank() } }
                    .map { row -> normalizeRowWidth(row, headers.size) }
                return ParsedImportTable(fileName, "CSV", headers, dataRows)
            }
        }
        return ParsedImportTable(fileName, "CSV", emptyList(), emptyList(), "ফাইল খোলা যায়নি।")
    }

    private fun detectDelimiter(text: String): Char {
        val sampleLines = text.lineSequence().take(5).toList()
        val sample = sampleLines.joinToString("\n")
        val commaCount = sample.count { it == ',' }
        val tabCount = sample.count { it == '\t' }
        val semiCount = sample.count { it == ';' }
        return when {
            tabCount >= commaCount && tabCount >= semiCount && tabCount > 0 -> '\t'
            semiCount > commaCount -> ';'
            else -> ','
        }
    }

    private fun parseDelimitedText(text: String, delimiter: Char): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        cell.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                }
                (c == '\n' || c == '\r') && !inQuotes -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') {
                        i++
                    }
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(currentRow.toList())
                    }
                    currentRow.clear()
                }
                else -> cell.append(c)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString().trim())
            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow.toList())
            }
        }
        return rows
    }

    private fun parseJsonBackup(uri: Uri, fileName: String): ParsedImportTable {
        val text = context.contentResolver.openInputStream(uri)?.use {
            BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
        }.orEmpty()
        if (text.isBlank()) {
            return ParsedImportTable(fileName, "JSON", emptyList(), emptyList(), "JSON ফাইলটি খালি।")
        }
        val root = JSONObject(text)
        val arr = root.optJSONArray("records")
            ?: return ParsedImportTable(fileName, "JSON", emptyList(), emptyList(), "বৈধ records তালিকা পাওয়া যায়নি।")

        val headers = listOf(
            "ক্রমিক", "ভোটার নম্বর", "ভোটারের নাম", "পিতার নাম", "মাতার নাম",
            "গ্রাম", "বাড়ির নাম", "ওয়ার্ড", "লিঙ্গ", "জন্ম তারিখ"
        )
        val rows = mutableListOf<List<String>>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            rows.add(
                listOf(
                    obj.optString("serialNumber"),
                    obj.optString("voterNumber"),
                    obj.optString("voterName"),
                    obj.optString("fatherName"),
                    obj.optString("motherName"),
                    obj.optString("village"),
                    obj.optString("houseName"),
                    obj.optString("ward", "২"),
                    obj.optString("gender"),
                    obj.optString("dateOfBirth")
                )
            )
        }
        return ParsedImportTable(fileName, "JSON", headers, rows)
    }

    private fun parseXlsx(
        uri: Uri,
        fileName: String,
        onProgress: (Int, Int, String) -> Unit
    ): ParsedImportTable {
        var sharedStrings: List<String> = emptyList()
        var sheetBytes: ByteArray? = null

        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    when {
                        name == "xl/sharedStrings.xml" -> {
                            sharedStrings = parseSharedStringsXml(zis.readBytes())
                        }
                        name == "xl/worksheets/sheet1.xml" -> {
                            sheetBytes = zis.readBytes()
                        }
                        sheetBytes == null && name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml") -> {
                            sheetBytes = zis.readBytes()
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }

        val bytes = sheetBytes ?: return ParsedImportTable(
            fileName,
            "XLSX",
            emptyList(),
            emptyList(),
            "Excel ওয়ার্কশিট পাওয়া যায়নি। দয়া করে বৈধ .xlsx ফাইল নির্বাচন করুন।"
        )

        onProgress(2, 3, "Excel সারি বিশ্লেষণ করা হচ্ছে...")
        val rawRows = parseWorksheetXml(bytes, sharedStrings)
        if (rawRows.isEmpty()) {
            return ParsedImportTable(fileName, "XLSX", emptyList(), emptyList(), "Excel ফাইলে কোনো ডেটা পাওয়া যায়নি।")
        }

        val maxCols = rawRows.maxOf { it.size }.coerceAtLeast(1)
        val headerRow = normalizeRowWidth(rawRows.first(), maxCols)
            .mapIndexed { idx, h -> h.trim().ifBlank { "কলাম ${idx + 1}" } }
        val dataRows = rawRows.drop(1)
            .filter { row -> row.any { it.isNotBlank() } }
            .map { normalizeRowWidth(it, maxCols) }

        onProgress(3, 3, "সম্পন্ন")
        return ParsedImportTable(fileName, "XLSX", headerRow, dataRows)
    }

    private fun parseSharedStringsXml(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")
        var insideSi = false
        var insideT = false
        val currentString = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "si" -> {
                            insideSi = true
                            currentString.clear()
                        }
                        "t" -> if (insideSi) insideT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideSi && insideT) {
                        currentString.append(parser.text ?: "")
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "t" -> insideT = false
                        "si" -> {
                            list.add(currentString.toString().trim())
                            insideSi = false
                        }
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseWorksheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var currentRow = mutableMapOf<Int, String>()
        var currentColIndex = -1
        var currentCellType = ""
        var insideValue = false
        var insideInlineT = false
        val valueBuilder = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> currentRow = mutableMapOf()
                        "c" -> {
                            val ref = parser.getAttributeValue(null, "r") ?: ""
                            currentColIndex = if (ref.isNotBlank()) columnIndexFromRef(ref) else (currentRow.keys.maxOrNull() ?: -1) + 1
                            currentCellType = parser.getAttributeValue(null, "t") ?: ""
                            valueBuilder.clear()
                        }
                        "v" -> insideValue = true
                        "t" -> if (currentCellType == "inlineStr") insideInlineT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideValue || insideInlineT) {
                        valueBuilder.append(parser.text ?: "")
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "v" -> insideValue = false
                        "t" -> insideInlineT = false
                        "c" -> {
                            val rawVal = valueBuilder.toString().trim()
                            val resolved = when (currentCellType) {
                                "s" -> {
                                    val idx = rawVal.toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawVal
                                }
                                else -> rawVal
                            }
                            if (currentColIndex >= 0 && resolved.isNotBlank()) {
                                currentRow[currentColIndex] = resolved
                            }
                        }
                        "row" -> {
                            if (currentRow.isNotEmpty()) {
                                val maxCol = currentRow.keys.maxOrNull() ?: 0
                                val rowList = (0..maxCol).map { idx -> currentRow[idx] ?: "" }
                                rows.add(rowList)
                            }
                        }
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun columnIndexFromRef(cellRef: String): Int {
        var col = 0
        for (ch in cellRef) {
            if (ch.isLetter()) {
                col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
            } else {
                break
            }
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun parseSearchablePdf(
        uri: Uri,
        fileName: String,
        onProgress: (Int, Int, String) -> Unit
    ): ParsedImportTable {
        PDFBoxResourceLoader.init(context.applicationContext)
        onProgress(1, 3, "অনুসন্ধানযোগ্য PDF থেকে লেখা পড়া হচ্ছে...")
        val extractedText = context.contentResolver.openInputStream(uri)?.use { stream ->
            PDDocument.load(stream).use { doc ->
                val stripper = PDFTextStripper()
                stripper.sortByPosition = true
                stripper.getText(doc)
            }
        }.orEmpty()

        if (extractedText.trim().length < 20) {
            return ParsedImportTable(
                fileName = fileName,
                fileFormat = "PDF",
                headers = emptyList(),
                rows = emptyList(),
                infoNote = "এই PDF-এ সরাসরি নির্বাচিত লেখা পাওয়া যায়নি (সম্ভবত স্ক্যান করা ছবি)। অনুমোদিত স্ক্যান করা নথি হলে নিচের 'OCR দ্বারা পড়ুন' বোতাম ব্যবহার করুন।",
                requiresOcrFallback = true
            )
        }

        onProgress(2, 3, "PDF সারণি বা তথ্য কাঠামো শনাক্ত করা হচ্ছে...")
        val parsed = parseStructuredTextLines(extractedText)
        onProgress(3, 3, "সম্পন্ন")
        return ParsedImportTable(
            fileName = fileName,
            fileFormat = "PDF",
            headers = parsed.first,
            rows = parsed.second,
            infoNote = "PDF থেকে ${parsed.second.size}টি সারি শনাক্ত হয়েছে। সংরক্ষণের আগে কলাম ম্যাপিং যাচাই করুন।"
        )
    }

    private fun parsePdfWithOcr(
        uri: Uri,
        fileName: String,
        onProgress: (Int, Int, String) -> Unit
    ): ParsedImportTable {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val extractedAllPages = StringBuilder()

        val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
            ?: return ParsedImportTable(fileName, "OCR", emptyList(), emptyList(), "PDF ফাইল খোলা যায়নি।")

        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                val pageCount = renderer.pageCount.coerceAtMost(10)
                for (pageIndex in 0 until pageCount) {
                    onProgress(pageIndex + 1, pageCount, "স্ক্যানকৃত PDF পৃষ্ঠা ${pageIndex + 1}/$pageCount OCR করা হচ্ছে...")
                    renderer.openPage(pageIndex).use { page ->
                        val bitmap = Bitmap.createBitmap(
                            (page.width * 2).coerceAtMost(2400),
                            (page.height * 2).coerceAtMost(3200),
                            Bitmap.Config.ARGB_8888
                        )
                        val canvas = Canvas(bitmap)
                        canvas.drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        val image = InputImage.fromBitmap(bitmap, 0)
                        val visionText = Tasks.await(recognizer.process(image))
                        extractedAllPages.append(visionText.text).append("\n")
                        bitmap.recycle()
                    }
                }
            }
        }

        val text = extractedAllPages.toString()
        val parsed = parseStructuredTextLines(text)
        return ParsedImportTable(
            fileName = fileName,
            fileFormat = "OCR",
            headers = parsed.first,
            rows = parsed.second,
            infoNote = "অফলাইন OCR সম্পন্ন হয়েছে (অনুমোদিত স্ক্যান নথি)। বিঃদ্রঃ অফলাইন OCR সংখ্যা ও ইংরেজি পাঠ্য শনাক্ত করে; বাংলা লেখা স্ক্যান করা থাকলে CSV/XLSX বা সার্চেবল PDF ব্যবহার করুন অথবা প্রিভিউ যাচাই করুন।"
        )
    }

    private fun parseImageWithOcr(
        uri: Uri,
        fileName: String,
        onProgress: (Int, Int, String) -> Unit
    ): ParsedImportTable {
        onProgress(1, 2, "অনুমোদিত নথির ছবি অফলাইন OCR করা হচ্ছে...")
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return ParsedImportTable(fileName, "OCR", emptyList(), emptyList(), "ছবি পড়া যায়নি।")

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val visionText = Tasks.await(recognizer.process(InputImage.fromBitmap(bitmap, 0)))
        bitmap.recycle()
        onProgress(2, 2, "সম্পন্ন")

        val parsed = parseStructuredTextLines(visionText.text)
        return ParsedImportTable(
            fileName = fileName,
            fileFormat = "OCR",
            headers = parsed.first,
            rows = parsed.second,
            infoNote = "ছবি থেকে অফলাইন OCR সম্পন্ন হয়েছে। স্ক্যানকৃত বাংলা তথ্যের জন্য প্রিভিউ যাচাই করে নিন।"
        )
    }

    private fun parseStructuredTextLines(rawText: String): Pair<List<String>, List<List<String>>> {
        val cleanLines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (cleanLines.isEmpty()) return emptyList<String>() to emptyList()

        // Try delimited lines first (tabs, pipes, commas, or 2+ spaces)
        val splitRows = cleanLines.mapNotNull { line ->
            val parts = when {
                line.contains('\t') -> line.split('\t')
                line.contains('|') -> line.split('|')
                line.contains(',') && line.count { it == ',' } >= 2 -> line.split(',')
                else -> line.split(Regex("\\s{2,}"))
            }.map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.size >= 2) parts else null
        }

        if (splitRows.size >= 2) {
            val maxCols = splitRows.maxOf { it.size }
            val firstRow = splitRows.first()
            val looksLikeHeader = firstRow.any { cell ->
                val lower = cell.lowercase()
                lower.contains("নাম") || lower.contains("name") ||
                    lower.contains("ক্রমিক") || lower.contains("serial") ||
                    lower.contains("ভোটার") || lower.contains("voter")
            }
            return if (looksLikeHeader) {
                val headers = normalizeRowWidth(firstRow, maxCols)
                    .mapIndexed { idx, h -> h.ifBlank { "কলাম ${idx + 1}" } }
                val rows = splitRows.drop(1).map { normalizeRowWidth(it, maxCols) }
                headers to rows
            } else {
                val headers = (1..maxCols).map { "কলাম $it" }
                val rows = splitRows.map { normalizeRowWidth(it, maxCols) }
                headers to rows
            }
        }

        // Fallback: single-column lines for review
        val headers = listOf("কলাম ১ (শনাক্তকৃত পাঠ্য)")
        val rows = cleanLines.map { listOf(it) }
        return headers to rows
    }

    private fun normalizeRowWidth(row: List<String>, targetSize: Int): List<String> {
        return if (row.size >= targetSize) {
            row.take(targetSize)
        } else {
            row + List(targetSize - row.size) { "" }
        }
    }
}
