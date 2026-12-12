package com.example.data.importer

import com.example.data.local.VoterEntity
import com.example.util.BengaliTextUtils

enum class VoterField(val labelBn: String) {
    VOTER_NAME("ভোটারের নাম *"),
    SERIAL_NUMBER("ক্রমিক নম্বর"),
    VOTER_NUMBER("ভোটার নম্বর"),
    FATHER_NAME("পিতার নাম"),
    MOTHER_NAME("মাতার নাম"),
    VILLAGE("গ্রাম / পাড়া"),
    HOUSE_NAME("বাড়ির নাম"),
    WARD("ওয়ার্ড"),
    GENDER("লিঙ্গ"),
    DATE_OF_BIRTH("জন্ম তারিখ (বৈধভাবে থাকলে)"),
    IGNORE("উপেক্ষা করুন")
}

data class ImportRowError(
    val rowNumber: Int,
    val reason: String
)

data class ImportPreviewResult(
    val validVoters: List<VoterEntity>,
    val duplicateInFileCount: Int,
    val duplicateExistingCount: Int,
    val errors: List<ImportRowError>,
    val totalDataRows: Int,
    val blockedSensitiveColumns: List<String>
)

object ImportValidator {

    private val blockedSensitiveKeywords = listOf(
        "nid", "national id", "national_id", "smart card", "smartcard",
        "জাতীয় পরিচয়", "এনআইডি", "স্মার্ট কার্ড"
    )

    fun isBlockedSensitiveHeader(header: String): Boolean {
        val norm = BengaliTextUtils.normalizeForMatch(header)
        return blockedSensitiveKeywords.any { norm.contains(it) }
    }

    fun autoDetectMappings(headers: List<String>): Map<Int, VoterField> {
        val usedFields = mutableSetOf<VoterField>()
        val result = mutableMapOf<Int, VoterField>()

        headers.forEachIndexed { index, rawHeader ->
            if (isBlockedSensitiveHeader(rawHeader)) {
                result[index] = VoterField.IGNORE
                return@forEachIndexed
            }

            val h = BengaliTextUtils.normalizeForMatch(rawHeader)
            val detected = when {
                h.contains("পিতার") || h.contains("পিতা") || h.contains("father") -> VoterField.FATHER_NAME
                h.contains("মাতার") || h.contains("মাতা") || h.contains("mother") -> VoterField.MOTHER_NAME
                h.contains("ভোটার নম্বর") || h.contains("ভোটার নং") || h.contains("voter no") || h.contains("voter_no") || h.contains("voter number") || h.contains("voter_id") -> VoterField.VOTER_NUMBER
                h.contains("ক্রমিক") || h.contains("serial") || h == "sl" || h == "sl no" || h == "no" -> VoterField.SERIAL_NUMBER
                h.contains("ভোটারের নাম") || h.contains("ভোটার নাম") || h == "নাম" || h == "name" || h.contains("voter name") -> VoterField.VOTER_NAME
                h.contains("গ্রাম") || h.contains("পাড়া") || h.contains("মহল্লা") || h.contains("village") -> VoterField.VILLAGE
                h.contains("বাড়ি") || h.contains("বাড়ী") || h.contains("house") || h.contains("holding") -> VoterField.HOUSE_NAME
                h.contains("ওয়ার্ড") || h.contains("ward") -> VoterField.WARD
                h.contains("লিঙ্গ") || h.contains("gender") || h == "sex" -> VoterField.GENDER
                h.contains("জন্ম") || h.contains("dob") || h.contains("birth") -> VoterField.DATE_OF_BIRTH
                else -> VoterField.IGNORE
            }

            if (detected != VoterField.IGNORE && !usedFields.contains(detected)) {
                result[index] = detected
                usedFields.add(detected)
            } else {
                result[index] = VoterField.IGNORE
            }
        }
        return result
    }

    fun validateAndBuildPreview(
        table: ParsedImportTable,
        mappings: Map<Int, VoterField>,
        existingDedupeKeys: Set<String>,
        sourceLabel: String
    ): ImportPreviewResult {
        val blockedCols = table.headers.filter { isBlockedSensitiveHeader(it) }
        val validList = mutableListOf<VoterEntity>()
        val errors = mutableListOf<ImportRowError>()
        val seenInFile = HashSet<String>()
        var dupInFile = 0
        var dupExisting = 0

        val now = System.currentTimeMillis()
        val hasNameMapping = mappings.values.any { it == VoterField.VOTER_NAME }
        if (!hasNameMapping) {
            return ImportPreviewResult(
                validVoters = emptyList(),
                duplicateInFileCount = 0,
                duplicateExistingCount = 0,
                errors = listOf(ImportRowError(0, "অন্তত একটি কলামকে 'ভোটারের নাম *' হিসেবে নির্ধারণ করুন।")),
                totalDataRows = table.rows.size,
                blockedSensitiveColumns = blockedCols
            )
        }

        table.rows.forEachIndexed { rowIdx, row ->
            val excelRowNumber = rowIdx + 2 // 1-indexed + header
            var serialNumber = ""
            var voterNumber = ""
            var voterName = ""
            var fatherName = ""
            var motherName = ""
            var village = ""
            var houseName = ""
            var ward = "২"
            var gender = ""
            var dob = ""

            mappings.forEach { (colIdx, field) ->
                val raw = row.getOrNull(colIdx)?.let { BengaliTextUtils.normalizeUnicode(it) }.orEmpty()
                if (raw.isBlank() || field == VoterField.IGNORE) return@forEach
                when (field) {
                    VoterField.VOTER_NAME -> voterName = raw
                    VoterField.SERIAL_NUMBER -> serialNumber = raw
                    VoterField.VOTER_NUMBER -> voterNumber = raw
                    VoterField.FATHER_NAME -> fatherName = raw
                    VoterField.MOTHER_NAME -> motherName = raw
                    VoterField.VILLAGE -> village = raw
                    VoterField.HOUSE_NAME -> houseName = raw
                    VoterField.WARD -> ward = raw
                    VoterField.GENDER -> gender = BengaliTextUtils.normalizeGender(raw)
                    VoterField.DATE_OF_BIRTH -> dob = raw
                    VoterField.IGNORE -> Unit
                }
            }

            if (voterName.isBlank()) {
                errors.add(ImportRowError(excelRowNumber, "ভোটারের নাম অনুপস্থিত বা খালি।"))
                return@forEachIndexed
            }

            if (voterName.length < 2) {
                errors.add(ImportRowError(excelRowNumber, "ভোটারের নাম ('$voterName') অত্যন্ত সংক্ষিপ্ত বা অবৈধ।"))
                return@forEachIndexed
            }

            val dedupeKey = buildDedupeKey(
                serialNumber = serialNumber,
                voterNumber = voterNumber,
                voterName = voterName,
                village = village
            )

            if (!seenInFile.add(dedupeKey)) {
                dupInFile++
                return@forEachIndexed
            }

            if (existingDedupeKeys.contains(dedupeKey)) {
                dupExisting++
            }

            validList.add(
                VoterEntity(
                    serialNumber = serialNumber.ifBlank { BengaliTextUtils.toBengaliNumber(rowIdx + 1) },
                    voterNumber = voterNumber,
                    voterName = voterName,
                    fatherName = fatherName,
                    motherName = motherName,
                    village = village,
                    houseName = houseName,
                    ward = ward.ifBlank { "২" },
                    unionName = "আতাবহ",
                    upazila = "কালিয়াকৈর",
                    district = "গাজীপুর",
                    gender = gender,
                    dateOfBirth = dob,
                    sourceLabel = sourceLabel.ifBlank { table.fileName },
                    isSyntheticSample = false,
                    isBookmarked = false,
                    importedAt = now,
                    dedupeKey = dedupeKey
                )
            )
        }

        return ImportPreviewResult(
            validVoters = validList,
            duplicateInFileCount = dupInFile,
            duplicateExistingCount = dupExisting,
            errors = errors,
            totalDataRows = table.rows.size,
            blockedSensitiveColumns = blockedCols
        )
    }

    fun buildDedupeKey(
        serialNumber: String,
        voterNumber: String,
        voterName: String,
        village: String
    ): String {
        val vn = BengaliTextUtils.normalizeForMatch(voterNumber)
        if (vn.isNotBlank()) {
            return "vn_$vn"
        }
        val sn = BengaliTextUtils.normalizeForMatch(serialNumber)
        val nm = BengaliTextUtils.normalizeForMatch(voterName)
        val vl = BengaliTextUtils.normalizeForMatch(village)
        return "sn_${sn}_${nm}_$vl"
    }
}
