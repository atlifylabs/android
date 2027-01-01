# <picture><source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/atlifylabs/standards/main/assets/logos/atlify-dark.svg"><img src="https://raw.githubusercontent.com/atlifylabs/standards/main/assets/logos/atlify-light.svg" width="40" height="40" align="center" alt=""></picture> Atlify Android

> Shared Kotlin and Jetpack Compose platform library for Atlify apps, covering both E-Ink devices (Mudita Mindful Design) and standard Android phones and tablets (Material 3).

[atlify.com](https://atlify.com/#platform) · [E-Ink Spec](https://github.com/atlifylabs/standards/blob/main/design/EINK.md) · [Mobile Spec](https://github.com/atlifylabs/standards/blob/main/design/MOBILE.md) · `Apache-2.0`

---

## Modules (`com.atlify:*`)

| Module | Target | Responsibility |
|---|---|---|
| `:core` | All Android apps | Appearance preferences and color tokens, QR bitmap generator (`QrCodeGenerator.encodeBitmap`), token and ticket redaction (`AtlifyLog`), tactile buzz haptics (`AtlifyHaptics`) |
| `:runtime` | All Android apps | Silent `IMPORTANCE_LOW` foreground keep-alive service (`SilentKeepAliveService`), MuditaOS DuraSpeed shortcut, battery-exemption helper |
| `:scanner` | All Android apps | High-contrast E-Ink-friendly CameraX + ZXing QR code scanner (`QrScanner`) |
| `:eink-ui` | E-Ink Android | Mudita Mindful Design (`com.mudita:MMD`) component kit (`NoIndication`, 1.8dp `AtlifyIcons`, `EinkScreen`, `NavRow`, `SwitchRow`, `ChoiceRow`, `DottedDivider`, `SquareIconButton`, `StatusFooter`) |
| [`:heim`](heim) | Lytt and Skriv | Foreground consent for linking a phone app, refreshing access and recovering ownership |
| `:ui` | Standard Android | Material 3 Compose implementation of Atlify's monochrome Light/Dark/System theme (`AtlifyTheme`) matching `atlify-gpui` |

## Quickstart

Requires JDK 17+ and Android SDK (platform 35, build-tools `34.0.0`).

```bash
gradle testReleaseUnitTest
gradle assembleRelease
```

## Local Composite-Build Linking

Check out this repository alongside `lytt` or `skriv` for local development. Both apps pin a specific revision for CI. Skriv checks it out under `.atlify-android` in CI. Its `apps/android/settings.gradle.kts` includes the shared build whenever the directory exists.

```kotlin
val localAtlifyAndroid = file("../../../android")
if (localAtlifyAndroid.exists()) {
    includeBuild(localAtlifyAndroid)
}
```

## License

Apache-2.0. See [LICENSE](./LICENSE).
