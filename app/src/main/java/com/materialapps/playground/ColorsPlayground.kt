@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.materialkolor.dynamiccolor.DynamicColor
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeTonalSpot
import java.util.Locale
import kotlin.math.roundToInt

private data class SeedPreset(
    val name: String,
    val argb: Int,
)

private data class PaletteStrip(
    val title: String,
    val palette: TonalPalette,
    val isError: Boolean = false,
)

private val defaultSeedArgb: Int = 0xFF6750A4.toInt()

private val seedPresets = listOf(
    SeedPreset("Purple", 0xFF6750A4.toInt()),
    SeedPreset("Indigo", 0xFF3F51B5.toInt()),
    SeedPreset("Blue", 0xFF4285F4.toInt()),
    SeedPreset("Cyan", 0xFF00BCD4.toInt()),
    SeedPreset("Teal", 0xFF009688.toInt()),
    SeedPreset("Green", 0xFF4CAF50.toInt()),
    SeedPreset("Amber", 0xFFFFC107.toInt()),
    SeedPreset("Orange", 0xFFFF9800.toInt()),
    SeedPreset("Red", 0xFFF44336.toInt()),
    SeedPreset("Pink", 0xFFE91E63.toInt()),
)

private val toneStops = listOf(0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 99, 100)

/**
 * Colors playground: HCT seed to tonal palettes to a mock-up UI. A seed color is converted to
 * the stock Material 3 Tonal Spot scheme (not Material Next) with Material Color Utilities,
 * showing the five seed-derived palettes plus the fixed Error palette, and re-theming both the
 * page and a miniature Material 3 app preview as the seed or light/dark mode changes.
 */
@Composable
fun ColorsPlayground(
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    var seedArgb by rememberSaveable { mutableStateOf(defaultSeedArgb) }
    var customHex by rememberSaveable { mutableStateOf(defaultSeedArgb.toHexRgb()) }
    var seedError by rememberSaveable { mutableStateOf("") }

    val seedHct = remember(seedArgb) { Hct.fromInt(seedArgb) }
    val (dynamicScheme, generatedScheme) = remember(seedArgb, dark) {
        buildScheme(seedArgb, dark)
    }
    val paletteStrips = remember(dynamicScheme) {
        listOf(
            PaletteStrip("Primary", dynamicScheme.primaryPalette),
            PaletteStrip("Secondary", dynamicScheme.secondaryPalette),
            PaletteStrip("Tertiary", dynamicScheme.tertiaryPalette),
            PaletteStrip("Neutral", dynamicScheme.neutralPalette),
            PaletteStrip("Neutral Variant", dynamicScheme.neutralVariantPalette),
            PaletteStrip("Error", dynamicScheme.errorPalette, isError = true),
        )
    }

    fun applySeed(argb: Int) {
        seedArgb = argb
        customHex = argb.toHexRgb()
        seedError = ""
    }

    fun applyCustomHex() {
        val parsed = parseSeedHex(customHex)
        if (parsed == null) {
            seedError = "Enter a 6-digit hex color such as #6750A4"
        } else {
            applySeed(parsed)
        }
    }

    MaterialExpressiveTheme(
        colorScheme = generatedScheme,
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
                        text = "HCT color seeding",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "A seed color becomes a complete Material 3 scheme through HCT, " +
                            "a color space described by hue, chroma, and tone (perceptual " +
                            "lightness). One seed builds five tonal palettes — Primary, " +
                            "Secondary, Tertiary, Neutral, and Neutral Variant — plus a " +
                            "fixed Error palette (red that is not derived from the seed). " +
                            "Each palette is a ramp from tone 0 (black) to tone 100 (white).",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Under the Tonal Spot variant used here, Primary keeps the seed " +
                            "hue at strong chroma, Secondary stays on that hue with calmer " +
                            "chroma, Tertiary shifts the hue for an accent, and the two Neutral " +
                            "palettes keep only a hint of chroma. Light and dark schemes select " +
                            "different tones from those same ramps for each role, so the whole " +
                            "page — including the mock app below — retints when the seed or " +
                            "mode changes.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "This page shows stock Material 3 (Tonal Spot), not Material Next.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SeedSection(
                    seedArgb = seedArgb,
                    seedHct = seedHct,
                    customHex = customHex,
                    seedError = seedError,
                    onCustomHexChange = {
                        customHex = it
                        seedError = ""
                    },
                    onUseCustomSeed = { applyCustomHex() },
                    onPresetSelected = { applySeed(it) },
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Tonal palettes",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Each ramp lists tones 0, 10, 20, 30, 40, 50, 60, 70, 80, 90, " +
                            "95, 99, and 100. Error is a fixed red palette, not derived from " +
                            "the seed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        paletteStrips.forEach { strip ->
                            ToneStrip(strip)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Mock app",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "A miniature Material 3 screen using the generated scheme. Its " +
                            "components read the same roles as the rest of the page.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MockAppPreview(seedHex = seedArgb.toHexRgb())
                }
            }
        }
    }
}

@Composable
private fun SeedSection(
    seedArgb: Int,
    seedHct: Hct,
    customHex: String,
    seedError: String,
    onCustomHexChange: (String) -> Unit,
    onUseCustomSeed: () -> Unit,
    onPresetSelected: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Seed",
            style = MaterialTheme.typography.titleLarge,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = Color(seedArgb),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(24.dp),
            ) {}
            Text(
                text = "Seed ${seedArgb.toHexRgb()} · HCT " +
                    "H ${seedHct.hue.roundToInt() % 360} · " +
                    "C ${seedHct.chroma.roundToInt()} · " +
                    "T ${seedHct.tone.roundToInt()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            seedPresets.forEach { preset ->
                val selected = preset.argb == seedArgb
                val swatch = Color(preset.argb)
                Surface(
                    onClick = { onPresetSelected(preset.argb) },
                    shape = CircleShape,
                    color = swatch,
                    contentColor = contentColorOn(swatch),
                    border = if (selected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .semantics {
                            contentDescription = "${preset.name} seed ${preset.argb.toHexRgb()}"
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customHex,
                onValueChange = onCustomHexChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Custom seed") },
                placeholder = { Text("#6750A4") },
                isError = seedError.isNotEmpty(),
                supportingText = if (seedError.isNotEmpty()) {
                    { Text(seedError) }
                } else {
                    null
                },
            )
            Button(onClick = onUseCustomSeed) {
                Text("Use seed")
            }
        }
    }
}

@Composable
private fun ToneStrip(strip: PaletteStrip) {
    val palette = strip.palette
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = strip.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "H ${palette.hue.roundToInt() % 360} · " +
                    "C ${palette.chroma.roundToInt()}" +
                    if (strip.isError) " · fixed red, not seeded" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            toneStops.forEach { tone ->
                val tileColor = Color(palette.tone(tone))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = tileColor,
                    contentColor = contentColorOn(tileColor),
                    modifier = Modifier
                        .width(44.dp)
                        .height(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tone.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockAppPreview(seedHex: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Menu",
                    tint = scheme.onSurface,
                )
                Text(
                    text = "Material Next",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "MN",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Your seed, in action",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Every role in this mock app is picked from the generated tonal " +
                        "palettes, so it follows the seed and light/dark mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Primary container",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Content inside this card uses onPrimaryContainer for readable " +
                            "contrast against the container tone.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = {}) {
                        Text("Continue")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MockChip("Calm", scheme.secondaryContainer, scheme.onSecondaryContainer)
                MockChip("Seeded", scheme.secondaryContainer, scheme.onSecondaryContainer)
                MockChip("Accent", scheme.tertiaryContainer, scheme.onTertiaryContainer)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = {}) { Text("Filled") }
                FilledTonalButton(onClick = {}) { Text("Tonal") }
                OutlinedButton(onClick = {}) { Text("Outlined") }
                TextButton(onClick = {}) { Text("Text") }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = scheme.surfaceContainerHigh,
                contentColor = scheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(scheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = scheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Tonal palette ready",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Surface container high · list item",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(color = scheme.outlineVariant)
                    Text(
                        text = "All roles retint from $seedHex",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = scheme.errorContainer,
                contentColor = scheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = scheme.onErrorContainer,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Error notice",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Error colors come from a fixed red palette, not the seed.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockChip(
    label: String,
    color: Color,
    contentColor: Color,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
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

/**
 * Builds the stock Material 3 Tonal Spot scheme for [seedArgb] with Material Color Utilities,
 * returning both the library scheme (for palette inspection) and the Compose [ColorScheme]
 * with every role mapped from the library's dynamic colors.
 */
private fun buildScheme(seedArgb: Int, dark: Boolean): Pair<DynamicScheme, ColorScheme> {
    val dynamicScheme = SchemeTonalSpot(Hct.fromInt(seedArgb), dark, 0.0)
    val colors = MaterialDynamicColors()
    fun role(color: DynamicColor): Color = Color(color.getArgb(dynamicScheme))

    val colorScheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = role(colors.primary()),
        onPrimary = role(colors.onPrimary()),
        primaryContainer = role(colors.primaryContainer()),
        onPrimaryContainer = role(colors.onPrimaryContainer()),
        inversePrimary = role(colors.inversePrimary()),
        secondary = role(colors.secondary()),
        onSecondary = role(colors.onSecondary()),
        secondaryContainer = role(colors.secondaryContainer()),
        onSecondaryContainer = role(colors.onSecondaryContainer()),
        tertiary = role(colors.tertiary()),
        onTertiary = role(colors.onTertiary()),
        tertiaryContainer = role(colors.tertiaryContainer()),
        onTertiaryContainer = role(colors.onTertiaryContainer()),
        error = role(colors.error()),
        onError = role(colors.onError()),
        errorContainer = role(colors.errorContainer()),
        onErrorContainer = role(colors.onErrorContainer()),
        background = role(colors.background()),
        onBackground = role(colors.onBackground()),
        surface = role(colors.surface()),
        onSurface = role(colors.onSurface()),
        surfaceVariant = role(colors.surfaceVariant()),
        onSurfaceVariant = role(colors.onSurfaceVariant()),
        surfaceDim = role(colors.surfaceDim()),
        surfaceBright = role(colors.surfaceBright()),
        surfaceContainerLowest = role(colors.surfaceContainerLowest()),
        surfaceContainerLow = role(colors.surfaceContainerLow()),
        surfaceContainer = role(colors.surfaceContainer()),
        surfaceContainerHigh = role(colors.surfaceContainerHigh()),
        surfaceContainerHighest = role(colors.surfaceContainerHighest()),
        outline = role(colors.outline()),
        outlineVariant = role(colors.outlineVariant()),
        inverseSurface = role(colors.inverseSurface()),
        inverseOnSurface = role(colors.inverseOnSurface()),
        scrim = role(colors.scrim()),
        surfaceTint = role(colors.surfaceTint()),
        primaryFixed = role(colors.primaryFixed()),
        primaryFixedDim = role(colors.primaryFixedDim()),
        onPrimaryFixed = role(colors.onPrimaryFixed()),
        onPrimaryFixedVariant = role(colors.onPrimaryFixedVariant()),
        secondaryFixed = role(colors.secondaryFixed()),
        secondaryFixedDim = role(colors.secondaryFixedDim()),
        onSecondaryFixed = role(colors.onSecondaryFixed()),
        onSecondaryFixedVariant = role(colors.onSecondaryFixedVariant()),
        tertiaryFixed = role(colors.tertiaryFixed()),
        tertiaryFixedDim = role(colors.tertiaryFixedDim()),
        onTertiaryFixed = role(colors.onTertiaryFixed()),
        onTertiaryFixedVariant = role(colors.onTertiaryFixedVariant()),
    )
    return dynamicScheme to colorScheme
}

private fun parseSeedHex(input: String): Int? {
    val hex = input.trim().removePrefix("#")
    if (hex.length != 6) return null
    if (!hex.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }) return null
    val value = hex.toIntOrNull(16) ?: return null
    return 0xFF000000.toInt() or value
}

private fun Int.toHexRgb(): String = "#%06X".format(Locale.US, this and 0xFFFFFF)

/**
 * Picks black or white for a label over [background], whichever has the higher contrast ratio
 * against its relative luminance.
 */
private fun contentColorOn(background: Color): Color {
    val luminance = background.luminance()
    val blackContrast = (luminance + 0.05f) / 0.05f
    val whiteContrast = 1.05f / (luminance + 0.05f)
    return if (blackContrast >= whiteContrast) Color.Black else Color.White
}
