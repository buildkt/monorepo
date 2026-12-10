package com.buildkt.conventions.internal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModuleGraphRulesTest {

    private val feature = ":samples:pricetrack:feature:product-list"
    private val otherFeature = ":samples:pricetrack:feature:product-detail"
    private val domain = ":samples:pricetrack:domain"
    private val data = ":samples:pricetrack:data"
    private val composition = ":samples:pricetrack:composition"
    private val app = ":samples:pricetrack:app"
    private val library = ":library:mvi:android"

    @Test
    fun `layers come from module paths`() {
        assertEquals(Layer.APP, ModuleGraphRules.layerOf(app))
        assertEquals(Layer.COMPOSITION, ModuleGraphRules.layerOf(composition))
        assertEquals(Layer.COMPOSITION, ModuleGraphRules.layerOf(":samples:pricetrack:desktop"))
        assertEquals(Layer.FEATURE, ModuleGraphRules.layerOf(feature))
        assertEquals(Layer.DATA, ModuleGraphRules.layerOf(data))
        assertEquals(Layer.DOMAIN, ModuleGraphRules.layerOf(domain))
        assertEquals(Layer.LIBRARY, ModuleGraphRules.layerOf(library))
        assertEquals(null, ModuleGraphRules.layerOf(":samples:pricetrack:utils"))
        assertEquals(null, ModuleGraphRules.layerOf(":tools"))
    }

    @Test
    fun `the current pricetrack graph is allowed`() {
        assertNoViolations(feature, domain, library)
        assertNoViolations(data, domain, library)
        assertNoViolations(composition, feature, otherFeature, data, domain, library)
        assertNoViolations(app, composition, library)
        assertNoViolations(domain, ":library:coroutines:core")
        assertNoViolations(library, ":library:mvi:core")
    }

    @Test
    fun `a feature must not depend on another feature`() {
        val violations = violations(feature, otherFeature)
        assertEquals(1, violations.size)
        assertTrue("must not depend on $otherFeature (feature)" in violations.single(), violations.single())
    }

    @Test
    fun `a feature must not depend on data`() {
        assertEquals(1, violations(feature, data).size)
    }

    @Test
    fun `domain is a leaf of the app`() {
        listOf(data, feature, composition, app).forEach { target ->
            assertEquals(1, violations(domain, target).size, "domain -> $target")
        }
    }

    @Test
    fun `data must not depend on features or composition`() {
        assertEquals(2, violations(data, feature, composition).size)
    }

    @Test
    fun `app depends on composition only`() {
        assertEquals(3, violations(app, feature, data, domain).size)
    }

    @Test
    fun `libraries never depend on samples`() {
        assertEquals(1, violations(library, domain).size)
    }

    @Test
    fun `sample apps never depend on each other`() {
        val violations = violations(feature, ":samples:otherapp:domain")
        assertEquals(1, violations.size)
        assertTrue("sample apps can't depend on each other" in violations.single(), violations.single())
    }

    @Test
    fun `test configurations follow the same rules`() {
        val violations = ModuleGraphRules.violations(feature, listOf(ProjectEdge("testImplementation", data)))
        assertTrue("'testImplementation'" in violations.single(), violations.single())
    }

    @Test
    fun `modules outside a known layer are rejected`() {
        assertEquals(1, violations(":samples:pricetrack:utils").size)
        assertEquals(1, violations(feature, ":samples:pricetrack:utils").size)
    }

    @Test
    fun `a module may reference itself`() {
        assertNoViolations(feature, feature)
    }

    private fun violations(from: String, vararg targets: String) =
        ModuleGraphRules.violations(from, targets.map { ProjectEdge("implementation", it) })

    private fun assertNoViolations(from: String, vararg targets: String) {
        val violations = violations(from, *targets)
        assertTrue(violations.isEmpty(), violations.joinToString("\n"))
    }
}
