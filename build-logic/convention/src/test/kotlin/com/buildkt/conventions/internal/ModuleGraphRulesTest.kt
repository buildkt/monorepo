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
    private val server = ":samples:pricetrack:server"
    private val contract = ":samples:pricetrack:api-contract"
    private val backendLibrary = ":library:backend:core"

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
    fun `backend layers come from module paths`() {
        assertEquals(Layer.SERVER, ModuleGraphRules.layerOf(server))
        assertEquals(Layer.API_CONTRACT, ModuleGraphRules.layerOf(contract))
        assertEquals(Layer.BACKEND_LIBRARY, ModuleGraphRules.layerOf(backendLibrary))
        assertEquals(Layer.LIBRARY, ModuleGraphRules.layerOf(":library:backend"))
    }

    @Test
    fun `the server depends on its contract and backend libraries only`() {
        assertNoViolations(server, contract, backendLibrary)
        assertEquals(4, violations(server, data, domain, library, ":samples:otherapp:api-contract").size)
    }

    @Test
    fun `data may use the contract, the rest of the app may not`() {
        assertNoViolations(data, contract, domain, library)
        listOf(feature, composition, app, domain).forEach { from ->
            assertEquals(1, violations(from, contract).size, "$from -> api-contract")
        }
    }

    @Test
    fun `the contract is a leaf`() {
        val violations = violations(contract, domain)
        assertTrue("nothing (it is a leaf)" in violations.single(), violations.single())
        assertEquals(1, violations(contract, backendLibrary).size)
    }

    @Test
    fun `android and backend libraries stay apart`() {
        assertNoViolations(backendLibrary, ":library:backend:persistence")
        assertEquals(1, violations(backendLibrary, library).size)
        assertEquals(1, violations(library, backendLibrary).size)
    }

    @Test
    fun `every module may run the architecture rules, but not link against them`() {
        val detektPlugins = ProjectEdge("detektPlugins", DETEKT_RULES_PROJECT)
        assertTrue(ModuleGraphRules.violations(server, listOf(detektPlugins)).isEmpty())
        assertTrue(ModuleGraphRules.violations(backendLibrary, listOf(detektPlugins)).isEmpty())
        assertEquals(1, ModuleGraphRules.violations(server, listOf(ProjectEdge("implementation", DETEKT_RULES_PROJECT))).size)
    }

    @Test
    fun `no android module depends on the server`() {
        listOf(app, composition, feature, data, domain, contract).forEach { from ->
            assertEquals(1, violations(from, server).size, "$from -> server")
        }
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
