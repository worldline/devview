plugins {
    alias(libs.plugins.convention.multiplatform.library)
    alias(libs.plugins.convention.compose.multiplatform)
    alias(libs.plugins.convention.datastore)
    alias(libs.plugins.convention.deviceTest)
    alias(libs.plugins.convention.ktor)
    id("com.worldline.devview")
}

// The Xcode Release configuration links the -noop DevView artifacts into the shared framework.
devview {
    noopFor("release")
}

kotlin {
    android {
        namespace = "com.worldline.devview.sample.shared"
        withHostTest {}
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "shared"
            isStatic = true

            export(projects.sample.network)
        }
    }
    
    sourceSets {
        androidDeviceTest.dependencies {
            implementation(projects.devviewTest)
        }
        androidMain.dependencies {
            implementation(libs.jetbrains.compose.ui.tooling)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
            implementation(libs.androidx.activity.compose)
        }
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
            implementation(libs.jetbrains.androidx.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.androidx.lifecycle.runtime.compose)

            // DevView modules
            implementation(projects.devview)
            implementation(projects.devviewFeatureflip)
            implementation(projects.devviewAnalytics)
            implementation(projects.devviewConsolelogger)
            implementation(projects.devviewTimecapsule)
            implementation(projects.devviewNetworkmock)
            implementation(projects.devviewUtils)

            api(projects.sample.network)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(projects.devviewTest)
        }
    }
}
