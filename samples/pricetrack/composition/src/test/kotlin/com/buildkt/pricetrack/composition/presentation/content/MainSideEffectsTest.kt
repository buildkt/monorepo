package com.buildkt.pricetrack.composition.presentation.content

import android.content.ContextWrapper
import androidx.room.DatabaseConfiguration
import androidx.room.InvalidationTracker
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.pricetrack.composition.navigation.PriceTrackGraph
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.ProductRemoteKeysDao
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.feature.accountmenu.AccountMenuRoute
import com.buildkt.pricetrack.feature.authenticationlogin.LoginRoute
import com.buildkt.pricetrack.feature.authenticationpasswordreset.ResetPasswordRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class MainSideEffectsTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = UnconfinedTestDispatcher()

    @Test
    fun `listenSessionUpdates emits SessionUpdate when session emits`() = runTest {
        val session = Session("acc", "ref", "user1")
        val fakeDb = FakePriceTrackDatabase()
        val sideEffects = MainSideEffects(createFakeSessionManager(flowOf(session)), fakeDb, testDispatcher)

        val result = sideEffects.listenSessionUpdates.invoke(
            MainUiState(),
            MainIntent.ListenSessionUpdates,
        )

        assertTrue(result is SideEffectResult.NewIntents)
        val emittedIntent = result.intents.first()
        assertTrue(emittedIntent is MainIntent.SessionUpdate)
        assertEquals(session, emittedIntent.session)
    }

    @Test
    fun `sessionUpdate when session is null clears database and returns Navigation`() = runTest {
        val fakeDb = FakePriceTrackDatabase()
        val sideEffects = MainSideEffects(createFakeSessionManager(flowOf(null)), fakeDb, testDispatcher)

        val result = sideEffects.sessionUpdate.invoke(
            MainUiState(),
            MainIntent.SessionUpdate(null),
        )

        assertTrue(result is SideEffectResult.Navigation)
        val event = result.event
        assertTrue(event is NavigationEvent.To)
        assertEquals(LoginRoute, event.route)
        assertEquals(PriceTrackGraph, event.popUpToRoute)
        assertTrue(event.inclusive)
        assertTrue(fakeDb.clearAllTablesCalled)
    }

    @Test
    fun `sessionUpdate when session is present returns NoOp`() = runTest {
        val fakeDb = FakePriceTrackDatabase()
        val session = Session("acc", "ref", "user1")
        val sideEffects = MainSideEffects(createFakeSessionManager(flowOf(session)), fakeDb, testDispatcher)

        val result = sideEffects.sessionUpdate.invoke(
            MainUiState(),
            MainIntent.SessionUpdate(session),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `an emailed link opens its screen once the app can navigate`() = runTest {
        val url = "https://api.example.com/reset?token=abc"
        val route = ResetPasswordRoute(token = "abc")
        val sideEffects =
            MainSideEffects(createFakeSessionManager(flowOf(null)), FakePriceTrackDatabase(), testDispatcher)
        val waiting = MainUiState(pendingLink = url)

        // Session unknown: wait
        assertTrue(sideEffects.linkOpened(MainUiState(), MainIntent.LinkOpened(url)) is SideEffectResult.NoOp)
        // Signed out: instead of login
        assertEquals(route, sideEffects.sessionUpdate(waiting, MainIntent.SessionUpdate(null)).route())
        // Signed in: over the start screen
        val onProducts = MainIntent.DestinationChanged(MainTab.Products)
        assertEquals(route, sideEffects.destinationChanged(waiting, onProducts).route())
        // Already running
        val running = MainUiState(isAuthenticated = true)
        assertEquals(route, sideEffects.linkOpened(running, MainIntent.LinkOpened(url)).route())
    }

    @Test
    fun `an unknown link opens nothing`() = runTest {
        val sideEffects =
            MainSideEffects(createFakeSessionManager(flowOf(null)), FakePriceTrackDatabase(), testDispatcher)
        val waiting = MainUiState(pendingLink = "https://example.com/")

        assertEquals(LoginRoute, sideEffects.sessionUpdate(waiting, MainIntent.SessionUpdate(null)).route())
        val onProducts = MainIntent.DestinationChanged(MainTab.Products)
        assertTrue(sideEffects.destinationChanged(waiting, onProducts) is SideEffectResult.NoOp)
    }

    private fun SideEffectResult<MainIntent, NavigationEvent>.route(): Any? =
        ((this as SideEffectResult.Navigation).event as NavigationEvent.To).route

    @Test
    fun `tabSelected returns Navigation when tab changes`() = runTest {
        val fakeDb = FakePriceTrackDatabase()
        val sideEffects = MainSideEffects(createFakeSessionManager(flowOf(null)), fakeDb, testDispatcher)

        val state = MainUiState(selectedTab = MainTab.Products)
        val result = sideEffects.tabSelected.invoke(
            state,
            MainIntent.TabSelected(MainTab.Account),
        )

        assertTrue(result is SideEffectResult.Navigation)
        val event = result.event
        assertTrue(event is NavigationEvent.To)
        assertEquals(AccountMenuRoute, event.route)
    }

    @Test
    fun `tabSelected returns NoOp when same tab is selected`() = runTest {
        val fakeDb = FakePriceTrackDatabase()
        val sideEffects = MainSideEffects(createFakeSessionManager(flowOf(null)), fakeDb, testDispatcher)

        val state = MainUiState(selectedTab = MainTab.Products)
        val result = sideEffects.tabSelected.invoke(
            state,
            MainIntent.TabSelected(MainTab.Products),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }
}

private fun <T> allocateInstance(clazz: Class<T>): T {
    val unsafeClass = Class.forName("sun.misc.Unsafe")
    val field = unsafeClass.getDeclaredField("theUnsafe")
    field.isAccessible = true
    val unsafe = field.get(null)
    val allocateMethod = unsafeClass.getMethod("allocateInstance", Class::class.java)
    @Suppress("UNCHECKED_CAST")
    return allocateMethod.invoke(unsafe, clazz) as T
}

private fun createFakeSessionManager(sessionFlow: Flow<Session?>): SessionManager = object : SessionManager(
    allocateInstance(ContextWrapper::class.java)
) {
    override val session: Flow<Session?> = sessionFlow
}

private class FakePriceTrackDatabase : PriceTrackDatabase() {
    var clearAllTablesCalled = false

    override fun clearAllTables() {
        clearAllTablesCalled = true
    }

    @Suppress("DEPRECATION")
    override fun createOpenHelper(config: DatabaseConfiguration): SupportSQLiteOpenHelper = error("Not needed")
    override fun createInvalidationTracker(): InvalidationTracker = error("Not needed")
    override fun priceDao(): PriceDao = error("Not needed")
    override fun productDao(): ProductDao = error("Not needed")
    override fun productRemoteKeysDao(): ProductRemoteKeysDao = error("Not needed")
    override fun supermarketDao(): SupermarketDao = error("Not needed")
}
