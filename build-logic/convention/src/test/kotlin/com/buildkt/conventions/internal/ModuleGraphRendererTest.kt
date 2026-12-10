package com.buildkt.conventions.internal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ModuleGraphRendererTest {

    private val edges = mapOf(
        ":samples:shop:app" to listOf(
            ProjectEdge("implementation", ":samples:shop:composition"),
            ProjectEdge("implementation", ":library:mvi:android"),
        ),
        ":samples:shop:composition" to listOf(
            ProjectEdge("implementation", ":samples:shop:feature:cart"),
            ProjectEdge("implementation", ":samples:shop:domain"),
            ProjectEdge("ksp", ":library:mvi:annotation-processor"),
        ),
        ":samples:shop:feature:cart" to listOf(
            ProjectEdge("implementation", ":samples:shop:domain"),
            ProjectEdge("testImplementation", ":samples:shop:domain"),
        ),
        ":samples:shop:domain" to emptyList(),
        ":library:mvi:android" to listOf(ProjectEdge("api", ":library:mvi:core")),
    )

    @Test
    fun `renders sample modules by layer with production edges only`() {
        val expected = """
            ```mermaid
            graph TD
                subgraph shop
                    samples_shop_app["app"]
                    samples_shop_composition["composition"]
                    samples_shop_feature_cart["feature:cart"]
                    samples_shop_domain["domain"]
                end
                samples_shop_app --> samples_shop_composition
                samples_shop_composition --> samples_shop_domain
                samples_shop_composition --> samples_shop_feature_cart
                samples_shop_feature_cart --> samples_shop_domain
            ```
        """.trimIndent()

        assertEquals(expected, ModuleGraphRenderer.mermaid(edges))
    }

    @Test
    fun `multiplatform main source sets count as production edges, their tests and KSP do not`() {
        listOf("api", "implementation", "commonMainImplementation", "androidMainApi", "desktopMainImplementation")
            .forEach { assertEquals(true, ModuleGraphRenderer.isGraphConfiguration(it), it) }
        listOf("testImplementation", "commonTestImplementation", "androidHostTestImplementation", "kspAndroid")
            .forEach { assertEquals(false, ModuleGraphRenderer.isGraphConfiguration(it), it) }
    }

    @Test
    fun `replaces only the text between the markers`() {
        val readme = "# Title\n${ModuleGraphRenderer.START_MARKER}\nold graph\n${ModuleGraphRenderer.END_MARKER}\nafter\n"

        val updated = ModuleGraphRenderer.replaceSection(readme, "new graph")

        assertEquals(
            "# Title\n${ModuleGraphRenderer.START_MARKER}\nnew graph\n${ModuleGraphRenderer.END_MARKER}\nafter\n",
            updated,
        )
        assertEquals(updated, ModuleGraphRenderer.replaceSection(updated, "new graph"))
    }

    @Test
    fun `keeps Windows line endings`() {
        val readme = "${ModuleGraphRenderer.START_MARKER}\r\n${ModuleGraphRenderer.END_MARKER}\r\n"

        assertEquals(
            "${ModuleGraphRenderer.START_MARKER}\r\na\r\nb\r\n${ModuleGraphRenderer.END_MARKER}\r\n",
            ModuleGraphRenderer.replaceSection(readme, "a\nb"),
        )
    }

    @Test
    fun `fails when the markers are missing`() {
        assertFailsWith<IllegalStateException> { ModuleGraphRenderer.replaceSection("# Title\n", "graph") }
    }
}
