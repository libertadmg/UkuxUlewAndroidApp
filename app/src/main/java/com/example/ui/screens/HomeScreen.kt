package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.UkuxUiState
import com.example.ui.components.EditorialFeatureCard
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens

private data class HomeModuleCardSpec(
    val id: String,
    val category: String,
    val romanPrefix: String,
    val italicPart: String,
    val romanSuffix: String = "",
    val description: String,
    val actionLabel: String,
    val illustrationRes: Int? = null,
    val accentTag: String? = null,
    val testTag: String
)

@Composable
fun HomeScreen(
    state: UkuxUiState,
    onOpenRhythm: () -> Unit,
    onOpenHydrationTimer: () -> Unit,
    onOpenAgniJournal: () -> Unit,
    onOpenStateAdvisor: () -> Unit,
    onOpenPranayama: () -> Unit,
    onOpenApothecary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val currentWindow = state.dailyRhythmPlan.currentWindow

    val modules = listOf(
        HomeModuleCardSpec(
            id = "rhythm",
            category = "Dinacharya y ciclos",
            romanPrefix = "Ritmos y ",
            italicPart = "ventanas del día",
            description = "Organiza tus horas de luz natural, comida principal en pico de Agni y transición suave al descanso según tu despertar.",
            actionLabel = "Explorar mi línea de tiempo",
            illustrationRes = R.drawable.img_circadian_rhythm_1797537430922,
            accentTag = "${state.dailyRhythmPlan.effectiveSeason} · Despertar ${state.dailyRhythmPlan.wakeUpFormatted}",
            testTag = "card_rhythm_calculator"
        ),
        HomeModuleCardSpec(
            id = "agni",
            category = "Autoobservación",
            romanPrefix = "Bitácora de ",
            italicPart = "Agni",
            description = "Registra en menos de diez segundos cómo responde tu digestión, descanso y serenidad; observa tus propios patrones sin culpa.",
            actionLabel = "Abrir bitácora (${state.agniLogs.size} notas)",
            illustrationRes = R.drawable.img_editorial_hero_1797537429316,
            accentTag = "Sin calorías ni rachas",
            testTag = "card_agni_journal"
        ),
        HomeModuleCardSpec(
            id = "hydration",
            category = "Infusiones y agua tibia",
            romanPrefix = "Hidratación y ",
            italicPart = "temporizador",
            description = "Calcula tu guía flexible de líquidos según clima y movimiento, y dosifica infusiones o decocciones con reposo medido.",
            actionLabel = "Preparar taza o calcular",
            illustrationRes = R.drawable.img_apothecary_botanical_1797537430113,
            accentTag = "Dosificador de boticario",
            testTag = "card_hydration_timer"
        ),
        HomeModuleCardSpec(
            id = "advisor",
            category = "Brújula del momento",
            romanPrefix = "Cómo se siente ",
            italicPart = "tu día hoy",
            description = "Cuatro preguntas breves para leer qué cualidad predomina hoy —sin etiquetas rígidas— y recibir un ajuste práctico.",
            actionLabel = "Hacer lectura de hoy",
            accentTag = "4 preguntas breves",
            testTag = "card_state_advisor"
        ),
        HomeModuleCardSpec(
            id = "pranayama",
            category = "Pranayama",
            romanPrefix = "Pausa y ",
            italicPart = "respiración",
            description = "Ritmos orgánicos de calma, coherencia o pausa laboral con guía háptica sutil para practicar incluso con los ojos cerrados.",
            actionLabel = "Iniciar pausa guiada",
            illustrationRes = R.drawable.img_breath_earth_1797537431937,
            accentTag = "2, 3 o 5 minutos",
            testTag = "card_pranayama"
        ),
        HomeModuleCardSpec(
            id = "apothecary",
            category = "Consulta sin conexión",
            romanPrefix = "Boticario y ",
            italicPart = "glosario A–Z",
            description = "Fichas de plantas, especias y materias nobles con formas de preparación, precauciones claras y vocabulario esencial.",
            actionLabel = "Consultar ${state.apothecaryItems.size} fichas y glosario",
            accentTag = "${state.favoriteItemIds.size} guardadas",
            testTag = "card_apothecary"
        )
    )

    val clickMap: Map<String, () -> Unit> = mapOf(
        "rhythm" to onOpenRhythm,
        "agni" to onOpenAgniJournal,
        "hydration" to onOpenHydrationTimer,
        "advisor" to onOpenStateAdvisor,
        "pranayama" to onOpenPranayama,
        "apothecary" to onOpenApothecary
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Discrete present-moment rhythm banner
            item(key = "today_rhythm_summary") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    EditorialSectionHeader(title = stringResource(R.string.section_today_rhythm))
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        onClick = onOpenRhythm,
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_today_rhythm_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentWindow.rangeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = state.dailyRhythmPlan.effectiveSeason.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            EditorialMixedSerifTitle(
                                romanPrefix = "Tu ritmo ",
                                italicPart = "de hoy",
                                romanSuffix = ": ${currentWindow.label}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = currentWindow.guidance,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Ajustar horarios y ver línea completa →",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            // Editorial heading: "¿Por dónde empezar?"
            item(key = "where_to_begin_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    EditorialSectionHeader(title = stringResource(R.string.section_where_to_begin))
                    Spacer(Modifier.height(10.dp))
                    EditorialMixedSerifTitle(
                        romanPrefix = "¿Por dónde ",
                        italicPart = "empezar",
                        romanSuffix = "?",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Todo funciona en calma, sin cuentas ni conexión. Elige únicamente lo que necesites en este momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            // Adaptive 1-column (phone) or 2-column (tablet/foldable) editorial cards
            if (isWide) {
                val paired = modules.chunked(2)
                items(paired.size, key = { "row_$it" }) { rowIdx ->
                    val pair = paired[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        pair.forEach { card ->
                            EditorialFeatureCard(
                                category = card.category,
                                romanPrefix = card.romanPrefix,
                                italicPart = card.italicPart,
                                romanSuffix = card.romanSuffix,
                                description = card.description,
                                actionLabel = card.actionLabel,
                                onClick = clickMap[card.id] ?: {},
                                illustrationRes = card.illustrationRes,
                                accentTag = card.accentTag,
                                testTag = card.testTag,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(modules.size, key = { modules[it].id }) { index ->
                    val card = modules[index]
                    EditorialFeatureCard(
                        category = card.category,
                        romanPrefix = card.romanPrefix,
                        italicPart = card.italicPart,
                        romanSuffix = card.romanSuffix,
                        description = card.description,
                        actionLabel = card.actionLabel,
                        onClick = clickMap[card.id] ?: {},
                        illustrationRes = card.illustrationRes,
                        accentTag = card.accentTag,
                        testTag = card.testTag,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                }
            }

            // Quiet local-first footer note
            item(key = "home_local_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PRIVACIDAD LOCAL · SIN CUENTAS · SIN DOGMAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
