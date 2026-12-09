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
        namespace = "com.worldline.devview.analytics.noop"
    }

    sourceSets {
        commonMain {
            // Same public declarations as devview-analytics.
            kotlin.srcDir("../devview-analytics/src/facadeMain/kotlin")
            dependencies {
                api(projects.devview)
                implementation(libs.kotlinx.collections.immutable)
            }
        }
    }
}
