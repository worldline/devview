import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.convention.multiplatform.library)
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
        namespace = "com.worldline.devview.networkmock.ktor.noop"
    }

    sourceSets {
        commonMain {
            // Same public declarations as devview-networkmock-ktor.
            kotlin.srcDir("../devview-networkmock-ktor/src/facadeMain/kotlin")
            dependencies {
                // Non-implementation: NetworkMockConfig exposes the core repository types.
                api(projects.devviewNetworkmockCore)
                implementation(project.dependencies.platform(libs.ktor.bom))
                implementation(libs.ktor.client.core)
            }
        }

        commonTest {
            dependencies {
                // DevViewGate: proves the noop plugin stays inert even when the gate is enabled.
                implementation(projects.devviewUtils)
            }
        }
    }
}
