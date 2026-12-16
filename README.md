<p align="center">
  <img src="BluvLauncher/src/main/res/drawable/img_launcher.png" width="140" alt="Bluv Launcher logo">
</p>

<h1 align="center">Bluv Launcher</h1>

<p align="center">
  A fast, elegant Minecraft: Java Edition launcher for Android, with a dark liquid-glass UI,<br>
  gradient themes and a built-in crash analyzer that fixes broken mod setups for you.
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

> **Bluv Launcher** is based on [Zalith Launcher 2 Plus](https://github.com/Star1xr/ZalithLauncher2Plus) by **Star1xr**,
> which is itself based on [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2) by **MovTery** and contributors.
> Bluv Launcher is maintained by **Zikz**. It is **not** an official Zalith Launcher release and is **not** affiliated with Mojang or Microsoft.

## Table of contents

- [Highlights](#highlights)
- [Crash Analyzer](#crash-analyzer)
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
| **Dark liquid-glass UI** | Translucent dark glass cards with a glowing gradient edge. No blur, so it stays smooth on weak GPUs. |
| **Gradient themes** | Default Bluv green `#35D477` plus Aurora, Ocean, Sunset, Sakura, Royal, Lava and Mono. |
| **Oxanium font** | The whole UI uses the Oxanium typeface. |
| **Crash Analyzer** | Reads the logs after a crash, explains the cause in your language and offers one-tap fixes. |
| **Game audio recording** | Screen recording can capture the in-game sound, not just the microphone (Android 10+). |
| **Default wallpaper** | A green Minecraft-style wallpaper is installed on first launch; change or remove it any time. |
| **Latest MobileGlues** | The newest MobileGlues release is fetched automatically at build time. |
| **Many languages** | The launcher UI is translated into a large set of languages and follows your system language. |

## Crash Analyzer

When the game exits with a non-zero code, Bluv Launcher does not just dump raw log text. It reads
`latest.log`, the launcher log and the newest file in `crash-reports/`, recognizes the cause and shows a
plain-language report in the launcher language (English, Indonesian, Chinese, Arabic and every other language
that has the strings translated).

Supported loaders: **Fabric, Quilt, Forge and NeoForge**.

| Detected problem | What you see | Action button |
|---|---|---|
| Missing dependency | "Iris requires supporting mod Sodium" | **Download Sodium** |
| Wrong mod version | "Sodium required by Iris is version 0.5.8, but you have 0.4.10 installed." | **Download Sodium v0.5.8** |
| Renderer / GPU error (GLFW, EGL, Zink/Vulkan, LWJGL natives) | Suggests LTW, GL4ES or Zink | **Open renderer settings** |
| `OutOfMemoryError` | Suggests more RAM or a lower render distance | n/a |
| Java version mismatch | Tells you which Java the version needs | n/a |
| General mod resolution error | Shows the loader's own message | n/a |

How the one-tap fix works:

1. The launcher queries the Modrinth API for the project, filtered by your Minecraft version and loader.
2. It picks the requested version, or the closest compatible one.
3. If an old copy of that mod exists, it is renamed to `<name>.jar.disabled` so two versions never load together.
4. The new `.jar` is downloaded into `mods/` and verified against Modrinth's SHA-1.
5. A success message appears and **Restart** is ready so you can launch again immediately.

The parser is pure Kotlin and covered by unit tests (`BluvLauncher/src/test/.../CrashAnalyzerTest.kt`).

## Themes and design

- **Liquid glass mode** (Settings → Launcher): dark translucent surfaces, gradient rim light, soft top sheen.
- **Color themes**: Bluv Green (default), Aurora, Ocean, Sunset, Sakura, Royal, Lava, Mono, plus the original dynamic and custom palettes.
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
BluvLauncher/            Main Android app (Compose UI, launcher core, crash analyzer, recorder)
  src/main/java/.../game/crash/       CrashAnalyzer, CrashReason models, Modrinth fixer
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

**Why did the crash report suggest a mod that does not exist on Modrinth?**
Some mods are only published on CurseForge or elsewhere. In that case the button reports that no compatible
file was found and you can install the mod manually.

**Can I turn off the liquid glass look?**
Yes: Settings → Launcher → Liquid glass mode.

## Community and support

- Website: <https://bluv.web.id>
- Channel: <https://channel.bluv.web.id>
- Donate: <https://sociabuzz.com/bluv/tribe>
- Issues and feature requests: <https://github.com/ItsZikz/BluvLauncher/issues>

Pull requests are welcome, see [CONTRIBUTING.md](CONTRIBUTING.md).

## License and credits

Bluv Launcher is licensed under the **GNU General Public License v3.0**, see [LICENSE](LICENSE).
Original code © MovTery and Zalith Launcher 2 contributors; Zalith Launcher 2 Plus modifications © Star1xr; Bluv Launcher modifications © Zikz.
As required by the GPL, original copyright notices are preserved in the source files.

Thanks to Star1xr (Zalith Launcher 2 Plus), MovTery (Zalith Launcher 2), PojavLauncher, FCL, HMCL, MobileGlues, GL4ES, LTW, Mesa/Turnip,
Terracotta/EasyTier, Modrinth, CurseForge and the Oxanium font (SIL Open Font License 1.1).
Minecraft is a trademark of Mojang AB.
