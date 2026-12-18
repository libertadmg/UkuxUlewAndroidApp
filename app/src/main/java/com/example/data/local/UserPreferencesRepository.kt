package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ukuxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ukux_ulew_preferences"
)

enum class ThemeMode(val key: String, val label: String) {
    EDITORIAL("EDITORIAL", "Editorial"),
    LIGHT("LIGHT", "Claro"),
    DARK("DARK", "Oscuro");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: EDITORIAL
    }
}

enum class ActivityLevel(val key: String, val label: String) {
    SUAVE("SUAVE", "Suave"),
    MODERADA("MODERADA", "Moderada"),
    ACTIVA("ACTIVA", "Activa");

    companion object {
        fun fromKey(key: String?): ActivityLevel =
            entries.firstOrNull { it.key == key } ?: MODERADA
    }
}

enum class SeasonPreference(val key: String, val label: String) {
    AUTO("AUTO", "Según fecha"),
    PRIMAVERA("PRIMAVERA", "Primavera"),
    VERANO("VERANO", "Verano"),
    OTONO("OTONO", "Otoño"),
    INVIERNO("INVIERNO", "Invierno");

    companion object {
        fun fromKey(key: String?): SeasonPreference =
            entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class ClimateLevel(val key: String, val label: String) {
    FRESCO("FRESCO", "Fresco"),
    TEMPLADO("TEMPLADO", "Templado"),
    CALIDO("CALIDO", "Cálido");

    companion object {
        fun fromKey(key: String?): ClimateLevel =
            entries.firstOrNull { it.key == key } ?: TEMPLADO
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.EDITORIAL,
    val wakeUpMinutes: Int = 420, // 07:00
    val activityLevel: ActivityLevel = ActivityLevel.MODERADA,
    val seasonPreference: SeasonPreference = SeasonPreference.AUTO,
    val weightKg: Int = 66,
    val climateLevel: ClimateLevel = ClimateLevel.TEMPLADO,
    val hapticsEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WAKE_UP_MINUTES = intPreferencesKey("wake_up_minutes")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val SEASON_PREF = stringPreferencesKey("season_pref")
        val WEIGHT_KG = intPreferencesKey("weight_kg")
        val CLIMATE_LEVEL = stringPreferencesKey("climate_level")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.ukuxDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            wakeUpMinutes = prefs[Keys.WAKE_UP_MINUTES] ?: 420,
            activityLevel = ActivityLevel.fromKey(prefs[Keys.ACTIVITY_LEVEL]),
            seasonPreference = SeasonPreference.fromKey(prefs[Keys.SEASON_PREF]),
            weightKg = prefs[Keys.WEIGHT_KG] ?: 66,
            climateLevel = ClimateLevel.fromKey(prefs[Keys.CLIMATE_LEVEL]),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.ukuxDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setRhythmProfile(
        wakeUpMinutes: Int,
        activityLevel: ActivityLevel,
        seasonPreference: SeasonPreference
    ) {
        context.ukuxDataStore.edit {
            it[Keys.WAKE_UP_MINUTES] = wakeUpMinutes
            it[Keys.ACTIVITY_LEVEL] = activityLevel.key
            it[Keys.SEASON_PREF] = seasonPreference.key
        }
    }

    suspend fun setHydrationDefaults(weightKg: Int, climateLevel: ClimateLevel) {
        context.ukuxDataStore.edit {
            it[Keys.WEIGHT_KG] = weightKg
            it[Keys.CLIMATE_LEVEL] = climateLevel.key
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.ukuxDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun resetAll() {
        context.ukuxDataStore.edit { it.clear() }
    }
}
