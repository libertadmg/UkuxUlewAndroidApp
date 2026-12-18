package com.example.domain

import com.example.data.local.ActivityLevel
import com.example.data.local.ClimateLevel
import com.example.data.local.PreparationType
import kotlin.math.roundToInt

data class HydrationGuidance(
    val minMl: Int,
    val maxMl: Int,
    val targetMl: Int,
    val glassesApprox: Int,
    val warmWaterMl: Int,
    val infusionMl: Int,
    val warmGlasses: Int,
    val infusionCups: Int,
    val contextualTip: String
)

data class ApothecaryDosage(
    val preparationType: PreparationType,
    val cups: Int,
    val waterMl: Int,
    val plantAmountText: String,
    val recommendedMinutes: Int,
    val methodInstruction: String
)

object HydrationCalculator {

    fun calculateHydration(
        weightKg: Int,
        climate: ClimateLevel,
        activity: ActivityLevel
    ): HydrationGuidance {
        val base = weightKg * 30 // flexible 30 ml/kg baseline
        val climateAdd = when (climate) {
            ClimateLevel.FRESCO -> 0
            ClimateLevel.TEMPLADO -> 180
            ClimateLevel.CALIDO -> 420
        }
        val activityAdd = when (activity) {
            ActivityLevel.SUAVE -> 0
            ActivityLevel.MODERADA -> 220
            ActivityLevel.ACTIVA -> 480
        }

        val target = (((base + climateAdd + activityAdd) / 50.0).roundToInt() * 50).coerceIn(1300, 3800)
        val minMl = (target - 200).coerceAtLeast(1100)
        val maxMl = target + 250
        val glasses = (target / 250.0).roundToInt().coerceAtLeast(5)

        val infusionRatio = when (climate) {
            ClimateLevel.FRESCO -> 0.35
            ClimateLevel.TEMPLADO -> 0.28
            ClimateLevel.CALIDO -> 0.22
        }
        val infusionCups = ((target * infusionRatio) / 250.0).roundToInt().coerceIn(2, 4)
        val infusionMl = infusionCups * 250
        val warmWaterMl = (target - infusionMl).coerceAtLeast(750)
        val warmGlasses = (warmWaterMl / 250.0).roundToInt().coerceAtLeast(3)

        val tip = when (climate) {
            ClimateLevel.FRESCO -> "En clima fresco, bebe a sorbos agua tibia o al tiempo; el cuerpo la asimila sin enfriar Agni."
            ClimateLevel.TEMPLADO -> "Distribuye tus vasos entre comidas y reserva tus infusiones para media mañana y después de cenar."
            ClimateLevel.CALIDO -> "En días cálidos prioriza agua fresca natural (sin hielo) e infusiones suaves de hinojo, cilantro o menta."
        }

        return HydrationGuidance(
            minMl = minMl,
            maxMl = maxMl,
            targetMl = target,
            glassesApprox = glasses,
            warmWaterMl = warmWaterMl,
            infusionMl = infusionMl,
            warmGlasses = warmGlasses,
            infusionCups = infusionCups,
            contextualTip = tip
        )
    }

    fun calculateDosage(
        preparationType: PreparationType,
        cups: Int,
        customMinutes: Int? = null
    ): ApothecaryDosage {
        val clampedCups = cups.coerceIn(1, 4)
        val waterMl = clampedCups * 250
        return when (preparationType) {
            PreparationType.INFUSION -> ApothecaryDosage(
                preparationType = PreparationType.INFUSION,
                cups = clampedCups,
                waterMl = waterMl,
                plantAmountText = if (clampedCups == 1) {
                    "1 cucharadita colmada (2–3 g) de hojas, flores o semillas"
                } else {
                    "$clampedCups cucharaditas colmadas (${clampedCups * 2}–${clampedCups * 3} g) de planta"
                },
                recommendedMinutes = customMinutes ?: 5,
                methodInstruction = "Vierte $waterMl ml de agua recién retirada del hervor, tapa el recipiente para conservar los aceites aromáticos y deja reposar en calma."
            )
            PreparationType.DECOCCION -> ApothecaryDosage(
                preparationType = PreparationType.DECOCCION,
                cups = clampedCups,
                waterMl = waterMl + 60 * clampedCups, // slight allowance for gentle evaporation
                plantAmountText = if (clampedCups == 1) {
                    "1 cucharadita de raíz, corteza o especia entera (3–4 g)"
                } else {
                    "$clampedCups cucharaditas (${clampedCups * 3}–${clampedCups * 4} g) de raíz o especias"
                },
                recommendedMinutes = customMinutes ?: 8,
                methodInstruction = "Coloca la planta en ${waterMl + 60 * clampedCups} ml de agua, lleva a hervor muy suave tapado parcialmente y cuela al terminar el tiempo."
            )
        }
    }
}
