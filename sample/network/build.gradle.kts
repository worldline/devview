plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.convention.ktor)
}

kotlin {
    android {
        namespace = "com.worldline.devview.sample.network"
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "network"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)

            // DevView modules
            implementation(projects.devviewNetworkmockKtor)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
