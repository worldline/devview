# Release Builds

DevView is a debug tool. This guide explains how to make sure it neither runs in, nor ships with, your
production builds, and what each module does when DevView is switched off.

Three independent layers do the work. Use all three for production builds, or only the first two if you
can't use the Gradle plugin.

| Layer | What it does | Where |
|---|---|---|
| **Runtime gate** | `DevView`, `rememberModules`, loggers and the network mock plugin do nothing while the gate is closed | Every artifact |
| **No-op artifacts** | Release builds link `-noop` variants of every DevView artifact, so the UI, the mock engine and the loggers are removed by R8 and the Kotlin/Native linker | `com.worldline.devview` Gradle plugin |
| **Debug-only mock files** | OpenAPI specs and response files are packaged in debug builds only | Your app project |

## The runtime gate

`DevViewGate` lives in `devview-utils`. It is **open in debuggable builds and closed everywhere else**:

- **Android**: open when the application has `FLAG_DEBUGGABLE` (that is, `android:debuggable` is true,
  which is the default for the `debug` build type).
- **iOS**: open when the Kotlin/Native binary was compiled in debug mode (`Platform.isDebugBinary`).

While the gate is closed:

| API | Behaviour |
|---|---|
| `DevView(...)` | Renders nothing |
| `rememberModules { }` | Returns an empty list and does **not** run the block |
| `FeatureFlip` | `rememberFeatureHandler` returns a handler that answers with the declared defaults (`LocalFeature.isEnabled`, `RemoteFeature.defaultRemoteValue`); nothing is written to DataStore |
| `NetworkMockPlugin` | `install` adds no interceptor and doesn't need the NetworkMock module; requests go straight to the engine |
| `AnalyticsLogger.log`, `ConsoleLogger.log`, `DevViewLogWriter` | Drop every entry, nothing is retained |
| `Console` | Starts no native console capture |
| `TimeCapsuleEffect` | Registers nothing and records no states |

You can read or override the gate yourself. Call `override` once, early (for example in
`Application.onCreate`), because the value is expected to stay constant for the life of the process:

```kotlin
DevViewGate.override(enabled = true)   // force on
DevViewGate.override(enabled = null)   // back to auto-detection
val open = DevViewGate.isEnabled
```

## No-op artifacts and the Gradle plugin

Each DevView artifact has a `-noop` twin with the **same public API**: `devview-noop`,
`devview-analytics-noop`, `devview-consolelogger-noop`, `devview-featureflip-noop`,
`devview-timecapsule-noop`, `devview-networkmock-noop` and `devview-networkmock-ktor-noop`.
Your code keeps compiling against the full artifacts. The plugin swaps in the no-op twins for the build
types you choose, so nothing in your source changes.

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
```

```kotlin
// androidApp/build.gradle.kts (the module that produces the APK)
plugins {
    id("com.worldline.devview") version "<devview-version>"
}

devview {
    noopFor("release")
}
```

Apply the plugin in the module that produces the APK (Android) and in the Kotlin Multiplatform module that
builds the iOS framework. A build type matches by name suffix, so `noopFor("release")` also covers a flavor
variant such as `paidRelease`, but not `qa`.

- **Android**: the `releaseRuntimeClasspath` (and `<flavor>ReleaseRuntimeClasspath`) of the listed build
  types use the `-noop` artifacts. Debug and test classpaths keep the full artifacts. R8 then removes the
  unreferenced screens, parsers and loggers.
- **iOS**: Gradle runs from the Xcode *Run Script* phase, which exports `CONFIGURATION`. When it matches
  an entry of `noopFor` (case-insensitive), the Apple target configurations use the `-noop` artifacts, so
  the Kotlin framework you embed contains none of the DevView implementation. You can also force it with
  `-Pdevview.noop=true`.

!!! warning "Builds started from the IDE"
    The Xcode project skips the Gradle script when the Kotlin IDE plugin builds the framework
    (`OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED=YES`). Those builds use the full artifacts and rely on the runtime
    gate. Check release candidates with a command-line `xcodebuild -configuration Release` build.

!!! note "Don't combine a no-op artifact with `DevViewGate.override(true)`"
    The no-op artifacts are inert, so forcing the gate open does nothing and the combination is not
    supported. Keep DevView in a build by leaving that build type or configuration out of `noopFor`.

### Without the plugin

You can do the same swap by hand. The key is to depend on the no-op twins in the release classpath only:

```kotlin
configurations.configureEach {
    if (name == "releaseRuntimeClasspath") {
        resolutionStrategy.dependencySubstitution {
            substitute(module("com.worldline.devview:devview")).using(module("com.worldline.devview:devview-noop:<version>"))
            // repeat for every DevView artifact you use
        }
    }
}
```

The public API of each pair is identical (`NoopAbiParityTest` in the `konsist` module compares the
metalava `api.txt` and the klib dumps), so a swapped classpath doesn't hit a `NoSuchMethodError`.

## Keeping DevView in QA release builds

Testers often install a release-configuration build (a TestFlight or internal track). Keep DevView there
by giving that build its own build type or Xcode configuration and leaving it out of `noopFor`:

```kotlin
android {
    buildTypes {
        create("qa") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
        }
    }
}

devview { noopFor("release") }   // "qa" keeps the full artifacts
```

A `qa` build isn't debuggable, so also open the gate at startup:

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        DevViewGate.override(enabled = BuildConfig.BUILD_TYPE == "qa")
    }
}
```

On iOS, create an Xcode configuration such as `QA`, leave it out of `noopFor`, and call
`DevViewGate.override(enabled = true)` from the shared startup code when that configuration is active.

## Keep the mock files out of release builds

`NetworkMock` reads the OpenAPI specs through a `NetworkMockResourceLoader`. The loader
`NetworkMockResourceLoader.bundled()` reads them from a **platform folder named `devview-networkmock`**
(Android assets, the iOS app bundle), so you decide per build type whether they are packaged. Don't put
the files into Compose resources: those are bundled into every build.

```kotlin
NetworkMock(
    resourceLoader = NetworkMockResourceLoader.bundled(),
    specPaths = listOf("specs/my-backend.json"),
)
```

Android: add the folder to the **debug** source set only.

```kotlin
android.sourceSets.getByName("debug").assets.srcDir("mocks")   // mocks/devview-networkmock/specs/...
```

iOS: copy the folder into the app in the *Debug* configuration only. The sample project does this with
a Run Script build phase that removes it when `CONFIGURATION` is `Release`. See
`sample/iosApp/iosApp.xcodeproj` and `sample/mocks/devview-networkmock`.

### Loading mocks from somewhere else

`NetworkMockResourceLoader` is a functional interface, so you can read the specs from any source: a
folder on the device, a file your QA team downloads, or your own resource system. A custom loader keeps
the specs out of the app package, but it must be registered only in builds that run DevView.

```kotlin
NetworkMock(
    resourceLoader = NetworkMockResourceLoader { path -> File(context.filesDir, "mocks/$path").readBytes() },
    specPaths = listOf("specs/my-backend.json"),
)
```

## Verify a release build

`scripts/check_release_artifacts.sh` fails when an artifact still contains DevView mock files and is run
in CI after the release builds:

```shell
./gradlew :sample:androidApp:assembleRelease
scripts/check_release_artifacts.sh android sample/androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk

xcodebuild -project sample/iosApp/iosApp.xcodeproj -scheme iosApp -configuration Release \
  -sdk iphonesimulator CODE_SIGNING_ALLOWED=NO build
```

The script also fails when the release APK or iOS binary still contains DevView implementation code. You
can inspect the result yourself: in the sample, the R8 `mapping.txt` lists a few dozen DevView classes
instead of about 500 (mostly small data types the app references), and `nm` on the iOS binary shows no
`FeatureFlipScreen` or `OpenApiParser` symbols.

## Distributing a framework or XCFramework

The plugin swaps artifacts while Gradle builds the iOS framework. If you build an XCFramework or a Swift
package of your shared code for another team, build it twice: a Debug framework that links the full
artifacts and a Release framework built with `-Pdevview.noop=true` (or with `CONFIGURATION=Release`).
Ship the Release framework to production builds.

## Trade-offs

- No-op artifacts add seven small modules to publish and keep in step with the full ones; the build checks
  that their public API stays identical.
- On iOS the swap is made when Gradle builds the framework, not by Xcode. An IDE-built framework isn't swapped.
- Declared flag defaults are the behaviour of FeatureFlip in release. `RemoteFeature` follows
  `defaultRemoteValue`; feed it from your own remote configuration.
