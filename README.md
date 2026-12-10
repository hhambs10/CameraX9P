# CameraX9P

An Android camera built for the OPPO Find X9 Pro.

[![Download APK – v0.24-beta](https://img.shields.io/badge/Download_APK-v0.24--beta-167447?style=for-the-badge)](https://github.com/hhambs10/CameraX9P/releases/download/v0.24-beta/CameraX9P-0.24.apk)

[Release notes and checksum](https://github.com/hhambs10/CameraX9P/releases/tag/v0.24-beta)

Version **0.24** adds an SDR/HDR switch for Ultra HDR JPEGs and 10-bit HLG video on compatible settings. Photo and video remember separate choices, which you can save in a preset. See the [changelog](CHANGELOG.md). The app was tested on the Find X9 Pro (CPH2791) with ColorOS 17. Camera, lens and recording options depend on the capabilities available to Android on each device.

| Photo | Video |
| --- | --- |
| <img src="docs/images/photo-viewfinder.png" alt="CameraX9P photo controls over a synthetic alpine lake" width="260"> | <img src="docs/images/video-viewfinder.png" alt="CameraX9P landscape video controls over a synthetic coastal road" width="550"> |

The screenshots show the app interface with generated scenes in the viewfinder. [View the video profile menu](docs/images/video-profiles.png) · [Image credits](docs/images/README.md).

## Features

- Ultra HDR JPEG on supported native photo sizes and 10-bit HLG video in Standard mode. The viewfinder preview stays SDR.

- JPEG, RAW DNG and RAW + JPEG capture where supported, with burst, self-timer and exposure bracketing.
- Xpan-style framing and a Polaroids frame with an optional caption.
- Video up to 4K, with Standard, Action, Horizon Lock, Slow Motion, Super Slow Motion and Time-lapse profiles. Available formats include 16:9, 4:3 and Modalità OG on supported configurations.
- Tap-to-focus, manual focus, grid, level, zoom ruler and individual resets for adjusted settings.
- Monochrome and optional SDR `.cube` LUT export for JPEG and MP4. Phone, wired and Bluetooth microphone options are available where Android exposes a compatible input.

## Install the beta

Open [Releases](https://github.com/hhambs10/CameraX9P/releases), choose the newest published version, and download the APK under **Assets**. Android may ask you to allow APK installation for the app that opened the download. Grant camera access when you first open the viewfinder. If you record with a microphone, Android will ask for audio access.

The APK requires Android 12 or later. Android requires matching signing certificates for in-place updates. If you previously installed a development build, back up its private app data before replacing it.

## Build from source

Install Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to the SDK directory and `JAVA_HOME` to a JDK supported by Gradle 9.3.1. The project was built with Android Studio's JDK 25. Java source targets version 17.

```powershell
.\gradlew.bat :probe:assembleDebug :probe:lintDebug
.\scripts\test-core.ps1 -JdkHome $env:JAVA_HOME
```

On macOS or Linux use `sh ./gradlew :probe:assembleDebug :probe:lintDebug`. The debug APK is under `probe/build/outputs/apk/debug/`. The `:probe:assembleRelease` task builds the unsigned release variant.

## Project and license

- [System Card](SYSTEM_CARD.md)
- [Beta validation](docs/VALIDATION.md)
- [Contributing](CONTRIBUTING.md)
- [Security](SECURITY.md)
- [Project notice](NOTICE.md) and [third-party notices](THIRD_PARTY_NOTICES.md)

Original project materials are available under the [PolyForm Noncommercial License 1.0.0](LICENSE). Third-party components retain their own licenses.
