package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CormorantSerifFamily
import com.example.ui.theme.UkuxThemeTokens

/**
 * Clean editorial top bar:
 * - Left: crafted tall-uppercase UKUX ULEW wordmark (or thin back button on sub-screens).
 * - Right: ONLY two thin-line icons inside delicate 1dp circles (Search & Menu), 48dp touch targets.
 */
@Composable
fun UkuxTopBar(
    isHome: Boolean,
    sectionTitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    onOpenSearch: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (isHome) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.encabezado),
                        contentDescription = stringResource(R.string.app_brand_wordmark),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("brand_wordmark"),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(colors.textPrimary)
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle_heart_of_earth),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { onNavigateBack?.invoke() },
                        modifier = Modifier.testTag("top_bar_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .border(1.dp, colors.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.cd_navigate_back),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = (sectionTitle ?: stringResource(R.string.app_brand_wordmark)).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("header_search_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.dp, colors.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.cd_open_search),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("header_menu_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.dp, colors.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 0.75.dp,
            color = colors.border
        )
    }
}

/**
 * Small ALL CAPS section header (11-12sp, wide letter spacing) paired with a 0.75dp sand-gray rule.
 */
@Composable
fun EditorialSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
        Spacer(Modifier.width(12.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.75.dp,
            color = colors.border
        )
    }
}

/**
 * Distinctive Ukux Ulew serif heading mixing roman and italic on the same line.
 */
@Composable
fun EditorialMixedSerifTitle(
    romanPrefix: String,
    italicPart: String,
    romanSuffix: String = "",
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    val text = buildAnnotatedString {
        append(romanPrefix)
        withStyle(
            SpanStyle(
                fontFamily = CormorantSerifFamily,
                fontStyle = FontStyle.Italic
            )
        ) {
            append(italicPart)
        }
        append(romanSuffix)
    }
    Text(
        text = text,
        style = style,
        color = colors.textPrimary,
        modifier = modifier
    )
}

/**
 * Standard editorial vertical card strictly following the 5-step anatomy:
 * 1. Sand-tone horizontal top decorative block with rounded corners (optional subtle botanical art)
 * 2. Discreet category label in warm taupe
 * 3. Serif title combining roman and italic
 * 4. Brief, direct paragraph
 * 5. Minimalist textual link ending with thin arrow (→)
 */
@Composable
fun EditorialFeatureCard(
    category: String,
    romanPrefix: String,
    italicPart: String,
    romanSuffix: String = "",
    description: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes illustrationRes: Int? = null,
    accentTag: String? = null,
    testTag: String? = null
) {
    val colors = UkuxThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            // 1. Horizontal sand-tone upper decorative block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (illustrationRes != null) 118.dp else 56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.sandBlock)
            ) {
                if (illustrationRes != null) {
                    val darkInvertFilter = if (colors.isDark) {
                        ColorFilter.colorMatrix(
                            ColorMatrix(
                                floatArrayOf(
                                    -0.85f, 0f, 0f, 0f, 235f,
                                    0f, -0.85f, 0f, 0f, 230f,
                                    0f, 0f, -0.85f, 0f, 222f,
                                    0f, 0f, 0f, 0.72f, 0f
                                )
                            )
                        )
                    } else null

                    Image(
                        painter = painterResource(id = illustrationRes),
                        contentDescription = stringResource(R.string.cd_editorial_illustration),
                        contentScale = ContentScale.Crop,
                        colorFilter = darkInvertFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (colors.isDark) 0.8f else 0.92f)
                    )
                }
                if (accentTag != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .background(
                                color = colors.surface.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(50)
                            )
                            .border(0.75.dp, colors.border, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = accentTag.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // 2. Discreet category label in warm taupe
            Text(
                text = category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )

            Spacer(Modifier.height(6.dp))

            // 3. Serif title combining roman and italic
            EditorialMixedSerifTitle(
                romanPrefix = romanPrefix,
                italicPart = italicPart,
                romanSuffix = romanSuffix,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            // 4. Concise, direct paragraph
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Spacer(Modifier.height(16.dp))

            // 5. Minimalist textual link with thin arrow
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "→",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
            }
        }
    }
}

/**
 * Subtle editorial container card (flat, 1dp fine border, generous padding).
 */
@Composable
fun EditorialCardSurface(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(20.dp),
    useSandBackground: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = UkuxThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (useSandBackground) colors.sandBlock else colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Outlined pill button with 1dp fine border, 48dp minimum touch target, and optional selected fill.
 */
@Composable
fun EditorialPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    filledPrimary: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val colors = UkuxThemeTokens.colors
    val isDarkFill = selected || filledPrimary
    val bgColor = when {
        !enabled -> colors.sandBlock.copy(alpha = 0.5f)
        isDarkFill -> colors.accent
        else -> colors.surface
    }
    val textColor = when {
        !enabled -> colors.textSecondary
        isDarkFill -> colors.onAccent
        else -> colors.textPrimary
    }
    val borderColor = if (isDarkFill) colors.accent else colors.border

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = textColor
            )
        }
    }
}

/**
 * Tactile 1–5 dot selector without harsh ratings or numeric scores.
 */
@Composable
fun EditorialScaleSelector(
    label: String,
    value: Int,
    lowHint: String,
    highHint: String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UkuxThemeTokens.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )
            Text(
                text = when (value) {
                    1 -> lowHint
                    5 -> highHint
                    else -> "$value / 5"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (1..5).forEach { step ->
                val isSelected = step <= value
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onValueChange(step) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (step == value) 28.dp else 22.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) colors.accent else colors.surface)
                            .border(1.dp, if (isSelected) colors.accent else colors.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = step.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onAccent else colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Editorial dark circular FAB for quick present-moment action.
 */
@Composable
fun EditorialCircularFab(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    icon: @Composable () -> Unit
) {
    val colors = UkuxThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.accent,
        contentColor = colors.onAccent,
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
