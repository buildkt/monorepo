package com.buildkt.playground.data

import com.buildkt.electronics.domain.Favorite
import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.Order
import com.buildkt.electronics.domain.OrderStatus
import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.electronics.domain.ThemeMode
import com.buildkt.electronics.domain.User
import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.OrderRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.SettingsRepository
import com.buildkt.electronics.domain.repository.UserRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeElectronicsProductRepository : ProductRepository {

    private val products = mutableListOf(
        Product(
            id = "1",
            name = "Samsung 55\" 4K Smart TV",
            description = "Experience stunning 4K resolution with HDR support. " +
                "Smart features include built-in streaming apps, voice control, and seamless connectivity.",
            price = 699.99,
            imageUrl = "https://picsum.photos/seed/tv1/400",
            category = ProductCategory.TV,
            sellerId = "seller1",
            createdAtMillis = System.currentTimeMillis() - 86400000,
        ),
        Product(
            id = "2",
            name = "MacBook Pro 14\"",
            description = "Apple M3 Pro chip, 18GB RAM, 512GB SSD. " +
                "Perfect for professionals who need power and portability.",
            price = 1999.99,
            imageUrl = "https://picsum.photos/seed/laptop1/400",
            category = ProductCategory.LAPTOP,
            sellerId = "seller2",
            createdAtMillis = System.currentTimeMillis() - 172800000,
        ),
        Product(
            id = "3",
            name = "iPhone 15 Pro Max",
            description = "A17 Pro chip, 256GB storage, Titanium design. " +
                "The most powerful iPhone ever with advanced camera system.",
            price = 1199.99,
            imageUrl = "https://picsum.photos/seed/phone1/400",
            category = ProductCategory.PHONE,
            sellerId = "seller1",
            createdAtMillis = System.currentTimeMillis() - 259200000,
        ),
        Product(
            id = "4",
            name = "iPad Pro 12.9\"",
            description = "M2 chip, Liquid Retina XDR display, 256GB. " +
                "Perfect for creative professionals and productivity.",
            price = 1099.99,
            imageUrl = "https://picsum.photos/seed/tablet1/400",
            category = ProductCategory.TABLET,
            sellerId = "seller3",
            createdAtMillis = System.currentTimeMillis() - 345600000,
        ),
        Product(
            id = "5",
            name = "Sony WH-1000XM5",
            description = "Industry-leading noise cancellation, 30-hour battery life, premium sound quality.",
            price = 349.99,
            imageUrl = "https://picsum.photos/seed/audio1/400",
            category = ProductCategory.AUDIO,
            sellerId = "seller2",
            createdAtMillis = System.currentTimeMillis() - 432000000,
        ),
        Product(
            id = "6",
            name = "PlayStation 5",
            description = "Next-gen gaming console with 4K gaming, ray tracing, and ultra-fast SSD storage.",
            price = 499.99,
            imageUrl = "https://picsum.photos/seed/gaming1/400",
            category = ProductCategory.GAMING,
            sellerId = "seller1",
            createdAtMillis = System.currentTimeMillis() - 518400000,
        ),
        Product(
            id = "7",
            name = "Dell 27\" 4K Monitor",
            description = "UltraSharp 4K UHD display with USB-C connectivity and excellent color accuracy.",
            price = 449.99,
            imageUrl = "https://picsum.photos/seed/monitor1/400",
            category = ProductCategory.ACCESSORIES,
            sellerId = "seller3",
            createdAtMillis = System.currentTimeMillis() - 604800000,
        ),
        Product(
            id = "8",
            name = "LG OLED 65\" TV",
            description = "Perfect blacks, infinite contrast, and stunning picture quality with OLED technology.",
            price = 1799.99,
            imageUrl = "https://picsum.photos/seed/tv2/400",
            category = ProductCategory.TV,
            sellerId = "seller2",
            createdAtMillis = System.currentTimeMillis() - 691200000,
        ),
    )

    override suspend fun getAll(): List<Product> = products.toList()

    override suspend fun getById(id: String): Product? = products.find { it.id == id }

    override suspend fun getByCategory(category: ProductCategory): List<Product> =
        products.filter { it.category == category }

    override suspend fun search(query: String): List<Product> =
        products.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }

    override suspend fun getBySellerId(sellerId: String): List<Product> =
        products.filter { it.sellerId == sellerId }

    override suspend fun create(product: Product): Product {
        val newProduct = product.copy(id = UUID.randomUUID().toString())
        products.add(0, newProduct)
        return newProduct
    }

    override suspend fun update(product: Product) {
        val index = products.indexOfFirst { it.id == product.id }
        if (index >= 0) {
            products[index] = product
        }
    }

    override suspend fun delete(id: String) {
        products.removeAll { it.id == id }
    }
}

class FakeElectronicsOrderRepository : OrderRepository {

    private val orders = mutableListOf<Order>()

    override suspend fun getByBuyerId(buyerId: String): List<Order> =
        orders.filter { it.buyerId == buyerId }

    override suspend fun getBySellerId(sellerId: String): List<Order> =
        orders.filter { it.sellerId == sellerId }

    override suspend fun getById(id: String): Order? =
        orders.find { it.id == id }

    override suspend fun create(order: Order): Order {
        val newOrder = order.copy(id = UUID.randomUUID().toString())
        orders.add(0, newOrder)
        return newOrder
    }

    override suspend fun updateStatus(orderId: String, status: OrderStatus) {
        val index = orders.indexOfFirst { it.id == orderId }
        if (index >= 0) {
            orders[index] = orders[index].copy(status = status)
        }
    }
}

class FakeElectronicsUserRepository : UserRepository {

    private val users = mutableListOf<User>()
    private val passwords = mutableMapOf<String, String>()
    private val currentUserFlow = MutableStateFlow<User?>(null)

    override fun observeCurrentUser(): Flow<User?> = currentUserFlow

    override suspend fun getCurrentUser(): User? = currentUserFlow.value

    override suspend fun isLoggedIn(): Boolean = currentUserFlow.value != null

    override suspend fun login(email: String, password: String): Result<User> {
        val user = users.find { it.email == email }
        return when {
            user == null -> Result.failure(Exception("User not found"))
            passwords[user.id] != password -> Result.failure(Exception("Invalid password"))
            else -> {
                currentUserFlow.value = user
                Result.success(user)
            }
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> {
        if (users.any { it.email == email }) {
            return Result.failure(Exception("Email already registered"))
        }

        val newUser = User(
            id = UUID.randomUUID().toString(),
            name = name,
            email = email,
            avatarUrl = null,
        )
        users.add(newUser)
        passwords[newUser.id] = password
        currentUserFlow.value = newUser
        return Result.success(newUser)
    }

    override suspend fun logout() {
        currentUserFlow.value = null
    }

    override suspend fun updateProfile(user: User) {
        val index = users.indexOfFirst { it.id == user.id }
        if (index >= 0) {
            users[index] = user
            if (currentUserFlow.value?.id == user.id) {
                currentUserFlow.value = user
            }
        }
    }
}

class FakeElectronicsFavoriteRepository : FavoriteRepository {

    private val favorites = mutableListOf<Favorite>()
    private val productRepository: ProductRepository

    constructor(productRepository: ProductRepository) {
        this.productRepository = productRepository
    }

    override suspend fun getFavorites(userId: String): List<Favorite> =
        favorites.filter { it.userId == userId }

    override suspend fun getFavoriteProducts(userId: String): List<Product> {
        val favoriteProductIds = favorites.filter { it.userId == userId }.map { it.productId }
        return productRepository.getAll().filter { it.id in favoriteProductIds }
    }

    override suspend fun isFavorite(userId: String, productId: String): Boolean =
        favorites.any { it.userId == userId && it.productId == productId }

    override suspend fun addFavorite(userId: String, productId: String) {
        if (!isFavorite(userId, productId)) {
            favorites.add(
                Favorite(
                    productId = productId,
                    userId = userId,
                    addedAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    override suspend fun removeFavorite(userId: String, productId: String) {
        favorites.removeAll { it.userId == userId && it.productId == productId }
    }

    override suspend fun toggleFavorite(userId: String, productId: String) {
        if (isFavorite(userId, productId)) {
            removeFavorite(userId, productId)
        } else {
            addFavorite(userId, productId)
        }
    }
}

class FakeElectronicsSettingsRepository : SettingsRepository {

    private val themeModeFlow = MutableStateFlow(ThemeMode.Auto)
    private val languageFlow = MutableStateFlow(Language.DeviceDefault)

    override fun observeThemeMode(): Flow<ThemeMode> = themeModeFlow

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeModeFlow.value = mode
    }

    override fun observeLanguage(): Flow<Language> = languageFlow

    override suspend fun setLanguage(language: Language) {
        languageFlow.value = language
    }
}
