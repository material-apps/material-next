@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.roundToInt

private data class TypeSample(
    val token: String,
    val sample: String,
)

private val typeScale = listOf(
    TypeSample("displayLarge", "Expressive"),
    TypeSample("displayMedium", "Expressive"),
    TypeSample("displaySmall", "Expressive"),
    TypeSample("headlineLarge", "Headline large"),
    TypeSample("headlineMedium", "Headline medium"),
    TypeSample("headlineSmall", "Headline small"),
    TypeSample("titleLarge", "Title large"),
    TypeSample("titleMedium", "Title medium"),
    TypeSample("titleSmall", "Title small"),
    TypeSample("bodyLarge", "Body large — readable paragraph text for long-form content."),
    TypeSample("bodyMedium", "Body medium — readable paragraph text for supporting content."),
    TypeSample("bodySmall", "Body small — compact supporting text and captions."),
    TypeSample("labelLarge", "Label large"),
    TypeSample("labelMedium", "Label medium"),
    TypeSample("labelSmall", "Label small"),
)

private val fontNotes = listOf(
    "Roboto — the default Material 3 typeface, used by the stock type scale shown above.",
    "Roboto Flex — variable expressive typeface; not part of the default Material 3 " +
        "type scale and not bundled.",
    "Roboto Serif — a serif companion designed for comfortable long-form reading.",
    "Roboto Mono — a monospaced companion for code, tables, and numbers.",
    "Noto Sans — the global fallback family that covers scripts beyond Latin.",
)

private val nextFontNotes = listOf(
    "Noto Sans — the readability typeface for title, body, and label styles, baseline " +
        "and emphasized. OFL-1.1, Google Fonts.",
    "Unbounded — the style typeface for display and headline styles, baseline and " +
        "emphasized. OFL-1.1, Google Fonts.",
    "Both families are bundled locally with the app for this playground; notices are in " +
        "THIRD-PARTY-NOTICES.md.",
)

private val NotoSans = FontFamily(
    Font(R.font.noto_sans_regular, FontWeight.Normal),
    Font(R.font.noto_sans_medium, FontWeight.Medium),
    Font(R.font.noto_sans_bold, FontWeight.Bold),
)

private val Unbounded = FontFamily(
    Font(R.font.unbounded_regular, FontWeight.Normal),
    Font(R.font.unbounded_medium, FontWeight.Medium),
    Font(R.font.unbounded_bold, FontWeight.Bold),
)

/**
 * Typography playground: shows the stock Material 3 type scale (baseline and emphasized) with
 * Roboto rendered through the Android system font, and a draft Material Next mode that swaps in
 * Noto Sans for readability roles and Unbounded for display and headline roles.
 */
@Composable
fun TypographyPlayground(
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    var isNext by rememberSaveable { mutableStateOf(false) }
    var isEmphasized by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Typography") },
                actions = {
                    TypographyModeSwitch(
                        isNext = isNext,
                        onModeSelected = { isNext = it },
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
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        if (isNext) {
            TypographyNextContent(
                isEmphasized = isEmphasized,
                onEmphasizedChange = { isEmphasized = it },
                modifier = contentModifier,
            )
        } else {
            TypographyStockContent(
                isEmphasized = isEmphasized,
                onEmphasizedChange = { isEmphasized = it },
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun TypographyModeSwitch(
    isNext: Boolean,
    onModeSelected: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compactPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SegmentedButton(
            selected = !isNext,
            onClick = { onModeSelected(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            contentPadding = compactPadding,
            icon = {},
            label = {
                Text(
                    text = "M3",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
        SegmentedButton(
            selected = isNext,
            onClick = { onModeSelected(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            contentPadding = compactPadding,
            icon = {},
            label = {
                Text(
                    text = "Next",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
    }
}

@Composable
private fun TypographyStockContent(
    isEmphasized: Boolean,
    onEmphasizedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Roboto",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Roboto is the default Material 3 typeface and is rendered here " +
                    "through the Android system font, so no font file is bundled. The " +
                    "Material 3 type scale has 15 baseline styles and 15 emphasized styles " +
                    "across the Display, Headline, Title, Body, and Label roles. This screen " +
                    "shows stock Material 3; no Material Next typography change exists yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TypeScaleSection(
            typography = typography,
            isEmphasized = isEmphasized,
            onEmphasizedChange = onEmphasizedChange,
        )

        FontsInfoCard(title = "Fonts in Material 3", notes = fontNotes) {
            Text(
                text = "Only Roboto is used here, through the Android system default. " +
                    "No font files are bundled with the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TypographyNextContent(
    isEmphasized: Boolean,
    onEmphasizedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Noto Sans + Unbounded",
                style = MaterialTheme.typography.headlineMedium.withFontFamily(Unbounded),
            )
            Text(
                text = "Draft Material Next typography pairs two typefaces. Noto Sans carries " +
                    "everyday readability for title, body, and label styles; Unbounded adds " +
                    "style to display and headline moments. Both apply to baseline and " +
                    "emphasized styles. Sizes, line heights, tracking, and weights stay on " +
                    "the stock Material 3 type scale for now; only the font family changes.",
                style = MaterialTheme.typography.bodyLarge.withFontFamily(NotoSans),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Draft — no accepted Material Next change yet. See " +
                    "spec/changes/0002-typography.md.",
                style = MaterialTheme.typography.bodyMedium.withFontFamily(NotoSans),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TypeScaleSection(
            typography = typography,
            isEmphasized = isEmphasized,
            onEmphasizedChange = onEmphasizedChange,
            isNext = true,
        )

        FontsInfoCard(
            title = "Fonts in Material Next (draft)",
            notes = nextFontNotes,
            fontFamily = NotoSans,
        ) {
            Text(
                text = "Non-Latin scripts fall back to system fonts for now. Only the font " +
                    "family is swapped; sizes, line heights, tracking, and weights stay stock.",
                style = MaterialTheme.typography.bodySmall.withFontFamily(NotoSans),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TypeScaleSection(
    typography: Typography,
    isEmphasized: Boolean,
    onEmphasizedChange: (Boolean) -> Unit,
    isNext: Boolean = false,
) {
    val controlLabelStyle = MaterialTheme.typography.labelLarge
        .withFontFamily(if (isNext) NotoSans else null)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Type scale",
            style = MaterialTheme.typography.titleLarge
                .withFontFamily(if (isNext) NotoSans else null),
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !isEmphasized,
                onClick = { onEmphasizedChange(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                label = { Text(text = "Baseline", style = controlLabelStyle) },
            )
            SegmentedButton(
                selected = isEmphasized,
                onClick = { onEmphasizedChange(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                label = { Text(text = "Emphasized", style = controlLabelStyle) },
            )
        }
        Column {
            typeScale.forEachIndexed { index, entry ->
                if (index > 0) {
                    HorizontalDivider()
                }
                TypeScaleRow(
                    entry = entry,
                    emphasized = isEmphasized,
                    typography = typography,
                    isNext = isNext,
                )
            }
        }
    }
}

@Composable
private fun TypeScaleRow(
    entry: TypeSample,
    emphasized: Boolean,
    typography: Typography,
    isNext: Boolean,
) {
    val style = styleFor(entry.token, emphasized, typography)
        .withFontFamily(if (isNext) nextFontFamilyFor(entry.token) else null)
    val tokenLabel = if (emphasized) "${entry.token}Emphasized" else entry.token

    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "$tokenLabel · ${sizeLabel(style)}",
            style = MaterialTheme.typography.labelSmall
                .withFontFamily(if (isNext) NotoSans else null),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = entry.sample,
            style = style,
        )
    }
}

@Composable
private fun FontsInfoCard(
    title: String,
    notes: List<String>,
    fontFamily: FontFamily? = null,
    footnote: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.withFontFamily(fontFamily),
            )
            notes.forEach { note ->
                Text(
                    text = "•  $note",
                    style = MaterialTheme.typography.bodyMedium.withFontFamily(fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            footnote()
        }
    }
}

private fun TextStyle.withFontFamily(family: FontFamily?): TextStyle =
    if (family != null) copy(fontFamily = family) else this

private fun nextFontFamilyFor(token: String): FontFamily =
    if (token.startsWith("display") || token.startsWith("headline")) Unbounded else NotoSans

private fun styleFor(
    token: String,
    emphasized: Boolean,
    typography: Typography,
): TextStyle = when (token) {
    "displayLarge" -> if (emphasized) typography.displayLargeEmphasized else typography.displayLarge
    "displayMedium" -> if (emphasized) typography.displayMediumEmphasized else typography.displayMedium
    "displaySmall" -> if (emphasized) typography.displaySmallEmphasized else typography.displaySmall
    "headlineLarge" -> if (emphasized) typography.headlineLargeEmphasized else typography.headlineLarge
    "headlineMedium" -> if (emphasized) typography.headlineMediumEmphasized else typography.headlineMedium
    "headlineSmall" -> if (emphasized) typography.headlineSmallEmphasized else typography.headlineSmall
    "titleLarge" -> if (emphasized) typography.titleLargeEmphasized else typography.titleLarge
    "titleMedium" -> if (emphasized) typography.titleMediumEmphasized else typography.titleMedium
    "titleSmall" -> if (emphasized) typography.titleSmallEmphasized else typography.titleSmall
    "bodyLarge" -> if (emphasized) typography.bodyLargeEmphasized else typography.bodyLarge
    "bodyMedium" -> if (emphasized) typography.bodyMediumEmphasized else typography.bodyMedium
    "bodySmall" -> if (emphasized) typography.bodySmallEmphasized else typography.bodySmall
    "labelLarge" -> if (emphasized) typography.labelLargeEmphasized else typography.labelLarge
    "labelMedium" -> if (emphasized) typography.labelMediumEmphasized else typography.labelMedium
    "labelSmall" -> if (emphasized) typography.labelSmallEmphasized else typography.labelSmall
    else -> typography.bodyLarge
}

private fun sizeLabel(style: TextStyle): String {
    val size = if (style.fontSize.isSpecified) formatSp(style.fontSize.value) else "—"
    val lineHeight = if (style.lineHeight.isSpecified) formatSp(style.lineHeight.value) else "—"
    return "$size / $lineHeight"
}

private fun formatSp(value: Float): String {
    val rounded = value.roundToInt()
    return if (value == rounded.toFloat()) "${rounded}sp" else "${value}sp"
}
