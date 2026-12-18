package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ApothecaryItem
import com.example.data.local.GlossaryEntry
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.UkuxThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApothecaryScreen(
    items: List<ApothecaryItem>,
    glossary: List<GlossaryEntry>,
    favoriteIds: Set<String>,
    selectedItemId: String?,
    onSelectItem: (String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onLaunchTimer: (ApothecaryItem) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0
) {
    val colors = UkuxThemeTokens.colors
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Boticario, 1 = Glosario A–Z
    var query by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var selectedLetter by remember { mutableStateOf<String?>(null) }

    val selectedItem = remember(selectedItemId, items) {
        items.firstOrNull { it.id == selectedItemId }
    }

    // Detail view for an individual Apothecary plant/spice
    if (selectedItem != null) {
        BackHandler { onSelectItem(null) }
        val isFav = favoriteIds.contains(selectedItem.id)

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    EditorialPillButton(
                        text = "← Volver al Boticario",
                        onClick = { onSelectItem(null) },
                        testTag = "apothecary_detail_back_button"
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedItem.categoria.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = selectedItem.nombre,
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = selectedItem.nombreBotanico,
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = colors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(selectedItem.id) },
                            modifier = Modifier.testTag("detail_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_favorite_toggle),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = selectedItem.resumen,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                }
            }

            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "PERFIL TRADICIONAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selectedItem.perfilTradicional,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedItem.necesidades.forEach { need ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.sandBlock,
                                border = BorderStroke(0.75.dp, colors.border)
                            ) {
                                Text(
                                    text = need,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text(
                        text = "PREPARACIÓN CASERA",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selectedItem.preparacionCasera,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(thickness = 0.75.dp, color = colors.border)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${selectedItem.proporcionPorTaza} · Reposo sugerido: ${selectedItem.minutosReposo} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    EditorialPillButton(
                        text = "Abrir temporizador (${selectedItem.minutosReposo} min) →",
                        filledPrimary = true,
                        onClick = { onLaunchTimer(selectedItem) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "apothecary_launch_timer_button"
                    )
                }
            }

            // Prominent Precautions block
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cautionBg,
                    border = BorderStroke(1.dp, colors.cautionText.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .testTag("apothecary_precautions_box")
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Precauciones de uso",
                                tint = colors.cautionText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "PRECAUCIONES DE USO",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cautionText
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = selectedItem.precauciones,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.cautionText
                        )
                    }
                }
            }
        }
        return
    }

    // List view: Boticario or Glosario A–Z
    val filteredItems = remember(items, query, onlyFavorites, favoriteIds) {
        val q = query.trim()
        items.filter { item ->
            val favPass = !onlyFavorites || favoriteIds.contains(item.id)
            val queryPass = q.isEmpty() ||
                item.nombre.contains(q, ignoreCase = true) ||
                item.nombreBotanico.contains(q, ignoreCase = true) ||
                item.categoria.contains(q, ignoreCase = true) ||
                item.resumen.contains(q, ignoreCase = true) ||
                item.necesidades.any { it.contains(q, ignoreCase = true) }
            favPass && queryPass
        }
    }

    val letters = remember(glossary) {
        glossary.map { it.letra.uppercase() }.distinct().sorted()
    }

    val filteredGlossary = remember(glossary, query, selectedLetter) {
        val q = query.trim()
        glossary.filter { entry ->
            val letterPass = selectedLetter == null || entry.letra.equals(selectedLetter, ignoreCase = true)
            val queryPass = q.isEmpty() ||
                entry.termino.contains(q, ignoreCase = true) ||
                entry.definicion.contains(q, ignoreCase = true) ||
                entry.categoria.contains(q, ignoreCase = true)
            letterPass && queryPass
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
                EditorialSectionHeader("CONSULTA SIN CONEXIÓN")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Boticario y ",
                    italicPart = "glosario A–Z",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EditorialPillButton(
                        text = "Boticario (${items.size})",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_apothecary"
                    )
                    EditorialPillButton(
                        text = "Glosario A–Z",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_glossary"
                    )
                }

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
                            text = if (activeTab == 0) {
                                "Buscar planta o necesidad (ej. acidez, sueño, jengibre)"
                            } else {
                                "Buscar término del glosario (ej. Agni, Dinacharya)"
                            },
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
                        .testTag("apothecary_search_input")
                )
            }
        }

        if (activeTab == 0) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditorialPillButton(
                        text = "Todas",
                        selected = !onlyFavorites,
                        onClick = { onlyFavorites = false }
                    )
                    EditorialPillButton(
                        text = "Guardadas (${favoriteIds.size})",
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = true },
                        testTag = "filter_favorites_button"
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                        Text(
                            text = "No se encontraron fichas con ese criterio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val isFav = favoriteIds.contains(item.id)
                    Surface(
                        onClick = { onSelectItem(item.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .testTag("apothecary_card_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.categoria.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = item.nombre,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.textPrimary
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleFavorite(item.id) }
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.resumen,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.necesidades.take(3).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Leer ficha →",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Alphabetical letter strip
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        EditorialPillButton(
                            text = "A–Z",
                            selected = selectedLetter == null,
                            onClick = { selectedLetter = null }
                        )
                    }
                    items(letters) { letter ->
                        EditorialPillButton(
                            text = letter,
                            selected = selectedLetter == letter,
                            onClick = {
                                selectedLetter = if (selectedLetter == letter) null else letter
                            }
                        )
                    }
                }
            }

            items(filteredGlossary, key = { it.id }) { entry ->
                EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = entry.categoria.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = entry.letra.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.termino,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.definicion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
