package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agni_logs")
data class AgniLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
    val mealWindow: String,
    val sensations: String, // comma-separated qualitative sensations
    val sleepQuality: Int, // 1..5
    val serenityLevel: Int, // 1..5
    val dinnerHour: Float? = null, // e.g., 19.5f for 19:30, optional
    val notes: String = ""
)

@Entity(tableName = "rhythm_snapshots")
data class RhythmSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val wakeUpMinutes: Int,
    val activityLevel: String,
    val season: String,
    val lightWindow: String,
    val agniPeakWindow: String,
    val lightDinnerWindow: String,
    val windDownWindow: String
)

@Entity(tableName = "hydration_records")
data class HydrationRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
    val weightKg: Int,
    val climate: String,
    val movementLevel: String,
    val totalMl: Int,
    val warmWaterMl: Int,
    val infusionMl: Int,
    val glassesConsumed: Int = 0
)

@Entity(tableName = "apothecary_favorites")
data class ApothecaryFavoriteEntity(
    @PrimaryKey val itemId: String,
    val savedAt: Long = System.currentTimeMillis()
)
