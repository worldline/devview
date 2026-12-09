# NetworkMock Module

A Kotlin Multiplatform library for mocking network requests and responses, with a built-in UI and Ktor plugin for flexible development and testing.

## Overview
NetworkMock enables developers to simulate API behaviour, test offline flows, and control network responses at runtime. It consists of three modules:
- **Core**: Shared configuration and state management
- **UI**: Compose-based interface for toggling and managing mocks
- **Ktor Plugin**: HTTP interception for Ktor clients

## Features
- Mock network requests and responses
- UI for toggling global and per-endpoint mocks, with search and a version filter
- Ktor plugin for HTTP interception
- Persistent configuration/state
- Multiplatform support (Android/iOS)

## Installation
Add to your `build.gradle.kts`:
```kotlin
dependencies {
    implementation(projects.devviewNetworkmock)
    implementation(projects.devviewNetworkmockKtor) // For Ktor plugin
}
```

## Integration Example
Add NetworkMock to your DevView modules list:
```kotlin
val modules = rememberModules {
    module(NetworkMock(
        resourceLoader = NetworkMockResourceLoader.bundled(),
        specPaths = listOf("specs/my-backend.json")
    ))
    // ...other modules...
}
```

## Where the mock files live (debug only)
`NetworkMockResourceLoader.bundled()` reads spec and response files from platform resources, not Compose Resources, so release builds do not have to carry them:

- **Android**: `src/debug/assets/devview-networkmock/specs/*.json`, with response bodies under `src/debug/assets/devview-networkmock/responses/`. Gradle merges the `debug` source set into debug builds only.
- **iOS**: a `devview-networkmock/` folder in the app bundle, added as a folder reference or copied by a Run Script build phase that is excluded or removed in the Release configuration.
- **Why**: a release build must not ship mock specs or canned responses.
- **Root**: `bundled(root = "devview-networkmock")` is the folder name. `specPaths` (`specs/my-backend.json`) and response `externalValue` / `$ref` paths (`/responses/my-backend/getUser/getUser-200.json`) are resolved against it.
- **Custom loaders** (`NetworkMockResourceLoader { path -> ... }`) still work for advanced setups, for example reading Compose Resources.

See [Where the mock files live](networkmock-core.md#where-the-mock-files-live-debug-only) for the full layout, the sample app's setup and the custom-loader example.

## Quick Start
### Using the UI
```kotlin
DevView(
    devViewIsOpen = isDevViewOpen,
    closeDevView = { isDevViewOpen = false },
    modules = modules
)
```
Open DevView → Network Mock. Tap an operation to see its configured behaviour, browse
Responses or Failures and search response variants. Selecting a radio choice saves it;
**Details** opens inspection/Compare/Copy body without selecting it. Build or edit a sequence
in the full-screen builder. The registered module owns these destinations and its operation sheet; there is
no public screen composable to add to host navigation.

Selected mocks that are unavailable fail the request without real-network fallback. Missing
or invalid configuration and unmatched requests still pass through. See the
[Ktor behaviour](networkmock-ktor.md) and [UI workflows](networkmock-workflows.md) for details.
### Using the Ktor Plugin
```kotlin
// Zero-config: repositories are resolved automatically from NetworkMockInitializer
val client = HttpClient(OkHttp) {
    install(NetworkMockPlugin)
}

// For testing or advanced DI, inject repositories explicitly:
val client = HttpClient(OkHttp) {
    install(NetworkMockPlugin) {
        mockRepository = myMockConfigRepository
        stateRepository = myMockStateRepository
    }
}
```

## Usage
- Use the UI to toggle mocks and select responses.
- Use the Ktor plugin to intercept requests in your client.
- Configuration/state is shared via the core module.

## Best Practices
1. Initialise the core module before using UI or Ktor plugin.
2. Keep mock configuration up to date for accurate testing.
3. Use workflows to streamline development and QA.

## Troubleshooting / FAQ
- **Why isn't my mock being applied?**
  - Ensure the Ktor plugin is installed and configuration matches the endpoint.
  - Check DataStore initialisation and permissions on both Android and iOS.
- **How do I reset all mocks?**
  - Use the UI reset option or reset state via the core repository.
- **Can I use this on iOS?**
  - Yes, Compose and Ktor Multiplatform are supported. Ensure platform-specific initialisation is correct.
- **Integration issues?**
  - Verify module is included in your DevView modules list and dependencies are present.

## Related Modules
- [FeatureFlip](featureflip.md): Combine with feature flags for advanced testing.
- [Analytics](analytics.md): Monitor analytics during mock scenarios.
- [Creating Custom Modules](custom-modules.md)

## API Reference
> _[Dokka API Reference](../api/devview-networkmock/index.html)_
