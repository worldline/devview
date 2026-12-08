package com.worldline.devview.gradle

import org.gradle.api.provider.SetProperty

/**
 * Configuration of the `com.worldline.devview` plugin.
 *
 * ```kotlin
 * devview {
 *     noopFor("release")
 * }
 * ```
 */
public abstract class DevViewExtension {
    /**
     * Android build types and Xcode configurations (compared case-insensitively) that must use the
     * `-noop` variant of every DevView artifact.
     */
    internal abstract val noopBuildTypes: SetProperty<String>

    /**
     * Use the `-noop` variant of every DevView artifact in the given Android build types and Xcode
     * configurations, for example `noopFor("release")`.
     *
     * @param buildTypes Names of the build types and configurations, compared case-insensitively.
     */
    public fun noopFor(vararg buildTypes: String) {
        noopBuildTypes.addAll(buildTypes.map { it.lowercase() })
    }
}
