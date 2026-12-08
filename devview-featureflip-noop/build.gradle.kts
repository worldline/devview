import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.compose.multiplatform)
    alias(libs.plugins.convention.unitTest)
    alias(libs.plugins.convention.metalava)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.poko)
}

@OptIn(ExperimentalAbiValidation::class)
kotlin {
    addDefaultDevViewTargets()

    abiValidation {
        enabled.set(true)
    }

    android {
        namespace = "com.worldline.devview.featureflip.noop"
    }

    sourceSets {
        commonMain {
            // Same public declarations as devview-featureflip.
            kotlin.srcDir("../devview-featureflip/src/facadeMain/kotlin")
            dependencies {
                api(projects.devview)
                implementation(projects.devviewUtils)
                implementation(libs.kotlinx.collections.immutable)
            }
        }
    }
}

poko {
    pokoAnnotation.set("com/worldline/devview/core/Poko")
}
