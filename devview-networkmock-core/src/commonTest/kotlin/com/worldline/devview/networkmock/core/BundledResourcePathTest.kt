package com.worldline.devview.networkmock.core

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class BundledResourcePathTest {
    @Test
    fun joinsRootAndPath() {
        bundledResourcePath(root = "devview-networkmock", path = "specs/api.json") shouldBe
            "devview-networkmock/specs/api.json"
    }

    @Test
    fun ignoresStraySlashes() {
        bundledResourcePath(root = "/mocks/", path = "/responses/a.json") shouldBe
            "mocks/responses/a.json"
    }

    @Test
    fun emptyRootReturnsPathOnly() {
        bundledResourcePath(root = "", path = "specs/api.json") shouldBe "specs/api.json"
    }
}
