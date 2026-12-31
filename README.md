# Atlify Android (`atlifylabs/android`)

Shared Kotlin & Jetpack Compose platform library for Atlify Labs Android apps, supporting both E-Ink devices (Mudita Kompakt via Mudita Mindful Design) and standard Android phones and tablets (Material 3).

- **Website:** [atlify.com/#platform](https://atlify.com/#platform)
- **License:** Apache-2.0

## Modules (`com.atlify:*`)

| Module | Audience | Purpose |
|---|---|---|
| `:core` | All Android apps | Semantic Atlify tokens, QR bitmap generator (`QrCodeBitmap`), PII-safe logger (`AtlifyLog`), tactile single/double-buzz haptics (`AtlifyHaptics`) |
| `:runtime` | All Android apps | Silent `IMPORTANCE_LOW` DuraSpeed foreground keep-alive service (`KeepAliveService`), MuditaOS DuraSpeed whitelist helper, standard Android battery-exemption helper |
| `:scanner` | All Android apps | High-contrast E-Ink-friendly CameraX + ZXing QR code scanner (`CameraPreview`) |
| `:eink-ui` | E-Ink apps | Mudita Mindful Design (`com.mudita:MMD`) component kit: `NoIndication`, 1.8dp `AtlifyIcons`, `Screen`, `ListRow`, `NavRow`, `SwitchRow`, `ChoiceRow`, `DottedDivider`, `SquareButton`, `ConfirmDialog`, `StatusFooter` |
| `:ui` | Standard Android apps | Material 3 Compose implementation of Atlify's quiet monochrome Light/Dark/System theme (`AtlifyTheme`) matching `atlify-gpui` |

## Local Composite-Build Development

Consuming apps auto-link a sibling `../android` checkout when `CI` is unset:

```kotlin
val localAtlifyAndroid = file("../../../android")
if (localAtlifyAndroid.exists() && System.getenv("CI") == null) {
    includeBuild(localAtlifyAndroid)
}
```

## License

Apache-2.0. See [LICENSE](./LICENSE).
