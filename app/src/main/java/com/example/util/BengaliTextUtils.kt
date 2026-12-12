package com.example.util

import java.text.Normalizer

object BengaliTextUtils {
    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun normalizeUnicode(input: String): String {
        val trimmed = input.trim().replace(Regex("\\s+"), " ")
        return Normalizer.normalize(trimmed, Normalizer.Form.NFC)
    }

    fun toEnglishDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = bengaliDigits.indexOf(ch)
            sb.append(if (idx >= 0) ('0' + idx) else ch)
        }
        return sb.toString()
    }

    fun toBengaliDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliNumber(number: Int): String = toBengaliDigits(number.toString())

    fun normalizeForMatch(input: String): String {
        return toEnglishDigits(normalizeUnicode(input)).lowercase()
    }

    fun containsNormalized(haystack: String, needle: String): Boolean {
        if (needle.isBlank()) return true
        return normalizeForMatch(haystack).contains(normalizeForMatch(needle))
    }

    fun normalizeGender(raw: String): String {
        val norm = normalizeForMatch(raw)
        return when {
            norm.isBlank() -> ""
            norm.contains("পুরুষ") || norm == "m" || norm == "male" || norm == "পুরু" -> "পুরুষ"
            norm.contains("মহিলা") || norm.contains("নারী") || norm == "f" || norm == "female" -> "মহিলা"
            norm.contains("অন্যান্য") || norm.contains("তৃতীয়") || norm.contains("other") -> "অন্যান্য"
            else -> normalizeUnicode(raw)
        }
    }

    fun maskDob(dob: String): String {
        if (dob.isBlank()) return ""
        return "••••-••-•• (সুরক্ষিত)"
    }

    fun maskName(value: String): String {
        if (value.isBlank()) return ""
        return "•••••••• (অনুমোদন প্রয়োজন)"
    }
}
