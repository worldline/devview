package com.worldline.devview.gradle

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import org.gradle.testkit.runner.GradleRunner

class DevViewPluginTest {
    private val projectDir: File = createTempDirectory("devview-plugin-test").toFile()

    @Test
    fun androidReleaseResolvesNoopAndDebugKeepsFull() {
        val resolved = resolve()

        assertEquals(
            expected = "devview-featureflip-noop|devview-networkmock-noop|project ':devview-timecapsule-noop'",
            actual = resolved.getValue("releaseRuntimeClasspath")
        )
        assertEquals(
            expected = "devview-featureflip|devview-networkmock|project ':devview-timecapsule'",
            actual = resolved.getValue("debugRuntimeClasspath")
        )
        assertEquals(
            expected = "devview-featureflip-noop|devview-networkmock-noop|project ':devview-timecapsule-noop'",
            actual = resolved.getValue("paidReleaseRuntimeClasspath")
        )
    }

    @Test
    fun androidUnitTestClasspathStaysFull() {
        assertEquals(
            expected = "devview-featureflip|devview-networkmock|project ':devview-timecapsule'",
            actual = resolve().getValue("releaseUnitTestRuntimeClasspath")
        )
    }

    @Test
    fun appleConfigurationSelectsNoop() {
        val release = resolve(environment = mapOf("CONFIGURATION" to "Release"))
        val debug = resolve(environment = mapOf("CONFIGURATION" to "Debug"))

        assertEquals(
            expected = "devview-featureflip-noop|devview-networkmock-noop|project ':devview-timecapsule-noop'",
            actual = release.getValue("iosArm64CompileKlibraries")
        )
        assertEquals(
            expected = "devview-featureflip|devview-networkmock|project ':devview-timecapsule'",
            actual = debug.getValue("iosArm64CompileKlibraries")
        )
    }

    @Test
    fun gradlePropertyForcesNoopOnApple() {
        assertEquals(
            expected = "devview-featureflip-noop|devview-networkmock-noop|project ':devview-timecapsule-noop'",
            actual = resolve(arguments = listOf("-Pdevview.noop=true")).getValue("iosArm64CompileKlibraries")
        )
    }

    /** Runs the fixture build and returns the resolved DevView components per configuration. */
    private fun resolve(
        arguments: List<String> = emptyList(),
        environment: Map<String, String> = emptyMap()
    ): Map<String, String> {
        writeFixture()
        val output = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withEnvironment(System.getenv() + environment)
            .withArguments(listOf(":app:printResolved", "-q", "--configuration-cache") + arguments)
            .build()
            .output
        return output.lines()
            .filter { it.contains("=>") }
            .associate { line -> line.substringBefore("=>") to line.substringAfter("=>") }
    }

    private fun writeFixture() {
        val repo = File(projectDir, "repo")
        listOf("devview-featureflip", "devview-networkmock").forEach { module ->
            listOf(module, "$module-noop").forEach { artifact ->
                File(repo, "com/worldline/devview/$artifact/1.0")
                    .apply { mkdirs() }
                    .resolve("$artifact-1.0.pom")
                    .writeText(
                        """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>com.worldline.devview</groupId>
                          <artifactId>$artifact</artifactId>
                          <version>1.0</version>
                          <packaging>pom</packaging>
                        </project>
                        """.trimIndent()
                    )
            }
        }
        File(projectDir, "settings.gradle.kts").writeText(
            """
            include(":app", ":devview-timecapsule", ":devview-timecapsule-noop")
            """.trimIndent()
        )
        File(projectDir, "devview-timecapsule").mkdirs()
        File(projectDir, "devview-timecapsule-noop").mkdirs()
        File(projectDir, "devview-timecapsule/build.gradle.kts").writeText("plugins { `java-library` }")
        File(projectDir, "devview-timecapsule-noop/build.gradle.kts").writeText("plugins { `java-library` }")
        File(projectDir, "app").mkdirs()
        File(projectDir, "app/build.gradle.kts").writeText(
            """
            plugins { id("com.worldline.devview") }

            repositories { maven { url = uri("${'$'}{rootDir}/repo") } }

            devview { noopFor("release") }

            val names = listOf(
                "releaseRuntimeClasspath",
                "debugRuntimeClasspath",
                "paidReleaseRuntimeClasspath",
                "releaseUnitTestRuntimeClasspath",
                "iosArm64CompileKlibraries"
            )
            names.forEach { name ->
                configurations.create(name) { isCanBeConsumed = false }
                dependencies.add(name, "com.worldline.devview:devview-featureflip:1.0")
                dependencies.add(name, "com.worldline.devview:devview-networkmock:1.0")
                dependencies.add(name, project(":devview-timecapsule"))
            }

            tasks.register("printResolved") {
                val results = names.associateWith { configurations.getByName(it).incoming.resolutionResult.rootComponent }
                doLast {
                    results.forEach { (name, root) ->
                        val ids = root.get().dependencies
                            .filterIsInstance<org.gradle.api.artifacts.result.ResolvedDependencyResult>()
                            .map { it.selected.id.displayName.removePrefix("com.worldline.devview:").removeSuffix(":1.0") }
                            .sorted()
                        println("${'$'}name=>${'$'}{ids.joinToString("|")}")
                    }
                }
            }
            """.trimIndent()
        )
    }
}
