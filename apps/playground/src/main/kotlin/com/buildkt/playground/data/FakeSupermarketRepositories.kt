package com.buildkt.playground.data

import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.CardType
import com.buildkt.supermarket.domain.CartItem
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.Order
import com.buildkt.supermarket.domain.OrderItem
import com.buildkt.supermarket.domain.OrderStatus
import com.buildkt.supermarket.domain.PaymentMethod
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.ProductCategory
import com.buildkt.supermarket.domain.Promotion
import com.buildkt.supermarket.domain.PromotionType
import com.buildkt.supermarket.domain.User
import com.buildkt.supermarket.domain.repository.AddressRepository
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.OrderRepository
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository
import com.buildkt.supermarket.domain.repository.ProductRepository
import com.buildkt.supermarket.domain.repository.PromotionRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeSupermarketProductRepository : ProductRepository {

    private val products = listOf(
        Product(
            id = "1",
            title = "Organic Bananas",
            description = "Fresh organic bananas from Ecuador. Perfect for smoothies or snacking.",
            imageUrl = "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=400",
            price = 2.99,
            originalPrice = 3.49,
            category = ProductCategory.FRUITS,
            isAvailable = true,
            nutritionInfo = "Calories: 105, Carbs: 27g, Fiber: 3g",
            unit = "bunch",
        ),
        Product(
            id = "2",
            title = "Whole Milk",
            description = "Fresh whole milk from local farms. Rich and creamy taste.",
            imageUrl = "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=400",
            price = 4.49,
            originalPrice = null,
            category = ProductCategory.DAIRY,
            isAvailable = true,
            nutritionInfo = "Calories: 150, Fat: 8g, Protein: 8g",
            unit = "gallon",
        ),
        Product(
            id = "3",
            title = "Sourdough Bread",
            description = "Artisan sourdough bread baked fresh daily.",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            price = 5.99,
            originalPrice = 6.99,
            category = ProductCategory.BAKERY,
            isAvailable = true,
            nutritionInfo = "Calories: 120 per slice, Carbs: 24g",
            unit = "loaf",
        ),
        Product(
            id = "4",
            title = "Fresh Salmon Fillet",
            description = "Wild-caught Atlantic salmon. Rich in Omega-3.",
            imageUrl = "https://images.unsplash.com/photo-1599084993091-1cb5c0721cc6?w=400",
            price = 12.99,
            originalPrice = 15.99,
            category = ProductCategory.SEAFOOD,
            isAvailable = true,
            nutritionInfo = "Calories: 208, Protein: 20g, Omega-3: 2g",
            unit = "lb",
        ),
        Product(
            id = "5",
            title = "Organic Avocados",
            description = "Ripe and ready to eat organic avocados.",
            imageUrl = "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=400",
            price = 1.99,
            originalPrice = null,
            category = ProductCategory.FRUITS,
            isAvailable = true,
            nutritionInfo = "Calories: 234, Fat: 21g, Fiber: 10g",
            unit = "each",
        ),
        Product(
            id = "6",
            title = "Greek Yogurt",
            description = "Creamy Greek yogurt with live cultures.",
            imageUrl = "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=400",
            price = 5.49,
            originalPrice = null,
            category = ProductCategory.DAIRY,
            isAvailable = true,
            nutritionInfo = "Calories: 100, Protein: 17g",
            unit = "32oz",
        ),
        Product(
            id = "7",
            title = "Chicken Breast",
            description = "Boneless, skinless chicken breast. Hormone-free.",
            imageUrl = "https://images.unsplash.com/photo-1604503468506-a8da13d82791?w=400",
            price = 8.99,
            originalPrice = 10.99,
            category = ProductCategory.MEAT,
            isAvailable = true,
            nutritionInfo = "Calories: 165, Protein: 31g",
            unit = "lb",
        ),
        Product(
            id = "8",
            title = "Fresh Spinach",
            description = "Organic baby spinach leaves. Pre-washed and ready to use.",
            imageUrl = "https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=400",
            price = 3.99,
            originalPrice = null,
            category = ProductCategory.VEGETABLES,
            isAvailable = true,
            nutritionInfo = "Calories: 7, Iron: 15% DV",
            unit = "5oz bag",
        ),
        Product(
            id = "9",
            title = "Orange Juice",
            description = "100% fresh squeezed orange juice. No pulp.",
            imageUrl = "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=400",
            price = 6.99,
            originalPrice = 7.99,
            category = ProductCategory.BEVERAGES,
            isAvailable = true,
            nutritionInfo = "Calories: 110, Vitamin C: 120% DV",
            unit = "52oz",
        ),
        Product(
            id = "10",
            title = "Mixed Nuts",
            description = "Premium roasted mixed nuts. Lightly salted.",
            imageUrl = "https://images.unsplash.com/photo-1599599810769-bcde5a160d32?w=400",
            price = 9.99,
            originalPrice = null,
            category = ProductCategory.SNACKS,
            isAvailable = true,
            nutritionInfo = "Calories: 170, Protein: 5g, Fat: 15g",
            unit = "16oz",
        ),
    )

    override suspend fun getAll(): List<Product> = products

    override suspend fun getById(id: String): Product? = products.find { it.id == id }

    override suspend fun getByCategory(category: ProductCategory): List<Product> =
        products.filter { it.category == category }

    override suspend fun search(query: String): List<Product> =
        products.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }

    override suspend fun getOnSale(): List<Product> =
        products.filter { it.originalPrice != null }

    override suspend fun getFeatured(): List<Product> =
        products.take(4)
}

class FakeSupermarketCartRepository : CartRepository {

    private val cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    private val productRepository = FakeSupermarketProductRepository()

    override fun getCartItems(): Flow<List<CartItem>> = cartItems

    override fun getCartItemCount(): Flow<Int> = cartItems.map { items ->
        items.sumOf { it.quantity }
    }

    override fun getCartTotal(): Flow<Double> = cartItems.map { items ->
        items.sumOf { it.subtotal }
    }

    override suspend fun addItem(product: Product, quantity: Int) {
        val currentItems = cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.id == product.id }

        if (existingIndex >= 0) {
            val existing = currentItems[existingIndex]
            currentItems[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            currentItems.add(
                CartItem(
                    id = UUID.randomUUID().toString(),
                    product = product,
                    quantity = quantity,
                )
            )
        }
        cartItems.value = currentItems
    }

    override suspend fun updateItemQuantity(itemId: String, quantity: Int) {
        val currentItems = cartItems.value.toMutableList()
        val index = currentItems.indexOfFirst { it.id == itemId }
        if (index >= 0) {
            if (quantity <= 0) {
                currentItems.removeAt(index)
            } else {
                currentItems[index] = currentItems[index].copy(quantity = quantity)
            }
            cartItems.value = currentItems
        }
    }

    override suspend fun removeItem(itemId: String) {
        cartItems.value = cartItems.value.filter { it.id != itemId }
    }

    override suspend fun clearCart() {
        cartItems.value = emptyList()
    }
}

class FakeSupermarketPromotionRepository : PromotionRepository {

    private val promotions = listOf(
        Promotion(
            id = "promo1",
            title = "Weekend Fresh Produce Sale",
            description = "Get up to 20% off on all fresh fruits and vegetables!",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=600",
            discountPercentage = 20,
            validFrom = System.currentTimeMillis() - 86400000,
            validUntil = System.currentTimeMillis() + 86400000 * 3,
            productIds = listOf("1", "5", "8"),
            promotionType = PromotionType.WEEKEND_DEAL,
        ),
        Promotion(
            id = "promo2",
            title = "Daily Deal: Dairy Discounts",
            description = "Save 15% on all dairy products today only!",
            imageUrl = "https://images.unsplash.com/photo-1628088062854-d1870b4553da?w=600",
            discountPercentage = 15,
            validFrom = System.currentTimeMillis() - 3600000,
            validUntil = System.currentTimeMillis() + 86400000,
            productIds = listOf("2", "6"),
            promotionType = PromotionType.DAILY_OFFER,
        ),
        Promotion(
            id = "promo3",
            title = "Seafood Saturday Special",
            description = "Fresh catch of the day at amazing prices!",
            imageUrl = "https://images.unsplash.com/photo-1510130387422-82bed34b37e9?w=600",
            discountPercentage = 25,
            validFrom = System.currentTimeMillis(),
            validUntil = System.currentTimeMillis() + 86400000 * 2,
            productIds = listOf("4"),
            promotionType = PromotionType.WEEKEND_DEAL,
        ),
    )

    override suspend fun getActivePromotions(): List<Promotion> = promotions

    override suspend fun getWeekendDeals(): List<Promotion> =
        promotions.filter { it.promotionType == PromotionType.WEEKEND_DEAL }

    override suspend fun getDailyOffers(): List<Promotion> =
        promotions.filter { it.promotionType == PromotionType.DAILY_OFFER }

    override suspend fun getById(id: String): Promotion? =
        promotions.find { it.id == id }
}

class FakeSupermarketOrderRepository : OrderRepository {

    private val orders = mutableListOf<Order>()

    override suspend fun getOrders(): List<Order> = orders.sortedByDescending { it.createdAt }

    override suspend fun getById(id: String): Order? = orders.find { it.id == id }

    override suspend fun getByStatus(status: OrderStatus): List<Order> =
        orders.filter { it.status == status }

    override suspend fun createOrder(order: Order): Order {
        val newOrder = order.copy(
            id = UUID.randomUUID().toString(),
            status = OrderStatus.CONFIRMED,
            createdAt = System.currentTimeMillis(),
        )
        orders.add(newOrder)
        return newOrder
    }

    override suspend fun cancelOrder(id: String) {
        val index = orders.indexOfFirst { it.id == id }
        if (index >= 0) {
            orders[index] = orders[index].copy(status = OrderStatus.CANCELLED)
        }
    }
}

class FakeSupermarketAddressRepository : AddressRepository {

    private val addresses = mutableListOf(
        Address(
            id = "addr1",
            fullName = "John Doe",
            phone = "+1 (555) 123-4567",
            streetAddress = "123 Main Street, Apt 4B",
            city = "San Francisco",
            state = "CA",
            postalCode = "94102",
            country = "United States",
            isDefault = true,
        ),
        Address(
            id = "addr2",
            fullName = "John Doe",
            phone = "+1 (555) 123-4567",
            streetAddress = "456 Office Park Drive",
            city = "San Francisco",
            state = "CA",
            postalCode = "94105",
            country = "United States",
            isDefault = false,
        ),
    )

    override suspend fun getAddresses(): List<Address> = addresses.toList()

    override suspend fun getById(id: String): Address? = addresses.find { it.id == id }

    override suspend fun getDefault(): Address? = addresses.find { it.isDefault }

    override suspend fun create(address: Address): Address {
        val newAddress = address.copy(id = UUID.randomUUID().toString())
        if (newAddress.isDefault) {
            addresses.forEachIndexed { index, addr ->
                addresses[index] = addr.copy(isDefault = false)
            }
        }
        addresses.add(newAddress)
        return newAddress
    }

    override suspend fun update(address: Address) {
        val index = addresses.indexOfFirst { it.id == address.id }
        if (index >= 0) {
            if (address.isDefault) {
                addresses.forEachIndexed { i, addr ->
                    addresses[i] = addr.copy(isDefault = false)
                }
            }
            addresses[index] = address
        }
    }

    override suspend fun delete(id: String) {
        addresses.removeAll { it.id == id }
    }

    override suspend fun setDefault(id: String) {
        addresses.forEachIndexed { index, addr ->
            addresses[index] = addr.copy(isDefault = addr.id == id)
        }
    }
}

class FakeSupermarketPaymentMethodRepository : PaymentMethodRepository {

    private val paymentMethods = mutableListOf(
        PaymentMethod(
            id = "card1",
            cardType = CardType.VISA,
            lastFourDigits = "4242",
            cardholderName = "John Doe",
            expiryMonth = 12,
            expiryYear = 2027,
            isDefault = true,
        ),
        PaymentMethod(
            id = "card2",
            cardType = CardType.MASTERCARD,
            lastFourDigits = "8888",
            cardholderName = "John Doe",
            expiryMonth = 6,
            expiryYear = 2026,
            isDefault = false,
        ),
    )

    override suspend fun getPaymentMethods(): List<PaymentMethod> = paymentMethods.toList()

    override suspend fun getById(id: String): PaymentMethod? =
        paymentMethods.find { it.id == id }

    override suspend fun getDefault(): PaymentMethod? =
        paymentMethods.find { it.isDefault }

    override suspend fun create(paymentMethod: PaymentMethod): PaymentMethod {
        val newMethod = paymentMethod.copy(id = UUID.randomUUID().toString())
        if (newMethod.isDefault) {
            paymentMethods.forEachIndexed { index, method ->
                paymentMethods[index] = method.copy(isDefault = false)
            }
        }
        paymentMethods.add(newMethod)
        return newMethod
    }

    override suspend fun delete(id: String) {
        paymentMethods.removeAll { it.id == id }
    }

    override suspend fun setDefault(id: String) {
        paymentMethods.forEachIndexed { index, method ->
            paymentMethods[index] = method.copy(isDefault = method.id == id)
        }
    }
}

class FakeSupermarketUserRepository : UserRepository {

    private val currentUser = MutableStateFlow<User?>(null)

    override fun getCurrentUser(): Flow<User?> = currentUser

    override suspend fun login(email: String, password: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            email = email,
            displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            avatarUrl = null,
            defaultAddressId = "addr1",
            defaultPaymentMethodId = "card1",
        )
        currentUser.value = user
        return user
    }

    override suspend fun register(email: String, password: String, displayName: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            email = email,
            displayName = displayName,
            avatarUrl = null,
            defaultAddressId = null,
            defaultPaymentMethodId = null,
        )
        currentUser.value = user
        return user
    }

    override suspend fun logout() {
        currentUser.value = null
    }

    override suspend fun updateProfile(user: User) {
        currentUser.value = user
    }
}
