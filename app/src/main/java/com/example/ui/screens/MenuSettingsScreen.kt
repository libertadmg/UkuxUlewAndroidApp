package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ThemeMode
import com.example.ui.UkuxUiState
import com.example.ui.components.EditorialCardSurface
import com.example.ui.components.EditorialMixedSerifTitle
import com.example.ui.components.EditorialPillButton
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EditorialBackground
import com.example.ui.theme.EditorialSandBlock
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightSurface
import com.example.ui.theme.UkuxThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MenuSettingsScreen(
    state: UkuxUiState,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onNotifyStatus: (String) -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onGenerateBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    onNotifyStatus("Respaldo JSON guardado en tu dispositivo.")
                }.onFailure {
                    onNotifyStatus("No se pudo escribir el archivo de respaldo.")
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onClearAllData()
                    },
                    modifier = Modifier.testTag("confirm_delete_all_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_delete),
                        color = colors.cautionText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = colors.textPrimary
                    )
                }
            }
        )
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
                EditorialSectionHeader("AJUSTES Y CRITERIO")
                Spacer(Modifier.height(10.dp))
                EditorialMixedSerifTitle(
                    romanPrefix = "Tu cuaderno, ",
                    italicPart = "a tu manera",
                    style = MaterialTheme.typography.displayMedium
                )
            }
        }

        // Theme selector: Editorial / Claro / Oscuro
        item {
            EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = stringResource(R.string.section_appearance),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_editorial),
                        swatchPrimary = EditorialBackground,
                        swatchSecondary = EditorialSandBlock,
                        selected = state.preferences.themeMode == ThemeMode.EDITORIAL,
                        onClick = { onSelectTheme(ThemeMode.EDITORIAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_editorial")
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_light),
                        swatchPrimary = LightBackground,
                        swatchSecondary = LightSurface,
                        selected = state.preferences.themeMode == ThemeMode.LIGHT,
                        onClick = { onSelectTheme(ThemeMode.LIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_light")
                    )
                    ThemeOptionCard(
                        label = stringResource(R.string.theme_dark),
                        swatchPrimary = DarkBackground,
                        swatchSecondary = DarkSurface,
                        selected = state.preferences.themeMode == ThemeMode.DARK,
                        onClick = { onSelectTheme(ThemeMode.DARK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_dark")
                    )
                }

                Spacer(Modifier.height(18.dp))
                HorizontalDivider(thickness = 0.75.dp, color = colors.border)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vibración suave",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Aviso háptico discreto al finalizar infusiones y pausas de respiración.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = state.preferences.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.sandBlock,
                            uncheckedBorderColor = colors.border
                        )
                    )
                }
            }
        }

        // Data sovereignty
        item {
            EditorialCardSurface(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = stringResource(R.string.section_data_sovereignty),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.privacy_promise_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "En este dispositivo: ${state.agniLogs.size} notas de bitácora · ${state.favoriteItemIds.size} fichas guardadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(16.dp))
                EditorialPillButton(
                    text = stringResource(R.string.action_export_json),
                    filledPrimary = true,
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        exportLauncher.launch("ukux_ulew_respaldo_$stamp.json")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "export_json_button"
                )
                Spacer(Modifier.height(10.dp))
                EditorialPillButton(
                    text = stringResource(R.string.action_delete_all_data),
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "delete_all_data_button"
                )
            }
        }

        // Editorial Criteria & Medical Disclaimer
        item {
            EditorialCardSurface(
                useSandBackground = true,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Text(
                    text = stringResource(R.string.section_editorial_criteria),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.editorial_disclaimer_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.editorial_disclaimer_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.75.dp, color = colors.border)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Ukux Ulew — Corazón de la Tierra · Edición de bolsillo local-first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    label: String,
    swatchPrimary: Color,
    swatchSecondary: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.sandBlock else colors.background,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.accent else colors.border),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(swatchPrimary)
                        .border(1.dp, colors.border, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(swatchSecondary)
                        .border(1.dp, colors.border, CircleShape)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary
            )
        }
    }
}
