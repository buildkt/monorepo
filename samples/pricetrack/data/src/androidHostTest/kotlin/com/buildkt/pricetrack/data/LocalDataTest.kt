package com.buildkt.pricetrack.data

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncResultDto
import com.buildkt.pricetrack.api.UserDto
import com.buildkt.pricetrack.data.local.PendingImages
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.openSessionManager
import com.buildkt.pricetrack.data.remote.ApiEndpoint
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.OpenFoodFactsProduct
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SyncRemoteDataSource
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.data.sync.SyncScheduler
import io.ktor.http.ContentType
import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What the user added on this device survives editing, being offline and a session the server ended. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class LocalDataTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, PriceTrackDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val products = database.productDao()
    private val images = PendingImages(File(context.filesDir, "pending-images"))
    private val sessionManager = openSessionManager(context)
    private val syncManager =
        SyncManager(database, NoRemote, NoRemote, images, sessionManager, Dispatchers.Unconfined)

    private val repository = ProductRepositoryImpl(
        productDao = products,
        priceDao = database.priceDao(),
        pendingImages = images,
        openFoodFactsRemoteDataSource = NoRemote,
        syncManager = syncManager,
        syncScheduler = NoSync,
        apiEndpoint = ApiEndpoint("http://api.test/"),
        ioDispatcher = Dispatchers.Unconfined,
    )
    private val auth = AuthRepositoryImpl(
        authRemoteDataSource = FakeAuth,
        sessionManager = sessionManager,
        database = database,
        pendingImages = images,
        syncScheduler = NoSync,
        ioDispatcher = Dispatchers.Unconfined,
    )

    /** The session is in a file that the tests of this class share. */
    @Before
    fun signOut() = runBlocking<Unit> { auth.logout() }

    @After
    fun tearDown() = database.close()

    @Test
    fun `editing a product keeps its image`() = runBlocking<Unit> {
        products.upsert(ProductEntity(id = "p1", name = "Eggs", helperText = null, imagePath = "products/p1.png"))

        // As the form does: it only knows the image's URL
        val shown = assertNotNull(repository.getProductById("p1"))
        repository.update(shown.copy(brand = "Farm", imagePath = null))

        val saved = assertNotNull(products.getById("p1"))
        assertEquals("Farm", saved.brand)
        assertEquals("products/p1.png", saved.imagePath)
        assertEquals(PendingSyncState.PENDING_UPDATE, saved.pendingSyncState)
    }

    @Test
    fun `a new image is kept on the device and shown until it's uploaded`() = runBlocking<Unit> {
        val created = repository.create(
            name = "Rice",
            helperText = null,
            imageBytes = byteArrayOf(1, 2),
            contentType = "image/png",
        )

        val image = assertNotNull(products.getById(created.id)?.pendingImage)
        assertContentEquals(byteArrayOf(1, 2), images.read(image))
        assertEquals(ContentType.Image.PNG, images.contentType(image))
        assertEquals(images.url(image), created.imageUrl)

        // Editing something else doesn't drop it; picking another image replaces it
        repository.update(created.copy(name = "Brown rice"))
        assertEquals(image, products.getById(created.id)?.pendingImage)
        repository.update(created, imageBytes = byteArrayOf(3), contentType = null)
        val second = assertNotNull(products.getById(created.id)?.pendingImage)
        assertContentEquals(byteArrayOf(3), images.read(second))
        assertEquals(ContentType.Image.JPEG, images.contentType(second))
    }

    @Test
    fun `undoing a delete brings back an image that wasn't uploaded`() = runBlocking<Unit> {
        val created =
            repository.create("Rice", helperText = null, imageBytes = byteArrayOf(1), contentType = "image/png")
        val image = products.getById(created.id)?.pendingImage

        repository.delete(created.id)
        products.deleteById(created.id) // The delete synced
        repository.restore(created.id)

        assertNotNull(image)
        assertEquals(image, products.getById(created.id)?.pendingImage)
    }

    @Test
    fun `only old images that nothing uses are deleted`() {
        val used = images.save(byteArrayOf(1), "image/png")
        val unused = images.save(byteArrayOf(2), "image/png")

        images.deleteUnused(used = setOf(used))
        assertNotNull(images.read(unused), "its product may not be saved yet")

        val inTwoDays = System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000L
        images.deleteUnused(used = setOf(used), nowMillis = inTwoDays)
        assertNotNull(images.read(used))
        assertNull(images.read(unused))
    }

    @Test
    fun `after the server ended the session, the same user finds their unsent edits`() = runBlocking<Unit> {
        auth.login("ada@example.com", "password")
        val created =
            repository.create("Rice", helperText = null, imageBytes = byteArrayOf(1), contentType = "image/png")

        sessionManager.expireSession()
        assertTrue(auth.isSessionExpired.first())
        assertNull(auth.session.first())

        auth.login("ada@example.com", "password")

        val kept = assertNotNull(products.getById(created.id))
        assertEquals(PendingSyncState.PENDING_CREATE, kept.pendingSyncState)
        assertNotNull(images.read(assertNotNull(kept.pendingImage)))
        assertFalse(auth.isSessionExpired.first())
    }

    @Test
    fun `another user finds nothing of the last one`() = runBlocking<Unit> {
        auth.login("ada@example.com", "password")
        val created =
            repository.create("Rice", helperText = null, imageBytes = byteArrayOf(1), contentType = "image/png")
        val image = assertNotNull(products.getById(created.id)?.pendingImage)
        sessionManager.expireSession()

        auth.login("bob@example.com", "password")

        assertNull(products.getByIdRaw(created.id))
        assertNull(images.read(image))
    }

    @Test
    fun `signing out deletes the local data and isn't an expired session`() = runBlocking<Unit> {
        auth.login("ada@example.com", "password")
        val created = repository.create("Rice", helperText = null)

        auth.logout()

        assertNull(products.getByIdRaw(created.id))
        assertFalse(auth.isSessionExpired.first())
    }
}

/** Signs anyone in; the email is the user's id. */
private object FakeAuth : AuthRemoteDataSource {
    override suspend fun login(email: String, password: String) = SessionDto(
        accessToken = "access",
        refreshToken = "refresh",
        expiresAt = Long.MAX_VALUE,
        user = UserDto(id = email, email = email, emailVerified = true),
    )

    override suspend fun refreshToken(refreshToken: String): SessionDto = error("Not needed")
    override suspend fun signUp(email: String, password: String) = error("Not needed")
    override suspend fun verifyEmail(token: String): SessionDto = error("Not needed")
    override suspend fun resendVerification(email: String) = error("Not needed")
    override suspend fun requestPasswordReset(email: String) = error("Not needed")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not needed")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): SessionDto = error("Not needed")
    override suspend fun logOut(refreshToken: String) = Unit
}

private object NoSync : SyncScheduler {
    override fun requestSync() = Unit
}

/** Saving must not need the server. */
private object NoRemote : SyncRemoteDataSource, ProductRemoteDataSource, OpenFoodFactsRemoteDataSource {
    override suspend fun push(operations: List<SyncOperationDto>): List<SyncResultDto> = error("Offline")
    override suspend fun changes(cursor: String?): SyncChangesDto = error("Offline")
    override suspend fun getProductInfo(barcode: String): OpenFoodFactsProduct? = error("Offline")
    override suspend fun uploadProductImage(
        productId: String,
        imageBytes: ByteArray,
        contentType: ContentType,
    ): String = error("Offline")
}
