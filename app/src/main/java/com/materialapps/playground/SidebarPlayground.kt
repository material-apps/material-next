@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class Destination(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val badge: String? = null,
)

private val destinations = listOf(
    Destination("Home", Icons.Outlined.Home, Icons.Filled.Home),
    Destination("Search", Icons.Outlined.Search, Icons.Filled.Search),
    Destination("Favorites", Icons.Outlined.Favorite, Icons.Filled.Favorite, badge = "3"),
    Destination("Info", Icons.Outlined.Info, Icons.Filled.Info),
    Destination("Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
)

/** The last destination sits below a divider, so the first group is indices 0..3. */
private const val DIVIDER_BEFORE_INDEX = 4

/**
 * Sidebar playground: a stock Material 3 modal navigation drawer over fake destination content.
 * The drawer, its items, colors, shape, width, and scrim all use Compose Material3 defaults.
 */
@Composable
fun SidebarPlayground(
    onExit: () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedIndex by rememberSaveable { mutableStateOf(0) }

    // Back closes the drawer through the predictive-back support in ModalDrawerSheet; only when
    // the drawer is closed does back leave the playground.
    BackHandler(enabled = drawerState.isClosed) {
        onExit()
    }

    fun select(index: Int) {
        selectedIndex = index
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawerState) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                ) {
                    Text(
                        text = "Sidebar",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            start = 28.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = 8.dp,
                        ),
                    )
                    destinations.forEachIndexed { index, destination ->
                        if (index == DIVIDER_BEFORE_INDEX) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    start = 28.dp,
                                    top = 8.dp,
                                    end = 28.dp,
                                    bottom = 8.dp,
                                ),
                            )
                        }
                        DrawerDestinationItem(
                            destination = destination,
                            selected = index == selectedIndex,
                            onClick = { select(index) },
                        )
                    }
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = destinations[selectedIndex].label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open navigation drawer",
                            )
                        }
                    },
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
            SidebarExplanation(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }
}

@Composable
private fun DrawerDestinationItem(
    destination: Destination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val badgeText = destination.badge
    NavigationDrawerItem(
        label = {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = null,
            )
        },
        badge = if (badgeText != null) {
            {
                Badge {
                    Text(badgeText)
                }
            }
        } else {
            null
        },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}

@Composable
private fun SidebarExplanation(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Modal navigation drawer",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "The sidebar is a Material 3 modal navigation drawer. It slides in from the " +
                "leading edge over the app content and dims the page behind a 32% scrim. Every " +
                "part on this screen uses the stock Compose Material3 components with their " +
                "default Material 3 values, so the behavior and styling match the spec 1:1.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Text(
            text = "Status and usage",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Material 3 Expressive no longer recommends the navigation drawer; an " +
                "expanded navigation rail is preferred. This playground shows the stock " +
                "drawer as a fallback reference.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = "Dimensions and tokens",
            style = MaterialTheme.typography.titleMedium,
        )
        BulletText(
            "Sheet: 360dp wide, 16dp end corners, surfaceContainerLow container, Level0 elevation.",
        )
        BulletText(
            "Items: 56dp tall with single-line labels, a 24dp icon before the label, and an " +
                "optional badge at the end.",
        )
        BulletText(
            "Icons: optional, but use them for all destinations or none, always before the " +
                "label. Selected destinations show the filled icon; unselected destinations " +
                "show the outlined icon.",
        )
        BulletText(
            "Labels: required and single-line. Truncate with an ellipsis — never wrap or " +
                "shrink the text.",
        )
        BulletText(
            "Active indicator: 56 × 336dp pill with a 28dp radius in secondaryContainer. " +
                "Selected icons and labels use onSecondaryContainer; unselected items use " +
                "onSurfaceVariant.",
        )
        BulletText(
            "Divider: 1dp outlineVariant, inset 28dp from the drawer edge.",
        )
        BulletText(
            "Headline: titleSmall in onSurfaceVariant.",
        )
        BulletText(
            "Scrim: 32% over the scrim color.",
        )

        Text(
            text = "Behavior",
            style = MaterialTheme.typography.titleMedium,
        )
        BulletText(
            "Open the drawer with the menu icon in the top app bar.",
        )
        BulletText(
            "Selecting a destination moves the active indicator and closes the drawer.",
        )
        BulletText(
            "The drawer also closes when you tap the scrim, swipe toward the drawer edge, " +
                "or press back.",
        )
        BulletText(
            "Pressing back while the drawer is closed exits the playground and returns to " +
                "the catalog.",
        )

        Text(
            text = "Compose",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "The playground builds the drawer with the stock Material3 APIs:",
            style = MaterialTheme.typography.bodyMedium,
        )
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = SIDEBAR_CODE,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun BulletText(text: String) {
    Text(
        text = "• $text",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private val SIDEBAR_CODE = """
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawerState) {
                val selected = selectedIndex == 0
                NavigationDrawerItem(
                    label = { Text("Home") },
                    selected = selected,
                    onClick = {
                        selectedIndex = 0
                        scope.launch { drawerState.close() }
                    },
                    icon = {
                        Icon(
                            imageVector = if (selected) {
                                Icons.Filled.Home
                            } else {
                                Icons.Outlined.Home
                            },
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier.padding(
                        NavigationDrawerItemDefaults.ItemPadding,
                    ),
                )
                // ...more destinations, then a divider, then Settings
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Home") },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open navigation drawer",
                            )
                        }
                    },
                )
            },
        ) { padding ->
            // Destination content
        }
    }
""".trimIndent()
