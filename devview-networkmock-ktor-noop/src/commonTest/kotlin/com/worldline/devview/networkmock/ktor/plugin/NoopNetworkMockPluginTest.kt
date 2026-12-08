package com.worldline.devview.networkmock.ktor.plugin

import com.worldline.devview.utils.DevViewGate
import io.kotest.matchers.shouldBe
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class NoopNetworkMockPluginTest {
    @AfterTest
    fun tearDown() {
        DevViewGate.override(enabled = null)
    }

    @Test
    fun `plugin installs without registered repositories and requests reach the engine untouched`() =
        runTest {
            DevViewGate.override(enabled = true)
            var engineCalls = 0
            val client = HttpClient(
                engine = MockEngine { _ ->
                    engineCalls++
                    respond(content = """{"source":"network"}""")
                }
            ) {
                install(plugin = NetworkMockPlugin)
            }

            val response = client.get(urlString = "https://staging.api.example.com/api/users/42")

            response.bodyAsText() shouldBe """{"source":"network"}"""
            engineCalls shouldBe 1
            client.close()
        }

    @Test
    fun `configuration block is accepted and repositories are never resolved`() = runTest {
        val client = HttpClient(
            engine = MockEngine { _ -> respond(content = "network") }
        ) {
            install(plugin = NetworkMockPlugin) {
                mockRepository = null
                stateRepository = null
            }
        }

        client.get(urlString = "https://staging.api.example.com/").bodyAsText() shouldBe "network"
        client.close()
    }
}
