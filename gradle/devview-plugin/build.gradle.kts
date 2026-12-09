import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    alias(libs.plugins.maven.publish)
}

// GROUP, VERSION_NAME and POM_* live in the root gradle.properties so a release only bumps one file.
val rootProperties = Properties().apply {
    file("../../gradle.properties").inputStream().use(::load)
}

group = rootProperties.getProperty("GROUP")
version = rootProperties.getProperty("VERSION_NAME")

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    explicitApi()
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation(gradleTestKit())
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

gradlePlugin {
    plugins {
        register("devview") {
            id = "com.worldline.devview"
            implementationClass = "com.worldline.devview.gradle.DevViewPlugin"
            displayName = "DevView"
            description = "Swaps DevView artifacts for their no-op variants in release builds."
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    coordinates(
        groupId = group.toString(),
        artifactId = "devview-gradle-plugin",
        version = version.toString()
    )
    // The root gradle.properties does not reach this included build, so its
    // mavenCentralAutomaticPublishing=true must be repeated here or the deployment stays staged.
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()
    pom {
        name.set("DevView Gradle plugin")
        description.set("Swaps DevView artifacts for their no-op variants in release builds.")
        url.set(rootProperties.getProperty("POM_URL"))
        licenses {
            license {
                name.set(rootProperties.getProperty("POM_LICENCE_NAME"))
                url.set(rootProperties.getProperty("POM_LICENCE_URL"))
                distribution.set(rootProperties.getProperty("POM_LICENCE_DIST"))
            }
        }
        developers {
            developer {
                id.set(rootProperties.getProperty("POM_DEVELOPER_ID"))
                name.set(rootProperties.getProperty("POM_DEVELOPER_NAME"))
            }
        }
        scm {
            url.set(rootProperties.getProperty("POM_SCM_URL"))
            connection.set(rootProperties.getProperty("POM_SCM_CONNECTION"))
            developerConnection.set(rootProperties.getProperty("POM_SCM_DEV_CONNECTION"))
        }
    }
}
