# Bluv Launcher 0.0.2

- New loading screen: no card and no spinner, just a brand line, a slim gradient bar and version chips.
- Redesigned in-game menus: action tiles, grouped switches and sliders, Force Close pinned at the bottom, and the control pages moved to a bottom dock.
- Redesigned account list: rounded avatar, a single-select marker and an action toolbar on every card.
- Redesigned version list: bigger icon, version and loader chips, a single-select marker and a pin / settings / menu toolbar on every card.
- New "Controls" pill in the header that opens Settings → Controls.
- Less stutter in game: the animated gradient clock now pauses while nothing that uses it is on screen.
- About: thanks to Natzxdev and Ority Team for the pre-recording options logic, with a GitHub button.

# Bluv Launcher 0.0.1

- New color picker: one row of round gradient swatches (Green, Red, Yellow, Blue, Purple, Pink, White, Solid black, Custom gradient) that scrolls sideways, with an arrow and fading edge showing there is more to swipe. Older themes keep working for existing users.
- Header: the Liquid Glass toggle and the clock were replaced by an account chip that opens the account manager. Header chips and primary buttons are now pill-shaped.
- Navigation dock is now a short, icon-only strip.
- Home page: the selected Minecraft version moved into the version card (top right); the account and version were removed from the bottom bar.
- Home page: the hero card, the version card and a free slot next to the tabs can show your own photo, GIF or video.
- Wallpaper is clearer in liquid glass mode (lighter scrim, the glass effect is unchanged) and there is an explicit "Choose photo / video" button in Settings → Launcher.
- New default wallpaper. It only replaces the old default one, never a wallpaper you picked.
- Loading screen: black background with an animated "Bluv Launcher" title.
- Home page: the selected Minecraft version card now launches the game ("Launch" replaces "Install" once a version exists) and the account chip in the header is larger.
- Home page: new tabs at the bottom: Changelog, Latest log, Mods, Shaders and Resource packs (Explore opens the download page, Manage opens the version's manager). This also gives the changelog and log back the room they lost on short screens.
- Every photo/video slot has an opacity slider and a Fill / Fit / Stretch option, so pictures are no longer cut off.
- The changelog now follows your language (English, Indonesian, Turkish) and falls back to English.
- File manager: the search field is no longer squeezed out by the toolbar (action buttons are icon-only), and the list sits higher with tighter spacing.
- Rebranded as **Bluv Launcher** by ItsZikz (Rozik), based on Zalith Launcher 2 Plus by Star1xr (itself based on Zalith Launcher 2 by MovTery).
- New design language: shape radii tuned per component, Oxanium font, darker liquid-glass surfaces (default), no blur.
- New layout: header chips, a labeled navigation dock, a hero + install card and a wide play bar on the home page; labeled section lists in Settings, Download and Version settings.
- Redesigned task menu, account cards, file manager, multiplayer page and in-game menu.
- New About page with an unofficial-build notice, source/website buttons and a donation card (translated).
- Removed the invoice/rank and play-time displays.
- Gradient everywhere: buttons, switches, indicators and the header line; presets, custom gradient and an optional flowing animation.
- Redesigned in-game FPS and RAM display.
- Screen recording can capture in-game audio.
- Default green wallpaper and 20% default element transparency.
- Fixed the update notification: it now reads releases of this repository (`vX.Y.Z` tags).
- Removed the statistics feature.
- Home: Mod, Shader and Resource pack tabs come first (Mod is the default) and show the top 3 most downloaded entries as square tiles; Changelog and Latest log moved after them. The side image panel is wider and every tab has its own icon.
- Download: horizontal pill tabs replace the side menu. Settings: grouped pill menu with a new order (General, Gameplay, Manage).
- Account manager redesigned: round avatars with an accent ring, per-type badges, grouped actions and a header with the account count.
- Version manager redesigned: game folders in their own card, accent pills for categories, rounded version cards with an accent ring and grouped actions.
- Floating in-game and control editor menu button uses the new Bluv ring icon.
- Liquid glass is darker with a soft gradient variation; effect itself is unchanged.
- New strings translated for all supported languages.
- Screen recorder: a dialog before recording lets you choose the resolution (same as game, 480p, 720p, 1080p, 1440p), FPS (24, 30, 60), quality (low, medium, high) and whether to record game audio. Lower resolutions also make recording lighter on the game.
- Renderer: new "Automatic" option, now the default. It picks the best built-in renderer for your device (GPU, OpenGL ES level, Vulkan, RAM) when the game launches, and you can still choose any renderer manually. The "Run Benchmark" button was removed.
