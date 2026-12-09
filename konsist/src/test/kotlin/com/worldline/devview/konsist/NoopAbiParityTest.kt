package com.worldline.devview.konsist

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.io.File

/**
 * Verifies that every `<module>-noop` artifact exposes exactly the public API of `<module>`, so a
 * release build can swap one for the other without a `NoSuchMethodError`.
 *
 * Compares the metalava `api/api.txt` (Android) and the klib dump `api/<module>.klib.api` (iOS).
 * Compose generates `$stableprop` fields for internal classes, which are not API and are ignored.
 */
class NoopAbiParityTest :
    FunSpec(body = {
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        val noopModules = root
            .listFiles { file -> file.isDirectory && file.name.endsWith(NOOP_SUFFIX) }
            .orEmpty()
            .map { it.name }
            .sorted()

        test(name = "Every -noop module is found") {
            noopModules.shouldNotBeEmpty()
        }

        noopModules.forEach { noop ->
            val full = noop.removeSuffix(NOOP_SUFFIX)

            test(name = "$noop api.txt matches $full") {
                File(
                    root,
                    "$noop/api/api.txt"
                ).readText() shouldBe File(root, "$full/api/api.txt").readText()
            }

            test(name = "$noop klib dump matches $full") {
                comparableKlibDump(file = File(root, "$noop/api/$noop.klib.api")) shouldBe
                    comparableKlibDump(file = File(root, "$full/api/$full.klib.api"))
            }
        }
    })

private fun comparableKlibDump(file: File): List<String> = file
    .readLines()
    .filterNot { it.contains("\$stableprop") || it.startsWith("// Library unique name") }
