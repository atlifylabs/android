# Atlify Android

> Shared Kotlin and Jetpack Compose platform library for Atlify Labs apps, covering both E-Ink devices (Mudita Mindful Design) and standard Android phones and tablets (Material 3).

[atlify.com](https://atlify.com/#platform) · [E-Ink Spec](https://github.com/atlifylabs/standards/blob/main/design/EINK.md) · [Mobile Spec](https://github.com/atlifylabs/standards/blob/main/design/MOBILE.md) · `Apache-2.0`

---

## Modules (`com.atlify:*`)

| Module | Target | Responsibility |
|---|---|---|
| `:core` | All Android apps | Semantic color/spacing tokens, QR bitmap generator (`QrCodeBitmap`), PII-safe logger (`AtlifyLog`), tactile buzz haptics (`AtlifyHaptics`) |
| `:runtime` | All Android apps | Silent `IMPORTANCE_LOW` foreground keep-alive service (`KeepAliveService`), MuditaOS DuraSpeed shortcut, battery-exemption helper |
| `:scanner` | All Android apps | High-contrast E-Ink-friendly CameraX + ZXing QR code scanner (`CameraPreview`) |
| `:eink-ui` | E-Ink Android | Mudita Mindful Design (`com.mudita:MMD`) component kit (`NoIndication`, 1.8dp `AtlifyIcons`, `Screen`, `ListRow`, `NavRow`, `SwitchRow`, `ChoiceRow`, `DottedDivider`, `SquareButton`, `ConfirmDialog`, `StatusFooter`) |
| `:ui` | Standard Android | Material 3 Compose implementation of Atlify's monochrome Light/Dark/System theme (`AtlifyTheme`) matching `atlify-gpui` |

## Quickstart

Requires JDK 17+ and Android SDK (platform 35, build-tools `34.0.0`).

```bash
gradle testReleaseUnitTest
gradle assembleRelease
```

## Local Composite-Build Linking

Consuming Android apps auto-link a sibling `../android` checkout when `CI` is unset:

```kotlin
val localAtlifyAndroid = file("../../../android")
if (localAtlifyAndroid.exists() && System.getenv("CI") == null) {
    includeBuild(localAtlifyAndroid)
}
```

## License

Apache-2.0. See [LICENSE](./LICENSE).
