# Veylora Mobile

**An independent Android utility and media hub.**

Veylora Mobile is a native Kotlin and Jetpack Compose app. It is developed and built in this repository independently of Veylora TV. It is a normal Android app and does not replace the phone's Home screen.

## Credits and third-party assets

The mobile interface, theme and launcher foreground vector are Veylora project work. The film and television catalogue contains titles and search terms, not copied posters or show artwork. The app uses Android and Jetpack Compose libraries; each dependency retains its own upstream author and licence. Wallhaven is referenced as a wallpaper provider in shared catalogue data, but the current mobile app does not fetch or display its images. The complete asset register and outstanding release licence checks are documented in **[docs/CREDITS-AND-ASSETS.md](docs/CREDITS-AND-ASSETS.md)**.

## Current implementation

- Independent mobile dashboard and navigation.
- Film and TV catalogue with search and filters.
- Locally saved media list.
- Offline scratchpad with automatic local saving.
- Dark, restrained interface using the same navy, cyan and muted-text palette as Veylora TV.
- Touch-friendly browsing and saved film/TV entries, with type-safe local storage.
- Shared Veylora starter catalogue; personal saved lists and notes remain device-local and are not synced.

TV remote control, authenticated pairing, TV screen viewing, secure file transfer, stackable CRT/VHS/film/glitch Effects Studio, media tools and wider utilities are planned, not yet implemented. The current mobile app does not claim to connect to or control Veylora TV.

## Build

Open this repository in Android Studio and allow Gradle sync, then build the `app` debug variant. The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Java 17 and Android SDK 35.

CI uses Gradle 8.9 and builds `app:assembleDebug`.

The [credits and asset register](docs/CREDITS-AND-ASSETS.md) records the current mobile asset provenance and release licence checks.

## Product principles

- Useful even when no TV is paired or switched on.
- Touch-first and accessible; never a phone-sized TV launcher clone.
- Clean layout, clear labels, restrained colour and minimal clutter.
- Share the Veylora visual identity with TV while keeping mobile navigation and interaction touch-first.
- Local-first features and explicit permissions.
- Pairing and file transfer must be authenticated and encrypted.
- TV screen viewing requires explicit capture consent; DRM-protected content may not be available.
- Third-party effects and assets must have verified licences and attribution.

## Roadmap

See [docs/MOBILE-HUB-PLAN.md](docs/MOBILE-HUB-PLAN.md).

See [the shared Veylora visual system](docs/VEYLORA-DESIGN-SYSTEM.md) for the exact palette and design rules.

## Relationship to Veylora TV

This is a separate repository, Android application and build pipeline. It does not depend on, include or build the TV launcher. The two projects may share visual identity and a documented connection protocol, but not application modules or build configuration.
