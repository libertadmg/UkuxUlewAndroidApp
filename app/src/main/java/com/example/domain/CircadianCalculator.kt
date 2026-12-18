package com.example.domain

import com.example.data.local.ActivityLevel
import com.example.data.local.SeasonPreference
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

enum class Dosha { VATA, PITTA, KAPHA }
enum class MorningMode { COMPLETA, INTERMEDIA, EXPRES }
enum class MassageRecommendation { ABHYANGA, GARSHANA, AMBOS, OMITIR }

data class TimeWindow(
    val startMinutes: Int,
    val endMinutes: Int
)

data class DailyRhythmSnapshot(
    val dateKey: String,
    val actualWakeMinutes: Int,
    val morningMode: MorningMode?,
    val massageRecommendation: MassageRecommendation?,
    val mainMealWindow: TimeWindow?,
    val dinnerTargetMinutes: Int,
    val sleepTargetMinutes: Int
)

data class CircadianWindow(
    val id: String,
    val label: String,
    val rangeText: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val guidance: String
)

data class DailyRhythmPlan(
    val effectiveSeason: String,
    val wakeUpFormatted: String,
    val windows: List<CircadianWindow>,
    val currentWindow: CircadianWindow,
    val seasonalNote: String,
    val snapshot: DailyRhythmSnapshot? = null
)

object CircadianCalculator {

    fun formatMinutes(totalMinutes: Int): String {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        val h = normalized / 60
        val m = normalized % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun resolveSeason(preference: SeasonPreference, monthZeroBased: Int = Calendar.getInstance().get(Calendar.MONTH)): String {
        return when (preference) {
            SeasonPreference.PRIMAVERA -> "Primavera"
            SeasonPreference.VERANO -> "Verano"
            SeasonPreference.OTONO -> "Otoño"
            SeasonPreference.INVIERNO -> "Invierno"
            SeasonPreference.AUTO -> when (monthZeroBased) {
                2, 3, 4 -> "Primavera"
                5, 6, 7 -> "Verano"
                8, 9, 10 -> "Otoño"
                else -> "Invierno"
            }
        }
    }

    fun calculate(
        wakeUpMinutes: Int,
        activityLevel: ActivityLevel,
        seasonPreference: SeasonPreference,
        habitualSleepMinutes: Int = 1380, // 23:00 default
        targetSleepMinutes: Int = 1320,   // 22:00 default
        isNightShift: Boolean = false,
        dominantDosha: Dosha = Dosha.VATA,
        hasAcuteIndigestion: Boolean = false,
        hasFever: Boolean = false,
        nowMinutes: Int = Calendar.getInstance().let {
            it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
        }
    ): DailyRhythmPlan {
        val season = resolveSeason(seasonPreference)

        var snapshot: DailyRhythmSnapshot? = null
        var morningMode: MorningMode? = null
        var massageRecommendation: MassageRecommendation? = null
        
        val lightStart: Int
        val lightEnd: Int
        val agniStart: Int
        val agniEnd: Int
        val dinnerStart: Int
        val dinnerEnd: Int
        val windDownStart: Int
        val windDownEnd: Int
        
        // Seasonal subtle shift: slightly earlier evening in winter/autumn, gentler in summer
        val seasonDinnerOffset = when (season) {
            "Invierno" -> -20
            "Otoño" -> -10
            "Verano" -> 20
            else -> 0
        }
        val activityAgniShift = when (activityLevel) {
            ActivityLevel.ACTIVA -> -15
            ActivityLevel.MODERADA -> 0
            ActivityLevel.SUAVE -> 15
        }

        if (isNightShift) {
            // Lógica relativa a hora de despertar (modelo previo)
            lightStart = wakeUpMinutes + 15
            lightEnd = wakeUpMinutes + 60

            agniStart = (wakeUpMinutes + 330 + activityAgniShift).coerceIn(690, 810) // ~11:30–13:30
            agniEnd = agniStart + 120

            val sleepTarget = wakeUpMinutes + 16 * 60 // ~16h awake window
            dinnerStart = (sleepTarget - 210 + seasonDinnerOffset).coerceIn(1080, 1245) // 2.5–3.5h before sleep
            dinnerEnd = dinnerStart + 60

            windDownStart = sleepTarget - 90
            windDownEnd = sleepTarget
        } else {
            // Lógica de anclas solares
            lightStart = wakeUpMinutes + 15
            lightEnd = wakeUpMinutes + 60

            morningMode = when {
                wakeUpMinutes <= 420 -> MorningMode.COMPLETA
                wakeUpMinutes <= 510 -> MorningMode.INTERMEDIA
                else -> MorningMode.EXPRES
            }

            massageRecommendation = if (hasAcuteIndigestion || hasFever) {
                MassageRecommendation.OMITIR
            } else if (morningMode == MorningMode.EXPRES || dominantDosha == Dosha.KAPHA) {
                MassageRecommendation.GARSHANA
            } else if (morningMode == MorningMode.COMPLETA && (season == "Invierno" || dominantDosha == Dosha.VATA)) {
                MassageRecommendation.ABHYANGA // Podría ser AMBOS si hay tiempo, pero por simplificación sugerimos ABHYANGA
            } else if (morningMode == MorningMode.INTERMEDIA) {
                MassageRecommendation.ABHYANGA
            } else {
                MassageRecommendation.OMITIR
            }

            // Anclas fijas para la comida (12:00 - 14:30)
            agniStart = if (wakeUpMinutes > 510) 840 else (720 + activityAgniShift).coerceIn(720, 840)
            agniEnd = agniStart + 90

            // Meta de sueño progresiva
            val finalSleepTarget = max(targetSleepMinutes, habitualSleepMinutes - 20)
            
            // Cena 18:30 - 20:00 o mínimo 2.5 horas antes de dormir
            dinnerStart = (finalSleepTarget - 180 + seasonDinnerOffset).coerceIn(1110, 1200)
            dinnerEnd = dinnerStart + 60

            windDownStart = finalSleepTarget - 90
            windDownEnd = finalSleepTarget
            
            snapshot = DailyRhythmSnapshot(
                dateKey = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time),
                actualWakeMinutes = wakeUpMinutes,
                morningMode = morningMode,
                massageRecommendation = massageRecommendation,
                mainMealWindow = TimeWindow(agniStart, agniEnd),
                dinnerTargetMinutes = dinnerStart,
                sleepTargetMinutes = finalSleepTarget
            )
        }

        val lightGuidance = if (!isNightShift && wakeUpMinutes in 360..420) {
            "Estás dentro de la ventana ideal para aprovechar la transición matutina y la luz natural. Un vaso de agua tibia despertará suavemente tu sistema."
        } else if (!isNightShift && morningMode == MorningMode.EXPRES) {
            "Hoy despertaste un poco más tarde, no pasa nada. Activamos tu rutina breve de 10 minutos y mantenemos tu comida principal cerca del mediodía para cuidar tu digestión y tu descanso nocturno."
        } else {
            "Abre una ventana o camina unos minutos bajo luz natural para sincronizar tu reloj interno; un vaso de agua tibia despierta suavemente el sistema digestivo."
        }

        val windows = listOf(
            CircadianWindow(
                id = "luz_natural",
                label = "Luz natural y despertar",
                rangeText = "${formatMinutes(lightStart)} – ${formatMinutes(lightEnd)}",
                startMinutes = lightStart,
                endMinutes = lightEnd,
                guidance = lightGuidance
            ),
            CircadianWindow(
                id = "fuego_agni",
                label = "Mayor fuego digestivo (Agni)",
                rangeText = "${formatMinutes(agniStart)} – ${formatMinutes(agniEnd)}",
                startMinutes = agniStart,
                endMinutes = agniEnd,
                guidance = "Ventana ideal para la comida principal del día: el metabolismo acompaña mejor platos completos, cereales, legumbres y variedad de sabores sin prisas."
            ),
            CircadianWindow(
                id = "cena_ligera",
                label = "Cena ligera y templada",
                rangeText = "${formatMinutes(dinnerStart)} – ${formatMinutes(dinnerEnd)}",
                startMinutes = dinnerStart,
                endMinutes = dinnerEnd,
                guidance = "Platos cálidos y fáciles de digerir (sopas, verduras cocidas, especias suaves) dejando entre 2.5 y 3 horas antes de acostarte."
            ),
            CircadianWindow(
                id = "descanso",
                label = "Corte de pantallas y descanso",
                rangeText = "${formatMinutes(windDownStart)} – ${formatMinutes(windDownEnd)}",
                startMinutes = windDownStart,
                endMinutes = windDownEnd,
                guidance = "Baja la intensidad de las luces, evita estimulantes y regálate una infusión floral o tres minutos de respiración serena."
            )
        )

        val active = windows.firstOrNull { nowMinutes in it.startMinutes..it.endMinutes }
            ?: windows.firstOrNull { nowMinutes < it.startMinutes }
            ?: windows.last()

        val seasonalNote = when (season) {
            "Invierno" -> "En invierno conviene abrigar la digestión con platos tibios, especias aromáticas suaves y acostarse un poco antes."
            "Otoño" -> "El otoño invita a horarios amables, preparaciones untuosas y calma frente al viento y la sequedad."
            "Verano" -> "En verano prefiere frescura natural, hidratación constante sin hielo y comidas luminosas."
            else -> "La primavera favorece platos ligeros, brotes verdes, amargos suaves y movimiento matutino."
        }

        return DailyRhythmPlan(
            effectiveSeason = season,
            wakeUpFormatted = formatMinutes(wakeUpMinutes),
            windows = windows,
            currentWindow = active,
            seasonalNote = seasonalNote,
            snapshot = snapshot
        )
    }
}
