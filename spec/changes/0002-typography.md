# 0002 — Typography: readability + style pairing

- **Status:** draft
- **Component:** Typography (Styles)
- **Stock baseline:** https://m3.material.io/styles/typography
- **Showcase:** Material Playground → Typography → Next

## Problem

Stock Material 3 uses Roboto for every role, from display headlines to small labels. The
Expressive type scale adds emphasized styles that increase contrast within that single
family, but one family cannot separate everyday readability in running text from styled
display moments. As a result, titles, body copy, and labels are indistinguishable in voice
from display and headline text, and the type system carries no expressive hierarchy beyond
size, weight, and tracking.

## Proposal

Material Next pairs two typefaces by role while keeping the stock scale intact:

- **Readability typeface — Noto Sans:** used for `title*`, `body*`, and `label*` styles,
  both baseline and emphasized. These are the styles that carry most reading and interface
  text.
- **Style typeface — Unbounded:** used for `display*` and `headline*` styles, both baseline
  and emphasized. These are the large, expressive moments where character matters more than
  long-form legibility.

### Scale and weights

- Sizes, line heights, letter tracking, and weights stay unchanged from stock Material 3 for
  now. Only `fontFamily` is swapped on each style.
- Emphasized styles keep their stock behavior; hierarchy within a role comes from weights
  and tracking exactly as in stock Material 3.

### Fallback and localization

- Non-Latin glyphs fall back to system fonts for now.
- Full localization coverage (per-script typefaces and metrics) is to be determined.

### Licensing

- Both Noto Sans and Unbounded are licensed under the SIL Open Font License 1.1 (OFL-1.1).
- Both families are bundled locally with the app; license texts and attribution are recorded
  in `THIRD-PARTY-NOTICES.md` and `licenses/`.

## Prototype notes

- Material Playground → Typography → Next implements the pairing: the Next mode derives its
  `Typography` from the stock scale by swapping only the font family on all 30 styles (15
  baseline + 15 emphasized) — Unbounded for display and headline, Noto Sans for title, body,
  and label.
- Noto Sans and Unbounded static Regular (400), Medium (500), and Bold (700) fonts are
  bundled in `app/src/main/res/font/`.
- The Typography playground keeps stock M3 mode rendered with Roboto 1:1; the M3 | Next
  header switch toggles between them.
- The Next type-scale viewer reuses the same token list, Baseline/Emphasized toggle, and
  size/line-height meta, rendered in the Next styles.

## Open questions

- Final weights, optical sizing, and variable font axes for both families.
- Tracking and size tuning after seeing the pairing on device.
- Whether emphasized styles need dedicated tuning beyond the stock weight/tracking changes.
- Non-Latin fallback strategy and full localization coverage.
- APK size impact of bundling two families (static instances vs. variable fonts, subsetting).
