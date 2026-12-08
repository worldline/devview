import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.compose.multiplatform)
    alias(libs.plugins.convention.unitTest)
    alias(libs.plugins.convention.metalava)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
}

@OptIn(ExperimentalAbiValidation::class)
kotlin {
    addDefaultDevViewTargets()

    abiValidation {
        enabled.set(true)
    }

    android {
        namespace = "com.worldline.devview.consolelogger.noop"
    }

    sourceSets {
        commonMain {
            // Same public declarations as devview-consolelogger.
            kotlin.srcDir("../devview-consolelogger/src/facadeMain/kotlin")
            dependencies {
                api(projects.devview)
                // Non-implementation: DevViewLogWriter extends Kermit's LogWriter,
                // so LogWriter must be visible to consumers of the public API.
                api(libs.kermit)
                implementation(libs.kotlinx.collections.immutable)
            }
        }
    }
}
