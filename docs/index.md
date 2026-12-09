# DevView

<div align="center" markdown>

<img class="devview-logo devview-logo--light" src="assets/branding/devview-logo-light.svg" alt="DevView" width="420" />
<img class="devview-logo devview-logo--dark" src="assets/branding/devview-logo-dark.svg" alt="DevView" width="420" />

</div>

<div align="center" markdown>

**A powerful, modular developer tools framework for Kotlin Multiplatform applications**

<!-- renovate: datasource=maven depName=org.jetbrains.kotlin:kotlin-stdlib -->
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
<!-- renovate: datasource=maven depName=org.jetbrains.compose:compose-gradle-plugin -->
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.11.1-green.svg?style=flat)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Licence](https://img.shields.io/badge/License-Apache%202.0-orange.svg)](https://opensource.org/licenses/Apache-2.0)
[![GitHub](https://img.shields.io/badge/GitHub-worldline%2Fdevview-blue.svg?style=flat&logo=github)](https://github.com/worldline/devview)

</div>

---

## What's New

### v0.3.0

**Added**

- DevView: `DevViewGate` in `devview-utils`. DevView is closed unless the build is debuggable (Android `FLAG_DEBUGGABLE`, iOS debug binary), and `DevViewGate.override(enabled)` opens or closes it for builds such as internal QA releases. While it is closed, `DevView` renders nothing, `rememberModules` skips its block, the loggers drop their input, `NetworkMockPlugin` installs no interceptor and `TimeCapsuleEffect` records nothing. On Android, `devview-utils` registers an internal manifest `ContentProvider` (`<applicationId>.devview-context`) that captures the application context for the gate and the bundled loader. ([#169](https://github.com/worldline/devview/pull/169))
- DevView: `-noop` variants of every artifact (`devview-noop`, `devview-analytics-noop`, `devview-consolelogger-noop`, `devview-featureflip-noop`, `devview-timecapsule-noop`, `devview-networkmock-noop`, `devview-networkmock-ktor-noop`) with the same public API and no implementation, and the `com.worldline.devview` Gradle plugin that links them into the build types listed in `devview { noopFor("release") }` (Android) or the Xcode configurations (iOS). In the sample, the release APK is about 30% smaller and the iOS release binary about 19% smaller. See the [release builds guide](https://worldline.github.io/devview/0.3.0/guides/release-builds/). ([#169](https://github.com/worldline/devview/pull/169))
- NetworkMock: `NetworkMockResourceLoader.bundled()` reads specs from a platform folder named `devview-networkmock` (Android assets, iOS app bundle), so they can be packaged in debug builds only. ([#169](https://github.com/worldline/devview/pull/169))

**Changed**

- **Breaking — DevView is closed in non-debuggable builds:** it used to open in every build. Builds that must keep it, such as QA or TestFlight releases, call `DevViewGate.override(enabled = true)` before the first composition (for example in `Application.onCreate`) and keep the full artifacts instead of the `-noop` ones. ([#169](https://github.com/worldline/devview/pull/169))
- **Breaking — NetworkMock files:** ship specs and response files in a platform folder instead of Compose resources. Replace `NetworkMock(resourceLoader = { Res.readBytes(it) }, ...)` with `NetworkMock(resourceLoader = NetworkMockResourceLoader.bundled(), specPaths = listOf("specs/my-backend.json"))`, move `files/networkmocks/` to `devview-networkmock/` in the debug assets (Android) or app bundle (iOS), and make `externalValue`/`$ref` paths relative to that folder. Custom `NetworkMockResourceLoader` implementations keep working. ([#169](https://github.com/worldline/devview/pull/169))
- FeatureFlip: while DevView is closed, `rememberFeatureHandler` returns a handler that answers with the declared defaults and needs no `FeatureFlip` registration. ([#169](https://github.com/worldline/devview/pull/169))

**Fixed**

- FeatureFlip: a local feature with no stored override resolves to its declared `isEnabled` instead of `false`. ([#169](https://github.com/worldline/devview/pull/169))
- Android: `rememberDataStore` uses the application context, so the shared preferences DataStore no longer retains the Activity. ([#170](https://github.com/worldline/devview/pull/170))

**Removed**

- **Breaking — internal types:** `HighlightedAnalyticsLog`, `ApiSpecUiModel`, `OperationUiModel`, `NetworkMockUiState` and `OperationSheetState` are internal. ([#169](https://github.com/worldline/devview/pull/169))

---

## What is DevView?

DevView is an extensible, in-app developer tools framework designed for Kotlin Multiplatform applications. It provides a unified interface for debugging, testing, and managing development features across Android and iOS platforms.

---

## Getting Started

Ready to integrate DevView into your project?

<div class="grid cards" markdown>

- :material-download: **[Installation Guide](getting-started/installation.md)**

    Get DevView up and running in minutes

- :material-rocket-launch: **[Quick Start](getting-started/quick-start.md)**

    Build your first DevView integration

- :material-puzzle: **[Module Documentation](modules/index.md)**

    Explore available modules and features

- :material-code-braces: **[API Reference](api/index.html)**

    Detailed API documentation

</div>

---

## Key Features

- 🎯 **Modular Architecture** – Pick and choose the modules you need
- 🔧 **Feature Flag Management** – Toggle features on/off during development and testing
- 📊 **Analytics Debugging** – Monitor and inspect analytics events in real time
- 🎨 **Compose Multiplatform UI** – Native Material Design 3 interface
- 🔐 **Type-Safe Navigation** – Built on Navigation3 with kotlinx.serialization
- 💾 **Persistent State** – Feature states survive app restarts with DataStore
- 🚀 **Easy Integration** – Simple setup with minimal boilerplate
- 📱 **Cross-Platform** – Works seamlessly on Android and iOS

---

## Quick Example

```kotlin
@Composable
fun App() {
    var isDevViewOpen by remember { mutableStateOf(false) }
    val modules = rememberModules {
        module(FeatureFlip)
        module(Analytics())
    }
    Box {
        // Your main app content
        MainAppContent()
        // DevView overlay
        DevView(
            devViewIsOpen = isDevViewOpen,
            closeDevView = { isDevViewOpen = false },
            modules = modules
        )
        // Debug trigger
        FloatingActionButton(
            onClick = { isDevViewOpen = true }
        ) {
            Icon(Icons.Default.DeveloperMode, "Open DevView")
        }
    }
}
```

---

## Available Modules

### 🎚️ FeatureFlip

Manage feature flags with support for both local and remote features.

- Simple on/off toggles for local features
- Remote configuration with local overrides
- Persistent state management
- Search and filter capabilities

[Learn more about FeatureFlip →](modules/featureflip.md)

### 📊 Analytics

Monitor and debug analytics events in real time.

- Real-time event logging
- Multiple event types (Screen, Event, Custom)
- Tabular display with timestamps
- Event type filtering

[Learn more about Analytics →](modules/analytics.md)

### 🌐 NetworkMock

Mock and control network requests and responses for development and testing.

- Mock network requests and responses
- UI for toggling global and per-endpoint mocks
- Ktor plugin for HTTP interception
- Persistent configuration/state
- Multiplatform support (Android/iOS)

[Learn more about NetworkMock →](modules/networkmock.md)

### 🔧 Custom Modules

Extend DevView with your own custom modules.

- Simple module interface
- Type-safe navigation
- Automatic UI integration
- Section-based organisation

[Learn how to create custom modules →](modules/custom-modules.md)

---

## Why DevView?

> **Tip:** DevView is designed to save you time and make debugging, testing, and feature management a breeze. Integrate it early in your project for maximum benefit!

### For Developers

- **Faster Debugging** – Inspect feature flags and analytics without rebuilding
- **Better Testing** – Toggle features to test different configurations
- **Enhanced Visibility** – See exactly what's happening in your app
- **Time Savings** – No need to navigate deep into settings or rebuild

### For QA Teams

- **Feature Validation** – Verify features work in all states
- **Analytics Verification** – Confirm events fire correctly
- **Test Scenarios** – Easily switch between different feature configurations
- **Bug Reporting** – Include feature states in bug reports

### For Product Teams

- **Risk Mitigation** – Test features before full rollout
- **Gradual Rollouts** – Control feature availability
- **Quick Rollbacks** – Disable problematic features instantly
- **Data-Driven Decisions** – Monitor feature usage and analytics

---

## Platform Support

| Platform | Minimum Version | Status |
|----------|----------------|--------|
| Android  | API 26 (Oreo) | ✅ Stable |
| iOS      | iOS 16.0 | ✅ Stable |

---

## Architecture

DevView follows a modular architecture where each module is:

1. **Self-Contained** – Modules manage their own state and UI
2. **Type-Safe** – Uses kotlinx.serialization for navigation
3. **Composable** – Built entirely with Compose Multiplatform
4. **Extensible** – Easy to add new modules

```mermaid
graph TD
    A[DevView Framework] --> B[Core Module]
    A --> C[FeatureFlip Module]
    A --> D[Analytics Module]
    A --> NM[NetworkMock Module]
    A --> E[Custom Modules]
    B --> F[Module Registry]
    B --> G[Navigation System]
    B --> H[UI Components]
    C --> I[Feature Handler]
    C --> J[DataStore Persistence]
    D --> K[Analytics Logger]
    D --> L[Event Display]
    NM --> MC[Mock Config Engine]
    NM --> MS[Mock State DataStore]
    NM --> KP[Ktor Plugin]
```

---

## Community & Support

- 📖 **Documentation** – You're reading it!
- 💬 **Discussions** – [GitHub Discussions](https://github.com/worldline/devview/discussions)
- 🐛 **Bug Reports** – [GitHub Issues](https://github.com/worldline/devview/issues)
- 💡 **Feature Requests** – [GitHub Issues](https://github.com/worldline/devview/issues)

---

## Licence

DevView is released under the [Apache Licence 2.0](license.md).

```
Copyright 2024-2026 Maxime Michel

Licensed under the Apache Licence, Version 2.0 (the "Licence");
you may not use this file except in compliance with the Licence.
You may obtain a copy of the Licence at

    http://www.apache.org/licenses/LICENSE-2.0
```

---

<div align="center" markdown>

**Made with ❤️ by Maxime Michel**

[Get Started](getting-started/installation.md){ .md-button .md-button--primary }
[View on GitHub](https://github.com/worldline/devview){ .md-button }

</div>
