# Aethra Design System

Code: `app/src/main/java/com/aethra/design`. Tests: `app/src/test/java/com/aethra/design`.

## Principles

Premium minimalism, depth through layered surfaces, restrained light. Few gradients, no heavy shadows, no glow effects.
Motion settles (slow-out) and never bounces. Own look, not Material, iOS or the original island UI.

## Palette

| Role | Dark | AMOLED | Light |
|---|---|---|---|
| background | #0B0D10 | #000000 | #F4F6FA |
| surface | #151922 | #0B0D11 | #FFFFFF |
| surfaceRaised | #1D2330 | #14181F | #EBEEF5 |
| accent | #8DB8FF | #8DB8FF | #2D5BBE |
| accentSecondary | #B89CFF | #B89CFF | #6445C4 |
| textPrimary | #F4F7FB | #F4F7FB | #0E1218 |
| textSecondary | #A8B0C0 | #A8B0C0 | #4A5366 |

Modes: System (follows device light/dark), Dark, AMOLED, Light. Optional accent adapted from the active wallpaper.
Text and accents are tested for at least 4.5:1 contrast on background and surface (`AethraColorsTest`).
The light accent values are darker than the dark ones on purpose, to keep that contrast.

## Building blocks

- Tokens: `Aethra.colors`, `Aethra.type`, `AethraSpacing`, `AethraShapes`, `AethraMotion`.
- Components: `AethraSurface`, `AethraButton`, `AethraRow`, `AethraSegmented`, `AethraSwitch`, `AethraStatus`, `AethraNavBar`, `AethraText`, `AethraIcon`.
- Icons: `AethraIcons`, 24dp grid, 1.75dp rounded stroke, built from arcs, horizons and points of light.
- Views: `AethraViewBridge` exposes the palette as ARGB ints for the island overlay and legacy pages.

## Logo

Three nested atmosphere layers rise over a horizon line, with a lilac light source behind them. Source:
`res/drawable/ic_aethra_mark.xml` (same vector for the launcher foreground; `ic_aethra_mark_mono.xml` for themed icons).
Background of the adaptive icon is #0B0D10.

## Where the system reaches

- Compose shell: `AethraTheme` (tokens plus a Material3 theme for sheets, dialogs and text fields).
- Wallpaper engine screens (Material3): `AtmoEngineTheme` maps Aethra tokens to a Material scheme. Target for new work: Aethra components.
- Island screens (Views): `Hig` renders Aethra tokens (`Hig(ctx, colors)`).
- Not yet: `IslandOverlay` (the capsule itself), notification and module card content.

Light mode note: Aethra Light uses darker accents (#2D5BBE, #6445C4) than the dark palette because the dark accents fail
4.5:1 on white.
