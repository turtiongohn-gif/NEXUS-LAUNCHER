# NEXUS LAUNCHER

A cross-platform companion experience for Minecraft Java Edition, with an Android-first launcher roadmap and an iOS companion app.

## Project status

**Early scaffold — not yet a playable Minecraft launcher.**

- Android: Kotlin + Jetpack Compose starter app.
- iOS: SwiftUI companion starter source.
- Shared product direction: version catalog, device diagnostics, compatible optimization profiles, and measured performance reporting.

## Important platform note

Minecraft Java Edition can be launched on Android with a compatible runtime/launcher implementation, subject to Minecraft account authentication, licensing, runtime, and distribution requirements. iOS does not provide a supported general-purpose path for launching the desktop Java client; the iOS target is therefore a companion app, not a Java game launcher.

## FPS estimates

The app must not present invented FPS values as benchmarks. Device details and a capability profile can be shown first; FPS estimates should only be displayed after a reproducible in-game benchmark, with the Minecraft version, renderer, resolution, settings, and test conditions attached.

## Android build

Open the `android/` directory in Android Studio (recent stable version) and sync Gradle. The starter app uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and Compose.

## Roadmap

1. Liquid-glass-inspired Android UI and device diagnostics.
2. Version metadata and profile management.
3. Runtime and account-authentication integration.
4. Loader-aware mod compatibility and safe optimization recommendations.
5. In-game benchmark collection and FPS reporting.
6. iOS companion screens.

## Legal and safety

NEXUS LAUNCHER is an independent community project and is not affiliated with or endorsed by Mojang or Microsoft. Users must provide their own legitimate Minecraft access. Do not redistribute proprietary game files or credentials.
