# NEXUS LAUNCHER

An independent Android-first Minecraft Java launcher project with an iOS companion roadmap.

## Current status — 0.2.0-alpha

- Android Kotlin + Jetpack Compose interface.
- Mojang Java version manifest reader.
- Fabric and Quilt loader metadata discovery.
- Forge recommended/latest build discovery.
- NeoForge Maven metadata discovery for explicitly mapped Minecraft version families.
- Local launcher profile creation and deletion using Android SharedPreferences.
- GitHub Actions workflow for Android debug APK assembly.

**This is still a metadata and profile-management milestone, not yet a playable launcher.** The app does not download game assets, install loaders, authenticate Microsoft accounts, or launch Minecraft.

## Metadata sources

- Mojang: `https://piston-meta.mojang.com/mc/game/version_manifest_v2.json`
- Fabric: `https://meta.fabricmc.net/v2/versions/loader/{gameVersion}`
- Quilt: `https://meta.quiltmc.org/v3/versions/loader/{gameVersion}`
- Forge: `https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json`
- NeoForge: Maven metadata at `https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml`

Metadata endpoints and availability can change. NeoForge support is intentionally limited to version families with an explicit mapping; unsupported versions return no builds instead of guessing.

## Android build

Open `android/` in Android Studio, sync Gradle, and run the `app` configuration. The GitHub Actions workflow builds `:app:assembleDebug` on pushes and pull requests touching Android sources.

## Next milestones

1. Validate build and test metadata parsing on device/emulator.
2. Resolve loader dependencies and install profiles safely.
3. Add Microsoft device-code authentication without handling passwords.
4. Integrate a compatible Android Java runtime and game launch pipeline.
5. Add real in-game benchmark capture before presenting FPS estimates.
6. Continue the iOS companion app (not a Java game launcher).

## Legal

NEXUS is not affiliated with Mojang or Microsoft. Users must have legitimate Minecraft access. Do not redistribute proprietary game files or credentials.
