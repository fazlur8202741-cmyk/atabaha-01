package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "voters",
    indices = [
        Index(value = ["voterNumber"]),
        Index(value = ["serialNumber"]),
        Index(value = ["voterName"]),
        Index(value = ["village"]),
        Index(value = ["dedupeKey"], unique = true)
    ]
)
data class VoterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serialNumber: String,
    val voterNumber: String,
    val voterName: String,
    val fatherName: String,
    val motherName: String,
    val village: String,
    val houseName: String,
    val ward: String,
    val unionName: String = "আতাবহ",
    val upazila: String = "কালিয়াকৈর",
    val district: String = "গাজীপুর",
    val gender: String,
    val dateOfBirth: String,
    val sourceLabel: String,
    val isSyntheticSample: Boolean = false,
    val isBookmarked: Boolean = false,
    val importedAt: Long = System.currentTimeMillis(),
    val dedupeKey: String
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displaySummary: String,
    val keyword: String,
    val wardFilter: String,
    val genderFilter: String,
    val villageFilter: String,
    val resultCount: Int,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "import_logs")
data class ImportLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val fileFormat: String,
    val totalRows: Int,
    val importedRows: Int,
    val duplicateRows: Int,
    val errorRows: Int,
    val isSyntheticSample: Boolean = false,
    val importedAt: Long = System.currentTimeMillis()
)
