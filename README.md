# Haste QR
[![Build & Release APKs](https://github.com/blitzlabx/hasteqr/actions/workflows/android-build.yml/badge.svg)](https://github.com/blitzlabx/hasteqr/actions/workflows/android-build.yml)

Fast, privacy-first QR code scanner built in native Kotlin and Jetpack Compose by **Blitz** ([@blitzlabx](https://github.com/blitzlabx)).

Repository: [blitzlabx/hasteqr](https://github.com/blitzlabx/hasteqr)

## Features

- **Live CameraX + ML Kit Scanner**: Instant on-device QR detection with flashlight toggle and zero-permission Android Photo Picker gallery scanning.
- **Smart Payload Handling**: Detects URLs, emails, phone numbers, Wi-Fi credentials, geo coordinates, and plain text with one-tap open and clipboard copy actions.
- **Local Scan History**: Offline Room persistence with relative timestamps and quick clear/delete controls.
- **Customizable Experience**: DataStore-backed toggles for haptic feedback, scan sound, auto-copy, auto-open web links, and history storage.

## CI/CD & Release Signing

The workflow at `.github/workflows/android-build.yml` runs unit tests and builds both `haste-qr-debug.apk` and `haste-qr-release.apk` on pushes, pull requests, and manual triggers, publishing GitHub Releases on `v*` tags or manual release runs.

To sign release builds with your production upload keystore (`alias: upload`), configure these repository secrets in GitHub:

- `KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password
