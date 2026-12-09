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
}

@OptIn(ExperimentalAbiValidation::class)
kotlin {
    addDefaultDevViewTargets()

    abiValidation {
        enabled.set(true)
    }

    android {
        namespace = "com.worldline.devview.networkmock"
    }

    sourceSets {
        commonMain {
            kotlin.srcDir("src/facadeMain/kotlin")
            dependencies {
                api(projects.devview)
                api(projects.devviewNetworkmockCore)
                implementation(libs.kotlinx.collections.immutable)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.jetbrains.androidx.lifecycle.viewmodel.compose)
                implementation(libs.kermit)
            }
        }

        androidHostTest {
            dependencies {
                implementation(projects.devviewTest)
            }
        }

        androidDeviceTest {
            dependencies {
                implementation(projects.devviewTest)
            }
        }
    }
}

tasks.withType<Test> {
    failOnNoDiscoveredTests.set(false)
}

dependencies {
    dokka(projects.devviewNetworkmockCore)
}
