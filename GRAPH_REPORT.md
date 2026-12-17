# Project map (UI layer)

Short map kept for faster future edits. Update it only when structure changes.

## Shared design system (`BluvLauncher/src/main/java/com/zikz/bluvlauncher/ui`)
- `theme/BluvThemes.kt`   gradient presets, `bluvColorScheme`, `AccentGradient`, `LocalGradientPhase`, `accentFlow`
- `theme/BluvShapes.kt`   chamfer `Shapes` (passed to the theme) + `BluvButtonShape`
- `theme/Type.kt`         Oxanium typography (font file downloaded at build time into assets/fonts)
- `components/GradientButton.kt`  `Button` wrapper (gradient unless caller passes colors) used app-wide
- `components/GradientRailItem.kt` `NavigationRailItem` wrapper (gradient chamfer tile)
- `components/Switch.kt`  gradient `DefaultSwitch`;  `components/LiquidGlass.kt` glass border + sheen
- `components/_SimpleRail.kt` `TextRailItem` (chamfer gradient indicator);  `components/Chamfer.kt` path helper

## Layout
- `screens/main/MainScreen.kt`  Row[`SideDock`, Column[`ContentHeader`, gradient line, NavigationUI + TaskMenu]]
- `screens/main/SideDock.kt`    dock + header composables
- `screens/content/LauncherScreen.kt` home: QuickActionRow, ContentMenu (changelog/log/custom page), PlayBar
- `screens/content/settings/*`  settings pages (cards use chamfer shapes from `layouts/_SettingsCard.kt`)
- `screens/game/*`              in-game UI; `game/elements/GameBall.kt` = FPS/RAM HUD

## Other
- `viewmodel/LauncherUpgradeViewModel.kt` update check (GitHub releases, `vX.Y.Z` tags)
- `game/recorder/*`             screen + game-audio recorder
- Removed on purpose: statistics screens, crash analyzer (backup of the latter is not part of the repo).
