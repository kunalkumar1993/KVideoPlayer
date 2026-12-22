# KVideoPlayer

![KVideoPlayer banner](docs/kvideoplayer-banner.svg)

A Kotlin-based Android video player project built with **Jetpack Compose** and **AndroidX Media3**. The repository is a hands-on playground for learning and implementing modern Android video playback, from basic URL-based playback to adaptive streaming.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Media3 / ExoPlayer
- Media3 HLS and DASH modules
- OkHttp
- AndroidX Lifecycle and ViewModel

## Playback Formats

The project includes Media3 dependencies for:
- MP4 and other progressive media sources
- HLS (`.m3u8`)
- MPEG-DASH (`.mpd`)

Format support in the app depends on the playback implementation and source configuration.

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/kunalkumar1993/KVideoPlayer.git
   ```
2. Open the project in Android Studio.
3. Allow Gradle to sync and resolve dependencies.
4. Run the `app` configuration on an Android device or emulator.

## Project Goal

Build practical Android video-player skills with a focus on Media3 integration, playback controls, streaming formats, player lifecycle, and a maintainable Compose-based UI.

## Status

This project is actively evolving as a learning and implementation project. Features and documentation will be expanded as playback capabilities are added.

---

**Built with Kotlin, Jetpack Compose, and AndroidX Media3.**
