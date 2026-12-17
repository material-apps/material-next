# 0001 — Sidebar: floating push

- **Status:** draft
- **Component:** Sidebar (modal navigation drawer)
- **Stock baseline:** https://m3.material.io/components/navigation-drawer/specs
- **Showcase:** Material Playground → Sidebar → Next

## Problem

The stock Material 3 modal navigation drawer slides in over the page and dims the page with a 32% scrim. It reads as an overlay placed on top of the app rather than a space the app owns, and the scrim-heavy entrance adds visual noise to a frequent, lightweight navigation action.

## Proposal

Material Next keeps the stock drawer's content, colors, typography, item shapes, and item behavior. It changes only how the drawer enters and layers: the sidebar **slides in** on the base plane while the page **lifts into a floating card**, creating a sense of depth.

### Layering and motion

- **Sidebar = sliding base layer.** Full height, pinned to the leading edge, `surfaceContainerLow`, square corners, content inset to system bars. Horizontal translation = `−W × (1 − progress)`: it slides in from off-screen to rest at the leading edge. It sits behind the page.
- **Page = floating card.** Drawn above the sidebar on an opaque `surface`, clipped to its rounded shape. As progress goes `0 → 1`: scale about center `1 → 0.94`; all four corners `0dp → 16dp` (`shape.large`); inner leading-edge shading only: a 20dp black gradient band inside the card's leading edge, dark at the edge and fading inward, peak alpha 10% light / 26% dark, × progress, clipped by the card shape, no outer/ambient shadow; translation = `progress × (W − (1 − 0.94) × windowWidth / 2)`. The translation compensates for the scale-induced leading margin, so the card's leading edge stays flush with the sidebar's trailing edge at every progress.
- **Depth.** The sidebar slides in on the base plane while the page lifts toward the viewer, shrinks, rounds its corners, and gains subtle inner leading-edge shading. Opening reads as moving into depth rather than an overlay covering the page.
- **No scrim.** The page stays at full brightness.
- **All transforms are linear in progress.** No opacity fade; visuals use progress clamped to `0..1`.
- **Rest state.** At `progress = 1`, the sidebar occupies the leading 82% of the window (capped at 360dp). The page is a 94% card with 16dp corners whose leading edge sits at the sidebar's trailing edge; its trailing part is off-screen, and its visible top, bottom, and leading edges show it lifting above the base plane.
- **RTL mirroring.** Leading edge and all translation signs mirror for right-to-left layouts.
- **Spring.** Settle uses the Material 3 Expressive default spatial spring (`MotionScheme.defaultSpatialSpec`). Drag is 1:1 with the pointer.

### Dimensions and tokens

| Token | Value |
|---|---|
| Sidebar width | `min(360dp, 82% of window width)` |
| Sidebar container | `surfaceContainerLow`, full height, 0dp corners |
| Sidebar translation | `−W × (1 − progress)` (RTL mirrored) |
| Page scale | `1 → 0.94` about center, linear with progress |
| Page corners | all four corners `0dp → 16dp` (`shape.large`), linear with progress |
| Page inner leading-edge shading | 20dp black gradient inside the card's leading edge, dark at the edge fading inward, peak alpha 10% light / 26% dark, × progress, clipped by the card shape; no outer/ambient shadow |
| Page translation | `progress × (W − (1 − 0.94) × windowWidth / 2)` (RTL mirrored) |
| Scrim | none |

All other tokens stay stock Material 3: drawer items 56dp, active indicator 56×336dp pill radius 28dp in `secondaryContainer`, selected icon/label `onSecondaryContainer`, unselected `onSurfaceVariant`, divider 1dp `outlineVariant` inset 28dp, headline `titleSmall` `onSurfaceVariant`, icons filled when selected and outlined when unselected.

### Behavior

**Open**
- Menu icon in the top app bar.
- Leading-edge drag: horizontal drag starting within 24dp of the leading edge while the sidebar is closed; that strip is excluded from the platform system gesture so the system back gesture does not take it.
- Page swipe: rightward horizontal swipe starting anywhere on the page content while closed. The detector watches in the Initial pointer pass and consumes only after touch slop when horizontal movement toward the open direction dominates; taps, vertical drags, and leftward drags pass through untouched. Rightward drags on horizontally scrollable content open the sidebar instead of scrolling it. A rightward drag started during a closing animation interrupts and reopens; the detector only yields when the sidebar is fully open and the page overlay owns gestures.

**Close**
- Horizontal drag / swipe toward the leading edge (including on the inert page strip).
- Tap the visible page strip (the page is inert while the sidebar is open: any tap on the page closes it).
- Select a destination (closes after selection, same as stock).
- System back (closes with the same animation if open; otherwise exits the playground).

**Gestures**
- Progress follows the pointer 1:1.
- On release, fling velocity settles open/closed; otherwise progress > 50% opens, else closes.
- In-flight animations are interruptible and reversible by a new drag.
- The page stays fully interactive while closed for taps, vertical scrolling, and leftward horizontal scrolling; the closed-state opener takes precedence over child horizontal scrollables for rightward horizontal drags.
- System bars and status bar stay fixed; the page is not interactive while the sidebar is open.

### What stays stock Material 3

Content anatomy, colors, typography, shapes of items, ripples, selection indicator, labels, icons, badges, dividers, and focus/selection semantics are unchanged. This change is container motion and layering only.

### Prototype notes

- The playground Next mode implements the rules above as a custom floating-push container around the stock drawer content and stock `NavigationDrawerItem`s.
- Visual progress is clamped to `0..1` for every visual value (sidebar translation, page scale, translation, corner radius, inner shading) so spring overshoot never produces a negative corner radius; the spring animation itself may still overshoot internally.
- The leading 24dp edge strip uses `Modifier.systemGestureExclusion()`; the closed-state swipe handler is attached to the demo container as a parent pointer handler (not an overlay) and intercepts only rightward horizontal drags in the Initial pointer pass after slop, so taps, vertical drags, and leftward drags reach page controls and scrollables normally while closed and the drawer stays interactive while open.
- Drag progress is updated directly inside the gesture loop without launching a coroutine per pointer event; settle animations run in the screen scope and can be interrupted by a new drag.
- The inner leading-edge shading is drawn as a 20dp horizontal gradient band inside the page card's leading edge, layered above the card content and automatically clipped by the card's rounded `graphicsLayer` clip+shape, mirrored for RTL, with black peak alpha 10% in light theme and 26% in dark theme scaled by clamped progress; it is non-interactive and hidden at progress 0.
- Predictive back preview is not wired in the prototype yet; system back closes the drawer with the spring (same progress model, so it can be added without new tokens).
- The drawer's own corner radius is 0dp in the prototype; the page card carries the rounded corners.

## Accessibility

- Items keep stock `NavigationDrawerItem` semantics and touch targets.
- Open question: reduced-motion fallback — to decide before acceptance.

## Open questions

- Default vs fast spatial spring token.
- Whether the inner leading-edge shading should ease down at rest open.
- Predictive-back preview integration.
- Reduced-motion behavior.
