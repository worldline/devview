package com.worldline.devview.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.DependencySubstitution
import org.gradle.api.artifacts.component.ModuleComponentSelector
import org.gradle.api.artifacts.component.ProjectComponentSelector

/**
 * Swaps DevView artifacts for their `-noop` variants where the build asks for it.
 *
 * - **Android**: in `<buildType>RuntimeClasspath` (and `<flavor><BuildType>RuntimeClasspath`) of the
 *   configured build types, so R8 strips DevView from the app.
 * - **Apple**: in the configurations of the Apple targets when the `CONFIGURATION` environment
 *   variable exported by Xcode (or the `devview.noop=true` Gradle property) selects a configured
 *   build type.
 *
 * The `-noop` artifacts expose the same public API, so no source change is needed.
 */
public class DevViewPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension = target.extensions.create("devview", DevViewExtension::class.java)
        val xcodeConfiguration = target.providers.environmentVariable("CONFIGURATION")
        val forceNoop = target.providers.gradleProperty("devview.noop")
        val noopProjectPaths = target.rootProject.allprojects
            .map { it.path }
            .filter { it.endsWith(NOOP_SUFFIX) }
            .toSet()

        // kotlin-dsl compiles Gradle `Action` lambdas with the argument as receiver (`this`).
        target.configurations.configureEach {
            val name = name
            val isAndroid = name.endsWith(RUNTIME_CLASSPATH) && !name.contains(TEST)
            val isApple = APPLE_TARGET.matches(name)
            if (!isAndroid && !isApple) return@configureEach

            val substitution = resolutionStrategy.dependencySubstitution
            substitution.all {
                // Read at resolution time: the extension is configured after the plugin is applied.
                val buildTypes = extension.noopBuildTypes.get()
                val enabled = when {
                    isApple -> forceNoop.orNull == "true" ||
                        xcodeConfiguration.orNull?.lowercase() in buildTypes

                    else -> buildTypes.any { name.removeSuffix(RUNTIME_CLASSPATH).lowercase().endsWith(it) }
                }
                if (enabled) swapToNoop(substitution = substitution, noopProjectPaths = noopProjectPaths)
            }
        }
    }

    private companion object {
        const val GROUP = "com.worldline.devview"
        const val NOOP_SUFFIX = "-noop"
        const val RUNTIME_CLASSPATH = "RuntimeClasspath"
        const val TEST = "Test"
        val APPLE_TARGET = Regex("^(ios|tvos|watchos|macos)[A-Z].*")

        /**
         * Artifacts that publish a `-noop` variant; keep in sync with the `-noop` modules.
         * `devview-networkmock-core` has none: shrinking removes its engine once nothing references it.
         */
        val NOOP_MODULES = setOf(
            "devview",
            "devview-analytics",
            "devview-consolelogger",
            "devview-featureflip",
            "devview-timecapsule",
            "devview-networkmock",
            "devview-networkmock-ktor"
        )

        fun DependencySubstitution.swapToNoop(
            substitution: org.gradle.api.artifacts.DependencySubstitutions,
            noopProjectPaths: Set<String>
        ) {
            when (val selector = requested) {
                is ModuleComponentSelector ->
                    if (selector.group == GROUP && selector.module in NOOP_MODULES) {
                        useTarget("${selector.group}:${selector.module}$NOOP_SUFFIX:${selector.version}")
                    }

                is ProjectComponentSelector ->
                    if (selector.projectPath + NOOP_SUFFIX in noopProjectPaths) {
                        useTarget(substitution.project(selector.projectPath + NOOP_SUFFIX))
                    }
            }
        }
    }
}
