package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.HapticFeedbackHelper
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens
import kotlinx.coroutines.delay
import java.util.Locale

private data class BreathPhase(
    val label: String,
    val durationMs: Long,
    val targetScale: Float
)

private data class BreathRhythm(
    val id: String,
    val title: String,
    val subtitle: String,
    val phases: List<BreathPhase>
)

private val BreathRhythms = listOf(
    BreathRhythm(
        id = "calma",
        title = "Calma / Descanso",
        subtitle = "Ritmo 4-7-8 · Ideal al atardecer o antes de dormir",
        phases = listOf(
            BreathPhase("Inhala suave", 4000L, 1.0f),
            BreathPhase("Sostén en calma", 7000L, 1.0f),
            BreathPhase("Exhala despacio", 8000L, 0.42f)
        )
    ),
    BreathRhythm(
        id = "equilibrio",
        title = "Equilibrio",
        subtitle = "Respiración coherente 5.5s – 5.5s · Serena el sistema nervioso",
        phases = listOf(
            BreathPhase("Inhala", 5500L, 1.0f),
            BreathPhase("Exhala", 5500L, 0.42f)
        )
    ),
    BreathRhythm(
        id = "pausa",
        title = "Pausa laboral",
        subtitle = "Respiración cuadrada 4-4-4-4 · Claridad y enfoque tranquilo",
        phases = listOf(
            BreathPhase("Inhala", 4000L, 1.0f),
            BreathPhase("Sostén", 4000L, 1.0f),
            BreathPhase("Exhala", 4000L, 0.42f),
            BreathPhase("Pausa vacía", 4000L, 0.42f)
        )
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PranayamaScreen(
    initialRhythmId: String?,
    hapticsEnabled: Boolean,
    onToggleHaptics: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val context = LocalContext.current

    var selectedRhythm by remember(initialRhythmId) {
        mutableStateOf(
            BreathRhythms.firstOrNull { it.id == initialRhythmId } ?: BreathRhythms[1]
        )
    }
    var durationMinutes by remember { mutableIntStateOf(3) }
    var isRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember(durationMinutes) { mutableIntStateOf(durationMinutes * 60) }
    var phaseLabel by remember { mutableStateOf("Respira a tu ritmo") }
    var targetScale by remember { mutableFloatStateOf(0.55f) }
    var currentAnimMs by remember { mutableIntStateOf(1000) }
    var isCompleted by remember { mutableStateOf(false) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = currentAnimMs, easing = LinearEasing),
        label = "breath_circle_scale"
    )

    // Countdown session timer
    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                isCompleted = true
                phaseLabel = "Pausa completada"
                targetScale = 0.55f
                if (hapticsEnabled) {
                    HapticFeedbackHelper.gentleCompletionPattern(context)
                }
            }
        }
    }

    // Breathing phase loop
    LaunchedEffect(isRunning, selectedRhythm) {
        if (!isRunning) {
            if (!isCompleted) {
                phaseLabel = "Listo cuando tú quieras"
                currentAnimMs = 700
                targetScale = 0.55f
            }
            return@LaunchedEffect
        }
        var idx = 0
        while (isRunning) {
            val phase = selectedRhythm.phases[idx % selectedRhythm.phases.size]
            phaseLabel = phase.label
            currentAnimMs = phase.durationMs.toInt()
            targetScale = phase.targetScale
            if (hapticsEnabled) {
                HapticFeedbackHelper.gentlePulse(context, durationMs = 45L)
            }
            delay(phase.durationMs)
            idx += 1
        }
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
                EditorialSectionHeader("PRANAYAMA Y PAUSA")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Volver a la ",
                    italicPart = "respiración",
                    style = MaterialTheme.typography.displayMedium
                )
            }
        }

        // Organic animated breathing circle
        item {
            EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val mins = remainingSeconds / 60
                    val secs = remainingSeconds % 60
                    Text(
                        text = "${selectedRhythm.title.uppercase()} · ${String.format(Locale.US, "%02d:%02d", mins, secs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val lineColor = colors.textPrimary
                        val guideColor = colors.border
                        val fillColor = colors.sandBlock

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxRadius = size.minDimension * 0.46f
                            val activeRadius = maxRadius * animatedScale

                            // Outer delicate reference ring
                            drawCircle(
                                color = guideColor,
                                radius = maxRadius,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            // Soft sand organic breath fill
                            drawCircle(
                                color = fillColor.copy(alpha = 0.55f),
                                radius = activeRadius
                            )
                            // Concentric fine-line breath ring
                            drawCircle(
                                color = lineColor,
                                radius = activeRadius,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            drawCircle(
                                color = lineColor.copy(alpha = 0.35f),
                                radius = activeRadius * 0.78f,
                                style = Stroke(width = 0.8.dp.toPx())
                            )
                        }

                        Text(
                            text = phaseLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary,
                            modifier = Modifier.testTag("pranayama_phase_label")
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialPillButton(
                            text = if (isRunning) "Pausar" else if (isCompleted) "Practicar otra vez" else "Comenzar",
                            filledPrimary = true,
                            onClick = {
                                if (isCompleted || remainingSeconds == 0) {
                                    remainingSeconds = durationMinutes * 60
                                    isCompleted = false
                                    isRunning = true
                                } else {
                                    isRunning = !isRunning
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "pranayama_start_pause_button"
                        )
                        EditorialPillButton(
                            text = "Reiniciar",
                            onClick = {
                                isRunning = false
                                isCompleted = false
                                remainingSeconds = durationMinutes * 60
                                phaseLabel = "Listo cuando tú quieras"
                                targetScale = 0.55f
                            },
                            testTag = "pranayama_reset_button"
                        )
                    }
                }
            }
        }

        // Rhythm selector & duration & haptics
        item {
            EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = "ELIGE UN RITMO",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BreathRhythms.forEach { rhythm ->
                        EditorialPillButton(
                            text = "${rhythm.title} — ${rhythm.subtitle.substringBefore(" ·")}",
                            selected = selectedRhythm.id == rhythm.id,
                            onClick = {
                                selectedRhythm = rhythm
                                isRunning = false
                                isCompleted = false
                                remainingSeconds = durationMinutes * 60
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "rhythm_option_${rhythm.id}"
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = "DURACIÓN DE LA PAUSA",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 3, 5).forEach { mins ->
                        EditorialPillButton(
                            text = "$mins minutos",
                            selected = durationMinutes == mins,
                            onClick = {
                                durationMinutes = mins
                                isRunning = false
                                isCompleted = false
                                remainingSeconds = mins * 60
                            },
                            testTag = "pranayama_duration_$mins"
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Guía háptica sutil",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Vibración suave en cada cambio de fase para practicar con los ojos cerrados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.sandBlock,
                            uncheckedBorderColor = colors.border
                        ),
                        modifier = Modifier.testTag("pranayama_haptics_switch")
                    )
                }
            }
        }
    }
}
