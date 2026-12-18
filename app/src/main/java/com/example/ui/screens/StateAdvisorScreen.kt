package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.example.domain.QualityTendency
import com.example.domain.StateAdvisorEngine
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens

@Composable
fun StateAdvisorScreen(
    onOpenApothecaryItem: (String) -> Unit,
    onOpenPranayamaWithRhythm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val questions = StateAdvisorEngine.questions
    var currentIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<String, QualityTendency>>(emptyMap()) }
    var showResult by remember { mutableStateOf(false) }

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
                EditorialSectionHeader("ORIENTADOR LOCAL DE ESTADO ACTUAL")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Cualidades del ",
                    italicPart = "momento presente",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Sin encasillarte en etiquetas permanentes. Cuatro preguntas para observar qué cualidad pide atención hoy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        if (!showResult) {
            val question = questions[currentIndex]
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = question.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "PREGUNTA ${currentIndex + 1} DE ${questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { option ->
                            val isSelected = answers[question.id] == option.tendency
                            Surface(
                                onClick = {
                                    answers = answers + (question.id to option.tendency)
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex += 1
                                    } else {
                                        showResult = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) colors.sandBlock else colors.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.accent else colors.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("advisor_option_${option.id}")
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)
                                )
                            }
                        }
                    }

                    if (currentIndex > 0) {
                        Spacer(Modifier.height(16.dp))
                        EditorialPillButton(
                            text = "← Pregunta anterior",
                            onClick = { currentIndex -= 1 }
                        )
                    }
                }
            }
        } else {
            val result = StateAdvisorEngine.evaluate(answers)
            item {
                EditorialCardSurface(
                    useSandBackground = true,
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Text(
                        text = "LECTURA DE HOY",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    EditorialMixedSerifTitle(
                        romanPrefix = result.titleRoman,
                        italicPart = result.titleItalic,
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }

            // 1. Food adjustment
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "1 · UN AJUSTE ALIMENTARIO PRÁCTICO",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result.foodAdjustment,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                }
            }

            // 2. Apothecary ally
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "2 · PLANTA O ESPECIA DEL BOTICARIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result.apothecaryName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result.apothecaryWhy,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.75.dp, color = colors.border)
                    Spacer(Modifier.height(12.dp))
                    EditorialPillButton(
                        text = "Ver ficha en Boticario →",
                        onClick = { onOpenApothecaryItem(result.apothecaryItemId) },
                        testTag = "advisor_open_apothecary_button"
                    )
                }
            }

            // 3. Breathing / mobility pause
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "3 · PAUSA DE RESPIRACIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result.breathLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result.breathWhy,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    EditorialPillButton(
                        text = "Practicar esta respiración →",
                        filledPrimary = true,
                        onClick = { onOpenPranayamaWithRhythm(result.breathRhythmId) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "advisor_open_pranayama_button"
                    )
                }
            }

            item {
                EditorialPillButton(
                    text = "Volver a responder las 4 preguntas",
                    onClick = {
                        answers = emptyMap()
                        currentIndex = 0
                        showResult = false
                    },
                    modifier = Modifier.widthIn(max = 640.dp),
                    testTag = "advisor_reset_button"
                )
            }
        }
    }
}
