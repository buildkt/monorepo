package com.buildkt.pricetrack.desktop

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListIntent
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListPane
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListReducer
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListUiState
import com.buildkt.pricetrack.feature.supermarketlist.supermarketListSideEffectMap
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.jetbrains.skia.EncodedImageFormat

class SupermarketListDesktopTest {

    @Test
    fun `the shared reducer and side effects load the list on the JVM`() = runTest {
        val stateHolder = DefaultStateHolder(
            initialState = SupermarketListUiState(),
            reducer = SupermarketListReducer,
            sideEffects = supermarketListSideEffectMap(InMemorySupermarketRepository()),
            coroutineScope = backgroundScope,
        )

        stateHolder.onIntent(SupermarketListIntent.LoadSupermarketList())
        val loaded = stateHolder.uiState.first { it.supermarkets.isNotEmpty() }

        assertFalse(loaded.isLoading)
        assertEquals(SampleSupermarkets.map { it.name }.sorted(), loaded.supermarkets.map { it.name })
    }

    /** Renders the shared Pane with Skia, as the desktop window would, and keeps the PNG for review. */
    @Test
    fun `the shared pane renders on desktop`() {
        for (darkTheme in listOf(false, true)) {
            val scene = ImageComposeScene(width = 480, height = 800, density = Density(1f)) {
                ExtendedMaterialTheme(darkTheme = darkTheme) {
                    SupermarketListPane(
                        state = SupermarketListUiState(supermarkets = SampleSupermarkets),
                        onIntent = {},
                    )
                }
            }
            val png = try {
                scene.render().encodeToData(EncodedImageFormat.PNG)?.bytes
            } finally {
                scene.close()
            }

            assertTrue(png != null && png.isNotEmpty())
            val name = if (darkTheme) "supermarket-list-dark.png" else "supermarket-list-light.png"
            File("build/desktop-screenshots").apply { mkdirs() }.resolve(name).writeBytes(png)
        }
    }
}
