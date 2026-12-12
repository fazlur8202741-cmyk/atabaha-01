package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoterDao {
    @Query("SELECT * FROM voters ORDER BY CAST(serialNumber AS INTEGER) ASC, id ASC")
    fun observeAllVoters(): Flow<List<VoterEntity>>

    @Query("SELECT * FROM voters WHERE id = :id LIMIT 1")
    fun observeVoterById(id: Long): Flow<VoterEntity?>

    @Query("SELECT * FROM voters WHERE isBookmarked = 1 ORDER BY voterName ASC")
    fun observeBookmarkedVoters(): Flow<List<VoterEntity>>

    @Query("SELECT COUNT(*) FROM voters")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM voters WHERE gender = 'পুরুষ'")
    fun observeMaleCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM voters WHERE gender = 'মহিলা'")
    fun observeFemaleCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM voters WHERE isSyntheticSample = 1")
    fun observeSyntheticCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM voters WHERE isBookmarked = 1")
    fun observeBookmarkCount(): Flow<Int>

    @Query("SELECT DISTINCT village FROM voters WHERE village != '' ORDER BY village ASC")
    fun observeDistinctVillages(): Flow<List<String>>

    @Query("SELECT DISTINCT ward FROM voters WHERE ward != '' ORDER BY ward ASC")
    fun observeDistinctWards(): Flow<List<String>>

    @Query("SELECT * FROM voters")
    suspend fun getAllVotersSnapshot(): List<VoterEntity>

    @Query("SELECT dedupeKey FROM voters")
    suspend fun getAllDedupeKeys(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReplace(voters: List<VoterEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(voters: List<VoterEntity>): List<Long>

    @Query("UPDATE voters SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("DELETE FROM voters WHERE isSyntheticSample = 1")
    suspend fun deleteSyntheticSamples()

    @Query("DELETE FROM voters")
    suspend fun deleteAllVoters()
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 50")
    fun observeHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

@Dao
interface ImportLogDao {
    @Query("SELECT * FROM import_logs ORDER BY importedAt DESC LIMIT 1")
    fun observeLatestImport(): Flow<ImportLogEntity?>

    @Query("SELECT * FROM import_logs ORDER BY importedAt DESC")
    fun observeAllImports(): Flow<List<ImportLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ImportLogEntity)

    @Query("DELETE FROM import_logs")
    suspend fun clearAll()
}
