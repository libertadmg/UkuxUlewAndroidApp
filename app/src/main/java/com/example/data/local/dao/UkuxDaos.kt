package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AgniLogEntity
import com.example.data.local.entity.ApothecaryFavoriteEntity
import com.example.data.local.entity.HydrationRecordEntity
import com.example.data.local.entity.RhythmSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgniLogDao {
    @Query("SELECT * FROM agni_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AgniLogEntity>>

    @Query("SELECT * FROM agni_logs ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<AgniLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AgniLogEntity): Long

    @Query("DELETE FROM agni_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM agni_logs")
    suspend fun clearAll()
}

@Dao
interface RhythmDao {
    @Query("SELECT * FROM rhythm_snapshots ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<RhythmSnapshotEntity?>

    @Query("SELECT * FROM rhythm_snapshots ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<RhythmSnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: RhythmSnapshotEntity): Long

    @Query("DELETE FROM rhythm_snapshots")
    suspend fun clearAll()
}

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_records WHERE dateKey = :dateKey ORDER BY timestamp DESC LIMIT 1")
    fun observeForDate(dateKey: String): Flow<HydrationRecordEntity?>

    @Query("SELECT * FROM hydration_records ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<HydrationRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: HydrationRecordEntity): Long

    @Query("DELETE FROM hydration_records")
    suspend fun clearAll()
}

@Dao
interface ApothecaryFavoriteDao {
    @Query("SELECT itemId FROM apothecary_favorites ORDER BY savedAt DESC")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT * FROM apothecary_favorites ORDER BY savedAt DESC")
    suspend fun getAllOnce(): List<ApothecaryFavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: ApothecaryFavoriteEntity)

    @Query("DELETE FROM apothecary_favorites WHERE itemId = :itemId")
    suspend fun removeFavorite(itemId: String)

    @Query("DELETE FROM apothecary_favorites")
    suspend fun clearAll()
}
