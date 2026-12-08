pluginManagement {
    includeBuild("gradle/build-logic")
    includeBuild("gradle/devview-plugin")

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
enableFeaturePreview("STABLE_CONFIGURATION_CACHE")

rootProject.name = "devview-root"

include(
    ":devview",
    ":devview-noop",
    ":devview-analytics",
    ":devview-analytics-noop",
    ":devview-consolelogger",
    ":devview-consolelogger-noop",
    ":devview-featureflip",
    ":devview-featureflip-noop",
    ":devview-timecapsule",
    ":devview-timecapsule-noop",
    ":devview-networkmock",
    ":devview-networkmock-noop",
    ":devview-networkmock-core",
    ":devview-networkmock-ktor",
    ":devview-networkmock-ktor-noop",
    ":devview-test",
    ":devview-utils",
    ":internal:dokka",
    "konsist",
    ":sample:androidApp",
    ":sample:network",
    ":sample:shared"
)