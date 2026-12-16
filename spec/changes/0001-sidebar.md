# 0001 — Sidebar: reveal drawer

- **Status:** draft
- **Component:** Sidebar (modal navigation drawer)
- **Stock baseline:** https://m3.material.io/components/navigation-drawer/specs
- **Showcase:** Material Playground → Sidebar → Next

## Problem

The stock Material 3 modal navigation drawer slides in over the page and dims the page with a 32% scrim. It reads as an overlay placed on top of the app rather than a space the app owns, and the scrim-heavy entrance adds visual noise to a frequent, lightweight navigation action.

## Proposal

Material Next keeps the stock drawer's content, colors, typography, item shapes, and item behavior. It changes only how the drawer enters and layers: the sidebar is **revealed**, not slid in.

### Layering and motion

- **Sidebar = stationary underlay.** Full height, pinned to the leading edge, `surfaceContainerLow`, square corners. It never translates, scales, fades, or animates its own content on open/close.
- **Page = moving layer.** Drawn above the sidebar. Horizontal offset = `progress × drawer width`. Pure translation — no scale, no opacity change.
- **No scrim.** The page stays at full brightness.
- **Peel cue.** The page's leading corners morph `0dp → 16dp` (`shape.large`), linear with progress. Leading-edge shadow = elevation Level 1 (`1dp`) × progress.
- **Rest state.** At `progress = 1`, the sidebar occupies the leading 82% of the window (capped at 360dp); the trailing strip of the page stays visible.
- **Spring.** Settle uses the Material 3 Expressive default spatial spring (`MotionScheme.defaultSpatialSpec`). Drag is 1:1 with the pointer.

### Dimensions and tokens

| Token | Value |
|---|---|
| Sidebar width | `min(360dp, 82% of window width)` |
| Sidebar container | `surfaceContainerLow`, full height, 0dp corners |
| Page leading corners | `0dp → 16dp` (`shape.large`), linear with progress |
| Page leading shadow | elevation Level 1 (1dp) × progress |
| Scrim | none |

All other tokens stay stock Material 3: drawer items 56dp, active indicator 56×336dp pill radius 28dp in `secondaryContainer`, selected icon/label `onSecondaryContainer`, unselected `onSurfaceVariant`, divider 1dp `outlineVariant` inset 28dp, headline `titleSmall` `onSurfaceVariant`, icons filled when selected and outlined when unselected.

### Behavior

**Open**
- Menu icon in the top app bar.
- Edge swipe: horizontal drag starting within 24dp of the leading edge while the drawer is closed.

**Close**
- Horizontal drag / swipe toward the leading edge.
- Tap the visible page strip (the page is inert while the drawer is open: any tap on the page closes it).
- Select a destination (closes after selection, same as stock).
- System back (closes with the same animation).

**Gestures**
- Progress follows the pointer 1:1.
- On release, fling velocity settles open/closed; otherwise progress > 50% opens, else closes.
- In-flight animations are interruptible and reversible by a new drag.
- System bars and status bar stay fixed; the page is not interactive while the drawer is open.

### What stays stock Material 3

Content anatomy, colors, typography, shapes of items, ripples, selection indicator, labels, icons, badges, dividers, and focus/selection semantics are unchanged. This change is container motion and layering only.

### Prototype notes

- The playground Next mode implements the rules above as a custom reveal container around the stock drawer content and stock `NavigationDrawerItem`s.
- Predictive back preview is not wired in the prototype yet; system back closes the drawer with the spring (same progress model, so it can be added without new tokens).
- The drawer's own corner radius is 0dp in the prototype (underlay); the page carries the rounded corners.

## Accessibility

- Items keep stock `NavigationDrawerItem` semantics and touch targets.
- Open question: reduced-motion fallback — to decide before acceptance.

## Open questions

- Default vs fast spatial spring token.
- Whether the leading-edge shadow should remain at rest open or fade to 0.
- Predictive-back preview integration.
- Reduced-motion behavior.
