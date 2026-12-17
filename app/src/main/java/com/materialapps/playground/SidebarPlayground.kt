@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.materialapps.playground

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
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

/** Width of the leading-edge gesture zone that opens the Next sidebar. */
private val EDGE_SWIPE_WIDTH = 24.dp

/** Fling speed above which a released drag settles in the fling direction. */
private val FLING_VELOCITY_THRESHOLD = 400.dp

/** Rest scale of the page when the Next sidebar is open. */
private const val PAGE_CARD_SCALE = 0.94f

/** Rest corner radius of the floating page card when the Next sidebar is open. */
private val PAGE_CARD_CORNER = 16.dp

/** Width of the leading-edge shadow band cast onto the Next sidebar. */
private val SHADOW_BAND_WIDTH = 20.dp

/**
 * Sidebar playground: a stock Material 3 modal navigation drawer over fake destination content,
 * with a top app bar mode switch to compare it against the Material Next floating push sidebar.
 * The stock branch uses Compose Material3 defaults; the Next branch is a draft prototype.
 */
@Composable
fun SidebarPlayground(
    onExit: () -> Unit,
) {
    var isNext by rememberSaveable { mutableStateOf(false) }
    var selectedIndex by rememberSaveable { mutableStateOf(0) }

    if (isNext) {
        SidebarNextDemo(
            selectedIndex = selectedIndex,
            onSelect = { selectedIndex = it },
            onExit = onExit,
            onModeSelected = { isNext = it },
        )
    } else {
        SidebarStockDemo(
            selectedIndex = selectedIndex,
            onSelect = { selectedIndex = it },
            onExit = onExit,
            onModeSelected = { isNext = it },
        )
    }
}

@Composable
private fun SidebarStockDemo(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onExit: () -> Unit,
    onModeSelected: (Boolean) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Back closes the drawer through the predictive-back support in ModalDrawerSheet; only when
    // the drawer is closed does back leave the playground.
    BackHandler(enabled = drawerState.isClosed) {
        onExit()
    }

    fun select(index: Int) {
        onSelect(index)
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawerState) {
                DrawerDestinationsContent(
                    selectedIndex = selectedIndex,
                    onSelect = { index -> select(index) },
                    modifier = Modifier.fillMaxHeight(),
                )
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                            SidebarModeSwitch(
                                isNext = false,
                                onModeSelected = onModeSelected,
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
                SidebarExplanation(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }
        }
    }
}

@Composable
private fun SidebarNextDemo(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onExit: () -> Unit,
    onModeSelected: (Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val controller = remember(scope) { SidebarController(scope) }
    val progress = controller.progress
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val density = LocalDensity.current
    val flingThresholdPx = with(density) { FLING_VELOCITY_THRESHOLD.toPx() }
    val shadowPeakAlpha = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        0.48f
    } else {
        0.18f
    }

    var gestureActive by remember { mutableStateOf(false) }
    val overlayVisible by remember {
        derivedStateOf { progress.value > 0f || gestureActive }
    }

    fun settle(velocityX: Float) {
        val target = when {
            velocityX > flingThresholdPx -> 1f
            velocityX < -flingThresholdPx -> 0f
            progress.value > 0.5f -> 1f
            else -> 0f
        }
        controller.animateTo(target, spatialSpec)
    }

    BackHandler {
        if (progress.value > 0f) {
            controller.animateTo(0f, spatialSpec)
        } else {
            onExit()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val drawerWidth = minOf(360.dp, maxWidth * 0.82f)
        val drawerWidthPx = with(density) { drawerWidth.toPx() }
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val directionSign = if (ltr) 1f else -1f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .pointerInput(drawerWidthPx, rootWidthPx, ltr) {
                    val sign = if (ltr) 1f else -1f
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial,
                        )
                        // While fully open the page overlay owns gestures. A drag started
                        // during a closing animation can still interrupt and reopen.
                        if (progress.value >= 1f) {
                            return@awaitEachGesture
                        }
                        val pointerId = down.id
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, down.position)
                        val downX = down.position.x
                        val downY = down.position.y
                        var dragStartX = 0f
                        var dragStartProgress = 0f
                        var dragging = false

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == pointerId }
                                ?: return@awaitEachGesture
                            tracker.addPosition(change.uptimeMillis, change.position)
                            if (!change.pressed) {
                                if (dragging) {
                                    change.consume()
                                    settle(tracker.calculateVelocity().x * sign)
                                }
                                return@awaitEachGesture
                            }
                            if (!dragging) {
                                val dx = change.position.x - downX
                                val dy = change.position.y - downY
                                if (abs(dx) > viewConfiguration.touchSlop ||
                                    abs(dy) > viewConfiguration.touchSlop
                                ) {
                                    // Intercept only rightward horizontal drags once intent
                                    // is clear. Taps, vertical drags, and leftward drags pass
                                    // through untouched.
                                    val horizontalTowardOpen =
                                        abs(dx) > abs(dy) && dx * sign > 0f
                                    if (!horizontalTowardOpen) {
                                        return@awaitEachGesture
                                    }
                                    dragging = true
                                    controller.cancel()
                                    dragStartProgress = progress.value
                                    dragStartX = downX + sign * viewConfiguration.touchSlop
                                    change.consume()
                                    val next = (dragStartProgress +
                                        sign * (change.position.x - dragStartX) /
                                        drawerWidthPx).coerceIn(0f, 1f)
                                    controller.snapTo(next)
                                }
                            } else {
                                change.consume()
                                val next = (dragStartProgress +
                                    sign * (change.position.x - dragStartX) /
                                    drawerWidthPx).coerceIn(0f, 1f)
                                controller.snapTo(next)
                            }
                        }
                    }
                },
        ) {
            // Leading-edge system gesture exclusion zone: lets edge drags reach the app instead
            // of being stolen by the platform back gesture. No pointer input here; the root
            // container's handler above detects leading-edge drags.
            Box(
                modifier = Modifier
                    .align(if (ltr) Alignment.TopStart else Alignment.TopEnd)
                    .fillMaxHeight()
                    .width(EDGE_SWIPE_WIDTH)
                    .systemGestureExclusion(),
            )

            // Sidebar layer slides in on the base plane, behind the floating page card.
            Box(
                modifier = Modifier
                    .align(if (ltr) Alignment.TopStart else Alignment.TopEnd)
                    .fillMaxHeight()
                    .width(drawerWidth)
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        translationX = -drawerWidthPx * (1f - p) * directionSign
                    }
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                DrawerDestinationsContent(
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        onSelect(index)
                        controller.animateTo(0f, spatialSpec)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }

            // Leading-edge shadow cast by the floating page card onto the sidebar between
            // the drawer and page layers. There is no ambient or all-around shadow: the
            // band sits immediately outside the card's leading edge and fades with progress.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val p = progress.value.coerceIn(0f, 1f)
                        if (p <= 0f) return@drawBehind
                        val scale = 1f - (1f - PAGE_CARD_SCALE) * p
                        val cardHeight = size.height * scale
                        val cardTop = (size.height - cardHeight) / 2f
                        val cornerRadius = PAGE_CARD_CORNER.toPx() * p
                        val bandWidth = SHADOW_BAND_WIDTH.toPx()
                        val edgeColor = Color.Black.copy(alpha = shadowPeakAlpha * p)
                        val clearColor = Color.Black.copy(alpha = 0f)
                        if (directionSign > 0f) {
                            val leadingEdgeX = p * drawerWidthPx
                            val bandLeft = leadingEdgeX - bandWidth
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(clearColor, edgeColor),
                                    startX = bandLeft,
                                    endX = leadingEdgeX,
                                ),
                                topLeft = Offset(bandLeft, cardTop),
                                size = Size(bandWidth, cardHeight),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            )
                        } else {
                            val leadingEdgeX = size.width - p * drawerWidthPx
                            val bandRight = leadingEdgeX + bandWidth
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(edgeColor, clearColor),
                                    startX = leadingEdgeX,
                                    endX = bandRight,
                                ),
                                topLeft = Offset(leadingEdgeX, cardTop),
                                size = Size(bandWidth, cardHeight),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            )
                        }
                    },
            )

            // Floating page card above the sidebar: pure linear transforms driven by
            // progress. All visual values use a clamped progress so spring overshoot can
            // never produce a negative corner radius or off-screen overshoot.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        val scale = 1f - (1f - PAGE_CARD_SCALE) * p
                        scaleX = scale
                        scaleY = scale
                        translationX = p * (
                            drawerWidthPx -
                                (1f - PAGE_CARD_SCALE) * rootWidthPx / 2f
                            ) * directionSign
                        shape = RoundedCornerShape(PAGE_CARD_CORNER * p)
                        clip = true
                    }
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.surface,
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
                                    onClick = { controller.animateTo(1f, spatialSpec) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = "Open navigation drawer",
                                    )
                                }
                            },
                            actions = {
                                SidebarModeSwitch(
                                    isNext = true,
                                    onModeSelected = onModeSelected,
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
                    SidebarNextExplanation(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                    )
                }
                if (overlayVisible) {
                    // Inert page overlay: the page is not interactive while the sidebar is
                    // open. It sits on the moving card, so drags accumulate deltas.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(drawerWidthPx, ltr) {
                                val sign = if (ltr) 1f else -1f
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    gestureActive = true
                                    val pointerId = down.id
                                    val tracker = VelocityTracker()
                                    var dragX = 0f
                                    tracker.addPosition(down.uptimeMillis, Offset.Zero)
                                    val startProgress = progress.value
                                    var dragging = false
                                    try {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull {
                                                it.id == pointerId
                                            } ?: break
                                            // A rightward drag on the root handler (e.g. a
                                            // reopen during the closing animation) wins; let
                                            // it own this gesture.
                                            if (change.isConsumed) break
                                            // Accumulate deltas instead of absolute positions:
                                            // the overlay moves with the transformed page, so
                                            // absolute coordinates are re-mapped each frame.
                                            val deltaX =
                                                (change.position - change.previousPosition).x
                                            dragX += deltaX
                                            tracker.addPosition(
                                                change.uptimeMillis,
                                                Offset(dragX, 0f),
                                            )
                                            change.consume()
                                            if (!change.pressed) {
                                                if (dragging) {
                                                    settle(
                                                        tracker.calculateVelocity().x * sign,
                                                    )
                                                } else {
                                                    controller.animateTo(0f, spatialSpec)
                                                }
                                                break
                                            }
                                            if (!dragging &&
                                                abs(dragX) > viewConfiguration.touchSlop
                                            ) {
                                                dragging = true
                                                controller.cancel()
                                            }
                                            if (dragging) {
                                                val next = (startProgress +
                                                    sign * dragX / drawerWidthPx)
                                                    .coerceIn(0f, 1f)
                                                controller.snapTo(next)
                                            }
                                        }
                                    } finally {
                                        gestureActive = false
                                    }
                                }
                            },
                    )
                }
            }
        }
    }
}

/**
 * Shared drawer destination list: headline, five destinations with the divider before Settings,
 * and stock [NavigationDrawerItem] styling. Used by both the stock and Next branches.
 */
@Composable
private fun DrawerDestinationsContent(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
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
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun SidebarModeSwitch(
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

/**
 * Small controller around the drawer progress so drag and settle coroutines always share one
 * owner and a new drag can interrupt an in-flight animation. Dragging updates the snapshot
 * state directly (no per-pointer-event coroutine); settle animations run in [scope].
 */
private class SidebarController(
    private val scope: CoroutineScope,
) {
    private val progressState = mutableFloatStateOf(0f)
    val progress: State<Float> get() = progressState
    private var job: Job? = null

    fun cancel() {
        job?.cancel()
        job = null
    }

    fun animateTo(target: Float, spec: AnimationSpec<Float>) {
        cancel()
        val start = progressState.floatValue
        job = scope.launch {
            animate(
                initialValue = start,
                targetValue = target,
                animationSpec = spec,
            ) { value, _ ->
                progressState.floatValue = value
            }
        }
    }

    fun snapTo(value: Float) {
        cancel()
        progressState.floatValue = value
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
            .padding(
                start = 24.dp,
                top = 20.dp,
                end = 24.dp,
                bottom = 24.dp,
            ),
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
private fun SidebarNextExplanation(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                start = 24.dp,
                top = 20.dp,
                end = 24.dp,
                bottom = 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Material Next sidebar — floating push (draft)",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "In Material Next the sidebar slides in on the base plane while the page " +
                "lifts toward the viewer and shrinks into a rounded floating card casting a " +
                "soft leading-edge shadow onto the sidebar. Opening reads as moving into " +
                "depth rather than an overlay covering the page. The sidebar's content " +
                "remains stock Material 3.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Text(
            text = "What changes",
            style = MaterialTheme.typography.titleMedium,
        )
        BulletText(
            "Sidebar: full-height surfaceContainerLow layer with square corners, width " +
                "min(360dp, 82% of window width). It slides in from the leading edge, " +
                "translated by −width × (1 − progress).",
        )
        BulletText(
            "Page: opaque surface card drawn above the sidebar. From progress 0 → 1 it " +
                "scales from 100% to 94% about center and translates so its leading edge " +
                "stays flush with the sidebar's trailing edge.",
        )
        BulletText(
            "Depth: the page's four corners morph 0dp → 16dp linearly with progress, and a soft " +
                "leading-edge shadow falls on the sidebar: a 20dp black gradient band, peak " +
                "alpha 18% light / 48% dark, × progress. There is no ambient or all-around " +
                "shadow, so the card appears to lift off the base plane.",
        )
        BulletText(
            "Scrim: none. The page stays at full brightness.",
        )
        BulletText(
            "Pointer: drags follow the pointer 1:1. Open from the menu icon, a drag from the " +
                "leading 24dp edge (excluded from the system back gesture), or a rightward " +
                "horizontal swipe anywhere on the page content. The closed-state detector " +
                "intercepts rightward drags in the Initial pointer pass after touch slop; " +
                "taps, vertical drags, and leftward drags pass through untouched. Release " +
                "flings by velocity; otherwise progress over 50% opens, else closes.",
        )
        BulletText(
            "Interaction: the page is inert while the sidebar is open. Tap the visible page " +
                "strip, drag toward the leading edge, select a destination, or press back to " +
                "close.",
        )

        Text(
            text = "What stays stock Material 3",
            style = MaterialTheme.typography.titleMedium,
        )
        BulletText(
            "Items, colors, typography, active indicator, divider, badges, headline, ripples, " +
                "and selection semantics keep stock navigation drawer values.",
        )

        Text(
            text = "Draft change 0001 — not yet part of the Material Next standard.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
