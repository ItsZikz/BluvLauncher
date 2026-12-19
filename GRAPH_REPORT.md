# Project map (UI layer)

Short map kept for faster future edits. Update it only when structure changes.

## Shared design system (`BluvLauncher/src/main/java/com/zikz/bluvlauncher/ui`)
- `theme/BluvThemes.kt`   gradient presets, `bluvColorScheme`, `AccentGradient`, `LocalGradientPhase`, `accentFlow`
- `theme/BluvShapes.kt`   rounded `Shapes` tuned per size (passed to the theme) + `BluvButtonShape`
- `theme/Type.kt`         Oxanium typography (font file downloaded at build time into assets/fonts)
- `components/GradientButton.kt`  `Button` wrapper (gradient unless caller passes colors) used app-wide
- `components/GradientRailItem.kt` `NavigationRailItem` wrapper (gradient tile)
- `components/Switch.kt`  gradient `DefaultSwitch`;  `components/LiquidGlass.kt` glass border + sheen
- `components/_SimpleRail.kt` `TextRailItem` (gradient indicator);  `components/Indicator.kt` path helper; `components/SectionMenu.kt` labeled section list; `components/GradientProgressBar.kt`

## Layout
- `screens/main/MainScreen.kt`  Row[`SideDock`, Column[`ContentHeader` (chips), gradient line, NavigationUI + TaskMenu]]
- `screens/main/SideDock.kt`    icon-only dock + header chips (brand, back, title, account chip)
- `screens/content/LauncherScreen.kt` home: HomeHeroRow (hero w/ media + version card), ContentMenu (changelog/log/custom page), PlayBar (media slot + standalone Launch)
- `screens/content/settings/*`  settings pages (cards use shapes from `layouts/_SettingsCard.kt`)
- `screens/game/*`              in-game UI; `game/elements/GameBall.kt` = FPS/RAM HUD

## Other
- `viewmodel/LauncherUpgradeViewModel.kt` update check (GitHub releases, `vX.Y.Z` tags)
- `game/recorder/*`             screen + game-audio recorder
- Removed on purpose: statistics screens, crash analyzer (backup of the latter is not part of the repo).
- `screens/content/elements/HomeMedia.kt`  per-slot (hero/panel) photo/GIF/video store + picker dialog + `HomeMediaFill`
- `screens/content/settings/layouts/ThemeSwatchCard.kt`  horizontally scrolling round color swatches
- `screens/splash/BrandTitle.kt`  animated "Bluv Launcher" title (splash)
