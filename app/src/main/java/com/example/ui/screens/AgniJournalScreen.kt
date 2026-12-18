package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AgniLogEntity
import com.example.domain.AgniPatternAnalyzer
import com.example.domain.AgniPatternSummary
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialScaleSelector
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgniJournalScreen(
    logs: List<AgniLogEntity>,
    patterns: AgniPatternSummary,
    onAddLog: (String, List<String>, Int, Int, Float?, String) -> Unit,
    onDeleteLog: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    var mealWindow by remember { mutableStateOf(AgniPatternAnalyzer.mealWindows[1]) }
    var selectedSensations by remember { mutableStateOf(setOf("Ligereza")) }
    var sleepQuality by remember { mutableIntStateOf(4) }
    var serenityLevel by remember { mutableIntStateOf(4) }
    var dinnerOption by remember { mutableStateOf<Pair<String, Float?>>("Antes de 20:00" to 19.5f) }
    var notes by remember { mutableStateOf("") }

    val dinnerOptions = listOf(
        "Antes de 20:00" to 19.5f,
        "20:00 – 21:00" to 20.5f,
        "Después de 21:00" to 21.5f,
        "Sin indicar" to null
    )

    val dateFormatter = remember { SimpleDateFormat("d MMM · HH:mm", Locale("es", "ES")) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                EditorialSectionHeader("BITÁCORA DE AGNI Y AUTOOBSERVACIÓN")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Escuchar sin ",
                    italicPart = "juicio ni conteos",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Un registro breve de cómo te sentiste tras comer y descansar. Sin calorías, sin rachas ni etiquetas rígidas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Local weekly patterns card
        item {
            EditorialCardSurface(
                useSandBackground = true,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PATRONES LOCALES (7 DÍAS)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "${patterns.entriesLast7Days} registros",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
                Spacer(Modifier.height(10.dp))
                patterns.observations.forEachIndexed { idx, observation ->
                    Text(
                        text = "• $observation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    if (idx < patterns.observations.lastIndex) {
                        Spacer(Modifier.height(6.dp))
                    }
                }
                if (patterns.mostFrequentSensations.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        patterns.mostFrequentSensations.forEach { sensation ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.surface,
                                border = BorderStroke(0.75.dp, colors.border)
                            ) {
                                Text(
                                    text = sensation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fast <10s entry form
        item {
            EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = "REGISTRO RÁPIDO",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Momento del día",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgniPatternAnalyzer.mealWindows.forEach { window ->
                        EditorialPillButton(
                            text = window,
                            selected = mealWindow == window,
                            onClick = { mealWindow = window }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Digestión y energía tras comer",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgniPatternAnalyzer.allSensations.forEach { sensation ->
                        val isSelected = selectedSensations.contains(sensation)
                        EditorialPillButton(
                            text = sensation,
                            selected = isSelected,
                            onClick = {
                                selectedSensations = if (isSelected && selectedSensations.size > 1) {
                                    selectedSensations - sensation
                                } else {
                                    selectedSensations + sensation
                                }
                            },
                            testTag = "sensation_chip_${sensation.lowercase().replace(" ", "_")}"
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                EditorialScaleSelector(
                    label = "Calidad del último descanso",
                    value = sleepQuality,
                    lowHint = "Liviano",
                    highHint = "Reparador",
                    onValueChange = { sleepQuality = it }
                )

                Spacer(Modifier.height(16.dp))
                EditorialScaleSelector(
                    label = "Serenidad y estado nervioso",
                    value = serenityLevel,
                    lowHint = "Acelerado",
                    highHint = "Sereno",
                    onValueChange = { serenityLevel = it }
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Horario aproximado de cena (opcional, para detectar patrones)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dinnerOptions.forEach { opt ->
                        EditorialPillButton(
                            text = opt.first,
                            selected = dinnerOption == opt,
                            onClick = { dinnerOption = opt }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = {
                        Text(
                            "Notas breves (especias, alimentos de temporada o hábitos que ayudaron)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agni_notes_input")
                )

                Spacer(Modifier.height(18.dp))
                EditorialPillButton(
                    text = "Guardar observación",
                    filledPrimary = true,
                    onClick = {
                        onAddLog(
                            mealWindow,
                            selectedSensations.toList(),
                            sleepQuality,
                            serenityLevel,
                            dinnerOption.second,
                            notes
                        )
                        notes = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_agni_log_button"
                )
            }
        }

        // Chronological history
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                EditorialSectionHeader("HISTORIAL RECIENTE")
            }
        }

        if (logs.isEmpty()) {
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "Tu cuaderno está en blanco y te recibe hoy, sin importar cuánto tiempo haya pasado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.mealWindow.uppercase()} · ${dateFormatter.format(Date(log.timestamp)).uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = log.sensations.replace(",", " · "),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }
                        IconButton(
                            onClick = { onDeleteLog(log.id) },
                            modifier = Modifier.testTag("delete_agni_log_${log.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Eliminar nota de bitácora",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Descanso ${log.sleepQuality}/5 · Serenidad ${log.serenityLevel}/5" +
                            (log.dinnerHour?.let { h ->
                                val hh = h.toInt()
                                val mm = ((h - hh) * 60).toInt()
                                " · Cena ${String.format(Locale.US, "%02d:%02d", hh, mm)}"
                            } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    if (log.notes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(thickness = 0.75.dp, color = colors.border)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = log.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
