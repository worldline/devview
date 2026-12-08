plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.ktor)
    alias(libs.plugins.convention.unitTest)
    alias(libs.plugins.convention.kover)
    alias(libs.plugins.convention.metalava)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
}

kotlin {
    addDefaultDevViewTargets()

    android {
        namespace = "com.worldline.devview.networkmock.ktor"
    }

    sourceSets {
        commonMain {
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
