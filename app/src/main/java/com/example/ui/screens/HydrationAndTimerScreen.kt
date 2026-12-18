package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityLevel
import com.example.data.local.ClimateLevel
import com.example.data.local.PreparationType
import com.example.data.local.UserPreferences
import com.example.data.local.entity.HydrationRecordEntity
import com.example.domain.HapticFeedbackHelper
import com.example.domain.HydrationCalculator
import com.example.ui.TimerPreset
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HydrationAndTimerScreen(
    preferences: UserPreferences,
    todayHydration: HydrationRecordEntity?,
    initialPreset: TimerPreset?,
    onClearPreset: () -> Unit,
    onSaveHydration: (Int, ClimateLevel, ActivityLevel, Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val context = LocalContext.current

    // Start on Timer tab directly if arriving from an Apothecary plant card
    var activeTab by remember(initialPreset) {
        mutableIntStateOf(if (initialPreset != null) 1 else 0)
    }

    // Hydration state
    var weightKg by remember(preferences.weightKg) { mutableIntStateOf(preferences.weightKg) }
    var climate by remember(preferences.climateLevel) { mutableStateOf(preferences.climateLevel) }
    var activity by remember(preferences.activityLevel) { mutableStateOf(preferences.activityLevel) }
    var glassesToday by remember(todayHydration?.glassesConsumed) {
        mutableIntStateOf(todayHydration?.glassesConsumed ?: 0)
    }

    val guidance = remember(weightKg, climate, activity) {
        HydrationCalculator.calculateHydration(weightKg, climate, activity)
    }

    // Apothecary Timer state
    var prepType by remember(initialPreset) {
        mutableStateOf(initialPreset?.preparationType ?: PreparationType.INFUSION)
    }
    var cups by remember { mutableIntStateOf(1) }
    var customMinutes by remember(initialPreset, prepType) {
        mutableIntStateOf(
            initialPreset?.minutes
                ?: if (prepType == PreparationType.INFUSION) 5 else 8
        )
    }
    var remainingSeconds by remember(customMinutes) { mutableIntStateOf(customMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }

    val dosage = remember(prepType, cups, customMinutes) {
        HydrationCalculator.calculateDosage(prepType, cups, customMinutes)
    }

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                isCompleted = true
                if (preferences.hapticsEnabled) {
                    HapticFeedbackHelper.gentleCompletionPattern(context)
                }
            }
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
                EditorialSectionHeader("HIDRATACIÓN Y BOTICARIO")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Agua tibia e ",
                    italicPart = "infusiones",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EditorialPillButton(
                        text = "Hidratación",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_hydration"
                    )
                    EditorialPillButton(
                        text = "Temporizador",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_timer"
                    )
                }
            }
        }

        if (activeTab == 0) {
            // Hydration calculator inputs
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "PESO APROXIMADO (KG)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { weightKg = (weightKg - 2).coerceAtLeast(38) },
                            modifier = Modifier.testTag("weight_minus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .border(1.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Remove,
                                    contentDescription = "Disminuir peso",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "$weightKg kg",
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.textPrimary
                        )
                        IconButton(
                            onClick = { weightKg = (weightKg + 2).coerceAtMost(140) },
                            modifier = Modifier.testTag("weight_plus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .border(1.dp, colors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Aumentar peso",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "CLIMA DE HOY",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClimateLevel.entries.forEach { c ->
                            EditorialPillButton(
                                text = c.label,
                                selected = climate == c,
                                onClick = { climate = c },
                                testTag = "climate_pill_${c.key.lowercase()}"
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "MOVIMIENTO DEL DÍA",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityLevel.entries.forEach { a ->
                            EditorialPillButton(
                                text = a.label,
                                selected = activity == a,
                                onClick = { activity = a },
                                testTag = "hydration_activity_${a.key.lowercase()}"
                            )
                        }
                    }
                }
            }

            // Flexible guidance output
            item {
                EditorialCardSurface(
                    useSandBackground = true,
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Text(
                        text = "GUÍA FLEXIBLE DEL DÍA (SIN ALARMAS)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    EditorialMixedSerifTitle(
                        romanPrefix = "${guidance.minMl} – ${guidance.maxMl} ",
                        italicPart = "ml aproximados",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Alrededor de ${guidance.glassesApprox} vasos de 250 ml a lo largo del día.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )

                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EditorialCardSurface(
                            modifier = Modifier.weight(1f),
                            padding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "AGUA TIBIA / NATURAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${guidance.warmGlasses} vasos",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${guidance.warmWaterMl} ml",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        EditorialCardSurface(
                            modifier = Modifier.weight(1f),
                            padding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "INFUSIONES DIGESTIVAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${guidance.infusionCups} tazas",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${guidance.infusionMl} ml",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = guidance.contextualTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }

            // Gentle optional daily counter without guilt
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "REGISTRO SUAVE DE HOY (OPCIONAL)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$glassesToday vasos o tazas hoy",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Solo una referencia tranquila para notar si bebiste entre comidas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = (glassesToday - 1).coerceAtLeast(0)
                                    glassesToday = next
                                    onSaveHydration(
                                        weightKg, climate, activity,
                                        guidance.targetMl, guidance.warmWaterMl, guidance.infusionMl, next
                                    )
                                },
                                modifier = Modifier.testTag("glasses_minus_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .border(1.dp, colors.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "Restar vaso",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    val next = glassesToday + 1
                                    glassesToday = next
                                    onSaveHydration(
                                        weightKg, climate, activity,
                                        guidance.targetMl, guidance.warmWaterMl, guidance.infusionMl, next
                                    )
                                },
                                modifier = Modifier.testTag("glasses_plus_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .border(1.dp, colors.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Sumar vaso",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Dosificador & Temporizador de Boticario
            if (initialPreset != null) {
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PREPARACIÓN SELECCIONADA DEL BOTICARIO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = initialPreset.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = initialPreset.ratioHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            EditorialPillButton(
                                text = "Cambiar",
                                onClick = { onClearPreset() }
                            )
                        }
                    }
                }
            }

            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "TIPO DE PREPARACIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PreparationType.entries.forEach { type ->
                            EditorialPillButton(
                                text = type.label,
                                selected = prepType == type,
                                onClick = {
                                    prepType = type
                                    isRunning = false
                                    isCompleted = false
                                    customMinutes = if (type == PreparationType.INFUSION) 5 else 8
                                    remainingSeconds = customMinutes * 60
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "prep_type_${type.key.lowercase()}"
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CANTIDAD DE TAZAS (250 ML)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { cups = (cups - 1).coerceAtLeast(1) },
                                modifier = Modifier.testTag("cups_minus_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .border(1.dp, colors.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "Menos tazas",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$cups",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { cups = (cups + 1).coerceAtMost(4) },
                                modifier = Modifier.testTag("cups_plus_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .border(1.dp, colors.border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Más tazas",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    EditorialCardSurface(
                        useSandBackground = true,
                        padding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = "PROPORCIÓN SUGERIDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = dosage.plantAmountText,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dosage.methodInstruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Minimalist countdown timer circle
            item {
                val totalSeconds = (customMinutes * 60).coerceAtLeast(1)
                val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()
                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                val timeFormatted = String.format(Locale.US, "%02d:%02d", mins, secs)

                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TEMPORIZADOR DE REPOSO",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(20.dp))

                        Box(
                            modifier = Modifier.size(204.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val trackColor = colors.border
                            val strokeColor = colors.textPrimary
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 2.dp.toPx()
                                drawCircle(
                                    color = trackColor,
                                    style = Stroke(width = strokePx)
                                )
                                drawArc(
                                    color = strokeColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = timeFormatted,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = colors.textPrimary,
                                    modifier = Modifier.testTag("infusion_timer_display")
                                )
                                Text(
                                    text = when {
                                        isCompleted -> "Listo para colar"
                                        isRunning -> "En reposo..."
                                        else -> "$customMinutes minutos"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        // Fine tune minutes when paused
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(4, 5, 6, 8, 10).forEach { m ->
                                EditorialPillButton(
                                    text = "${m}m",
                                    selected = customMinutes == m,
                                    enabled = !isRunning,
                                    onClick = {
                                        customMinutes = m
                                        remainingSeconds = m * 60
                                        isCompleted = false
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EditorialPillButton(
                                text = if (isRunning) "Pausar" else if (isCompleted) "Repetir" else "Iniciar reposo",
                                filledPrimary = true,
                                onClick = {
                                    if (isCompleted || remainingSeconds == 0) {
                                        remainingSeconds = customMinutes * 60
                                        isCompleted = false
                                        isRunning = true
                                    } else {
                                        isRunning = !isRunning
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "timer_start_pause_button"
                            )
                            EditorialPillButton(
                                text = "Reiniciar",
                                onClick = {
                                    isRunning = false
                                    isCompleted = false
                                    remainingSeconds = customMinutes * 60
                                },
                                testTag = "timer_reset_button"
                            )
                        }
                    }
                }
            }
        }
    }
}
