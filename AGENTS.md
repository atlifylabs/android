# AGENTS.md — `atlifylabs/android`

Inherits global rules from [`../standards/AGENTS.md`](../standards/AGENTS.md) and visual tokens from [`../standards/DESIGN.md`](../standards/DESIGN.md).

## Modules & Commands
- Modules: `:core`, `:runtime`, `:scanner`, `:eink-ui`, `:ui`.
- Test & assemble: `gradle testReleaseUnitTest assembleRelease` (with `ANDROID_HOME` set).

## Repo Invariants
- `:eink-ui` owns `AtlifyEinkTheme`, `AtlifyEinkPalette`, `LocalEinkPalette`, `AtlifyIcons` (gear icon for Settings, 1.8dp open line stroke), and `EinkScreen`.
- Always pass the full Light/Dark `ColorScheme` (including `primaryContainer`, `onPrimaryContainer`, `outline`, `outlineVariant`) into `ThemeMMD(colorScheme = ...)`.
- `lytt` consumes this repo via Gradle composite build (`includeBuild("../../../android")`) locally and in CI.
