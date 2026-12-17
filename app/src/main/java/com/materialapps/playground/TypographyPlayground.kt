@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

/**
 * Typography playground: shows the stock Material 3 type scale (baseline and emphasized) with
 * Roboto rendered through the Android system font. There is no Material Next typography change
 * yet, so no M3/Next switch is offered here.
 */
@Composable
fun TypographyPlayground(
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    var isEmphasized by rememberSaveable { mutableStateOf(false) }
    val typography = MaterialTheme.typography

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Typography") },
                actions = {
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

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Type scale",
                    style = MaterialTheme.typography.titleLarge,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isEmphasized,
                        onClick = { isEmphasized = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text("Baseline") },
                    )
                    SegmentedButton(
                        selected = isEmphasized,
                        onClick = { isEmphasized = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text("Emphasized") },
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
                        )
                    }
                }
            }

            FontsInfoCard()
        }
    }
}

@Composable
private fun TypeScaleRow(
    entry: TypeSample,
    emphasized: Boolean,
    typography: Typography,
) {
    val style = styleFor(entry.token, emphasized, typography)
    val tokenLabel = if (emphasized) "${entry.token}Emphasized" else entry.token

    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "$tokenLabel · ${sizeLabel(style)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = entry.sample,
            style = style,
        )
    }
}

@Composable
private fun FontsInfoCard() {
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
                text = "Fonts in Material 3",
                style = MaterialTheme.typography.titleMedium,
            )
            fontNotes.forEach { note ->
                Text(
                    text = "•  $note",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Only Roboto is used here, through the Android system default. " +
                    "No font files are bundled with the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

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
