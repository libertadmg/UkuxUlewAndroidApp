package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.UkuxUiState
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens

@Composable
fun GlobalSearchScreen(
    state: UkuxUiState,
    onOpenApothecaryItem: (String) -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenAgniJournal: () -> Unit,
    onOpenToolRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    var query by remember { mutableStateOf("") }
    val q = query.trim()

    val matchingPlants = remember(q, state.apothecaryItems) {
        if (q.isEmpty()) state.apothecaryItems.take(4)
        else state.apothecaryItems.filter { item ->
            item.nombre.contains(q, ignoreCase = true) ||
                item.resumen.contains(q, ignoreCase = true) ||
                item.perfilTradicional.contains(q, ignoreCase = true) ||
                item.necesidades.any { it.contains(q, ignoreCase = true) }
        }
    }

    val matchingGlossary = remember(q, state.glossaryEntries) {
        if (q.isEmpty()) state.glossaryEntries.take(3)
        else state.glossaryEntries.filter { entry ->
            entry.termino.contains(q, ignoreCase = true) ||
                entry.definicion.contains(q, ignoreCase = true)
        }
    }

    val matchingNotes = remember(q, state.agniLogs) {
        if (q.isEmpty()) emptyList()
        else state.agniLogs.filter { log ->
            log.notes.contains(q, ignoreCase = true) ||
                log.sensations.contains(q, ignoreCase = true) ||
                log.mealWindow.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                EditorialSectionHeader("BÚSQUEDA GLOBAL SIN CONEXIÓN")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Explora tu ",
                    italicPart = "prontuario",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Buscar",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Plantas, síntomas cotidianos, glosario o tus notas...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )
            }
        }

        if (matchingPlants.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    EditorialSectionHeader("BOTICARIO")
                }
            }
            items(matchingPlants, key = { "plant_${it.id}" }) { plant ->
                Surface(
                    onClick = { onOpenApothecaryItem(plant.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = plant.categoria.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = plant.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = plant.resumen,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        if (matchingGlossary.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    EditorialSectionHeader("GLOSARIO A–Z")
                }
            }
            items(matchingGlossary, key = { "gloss_${it.id}" }) { entry ->
                Surface(
                    onClick = onOpenGlossary,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = entry.termino,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = entry.definicion,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        if (matchingNotes.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    EditorialSectionHeader("TUS NOTAS DE BITÁCORA")
                }
            }
            items(matchingNotes, key = { "log_${it.id}" }) { log ->
                Surface(
                    onClick = onOpenAgniJournal,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${log.mealWindow} · ${log.sensations.replace(",", ", ")}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        if (log.notes.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = log.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        if (q.isNotEmpty() && matchingPlants.isEmpty() && matchingGlossary.isEmpty() && matchingNotes.isEmpty()) {
            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "No hay coincidencias locales para «$q». Prueba con palabras como jengibre, agni, sueño, hinojo o calma.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
