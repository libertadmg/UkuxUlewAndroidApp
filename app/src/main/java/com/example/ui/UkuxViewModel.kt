package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityLevel
import com.example.data.local.ApothecaryItem
import com.example.data.local.ClimateLevel
import com.example.data.local.GlossaryEntry
import com.example.data.local.PreparationType
import com.example.data.local.SeasonPreference
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.local.entity.AgniLogEntity
import com.example.data.local.entity.HydrationRecordEntity
import com.example.data.local.entity.RhythmSnapshotEntity
import com.example.data.repository.UkuxRepository
import com.example.domain.AgniPatternAnalyzer
import com.example.domain.AgniPatternSummary
import com.example.domain.CircadianCalculator
import com.example.domain.DailyRhythmPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TimerPreset(
    val title: String,
    val preparationType: PreparationType,
    val minutes: Int,
    val ratioHint: String
)

data class UkuxUiState(
    val preferences: UserPreferences = UserPreferences(),
    val dailyRhythmPlan: DailyRhythmPlan = CircadianCalculator.calculate(
        420,
        ActivityLevel.MODERADA,
        SeasonPreference.AUTO
    ),
    val agniLogs: List<AgniLogEntity> = emptyList(),
    val weeklyPatterns: AgniPatternSummary = AgniPatternAnalyzer.analyzeWeeklyPatterns(emptyList()),
    val todayHydration: HydrationRecordEntity? = null,
    val apothecaryItems: List<ApothecaryItem> = emptyList(),
    val glossaryEntries: List<GlossaryEntry> = emptyList(),
    val favoriteItemIds: Set<String> = emptySet(),
    val activeTimerPreset: TimerPreset? = null,
    val activeBreathPresetId: String? = null,
    val selectedApothecaryId: String? = null,
    val statusMessage: String? = null
)

class UkuxViewModel(
    private val repository: UkuxRepository
) : ViewModel() {

    private val todayDateKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val _staticApothecary = MutableStateFlow<List<ApothecaryItem>>(emptyList())
    private val _staticGlossary = MutableStateFlow<List<GlossaryEntry>>(emptyList())
    private val _timerPreset = MutableStateFlow<TimerPreset?>(null)
    private val _breathPresetId = MutableStateFlow<String?>(null)
    private val _selectedApothecaryId = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val staticAndSessionFlow = combine(
        _staticApothecary,
        _staticGlossary,
        _timerPreset,
        _breathPresetId,
        _selectedApothecaryId
    ) { apothecary, glossary, timerPreset, breathPreset, selectedId ->
        SessionBundle(apothecary, glossary, timerPreset, breathPreset, selectedId)
    }

    val uiState: StateFlow<UkuxUiState> = combine(
        repository.preferencesFlow,
        repository.agniLogsFlow,
        repository.observeTodayHydration(todayDateKey),
        repository.favoriteIdsFlow,
        staticAndSessionFlow,
        _statusMessage
    ) { values ->
        val prefs = values[0] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val logs = values[1] as List<AgniLogEntity>
        val hydration = values[2] as HydrationRecordEntity?
        @Suppress("UNCHECKED_CAST")
        val favIds = (values[3] as List<String>).toSet()
        val bundle = values[4] as SessionBundle
        val message = values[5] as String?

        val plan = CircadianCalculator.calculate(
            wakeUpMinutes = prefs.wakeUpMinutes,
            activityLevel = prefs.activityLevel,
            seasonPreference = prefs.seasonPreference
        )
        val patterns = AgniPatternAnalyzer.analyzeWeeklyPatterns(logs)

        UkuxUiState(
            preferences = prefs,
            dailyRhythmPlan = plan,
            agniLogs = logs,
            weeklyPatterns = patterns,
            todayHydration = hydration,
            apothecaryItems = bundle.apothecary,
            glossaryEntries = bundle.glossary,
            favoriteItemIds = favIds,
            activeTimerPreset = bundle.timerPreset,
            activeBreathPresetId = bundle.breathPreset,
            selectedApothecaryId = bundle.selectedApothecaryId,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UkuxUiState()
    )

    init {
        viewModelScope.launch {
            _staticApothecary.value = repository.loadApothecary()
            _staticGlossary.value = repository.loadGlossary()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun saveRhythmProfile(
        wakeUpMinutes: Int,
        activityLevel: ActivityLevel,
        seasonPreference: SeasonPreference
    ) {
        viewModelScope.launch {
            val plan = CircadianCalculator.calculate(wakeUpMinutes, activityLevel, seasonPreference)
            val snapshot = RhythmSnapshotEntity(
                wakeUpMinutes = wakeUpMinutes,
                activityLevel = activityLevel.key,
                season = plan.effectiveSeason,
                lightWindow = plan.windows.getOrNull(0)?.rangeText.orEmpty(),
                agniPeakWindow = plan.windows.getOrNull(1)?.rangeText.orEmpty(),
                lightDinnerWindow = plan.windows.getOrNull(2)?.rangeText.orEmpty(),
                windDownWindow = plan.windows.getOrNull(3)?.rangeText.orEmpty()
            )
            repository.saveRhythmProfile(wakeUpMinutes, activityLevel, seasonPreference, snapshot)
            postStatus("Ritmo diario guardado en tu dispositivo.")
        }
    }

    fun saveHydrationState(
        weightKg: Int,
        climateLevel: ClimateLevel,
        activityLevel: ActivityLevel,
        totalMl: Int,
        warmWaterMl: Int,
        infusionMl: Int,
        glassesConsumed: Int
    ) {
        viewModelScope.launch {
            val existingId = uiState.value.todayHydration?.id ?: 0L
            repository.saveHydrationRecord(
                weightKg = weightKg,
                climateLevel = climateLevel,
                record = HydrationRecordEntity(
                    id = existingId,
                    dateKey = todayDateKey,
                    weightKg = weightKg,
                    climate = climateLevel.key,
                    movementLevel = activityLevel.key,
                    totalMl = totalMl,
                    warmWaterMl = warmWaterMl,
                    infusionMl = infusionMl,
                    glassesConsumed = glassesConsumed
                )
            )
        }
    }

    fun addAgniLog(
        mealWindow: String,
        sensations: List<String>,
        sleepQuality: Int,
        serenityLevel: Int,
        dinnerHour: Float?,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addAgniLog(
                AgniLogEntity(
                    dateKey = todayDateKey,
                    mealWindow = mealWindow,
                    sensations = sensations.joinToString(","),
                    sleepQuality = sleepQuality,
                    serenityLevel = serenityLevel,
                    dinnerHour = dinnerHour,
                    notes = notes.trim()
                )
            )
            postStatus("Observación guardada en tu bitácora local.")
        }
    }

    fun deleteAgniLog(id: Long) {
        viewModelScope.launch {
            repository.deleteAgniLog(id)
        }
    }

    fun toggleFavorite(itemId: String) {
        viewModelScope.launch {
            val isFav = uiState.value.favoriteItemIds.contains(itemId)
            repository.toggleApothecaryFavorite(itemId, isFav)
        }
    }

    fun prepareTimerFromApothecary(item: ApothecaryItem) {
        _timerPreset.value = TimerPreset(
            title = item.nombre,
            preparationType = item.tipoPreparacion,
            minutes = item.minutosReposo,
            ratioHint = item.proporcionPorTaza
        )
    }

    fun clearTimerPreset() {
        _timerPreset.value = null
    }

    fun setBreathPreset(rhythmId: String?) {
        _breathPresetId.value = rhythmId
    }

    fun selectApothecaryItem(itemId: String?) {
        _selectedApothecaryId.value = itemId
    }

    suspend fun generateBackupJson(): String = repository.exportLocalBackupJson()

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllLocalData()
            postStatus("Todos los datos locales han sido borrados.")
        }
    }

    fun postStatus(message: String) {
        _statusMessage.update { message }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    private data class SessionBundle(
        val apothecary: List<ApothecaryItem>,
        val glossary: List<GlossaryEntry>,
        val timerPreset: TimerPreset?,
        val breathPreset: String?,
        val selectedApothecaryId: String?
    )

    class Factory(private val repository: UkuxRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UkuxViewModel(repository) as T
        }
    }
}
