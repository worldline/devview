import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.ktor)
    alias(libs.plugins.convention.unitTest)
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
        namespace = "com.worldline.devview.networkmock.ktor"
    }

    sourceSets {
        commonMain {
            kotlin.srcDir("src/facadeMain/kotlin")
            dependencies {
                api(projects.devviewNetworkmockCore)
                implementation(projects.devviewUtils)
            }
        }

        androidHostTest {
            dependencies {
                implementation(projects.devviewTest)
                implementation(libs.androidx.datastore.preferences.core)
            }
        }
    }
}

tasks.withType<Test> {
    failOnNoDiscoveredTests.set(false)
}

dependencies {
    dokka(projects.devviewNetworkmock)
    dokka(projects.devviewNetworkmockCore)
}
