package com.worldline.devview.konsist

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import java.io.File

/**
 * Verifies that every module published to Maven Central declares its artifact id and POM name.
 *
 * Maven Central rejects the whole deployment when one POM has no `<name>`, and the release helper
 * only snapshots the API of modules that declare `POM_ARTIFACT_ID`.
 */
class PublicationMetadataTest :
    FunSpec(body = {
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        val publishedModules = root
            .listFiles { file -> file.isDirectory }
            .orEmpty()
            .filter { applies(plugin = MAVEN_PUBLISH_PLUGIN, module = it) }
            .map { it.name }
            .sorted()

        test(name = "Published modules are found") {
            publishedModules.shouldNotBeEmpty()
        }

        publishedModules.forEach { module ->
            test(name = "$module declares POM_ARTIFACT_ID and POM_NAME") {
                val properties = File(root, "$module/gradle.properties").readText()
                properties shouldContain "POM_ARTIFACT_ID=$module"
                properties shouldContain "POM_NAME="
            }
        }
    })

private const val MAVEN_PUBLISH_PLUGIN = "libs.plugins.maven.publish"

private fun applies(plugin: String, module: File): Boolean {
    val buildFile = File(module, "build.gradle.kts")
    return buildFile.exists() && buildFile.readText().contains(plugin)
}
