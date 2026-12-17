@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

private data class ColorRole(
    val name: String,
    val color: Color,
    val contentColor: Color,
)

private data class ColorSection(
    val title: String,
    val roles: List<ColorRole>,
)

/**
 * Colors playground: the stock Material 3 baseline color scheme (default purple seed, no dynamic
 * color) rendered as full-width swatches for every semantic color role. A top app bar switch
 * flips the playground between the stock light and dark schemes. No Material Next color change
 * exists yet, so only stock M3 is shown.
 */
@Composable
fun ColorsPlayground(
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }

    MaterialExpressiveTheme(
        colorScheme = if (dark) darkColorScheme() else lightColorScheme(),
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Colors",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        ThemeModeSwitch(
                            dark = dark,
                            onDarkChange = { dark = it },
                            modifier = Modifier.padding(end = 4.dp),
                        )
                        IconButton(onClick = onExit) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Exit playground",
                            )
                        }
                    },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Stock Material 3 color scheme",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Material 3 colors are semantic roles, not fixed swatches. Each " +
                            "role maps to a tone in a tonal palette derived from a seed color, " +
                            "so components ask for a purpose such as primary or surface instead " +
                            "of a literal hue. Both the light and dark schemes are shown here " +
                            "for the stock baseline: the default purple seed with dynamic color " +
                            "and wallpaper theming turned off. Hex values are listed for every " +
                            "role and update when the theme switches.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                colorSections(MaterialTheme.colorScheme).forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            section.roles.forEach { role ->
                                ColorSwatchRow(role)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeSwitch(
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compactPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SegmentedButton(
            selected = !dark,
            onClick = { onDarkChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            contentPadding = compactPadding,
            icon = {},
            label = {
                Text(
                    text = "Light",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
        SegmentedButton(
            selected = dark,
            onClick = { onDarkChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            contentPadding = compactPadding,
            icon = {},
            label = {
                Text(
                    text = "Dark",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
    }
}

@Composable
private fun ColorSwatchRow(role: ColorRole) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = role.color,
        contentColor = role.contentColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = role.name,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = role.color.toHex(),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

private fun colorSections(scheme: ColorScheme): List<ColorSection> = listOf(
    ColorSection(
        title = "Primary",
        roles = listOf(
            ColorRole("primary", scheme.primary, scheme.onPrimary),
            ColorRole("onPrimary", scheme.onPrimary, scheme.primary),
            ColorRole("primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer),
            ColorRole("onPrimaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer),
        ),
    ),
    ColorSection(
        title = "Secondary",
        roles = listOf(
            ColorRole("secondary", scheme.secondary, scheme.onSecondary),
            ColorRole("onSecondary", scheme.onSecondary, scheme.secondary),
            ColorRole(
                "secondaryContainer",
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
            ),
            ColorRole(
                "onSecondaryContainer",
                scheme.onSecondaryContainer,
                scheme.secondaryContainer,
            ),
        ),
    ),
    ColorSection(
        title = "Tertiary",
        roles = listOf(
            ColorRole("tertiary", scheme.tertiary, scheme.onTertiary),
            ColorRole("onTertiary", scheme.onTertiary, scheme.tertiary),
            ColorRole("tertiaryContainer", scheme.tertiaryContainer, scheme.onTertiaryContainer),
            ColorRole("onTertiaryContainer", scheme.onTertiaryContainer, scheme.tertiaryContainer),
        ),
    ),
    ColorSection(
        title = "Error",
        roles = listOf(
            ColorRole("error", scheme.error, scheme.onError),
            ColorRole("onError", scheme.onError, scheme.error),
            ColorRole("errorContainer", scheme.errorContainer, scheme.onErrorContainer),
            ColorRole("onErrorContainer", scheme.onErrorContainer, scheme.errorContainer),
        ),
    ),
    ColorSection(
        title = "Surfaces",
        roles = listOf(
            ColorRole("surface", scheme.surface, scheme.onSurface),
            ColorRole("onSurface", scheme.onSurface, scheme.surface),
            ColorRole("surfaceVariant", scheme.surfaceVariant, scheme.onSurfaceVariant),
            ColorRole("onSurfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant),
            ColorRole("surfaceDim", scheme.surfaceDim, scheme.onSurface),
            ColorRole("surfaceBright", scheme.surfaceBright, scheme.onSurface),
            ColorRole("surfaceContainerLowest", scheme.surfaceContainerLowest, scheme.onSurface),
            ColorRole("surfaceContainerLow", scheme.surfaceContainerLow, scheme.onSurface),
            ColorRole("surfaceContainer", scheme.surfaceContainer, scheme.onSurface),
            ColorRole("surfaceContainerHigh", scheme.surfaceContainerHigh, scheme.onSurface),
            ColorRole("surfaceContainerHighest", scheme.surfaceContainerHighest, scheme.onSurface),
            ColorRole("inverseSurface", scheme.inverseSurface, scheme.inverseOnSurface),
            ColorRole("inverseOnSurface", scheme.inverseOnSurface, scheme.inverseSurface),
        ),
    ),
    ColorSection(
        title = "Utility",
        roles = listOf(
            ColorRole("outline", scheme.outline, readableOn(scheme.outline, scheme)),
            ColorRole(
                "outlineVariant",
                scheme.outlineVariant,
                readableOn(scheme.outlineVariant, scheme),
            ),
            ColorRole("scrim", scheme.scrim, readableOn(scheme.scrim, scheme)),
            ColorRole(
                "inversePrimary",
                scheme.inversePrimary,
                readableOn(scheme.inversePrimary, scheme),
            ),
            ColorRole(
                "surfaceTint",
                scheme.surfaceTint,
                readableOn(scheme.surfaceTint, scheme),
            ),
        ),
    ),
)

/**
 * Picks the higher-contrast neutral label color ([ColorScheme.onSurface] or
 * [ColorScheme.surface]) for roles that have no direct Material on-role pair.
 */
private fun readableOn(background: Color, scheme: ColorScheme): Color {
    val onSurfaceContrast = contrastRatio(scheme.onSurface, background)
    val surfaceContrast = contrastRatio(scheme.surface, background)
    return if (onSurfaceContrast >= surfaceContrast) scheme.onSurface else scheme.surface
}

private fun contrastRatio(first: Color, second: Color): Float {
    val firstLuminance = first.luminance()
    val secondLuminance = second.luminance()
    val lighter = maxOf(firstLuminance, secondLuminance)
    val darker = minOf(firstLuminance, secondLuminance)
    return (lighter + 0.05f) / (darker + 0.05f)
}

private fun Color.toHex(): String = "#%06X".format(Locale.US, 0xFFFFFF and toArgb())
