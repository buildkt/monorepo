package com.buildkt.conventions.internal

import kotlin.test.Test
import kotlin.test.assertEquals

class AffectedModulesTest {

    private val domain = ":samples:pricetrack:domain"
    private val data = ":samples:pricetrack:data"
    private val feature = ":samples:pricetrack:feature:product-list"
    private val otherFeature = ":samples:pricetrack:feature:product-search"
    private val composition = ":samples:pricetrack:composition"
    private val app = ":samples:pricetrack:app"
    private val mviCore = ":library:mvi:core"
    private val mviAndroid = ":library:mvi:android"
    private val designSystem = ":library:design-system:compose"

    private val moduleDirs = mapOf(
        domain to "samples/pricetrack/domain",
        data to "samples/pricetrack/data",
        feature to "samples/pricetrack/feature/product-list",
        otherFeature to "samples/pricetrack/feature/product-search",
        composition to "samples/pricetrack/composition",
        app to "samples/pricetrack/app",
        mviCore to "library/mvi/core",
        mviAndroid to "library/mvi/android",
        designSystem to "library/design-system/compose",
    )

    private val dependencies = mapOf(
        data to listOf(domain),
        feature to listOf(domain, mviAndroid, designSystem),
        otherFeature to listOf(domain, mviAndroid),
        composition to listOf(data, feature, otherFeature, mviAndroid),
        app to listOf(composition),
        mviAndroid to listOf(mviCore),
    )

    private fun affected(vararg files: String) = AffectedModules.compute(files.toList(), moduleDirs, dependencies)

    @Test
    fun `a changed module affects itself and everything that depends on it`() {
        assertEquals(
            Affected.Modules(setOf(feature, composition, app)),
            affected("samples/pricetrack/feature/product-list/src/main/kotlin/ProductListPane.kt"),
        )
    }

    @Test
    fun `dependents are found transitively`() {
        assertEquals(
            Affected.Modules(setOf(mviCore, mviAndroid, feature, otherFeature, composition, app)),
            affected("library/mvi/core/src/main/kotlin/Reducer.kt"),
        )
    }

    @Test
    fun `a leaf change leaves unrelated modules out`() {
        assertEquals(
            Affected.Modules(setOf(designSystem, feature, composition, app)),
            affected("library/design-system/compose/src/main/kotlin/Button.kt"),
        )
    }

    @Test
    fun `files outside every module affect nothing`() {
        assertEquals(Affected.Modules(emptySet()), affected("docs/guides/testing.md", "README.md", ".github/labeler.yml"))
    }

    @Test
    fun `a build file affects everything`() {
        assertEquals(Affected.All(because = "gradle/libs.versions.toml"), affected("README.md", "gradle/libs.versions.toml"))
        assertEquals(
            Affected.All(because = "build-logic/convention/src/main/kotlin/AndroidDataPlugin.kt"),
            affected("build-logic/convention/src/main/kotlin/AndroidDataPlugin.kt"),
        )
        assertEquals(Affected.All(because = "settings.gradle.kts"), affected("settings.gradle.kts"))
    }

    @Test
    fun `a module's own build file only affects that module and its dependents`() {
        assertEquals(Affected.Modules(setOf(app)), affected("samples/pricetrack/app/build.gradle.kts"))
    }

    @Test
    fun `a file belongs to the module that most closely contains it`() {
        val dirs = mapOf(":samples:pricetrack" to "samples/pricetrack", data to "samples/pricetrack/data")

        assertEquals(
            Affected.Modules(setOf(data)),
            AffectedModules.compute(listOf("samples/pricetrack/data/src/Dao.kt"), dirs, emptyMap()),
        )
    }

    @Test
    fun `Windows separators are accepted`() {
        assertEquals(
            Affected.Modules(setOf(data, composition, app)),
            AffectedModules.compute(
                listOf("samples\\pricetrack\\data\\src\\Dao.kt"),
                moduleDirs.mapValues { (_, dir) -> dir.replace('/', '\\') },
                dependencies,
            ),
        )
    }
}
