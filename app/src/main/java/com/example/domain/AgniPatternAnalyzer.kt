package com.example.domain

import com.example.data.local.entity.AgniLogEntity
import java.util.concurrent.TimeUnit

data class AgniPatternSummary(
    val entriesLast7Days: Int,
    val observations: List<String>,
    val mostFrequentSensations: List<String>
)

object AgniPatternAnalyzer {

    val allSensations = listOf(
        "Ligereza",
        "Calma",
        "Buena energía",
        "Pesadez",
        "Calor / Acidez",
        "Inflamación"
    )

    val mealWindows = listOf(
        "Desayuno",
        "Comida principal",
        "Cena",
        "Observación general"
    )

    fun analyzeWeeklyPatterns(logs: List<AgniLogEntity>, nowMillis: Long = System.currentTimeMillis()): AgniPatternSummary {
        val sevenDaysAgo = nowMillis - TimeUnit.DAYS.toMillis(7)
        val recent = logs.filter { it.timestamp >= sevenDaysAgo }

        if (recent.isEmpty()) {
            return AgniPatternSummary(
                entriesLast7Days = 0,
                observations = listOf(
                    "Cuando registres tus sensaciones esta semana, aquí verás observaciones neutras sobre tus ritmos, sin juicios ni puntajes."
                ),
                mostFrequentSensations = emptyList()
            )
        }

        val sensationCounts = mutableMapOf<String, Int>()
        recent.forEach { log ->
            log.sensations.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { s -> sensationCounts[s] = (sensationCounts[s] ?: 0) + 1 }
        }

        val topSensations = sensationCounts.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }

        val observations = mutableListOf<String>()

        // Observation 1: Dinner before 20:00 vs lightness
        val earlyDinners = recent.filter { it.dinnerHour != null && it.dinnerHour <= 20.0f }
        val lateDinners = recent.filter { it.dinnerHour != null && it.dinnerHour > 20.0f }
        val earlyLightCount = earlyDinners.count {
            it.sensations.contains("Ligereza", ignoreCase = true) ||
                it.sensations.contains("Calma", ignoreCase = true)
        }
        if (earlyDinners.isNotEmpty() && earlyLightCount >= earlyDinners.size / 2 + 1) {
            observations.add(
                "Esta semana reportaste mayor ligereza los días que cenaste antes de las 20:00."
            )
        } else if (lateDinners.isNotEmpty() && lateDinners.any {
                it.sensations.contains("Pesadez", ignoreCase = true) ||
                    it.sensations.contains("Inflamación", ignoreCase = true)
            }
        ) {
            observations.add(
                "En las noches con cena posterior a las 20:00 aparecieron con más frecuencia notas de pesadez o descanso más liviano."
            )
        }

        // Observation 2: Sleep & serenity correlation
        val restfulDays = recent.filter { it.sleepQuality >= 4 }
        if (restfulDays.size >= 2) {
            val avgSerenity = restfulDays.map { it.serenityLevel }.average()
            if (avgSerenity >= 3.8) {
                observations.add(
                    "Los días con descanso reparador coincidieron con un estado nervioso más sereno y estable."
                )
            }
        }

        // Observation 3: Spices or infusions noted in helpful entries
        val knownAllies = listOf("jengibre", "hinojo", "manzanilla", "comino", "cúrcuma", "ghee", "canela", "menta", "tulsi")
        val mentionedAllies = knownAllies.filter { ally ->
            recent.any { it.notes.contains(ally, ignoreCase = true) }
        }
        if (mentionedAllies.isNotEmpty()) {
            val alliesText = mentionedAllies.take(3).joinToString(", ")
            observations.add(
                "En tus notas de esta semana acompañaste tus comidas con: $alliesText."
            )
        }

        if (observations.isEmpty()) {
            observations.add(
                "Llevas ${recent.size} observaciones registradas en los últimos 7 días. Cada nota breve ayuda a reconocer tus propios matices."
            )
        }

        return AgniPatternSummary(
            entriesLast7Days = recent.size,
            observations = observations.take(3),
            mostFrequentSensations = topSensations
        )
    }
}
