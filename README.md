# NEXUS LAUNCHER

An independent Android-first Minecraft Java launcher project with an iOS companion roadmap.

## Current status — 0.4.0-alpha

- Android Kotlin + Jetpack Compose interface.
- Mojang Java version manifest reader with metadata SHA-1 validation.
- Fabric and Quilt loader metadata discovery.
- Forge build discovery from Maven metadata and recommended/latest promotions.
- NeoForge Maven metadata discovery for explicitly mapped Minecraft version families.
- Local launcher profile creation, selection and deletion using Android SharedPreferences.
- Vanilla installer downloads the official client JAR, applicable library artifacts, asset index and asset objects.
- Downloaded files are checked against Mojang-provided SHA-1 hashes and written through temporary files before finalization.
- Install progress is surfaced in the Android UI.
- Asset download destinations are deduplicated to avoid parallel writes to the same content-addressed file; file finalization uses an atomic move when supported.
- Refreshed dark Liquid Glass-inspired interface, improved typography, device summary and an honest FPS measurement status panel.
- GitHub Actions uploads the debug APK as a downloadable artifact.
- GitHub Actions workflow builds the Android debug APK.

**This is an installation milestone, not yet a playable launcher.** The app does not yet authenticate Microsoft accounts, install mod loaders, extract Android-compatible native libraries, configure an Android Java runtime, or launch Minecraft. The installer intentionally does not download desktop native classifiers because those are not Android-compatible.

## Metadata sources

- Mojang: `https://piston-meta.mojang.com/mc/game/version_manifest_v2.json`
- Fabric: `https://meta.fabricmc.net/v2/versions/loader/{gameVersion}`
- Quilt: `https://meta.quiltmc.org/v3/versions/loader/{gameVersion}`
- Forge: `https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml` and Forge promotions metadata.
- NeoForge: `https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml`

Metadata endpoints and availability can change. NeoForge support is limited to version families with a version mapping; unsupported versions return no builds instead of guessing.

## Android install layout

Game data is stored in the app-private directory under `files/nexus/game`:
- `versions/{id}/{id}.json` — Mojang version metadata.
- `versions/{id}/{id}.jar` — Minecraft client.
- `libraries/` — applicable library artifacts from version metadata.
- `assets/indexes/` and `assets/objects/` — indexed game assets.

Uninstalling or clearing app data removes this app-private game directory.

## Android build

Open `android/` in Android Studio, sync Gradle, and run the `app` configuration. GitHub Actions runs `:app:assembleDebug` on pushes and pull requests touching Android sources.

## Next milestones

1. Run the installer on emulator/device and test large asset downloads, retry/resume and storage handling.
2. Add verified Fabric, Forge, NeoForge and Quilt installer pipelines.
3. Integrate a compatible Android Java runtime and native compatibility layer.
4. Add Microsoft device-code authentication using a registered OAuth client; never collect account passwords.
5. Build the launch command/classpath from the installed version metadata.
6. Add real in-game benchmark capture before presenting FPS estimates.
7. Continue the iOS companion app (not a Java game launcher).

## Legal

NEXUS is not affiliated with Mojang or Microsoft. Users must have legitimate Minecraft access. Do not redistribute proprietary game files or credentials.
