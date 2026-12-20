<p align="center">
  <img src="BluvLauncher/src/main/res/drawable/img_launcher.png" width="140" alt="Bluv Launcher logo">
</p>

<h1 align="center">Bluv Launcher</h1>

<p align="center">
  A fast, elegant Minecraft: Java Edition launcher for Android, with a dark liquid-glass UI,<br>
  gradient themes and a fully custom interface.
</p>

<p align="center">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-35D477?style=flat-square"></a>
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%208.0%2B-35D477?style=flat-square">
  <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-26-14B8A6?style=flat-square">
  <a href="https://github.com/ItsZikz/BluvLauncher/releases"><img alt="Release" src="https://img.shields.io/github/v/release/ItsZikz/BluvLauncher?style=flat-square&color=35D477"></a>
  <a href="https://github.com/ItsZikz/BluvLauncher/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/ItsZikz/BluvLauncher?style=flat-square&color=35D477"></a>
</p>

<p align="center">
  <a href="https://bluv.web.id">Website</a> ·
  <a href="https://github.com/ItsZikz/BluvLauncher/releases">Download</a> ·
  <a href="https://channel.bluv.web.id">WhatsApp Channel</a> ·
  <a href="https://sociabuzz.com/bluv/tribe">Support the project</a> ·
  <a href="https://github.com/ItsZikz/BluvLauncher/issues">Report a bug</a>
</p>

---

> **Bluv Launcher** is an unofficial build based on [Zalith Launcher 2 Plus](https://github.com/Star1xr/ZalithLauncher2Plus) by **Star1xr**,
> which is itself based on [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2) by **MovTery** and contributors.
> Bluv Launcher is maintained by **ItsZikz (Rozik)**. It is **not** an official Zalith Launcher release and is **not** affiliated with Mojang or Microsoft.

## Updates

Bluv Launcher checks the latest GitHub release of this repository on start-up. Tag your releases as `vX.Y.Z`
(for example `v0.0.2`); the version code is `major*10000 + minor*100 + patch`, and the release workflow builds the
APKs with the tag as the app version, so the update dialog appears for everyone running an older build.

## Table of contents

- [Highlights](#highlights)
- [Themes and design](#themes-and-design)
- [Screen recording with game audio](#screen-recording-with-game-audio)
- [Requirements](#requirements)
- [Building from source](#building-from-source)
- [Secrets and configuration](#secrets-and-configuration)
- [Project structure](#project-structure)
- [FAQ](#faq)
- [Community and support](#community-and-support)
- [License and credits](#license-and-credits)

## Highlights

| | |
|---|---|
| **Tuned shapes** | Plain square/rounded shapes with a radius chosen per component: tiny tags stay tight, buttons and fields are softly rounded, cards and dialogs get a calm medium radius. Paired with the Oxanium typeface. |
| **Dark liquid-glass UI** | Translucent dark glass cards with a glowing gradient edge. No blur, so it stays smooth on weak GPUs. |
| **Gradient everywhere** | Buttons, switches, the navigation dock and the header line all use the accent gradient. Pick a swatch (Green, Red, Yellow, Blue, Purple, Pink, White, Solid black) or build your own two-color gradient. |
| **Flowing gradient** | The accent gradient can slowly flow across the UI. It only redraws, never recomposes, so it stays light. |
| **Layout** | Pill-shaped header chips (brand and version, page title, current account), a short icon-only navigation dock on the left, and a home page with a hero card, a Minecraft version card (Launch / Install) and tabs for Changelog, Latest log, Mods, Shaders and Resource packs. |
| **Your own media on Home** | The hero card, the version card and a free slot next to the tabs can show your own photo, GIF or video, with an opacity slider and Fill / Fit / Stretch. |
| **Localized changelog** | The in-launcher changelog follows your language (English, Indonesian, Turkish) and falls back to English. |
| **Oxanium font** | The whole UI uses the Oxanium typeface. |
| **Game audio recording** | Screen recording can capture the in-game sound, not just the microphone (Android 10+). |
| **Default wallpaper** | A night-forest Minecraft-style wallpaper is installed on first launch; change or remove it any time. |
| **Latest MobileGlues** | The newest MobileGlues release is fetched automatically at build time. |
| **Many languages** | The launcher UI is translated into a large set of languages and follows your system language. |

## Themes and design

- **Liquid glass mode** (default; Settings → Launcher): near-black translucent glass, light-catching rim, soft top sheen. No blur.
- **Color themes**: a sideways-scrolling row of swatches: Green (default), Red, Yellow, Blue, Purple, Pink, White, Solid black and **Custom gradient** (pick any two colors). Themes from earlier versions keep working.
- **Flowing gradient** toggle in the same page.
- **Dark mode is the default**; light and system-follow modes remain available.
- **Element transparency** defaults to 20% and can be adjusted in the same settings page.
- **Custom backgrounds**: pick your own image or video wallpaper instead of the default.

## Screen recording with game audio

Start recording from the in-game menu. On Android 10+ the launcher uses `AudioPlaybackCapture` with
`MediaProjection` to record the game's own sound and muxes it with the video into a single MP4 saved under
`Movies/Bluv Recordings`. You will be asked for microphone permission (required by Android for audio capture)
and for screen-capture consent. If you decline, or the device is older, it falls back to video-only recording.
The behavior is controlled by the `recordGameAudio` setting (enabled by default).

## Requirements

- Android 8.0 (API 26) or newer
- 64-bit ARM device recommended (arm64-v8a); x86_64 and armeabi-v7a builds are also produced
- A GPU/driver supported by one of the bundled renderers (MobileGlues, GL4ES, LTW, Zink, Turnip and others)

## Building from source

Prerequisites: JDK 17, Android SDK platform 37, NDK `25.2.9519653`, and internet access during the first build
(the build downloads MobileGlues, the native library plugin and the Oxanium font).

```bash
git clone https://github.com/ItsZikz/BluvLauncher.git
cd BluvLauncher

# Debug APK for a single architecture
./gradlew BluvLauncher:assembleDebug -Darch=arm64

# Release APK (signed with your keystore secrets, see below)
./gradlew BluvLauncher:assembleRelease -Darch=arm64
```

Valid `-Darch` values: `arm64`, `arm`, `x86_64`, `all` (default).
Run the unit tests with `./gradlew BluvLauncher:testDebugUnitTest`.

> If the Oxanium download fails (offline build), the launcher still works and falls back to the system font.
> You can also place `Oxanium.ttf` manually in `BluvLauncher/src/main/assets/fonts/`.

## Secrets and configuration

Never commit keys. Provide them as **GitHub Actions secrets** (Settings → Secrets and variables → Actions)
or as environment variables for local builds.

| Name | Purpose |
|---|---|
| `OAUTH_CLIENT_ID` | Application (client) ID of your Microsoft Entra app, used for Microsoft account login |
| `CURSEFORGE_API_KEY` | CurseForge API key used for CurseForge search and downloads |
| `KEYSTORE_BASE64` | Release keystore encoded as base64 (`base64 -w0 release.jks`) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

Without the keystore secrets, release builds are signed with the bundled debug keystore.
For local builds you can instead create `.oauth_client_id.txt` and `.curseforge_api.txt` in the repository root
(both are git-ignored).

### Setting up Microsoft login (Microsoft Entra)

1. Open <https://entra.microsoft.com> → **Identity → Applications → App registrations → New registration**.
2. Name it `Bluv Launcher`. For **Supported account types** choose **Personal Microsoft accounts only**
   (the launcher signs in against the `/consumers` tenant).
3. Open **Authentication → Advanced settings** and set **Allow public client flows** to **Yes**.
   The launcher uses the OAuth *device code* flow, so no client secret and no redirect URI are needed.
4. Copy the **Application (client) ID** and save it as the `OAUTH_CLIENT_ID` secret.
5. Minecraft services only accept app registrations approved by Mojang. Submit your client ID through the form at
   <https://aka.ms/AppRegInfo>. Until it is approved, sign-in can fail with an "Invalid app registration" error.

### Setting up CurseForge

1. Sign in at <https://console.curseforge.com> and create an API key.
2. Save it as the `CURSEFORGE_API_KEY` secret. The launcher sends it as the `x-api-key` header to CurseForge only.

### Continuous integration

| Workflow | Trigger | Result |
|---|---|---|
| `push_ci.yml` | push / pull request | Debug build, APK artifacts |
| `release_ci.yml` | GitHub release published | Signed release APKs attached to the release |
| `last.yml` | manual | Pre-release build |

## Project structure

```
BluvLauncher/            Main Android app (Compose UI, launcher core, recorder)
  src/main/java/.../game/recorder/    Screen + game audio recorder
  src/main/java/.../ui/theme/         Colors, gradient themes, Oxanium typography
ColorPicker/             Color picker library
LayerController/         On-screen control layer library
LWJGL/                   LWJGL bridge classes for the game JVM
Terracotta/              Multiplayer (EasyTier) integration
```

## FAQ

**Is Bluv Launcher safe to use with my Microsoft account?**
Sign-in goes directly to Microsoft through the official device-code flow. Tokens are stored on your device only.

**Does it include Minecraft?**
No. You need to own Minecraft: Java Edition. Offline accounts are provided only for testing and local play.

**Can I turn off the liquid glass look?**
Yes: Settings → Launcher → Liquid glass mode.

## Community and support

- Website: <https://bluv.web.id>
- Channel: <https://channel.bluv.web.id>
- Donate: <https://sociabuzz.com/bluv/tribe>
- Issues and feature requests: <https://github.com/ItsZikz/BluvLauncher/issues>

Bluv Launcher is currently developed by its maintainer alone and is not taking outside code contributions right now. Bug reports and ideas are still appreciated, see [CONTRIBUTING.md](CONTRIBUTING.md).

## License and credits

Bluv Launcher is licensed under the **GNU General Public License v3.0**, see [LICENSE](LICENSE).
Original code © MovTery and Zalith Launcher 2 contributors; Zalith Launcher 2 Plus modifications © Star1xr; Bluv Launcher modifications © ItsZikz (Rozik).
As required by the GPL, original copyright notices are preserved in the source files.

Thanks to Star1xr (Zalith Launcher 2 Plus), MovTery (Zalith Launcher 2), PojavLauncher, FCL, HMCL, MobileGlues, GL4ES, LTW, Mesa/Turnip,
Terracotta/EasyTier, Modrinth, CurseForge and the Oxanium font (SIL Open Font License 1.1).
Minecraft is a trademark of Mojang AB.
