import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.compose.multiplatform)
    alias(libs.plugins.convention.unitTest)
    alias(libs.plugins.convention.deviceTest)
    alias(libs.plugins.convention.kover)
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
        namespace = "com.worldline.devview"
    }

    sourceSets {
        commonMain {
            kotlin.srcDir("src/facadeMain/kotlin")
            dependencies {
                implementation(libs.jetbrains.compose.components.resources)

                api(libs.kotlinx.collections.immutable)
                api(projects.devviewUtils)
                implementation(libs.jetbrains.androidx.lifecycle.viewmodel.navigation3)
            }
        }
    }
}

poko {
    pokoAnnotation.set("com/worldline/devview/core/Poko")
}

tasks.withType<Test> {
    failOnNoDiscoveredTests.set(false)
}

compose {
    resources {
        packageOfResClass = "com.worldline.devview"
    }
}

dependencies {
    kover(projects.devviewAnalytics)
    kover(projects.devviewConsolelogger)
    kover(projects.devviewFeatureflip)
    kover(projects.devviewTimecapsule)
    kover(projects.devviewNetworkmock)
    kover(projects.devviewNetworkmockCore)
    kover(projects.devviewNetworkmockKtor)
    kover(projects.devviewUtils)
}
