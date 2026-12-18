package com.example.data.repository

import com.example.data.local.ActivityLevel
import com.example.data.local.ApothecaryItem
import com.example.data.local.ClimateLevel
import com.example.data.local.GlossaryEntry
import com.example.data.local.SeasonPreference
import com.example.data.local.StaticContentRepository
import com.example.data.local.ThemeMode
import com.example.data.local.UkuxDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.entity.AgniLogEntity
import com.example.data.local.entity.ApothecaryFavoriteEntity
import com.example.data.local.entity.HydrationRecordEntity
import com.example.data.local.entity.RhythmSnapshotEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UkuxRepository(
    private val database: UkuxDatabase,
    private val preferencesRepository: UserPreferencesRepository,
    private val staticContentRepository: StaticContentRepository
) {
    val preferencesFlow: Flow<UserPreferences> = preferencesRepository.preferencesFlow
    val agniLogsFlow: Flow<List<AgniLogEntity>> = database.agniLogDao().observeAll()
    val latestRhythmFlow: Flow<RhythmSnapshotEntity?> = database.rhythmDao().observeLatest()
    val favoriteIdsFlow: Flow<List<String>> = database.apothecaryFavoriteDao().observeFavoriteIds()

    fun observeTodayHydration(dateKey: String): Flow<HydrationRecordEntity?> =
        database.hydrationDao().observeForDate(dateKey)

    suspend fun loadApothecary(): List<ApothecaryItem> = staticContentRepository.loadApothecary()
    suspend fun loadGlossary(): List<GlossaryEntry> = staticContentRepository.loadGlossary()

    suspend fun setThemeMode(mode: ThemeMode) = preferencesRepository.setThemeMode(mode)

    suspend fun setHapticsEnabled(enabled: Boolean) = preferencesRepository.setHapticsEnabled(enabled)

    suspend fun saveRhythmProfile(
        wakeUpMinutes: Int,
        activityLevel: ActivityLevel,
        seasonPreference: SeasonPreference,
        snapshot: RhythmSnapshotEntity
    ) {
        preferencesRepository.setRhythmProfile(wakeUpMinutes, activityLevel, seasonPreference)
        database.rhythmDao().insert(snapshot)
    }

    suspend fun saveHydrationRecord(
        weightKg: Int,
        climateLevel: ClimateLevel,
        record: HydrationRecordEntity
    ) {
        preferencesRepository.setHydrationDefaults(weightKg, climateLevel)
        database.hydrationDao().insert(record)
    }

    suspend fun addAgniLog(log: AgniLogEntity) {
        database.agniLogDao().insert(log)
    }

    suspend fun deleteAgniLog(id: Long) {
        database.agniLogDao().deleteById(id)
    }

    suspend fun toggleApothecaryFavorite(itemId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            database.apothecaryFavoriteDao().removeFavorite(itemId)
        } else {
            database.apothecaryFavoriteDao().addFavorite(ApothecaryFavoriteEntity(itemId = itemId))
        }
    }

    suspend fun exportLocalBackupJson(): String = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.getSnapshot()
        val agniLogs = database.agniLogDao().getAllOnce()
        val rhythms = database.rhythmDao().getAllOnce()
        val hydrations = database.hydrationDao().getAllOnce()
        val favorites = database.apothecaryFavoriteDao().getAllOnce()

        val root = JSONObject().apply {
            put("app", "Ukux Ulew")
            put("schemaVersion", 1)
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()))
            put("privacyNote", "Respaldo local generado en tu dispositivo. Sin cuentas ni servidores.")

            put("preferences", JSONObject().apply {
                put("themeMode", prefs.themeMode.key)
                put("wakeUpMinutes", prefs.wakeUpMinutes)
                put("activityLevel", prefs.activityLevel.key)
                put("seasonPreference", prefs.seasonPreference.key)
                put("weightKg", prefs.weightKg)
                put("climateLevel", prefs.climateLevel.key)
                put("hapticsEnabled", prefs.hapticsEnabled)
            })

            put("agniLogs", JSONArray().apply {
                agniLogs.forEach { log ->
                    put(JSONObject().apply {
                        put("id", log.id)
                        put("timestamp", log.timestamp)
                        put("dateKey", log.dateKey)
                        put("mealWindow", log.mealWindow)
                        put("sensations", log.sensations)
                        put("sleepQuality", log.sleepQuality)
                        put("serenityLevel", log.serenityLevel)
                        if (log.dinnerHour != null) put("dinnerHour", log.dinnerHour)
                        put("notes", log.notes)
                    })
                }
            })

            put("rhythmSnapshots", JSONArray().apply {
                rhythms.forEach { r ->
                    put(JSONObject().apply {
                        put("timestamp", r.timestamp)
                        put("wakeUpMinutes", r.wakeUpMinutes)
                        put("activityLevel", r.activityLevel)
                        put("season", r.season)
                        put("lightWindow", r.lightWindow)
                        put("agniPeakWindow", r.agniPeakWindow)
                        put("lightDinnerWindow", r.lightDinnerWindow)
                        put("windDownWindow", r.windDownWindow)
                    })
                }
            })

            put("hydrationRecords", JSONArray().apply {
                hydrations.forEach { h ->
                    put(JSONObject().apply {
                        put("dateKey", h.dateKey)
                        put("weightKg", h.weightKg)
                        put("climate", h.climate)
                        put("movementLevel", h.movementLevel)
                        put("totalMl", h.totalMl)
                        put("warmWaterMl", h.warmWaterMl)
                        put("infusionMl", h.infusionMl)
                        put("glassesConsumed", h.glassesConsumed)
                    })
                }
            })

            put("apothecaryFavorites", JSONArray().apply {
                favorites.forEach { put(it.itemId) }
            })
        }

        root.toString(2)
    }

    suspend fun clearAllLocalData() = withContext(Dispatchers.IO) {
        database.agniLogDao().clearAll()
        database.rhythmDao().clearAll()
        database.hydrationDao().clearAll()
        database.apothecaryFavoriteDao().clearAll()
        preferencesRepository.resetAll()
    }
}
