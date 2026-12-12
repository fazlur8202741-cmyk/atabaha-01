package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.ImportLogEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SecurityPreferences
import com.example.data.local.SecuritySettings
import com.example.data.local.VoterEntity
import com.example.util.BengaliTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter

enum class DuplicatePolicy {
    SKIP,
    REPLACE
}

data class ImportProgress(
    val processed: Int,
    val total: Int,
    val message: String
)

data class SearchFilterCriteria(
    val keyword: String = "",
    val voterName: String = "",
    val voterNumber: String = "",
    val serialNumber: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val village: String = "",
    val houseName: String = "",
    val ward: String = "",
    val gender: String = "",
    val dateOfBirth: String = ""
) {
    fun hasAnyCriteria(): Boolean {
        return keyword.isNotBlank() ||
            voterName.isNotBlank() ||
            voterNumber.isNotBlank() ||
            serialNumber.isNotBlank() ||
            fatherName.isNotBlank() ||
            motherName.isNotBlank() ||
            village.isNotBlank() ||
            houseName.isNotBlank() ||
            ward.isNotBlank() ||
            gender.isNotBlank() ||
            dateOfBirth.isNotBlank()
    }
}

class VoterRepository(private val context: Context) {
    private val database = AppDatabase.getInstance(context)
    private val voterDao = database.voterDao()
    private val historyDao = database.searchHistoryDao()
    private val importLogDao = database.importLogDao()
    val securityPreferences = SecurityPreferences(context)

    val allVoters: Flow<List<VoterEntity>> = voterDao.observeAllVoters()
    val bookmarkedVoters: Flow<List<VoterEntity>> = voterDao.observeBookmarkedVoters()
    val totalCount: Flow<Int> = voterDao.observeTotalCount()
    val maleCount: Flow<Int> = voterDao.observeMaleCount()
    val femaleCount: Flow<Int> = voterDao.observeFemaleCount()
    val syntheticCount: Flow<Int> = voterDao.observeSyntheticCount()
    val bookmarkCount: Flow<Int> = voterDao.observeBookmarkCount()
    val distinctVillages: Flow<List<String>> = voterDao.observeDistinctVillages()
    val distinctWards: Flow<List<String>> = voterDao.observeDistinctWards()
    val latestImport: Flow<ImportLogEntity?> = importLogDao.observeLatestImport()
    val importLogs: Flow<List<ImportLogEntity>> = importLogDao.observeAllImports()
    val searchHistory: Flow<List<SearchHistoryEntity>> = historyDao.observeHistory()
    val securitySettings: Flow<SecuritySettings> = securityPreferences.settingsFlow

    fun observeVoterById(id: Long): Flow<VoterEntity?> = voterDao.observeVoterById(id)

    suspend fun toggleBookmark(id: Long, currentState: Boolean) {
        voterDao.setBookmarked(id, !currentState)
    }

    suspend fun getExistingDedupeKeys(): Set<String> = withContext(Dispatchers.IO) {
        voterDao.getAllDedupeKeys().toHashSet()
    }

    fun filterVoters(
        voters: List<VoterEntity>,
        criteria: SearchFilterCriteria,
        allowDobSearch: Boolean
    ): List<VoterEntity> {
        if (!criteria.hasAnyCriteria()) return voters
        return voters.filter { voter ->
            val keywordMatch = if (criteria.keyword.isBlank()) {
                true
            } else {
                val q = criteria.keyword
                BengaliTextUtils.containsNormalized(voter.voterName, q) ||
                    BengaliTextUtils.containsNormalized(voter.voterNumber, q) ||
                    BengaliTextUtils.containsNormalized(voter.serialNumber, q) ||
                    BengaliTextUtils.containsNormalized(voter.village, q) ||
                    BengaliTextUtils.containsNormalized(voter.houseName, q) ||
                    BengaliTextUtils.containsNormalized(voter.fatherName, q) ||
                    BengaliTextUtils.containsNormalized(voter.motherName, q)
            }

            val nameMatch = BengaliTextUtils.containsNormalized(voter.voterName, criteria.voterName)
            val voterNoMatch = BengaliTextUtils.containsNormalized(voter.voterNumber, criteria.voterNumber)
            val serialMatch = if (criteria.serialNumber.isBlank()) {
                true
            } else {
                val target = BengaliTextUtils.normalizeForMatch(criteria.serialNumber)
                val actual = BengaliTextUtils.normalizeForMatch(voter.serialNumber)
                actual == target || actual.contains(target)
            }
            val fatherMatch = BengaliTextUtils.containsNormalized(voter.fatherName, criteria.fatherName)
            val motherMatch = BengaliTextUtils.containsNormalized(voter.motherName, criteria.motherName)
            val villageMatch = BengaliTextUtils.containsNormalized(voter.village, criteria.village)
            val houseMatch = BengaliTextUtils.containsNormalized(voter.houseName, criteria.houseName)
            val wardMatch = if (criteria.ward.isBlank()) {
                true
            } else {
                BengaliTextUtils.normalizeForMatch(voter.ward) ==
                    BengaliTextUtils.normalizeForMatch(criteria.ward) ||
                    BengaliTextUtils.containsNormalized(voter.ward, criteria.ward)
            }
            val genderMatch = if (criteria.gender.isBlank()) {
                true
            } else {
                BengaliTextUtils.normalizeGender(voter.gender) ==
                    BengaliTextUtils.normalizeGender(criteria.gender)
            }
            val dobMatch = if (!allowDobSearch || criteria.dateOfBirth.isBlank()) {
                true
            } else {
                BengaliTextUtils.containsNormalized(voter.dateOfBirth, criteria.dateOfBirth)
            }

            keywordMatch && nameMatch && voterNoMatch && serialMatch &&
                fatherMatch && motherMatch && villageMatch && houseMatch &&
                wardMatch && genderMatch && dobMatch
        }
    }

    suspend fun recordSearch(criteria: SearchFilterCriteria, resultCount: Int) {
        if (!criteria.hasAnyCriteria()) return
        securityPreferences.incrementSearchStats()

        // Privacy rule: Do NOT store sensitive DOB or parent-name query details in Search History.
        val summaryParts = buildList {
            if (criteria.keyword.isNotBlank()) add(criteria.keyword.trim())
            if (criteria.voterName.isNotBlank()) add("নাম: ${criteria.voterName.trim()}")
            if (criteria.serialNumber.isNotBlank()) add("ক্রমিক: ${criteria.serialNumber.trim()}")
            if (criteria.voterNumber.isNotBlank()) add("ভোটার নং: ${criteria.voterNumber.trim()}")
            if (criteria.village.isNotBlank()) add("গ্রাম: ${criteria.village.trim()}")
            if (criteria.houseName.isNotBlank()) add("বাড়ি: ${criteria.houseName.trim()}")
            if (criteria.ward.isNotBlank()) add("ওয়ার্ড: ${criteria.ward.trim()}")
            if (criteria.gender.isNotBlank()) add("লিঙ্গ: ${criteria.gender.trim()}")
            if (criteria.fatherName.isNotBlank() || criteria.motherName.isNotBlank() || criteria.dateOfBirth.isNotBlank()) {
                add("সংরক্ষিত ফিল্টার ব্যবহৃত")
            }
        }
        val summary = summaryParts.joinToString(" • ").ifBlank { "উন্নত অনুসন্ধান" }
        historyDao.insert(
            SearchHistoryEntity(
                displaySummary = summary,
                keyword = criteria.keyword.trim(),
                wardFilter = criteria.ward.trim(),
                genderFilter = criteria.gender.trim(),
                villageFilter = criteria.village.trim(),
                resultCount = resultCount
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearSearchHistory() {
        historyDao.clearAll()
    }

    suspend fun saveImportedVoters(
        voters: List<VoterEntity>,
        fileName: String,
        fileFormat: String,
        totalParsedRows: Int,
        duplicateCountInFile: Int,
        errorCount: Int,
        duplicatePolicy: DuplicatePolicy,
        isSyntheticSample: Boolean = false,
        onProgress: (ImportProgress) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        if (voters.isEmpty()) {
            importLogDao.insert(
                ImportLogEntity(
                    fileName = fileName,
                    fileFormat = fileFormat,
                    totalRows = totalParsedRows,
                    importedRows = 0,
                    duplicateRows = duplicateCountInFile,
                    errorRows = errorCount,
                    isSyntheticSample = isSyntheticSample
                )
            )
            return@withContext 0
        }

        val chunkSize = 200
        var savedCount = 0
        var skippedExisting = 0
        val existingKeys = voterDao.getAllDedupeKeys().toHashSet()

        voters.chunked(chunkSize).forEachIndexed { index, chunk ->
            val currentProcessed = (index * chunkSize).coerceAtMost(voters.size)
            onProgress(
                ImportProgress(
                    processed = currentProcessed,
                    total = voters.size,
                    message = "স্থানীয় ডাটাবেসে সংরক্ষণ চলছে..."
                )
            )

            when (duplicatePolicy) {
                DuplicatePolicy.SKIP -> {
                    val insertedIds = voterDao.insertAllIgnore(chunk)
                    val inserted = insertedIds.count { it != -1L }
                    savedCount += inserted
                    skippedExisting += (chunk.size - inserted)
                }
                DuplicatePolicy.REPLACE -> {
                    val alreadyPresent = chunk.count { existingKeys.contains(it.dedupeKey) }
                    voterDao.insertAllReplace(chunk)
                    savedCount += chunk.size
                    skippedExisting += alreadyPresent
                }
            }
        }

        onProgress(
            ImportProgress(
                processed = voters.size,
                total = voters.size,
                message = "সংরক্ষণ সম্পন্ন হয়েছে"
            )
        )

        importLogDao.insert(
            ImportLogEntity(
                fileName = fileName,
                fileFormat = fileFormat,
                totalRows = totalParsedRows,
                importedRows = savedCount,
                duplicateRows = duplicateCountInFile + if (duplicatePolicy == DuplicatePolicy.SKIP) skippedExisting else 0,
                errorRows = errorCount,
                isSyntheticSample = isSyntheticSample
            )
        )
        savedCount
    }

    suspend fun loadSyntheticTestDataset(): Int = withContext(Dispatchers.IO) {
        // Clearly labeled fictional synthetic dataset strictly for offline UI & search testing.
        val now = System.currentTimeMillis()
        val syntheticRows = listOf(
            Triple("১", "পরীক্ষামূলক ভোটার ১ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ১", "নমুনা মাতা ১", "আতাবহ পূর্বপাড়া (নমুনা)", "তালুকদার বাড়ি (নমুনা)", "1986-04-12"),
            Triple("২", "পরীক্ষামূলক ভোটার ২ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ২", "নমুনা মাতা ২", "আতাবহ পূর্বপাড়া (নমুনা)", "তালুকদার বাড়ি (নমুনা)", "1991-09-21"),
            Triple("৩", "পরীক্ষামূলক ভোটার ৩ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ৩", "নমুনা মাতা ৩", "আতাবহ মধ্যপাড়া (নমুনা)", "সরকার বাড়ি (নমুনা)", "1979-02-15"),
            Triple("৪", "পরীক্ষামূলক ভোটার ৪ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ৪", "নমুনা মাতা ৪", "আতাবহ মধ্যপাড়া (নমুনা)", "সরকার বাড়ি (নমুনা)", "1984-11-03"),
            Triple("৫", "পরীক্ষামূলক ভোটার ৫ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ৫", "নমুনা মাতা ৫", "আতাবহ পশ্চিমপাড়া (নমুনা)", "মোল্লা বাড়ি (নমুনা)", "1995-07-18"),
            Triple("৬", "পরীক্ষামূলক ভোটার ৬ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ৬", "নমুনা মাতা ৬", "আতাবহ পশ্চিমপাড়া (নমুনা)", "মোল্লা বাড়ি (নমুনা)", "1998-01-29"),
            Triple("৭", "পরীক্ষামূলক ভোটার ৭ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ৭", "নমুনা মাতা ৭", "আতাবহ উত্তরপাড়া (নমুনা)", "চৌধুরী বাড়ি (নমুনা)", "1972-06-10"),
            Triple("৮", "পরীক্ষামূলক ভোটার ৮ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ৮", "নমুনা মাতা ৮", "আতাবহ উত্তরপাড়া (নমুনা)", "চৌধুরী বাড়ি (নমুনা)", "1976-08-14"),
            Triple("৯", "পরীক্ষামূলক ভোটার ৯ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ৯", "নমুনা মাতা ৯", "আতাবহ বাজার এলাকা (নমুনা)", "মৃধা বাড়ি (নমুনা)", "2001-03-05"),
            Triple("১০", "পরীক্ষামূলক ভোটার ১০ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ১০", "নমুনা মাতা ১০", "আতাবহ বাজার এলাকা (নমুনা)", "মৃধা বাড়ি (নমুনা)", "2002-12-22"),
            Triple("১১", "পরীক্ষামূলক ভোটার ১১ (কাল্পনিক)", "পুরুষ") to listOf("নমুনা পিতা ১১", "নমুনা মাতা ১১", "আতাবহ দক্ষিণপাড়া (নমুনা)", "ভূঁইয়া বাড়ি (নমুনা)", "1988-05-19"),
            Triple("১২", "পরীক্ষামূলক ভোটার ১২ (কাল্পনিক)", "মহিলা") to listOf("নমুনা পিতা ১২", "নমুনা মাতা ১২", "আতাবহ দক্ষিণপাড়া (নমুনা)", "ভূঁইয়া বাড়ি (নমুনা)", "1993-10-08")
        ).mapIndexed { index, (core, extra) ->
            val (serialBn, name, gender) = core
            val sampleCode = "TEST-W2-${(index + 1).toString().padStart(4, '0')}"
            VoterEntity(
                serialNumber = serialBn,
                voterNumber = sampleCode,
                voterName = name,
                fatherName = extra[0],
                motherName = extra[1],
                village = extra[2],
                houseName = extra[3],
                ward = "২",
                unionName = "আতাবহ",
                upazila = "কালিয়াকৈর",
                district = "গাজীপুর",
                gender = gender,
                dateOfBirth = extra[4],
                sourceLabel = "কাল্পনিক পরীক্ষামূলক ডেটা (শুধুমাত্র পরীক্ষার জন্য)",
                isSyntheticSample = true,
                isBookmarked = false,
                importedAt = now,
                dedupeKey = "sample_${sampleCode.lowercase()}"
            )
        }

        saveImportedVoters(
            voters = syntheticRows,
            fileName = "কাল্পনিক_নমুনা_ওয়ার্ড২.sample",
            fileFormat = "SAMPLE",
            totalParsedRows = syntheticRows.size,
            duplicateCountInFile = 0,
            errorCount = 0,
            duplicatePolicy = DuplicatePolicy.REPLACE,
            isSyntheticSample = true
        )
    }

    suspend fun removeSyntheticSamples() = withContext(Dispatchers.IO) {
        voterDao.deleteSyntheticSamples()
    }

    suspend fun exportBackupToUri(uri: Uri, asCsv: Boolean): Int = withContext(Dispatchers.IO) {
        val all = voterDao.getAllVotersSnapshot()
        context.contentResolver.openOutputStream(uri)?.use { out ->
            BufferedWriter(OutputStreamWriter(out, Charsets.UTF_8)).use { writer ->
                if (asCsv) {
                    // UTF-8 BOM for Excel Bengali compatibility
                    writer.write("\uFEFF")
                    writer.write("ক্রমিক,ভোটার নম্বর,ভোটারের নাম,পিতার নাম,মাতার নাম,গ্রাম,বাড়ির নাম,ওয়ার্ড,ইউনিয়ন,উপজেলা,জেলা,লিঙ্গ,জন্ম তারিখ,উৎস\n")
                    for (v in all) {
                        val row = listOf(
                            v.serialNumber,
                            v.voterNumber,
                            v.voterName,
                            v.fatherName,
                            v.motherName,
                            v.village,
                            v.houseName,
                            v.ward,
                            v.unionName,
                            v.upazila,
                            v.district,
                            v.gender,
                            v.dateOfBirth,
                            v.sourceLabel
                        ).joinToString(",") { escapeCsv(it) }
                        writer.write(row)
                        writer.write("\n")
                    }
                } else {
                    val root = JSONObject()
                    root.put("app", "Atabaha Ward 2 Voter Search")
                    root.put("exportedAt", System.currentTimeMillis())
                    root.put("recordCount", all.size)
                    val arr = JSONArray()
                    for (v in all) {
                        val obj = JSONObject()
                        obj.put("serialNumber", v.serialNumber)
                        obj.put("voterNumber", v.voterNumber)
                        obj.put("voterName", v.voterName)
                        obj.put("fatherName", v.fatherName)
                        obj.put("motherName", v.motherName)
                        obj.put("village", v.village)
                        obj.put("houseName", v.houseName)
                        obj.put("ward", v.ward)
                        obj.put("unionName", v.unionName)
                        obj.put("upazila", v.upazila)
                        obj.put("district", v.district)
                        obj.put("gender", v.gender)
                        obj.put("dateOfBirth", v.dateOfBirth)
                        obj.put("sourceLabel", v.sourceLabel)
                        obj.put("isSyntheticSample", v.isSyntheticSample)
                        obj.put("isBookmarked", v.isBookmarked)
                        arr.put(obj)
                    }
                    root.put("records", arr)
                    writer.write(root.toString(2))
                }
            }
        }
        all.size
    }

    suspend fun deleteAllVoterData() = withContext(Dispatchers.IO) {
        voterDao.deleteAllVoters()
        importLogDao.clearAll()
    }

    suspend fun wipeEverythingSecurely() = withContext(Dispatchers.IO) {
        voterDao.deleteAllVoters()
        historyDao.clearAll()
        importLogDao.clearAll()
        securityPreferences.resetAll()
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return if (clean.contains(',') || clean.contains('"') || clean.contains('\n')) {
            "\"$clean\""
        } else {
            clean
        }
    }
}
