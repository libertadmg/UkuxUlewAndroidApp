package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityLevel
import com.example.data.local.SeasonPreference
import com.example.data.local.UserPreferences
import com.example.domain.CircadianCalculator
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RhythmCalculatorScreen(
    preferences: UserPreferences,
    onSaveProfile: (Int, ActivityLevel, SeasonPreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    var wakeMinutes by remember(preferences.wakeUpMinutes) { mutableIntStateOf(preferences.wakeUpMinutes) }
    var activityLevel by remember(preferences.activityLevel) { mutableStateOf(preferences.activityLevel) }
    var seasonPref by remember(preferences.seasonPreference) { mutableStateOf(preferences.seasonPreference) }

    val plan = remember(wakeMinutes, activityLevel, seasonPref) {
        CircadianCalculator.calculate(wakeMinutes, activityLevel, seasonPref)
    }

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
                EditorialSectionHeader("DINACHARYA Y RITMO CIRCADIANO")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Ventanas ",
                    italicPart = "suaves del día",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Alinea tus horarios de luz, comida principal y descanso con la biología cotidiana. Son referencias amables, nunca reglas estrictas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Inputs card
        item {
            EditorialCardSurface(
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Text(
                    text = "HORA HABITUAL DE DESPERTAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { wakeMinutes = (wakeMinutes - 15).coerceAtLeast(240) },
                        modifier = Modifier.testTag("wake_time_minus_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .border(1.dp, colors.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "Restar 15 minutos",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = CircadianCalculator.formatMinutes(wakeMinutes),
                        style = MaterialTheme.typography.displayLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.testTag("wake_time_display")
                    )

                    IconButton(
                        onClick = { wakeMinutes = (wakeMinutes + 15).coerceAtMost(660) },
                        modifier = Modifier.testTag("wake_time_plus_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .border(1.dp, colors.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Sumar 15 minutos",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    text = "NIVEL DE ACTIVIDAD DEL DÍA",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActivityLevel.entries.forEach { level ->
                        EditorialPillButton(
                            text = level.label,
                            selected = activityLevel == level,
                            onClick = { activityLevel = level },
                            testTag = "activity_pill_${level.key.lowercase()}"
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    text = "ESTACIÓN (${plan.effectiveSeason.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeasonPreference.entries.forEach { season ->
                        EditorialPillButton(
                            text = season.label,
                            selected = seasonPref == season,
                            onClick = { seasonPref = season },
                            testTag = "season_pill_${season.key.lowercase()}"
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                EditorialPillButton(
                    text = "Guardar perfil en inicio",
                    filledPrimary = true,
                    onClick = { onSaveProfile(wakeMinutes, activityLevel, seasonPref) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_rhythm_profile_button"
                )
            }
        }

        // Soft vertical timeline
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                EditorialSectionHeader("LÍNEA DE TIEMPO SUGERIDA")
                Spacer(Modifier.height(14.dp))
                EditorialCardSurface {
                    plan.windows.forEachIndexed { index, window ->
                        val isCurrent = window.id == plan.currentWindow.id
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (isCurrent) colors.accent else colors.surface)
                                        .border(1.25.dp, colors.textPrimary, CircleShape)
                                )
                                if (index < plan.windows.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(92.dp)
                                            .background(colors.border)
                                    )
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (index < plan.windows.lastIndex) 20.dp else 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = window.rangeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) colors.textPrimary else colors.textSecondary
                                    )
                                    if (isCurrent) {
                                        Text(
                                            text = "AHORA / PRÓXIMA",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = window.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = window.guidance,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Seasonal gentle note
        item {
            EditorialCardSurface(
                useSandBackground = true,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Text(
                    text = "NOTA DE ESTACIÓN · ${plan.effectiveSeason.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = plan.seasonalNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}
