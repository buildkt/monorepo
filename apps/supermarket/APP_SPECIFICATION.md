# App Specification: Supermarket

> Supermarket shopping app with product browsing, cart management, and checkout flow.

---

## App Overview

**Name:** `Supermarket`
**Package:** `com.buildkt.supermarket`
**Description:** A supermarket shopping app that allows users to browse products, view daily offers and weekend promotions, add items to cart, complete purchases with shipping and payment options, and manage their profile including order history.

---

## Navigation Structure

### Bottom Navigation Tabs

| Tab | Icon | Description |
|-----|------|-------------|
| Home | `Icons.Outlined.Home` | Dynamic content with promos, weekend deals, and daily offers |
| Products | `Icons.Outlined.ShoppingCart` | Browse all products with search functionality |
| Profile | `Icons.Outlined.Person` | User account, settings, and order history |

> Common icons: Home, Search, Add, AddBox, Person, AccountCircle, Settings, Favorite, ShoppingCart, Notifications, Menu

---

## Screens

### Screen: `Home`

- **Route:** `supermarket/home`
- **Type:** `Dashboard`
- **Description:** Landing screen with dynamic promotional content, weekend deals, and daily offers
- **Tab:** `Home`

**UI Elements:**
- Welcome banner with personalized greeting (if logged in)
- Horizontal carousel of weekend promotions
- Section header "Today's Offers" with horizontal scrollable product cards
- Section header "Featured Products" with grid of product cards
- Pull-to-refresh functionality
- Each product card shows: image, title, original price (strikethrough if discounted), current price, discount badge

**User Actions:**
- `Tap product card` → `Navigate to Products tab and show product detail bottom sheet`
- `Tap "See All" on section` → `Navigate to Products tab with filter applied`
- `Pull to refresh` → `Reload dynamic content`

---

### Screen: `Products`

- **Route:** `supermarket/products`
- **Type:** `List`
- **Description:** Browse and search all available products with cart access
- **Tab:** `Products`

**UI Elements:**
- Top app bar with title "Products" and shopping cart icon with badge showing item count
- Search bar with placeholder "Search products..."
- Category filter chips (horizontal scrollable)
- Product grid (2 columns) with cards showing: product image, title, price
- Floating action button or cart summary bar at bottom (optional)

**User Actions:**
- `Type in search bar` → `Filter products in real-time`
- `Tap category chip` → `Filter products by category`
- `Tap product card` → `Open ProductDetail bottom sheet`
- `Tap cart icon` → `Navigate to Cart screen`

---

### Screen: `ProductDetail` (Bottom Sheet)

- **Route:** `supermarket/products/detail/{productId}`
- **Type:** `Detail`
- **Description:** Bottom sheet overlay showing full product information with add-to-cart functionality
- **Tab:** `None (overlay on Products screen)`

**UI Elements:**
- Large product image at top
- Product title (prominent)
- Price display (with original price strikethrough if on sale)
- Product description text
- Nutritional information or specifications (collapsible)
- Quantity selector (minus button, quantity number, plus button)
- "Add to Cart" primary button
- Close/drag handle at top of sheet

**User Actions:**
- `Tap minus button` → `Decrease quantity (minimum 1)`
- `Tap plus button` → `Increase quantity`
- `Tap "Add to Cart"` → `Add product with selected quantity to cart, show confirmation snackbar, close sheet`
- `Swipe down or tap outside` → `Close bottom sheet`

---

### Screen: `Cart`

- **Route:** `supermarket/cart`
- **Type:** `List`
- **Description:** Review current cart contents before proceeding to checkout
- **Tab:** `None (accessed from Products top bar)`

**UI Elements:**
- Top app bar with back arrow and title "My Cart"
- List of cart items, each showing: product image (thumbnail), title, unit price, quantity selector, subtotal, remove button
- Empty state illustration and message when cart is empty
- Order summary section: subtotal, estimated tax, total
- "Proceed to Checkout" primary button (disabled if cart empty)
- "Continue Shopping" text button

**User Actions:**
- `Tap minus/plus on item` → `Update item quantity`
- `Tap remove button` → `Remove item from cart with undo snackbar`
- `Tap "Proceed to Checkout"` → `Navigate to Shipping screen (requires login)`
- `Tap "Continue Shopping"` → `Navigate back to Products`
- `Tap back arrow` → `Navigate back to Products`

---

### Screen: `Shipping`

- **Route:** `supermarket/checkout/shipping`
- **Type:** `Form`
- **Description:** Select or enter shipping address and delivery method
- **Tab:** `None (checkout flow)`

**UI Elements:**
- Top app bar with back arrow and title "Shipping"
- Checkout progress indicator (Step 1 of 3: Shipping)
- Saved addresses list (radio selection) if user has saved addresses
- "Add New Address" button
- Address form fields (when adding new): Full name, Phone number, Street address, City, State/Province, Postal code, Country
- Delivery method selection: Standard delivery, Express delivery, Store pickup
- Estimated delivery date display
- "Continue to Payment" primary button

**User Actions:**
- `Select saved address` → `Highlight selected address`
- `Tap "Add New Address"` → `Expand address form`
- `Select delivery method` → `Update estimated delivery and cost`
- `Tap "Continue to Payment"` → `Validate and navigate to Payment screen`
- `Tap back` → `Navigate back to Cart`

**Validation:**
- `Full Name`: Required, minimum 2 characters
- `Phone`: Required, valid phone format
- `Street Address`: Required, minimum 5 characters
- `City`: Required
- `Postal Code`: Required, valid format for selected country
- `Delivery Method`: Required selection

---

### Screen: `Payment`

- **Route:** `supermarket/checkout/payment`
- **Type:** `Form`
- **Description:** Select payment method and enter card details
- **Tab:** `None (checkout flow)`

**UI Elements:**
- Top app bar with back arrow and title "Payment"
- Checkout progress indicator (Step 2 of 3: Payment)
- Saved payment methods list (radio selection) if user has saved cards
- "Add New Card" button
- Card form fields (when adding new): Card number, Cardholder name, Expiry date (MM/YY), CVV
- Card type auto-detection icon (Visa, Mastercard, etc.)
- "Save card for future purchases" checkbox
- Order summary sidebar/section (collapsible on mobile)
- "Review Order" primary button

**User Actions:**
- `Select saved card` → `Highlight selected payment method`
- `Tap "Add New Card"` → `Expand card form`
- `Enter card number` → `Auto-detect and show card type icon`
- `Tap "Review Order"` → `Validate and navigate to Summary screen`
- `Tap back` → `Navigate back to Shipping`

**Validation:**
- `Card Number`: Required, valid card number (Luhn algorithm)
- `Cardholder Name`: Required
- `Expiry Date`: Required, MM/YY format, not expired
- `CVV`: Required, 3-4 digits

---

### Screen: `OrderSummary`

- **Route:** `supermarket/checkout/summary`
- **Type:** `Detail`
- **Description:** Final review of order before confirming purchase
- **Tab:** `None (checkout flow)`

**UI Elements:**
- Top app bar with back arrow and title "Order Summary"
- Checkout progress indicator (Step 3 of 3: Review)
- Shipping address summary with "Edit" link
- Delivery method summary with "Edit" link
- Payment method summary (masked card number) with "Edit" link
- Order items list with quantities and prices
- Price breakdown: Subtotal, Shipping, Tax, Discount (if any), Total
- Promo code input field with "Apply" button
- Terms and conditions checkbox
- "Place Order" primary button

**User Actions:**
- `Tap "Edit" on any section` → `Navigate back to respective screen`
- `Enter promo code and tap Apply` → `Validate and apply discount`
- `Toggle terms checkbox` → `Enable/disable Place Order button`
- `Tap "Place Order"` → `Process payment and navigate to Confirmation screen`
- `Tap back` → `Navigate back to Payment`

---

### Screen: `OrderConfirmation`

- **Route:** `supermarket/checkout/confirmation/{orderId}`
- **Type:** `Detail`
- **Description:** Purchase success screen with order confirmation details
- **Tab:** `None (checkout flow - terminal screen)`

**UI Elements:**
- Success illustration/animation (checkmark or celebration)
- "Thank You!" heading
- "Your order has been placed" subheading
- Order number display (prominent)
- Estimated delivery date
- Order summary (collapsible)
- "Track Order" secondary button
- "Continue Shopping" primary button
- "View Order Details" text link

**User Actions:**
- `Tap "Track Order"` → `Navigate to OrderDetail screen`
- `Tap "Continue Shopping"` → `Navigate to Home screen, clear checkout state`
- `Tap "View Order Details"` → `Navigate to OrderDetail screen`

---

### Screen: `Profile`

- **Route:** `supermarket/profile`
- **Type:** `Settings`
- **Description:** User account management, settings, and order history access
- **Tab:** `Profile`

**UI Elements:**
- User avatar and name (or "Guest" if not logged in)
- "Login" / "Logout" button depending on auth state
- Settings section header
- Theme selector row (Light, Dark, Auto)
- Language selector row
- "My Orders" navigation row with chevron
- "My Addresses" navigation row with chevron
- "Payment Methods" navigation row with chevron
- "Notifications" toggle row
- App version at bottom
- "Delete Account" destructive button (if logged in)

**User Actions:**
- `Tap Login` → `Navigate to Login screen`
- `Tap Logout` → `Show confirmation dialog, logout on confirm`
- `Tap Theme row` → `Show theme picker dialog`
- `Tap Language row` → `Show language picker dialog`
- `Tap "My Orders"` → `Navigate to Orders screen`
- `Tap "My Addresses"` → `Navigate to saved addresses screen`
- `Tap "Payment Methods"` → `Navigate to saved cards screen`

---

### Screen: `Login`

- **Route:** `supermarket/login`
- **Type:** `Form`
- **Description:** User authentication screen
- **Tab:** `None (accessed from Profile or checkout)`

**UI Elements:**
- App logo at top
- "Welcome Back" heading
- Email input field
- Password input field with visibility toggle
- "Forgot Password?" text link
- "Login" primary button
- Divider with "OR" text
- Social login buttons (Google, Apple)
- "Don't have an account? Sign Up" text link
- "Continue as Guest" text button

**User Actions:**
- `Enter credentials and tap Login` → `Authenticate and navigate back`
- `Tap "Forgot Password?"` → `Navigate to password reset flow`
- `Tap social login button` → `Initiate OAuth flow`
- `Tap "Sign Up"` → `Navigate to Registration screen`
- `Tap "Continue as Guest"` → `Navigate back without auth`

**Validation:**
- `Email`: Required, valid email format
- `Password`: Required, minimum 8 characters

---

### Screen: `Orders`

- **Route:** `supermarket/orders`
- **Type:** `List`
- **Description:** List of user's past orders
- **Tab:** `None (accessed from Profile)`

**UI Elements:**
- Top app bar with back arrow and title "My Orders"
- Tabs or filter chips: All, Active, Completed, Cancelled
- List of order cards showing: order number, date, status badge, item count, total amount, primary item thumbnail
- Empty state for each filter
- Pull-to-refresh

**User Actions:**
- `Tap order card` → `Navigate to OrderDetail screen`
- `Tap filter tab/chip` → `Filter orders by status`
- `Pull to refresh` → `Reload orders`

---

### Screen: `OrderDetail`

- **Route:** `supermarket/orders/{orderId}`
- **Type:** `Detail`
- **Description:** Detailed view of a specific order with tracking
- **Tab:** `None (accessed from Orders or Confirmation)`

**UI Elements:**
- Top app bar with back arrow and title "Order #{orderId}"
- Order status with timeline/stepper (Placed → Processing → Shipped → Delivered)
- Estimated/actual delivery date
- Shipping address display
- List of ordered items with quantities and prices
- Price breakdown
- "Reorder" button (if completed)
- "Cancel Order" button (if eligible)
- "Contact Support" text link

**User Actions:**
- `Tap "Reorder"` → `Add all items to cart and navigate to Cart`
- `Tap "Cancel Order"` → `Show confirmation, cancel on confirm`
- `Tap "Contact Support"` → `Open support chat or email`

---

## Domain Models

```kotlin
data class Product(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val price: Double,
    val originalPrice: Double?, // null if not on sale
    val category: ProductCategory,
    val isAvailable: Boolean,
    val nutritionInfo: String?,
    val unit: String, // e.g., "kg", "unit", "liter"
)

data class CartItem(
    val id: String,
    val product: Product,
    val quantity: Int,
)

data class Promotion(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val discountPercentage: Int?,
    val validFrom: Long, // timestamp
    val validUntil: Long, // timestamp
    val productIds: List<String>?, // associated products
    val promotionType: PromotionType,
)

data class Order(
    val id: String,
    val userId: String,
    val items: List<OrderItem>,
    val status: OrderStatus,
    val shippingAddress: Address,
    val deliveryMethod: DeliveryMethod,
    val paymentMethod: PaymentMethod,
    val subtotal: Double,
    val shippingCost: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val createdAt: Long,
    val estimatedDelivery: Long?,
    val deliveredAt: Long?,
)

data class OrderItem(
    val productId: String,
    val productTitle: String,
    val productImageUrl: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
)

data class Address(
    val id: String,
    val fullName: String,
    val phone: String,
    val streetAddress: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val isDefault: Boolean,
)

data class PaymentMethod(
    val id: String,
    val cardType: CardType,
    val lastFourDigits: String,
    val cardholderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val isDefault: Boolean,
)

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val defaultAddressId: String?,
    val defaultPaymentMethodId: String?,
)

enum class ProductCategory(val displayName: String) {
    FRUITS("Fruits"),
    VEGETABLES("Vegetables"),
    DAIRY("Dairy"),
    MEAT("Meat & Poultry"),
    SEAFOOD("Seafood"),
    BAKERY("Bakery"),
    BEVERAGES("Beverages"),
    SNACKS("Snacks"),
    FROZEN("Frozen Foods"),
    PANTRY("Pantry"),
    HOUSEHOLD("Household"),
    PERSONAL_CARE("Personal Care"),
}

enum class PromotionType(val displayName: String) {
    WEEKEND_DEAL("Weekend Deal"),
    DAILY_OFFER("Daily Offer"),
    FLASH_SALE("Flash Sale"),
    CLEARANCE("Clearance"),
    SEASONAL("Seasonal"),
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
}

enum class DeliveryMethod(val displayName: String, val baseCost: Double) {
    STANDARD("Standard Delivery", 4.99),
    EXPRESS("Express Delivery", 9.99),
    STORE_PICKUP("Store Pickup", 0.0),
}

enum class CardType(val displayName: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    AMEX("American Express"),
    DISCOVER("Discover"),
}
```

### Model Definitions

| Model | Description | Key Fields |
|-------|-------------|------------|
| `Product` | A product available for purchase | `id, title, price, imageUrl, category` |
| `CartItem` | A product with quantity in the shopping cart | `id, product, quantity` |
| `Promotion` | A promotional offer or deal | `id, title, discountPercentage, promotionType, validUntil` |
| `Order` | A completed or in-progress purchase | `id, items, status, total, shippingAddress` |
| `OrderItem` | A line item within an order | `productId, quantity, unitPrice, subtotal` |
| `Address` | A shipping/delivery address | `id, fullName, streetAddress, city, postalCode` |
| `PaymentMethod` | A saved payment card | `id, cardType, lastFourDigits, expiryMonth` |
| `User` | The authenticated user | `id, email, displayName` |

---

## Repository Interfaces

```kotlin
interface ProductRepository {
    suspend fun getAll(): List<Product>
    suspend fun getById(id: String): Product?
    suspend fun getByCategory(category: ProductCategory): List<Product>
    suspend fun search(query: String): List<Product>
    suspend fun getOnSale(): List<Product>
    suspend fun getFeatured(): List<Product>
}

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    fun getCartItemCount(): Flow<Int>
    fun getCartTotal(): Flow<Double>
    suspend fun addItem(product: Product, quantity: Int)
    suspend fun updateItemQuantity(itemId: String, quantity: Int)
    suspend fun removeItem(itemId: String)
    suspend fun clearCart()
}

interface PromotionRepository {
    suspend fun getActivePromotions(): List<Promotion>
    suspend fun getWeekendDeals(): List<Promotion>
    suspend fun getDailyOffers(): List<Promotion>
    suspend fun getById(id: String): Promotion?
}

interface OrderRepository {
    suspend fun getOrders(): List<Order>
    suspend fun getById(id: String): Order?
    suspend fun getByStatus(status: OrderStatus): List<Order>
    suspend fun createOrder(order: Order): Order
    suspend fun cancelOrder(id: String)
}

interface AddressRepository {
    suspend fun getAddresses(): List<Address>
    suspend fun getById(id: String): Address?
    suspend fun getDefault(): Address?
    suspend fun create(address: Address): Address
    suspend fun update(address: Address)
    suspend fun delete(id: String)
    suspend fun setDefault(id: String)
}

interface PaymentMethodRepository {
    suspend fun getPaymentMethods(): List<PaymentMethod>
    suspend fun getById(id: String): PaymentMethod?
    suspend fun getDefault(): PaymentMethod?
    suspend fun create(paymentMethod: PaymentMethod): PaymentMethod
    suspend fun delete(id: String)
    suspend fun setDefault(id: String)
}

interface UserRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun login(email: String, password: String): User
    suspend fun register(email: String, password: String, displayName: String): User
    suspend fun logout()
    suspend fun updateProfile(user: User)
}
```

### Repository Summary

| Repository | Description | Key Methods |
|------------|-------------|-------------|
| `ProductRepository` | Manages product catalog | `getAll, search, getByCategory, getOnSale` |
| `CartRepository` | Manages shopping cart state | `getCartItems, addItem, updateItemQuantity, clearCart` |
| `PromotionRepository` | Manages promotional content | `getActivePromotions, getWeekendDeals, getDailyOffers` |
| `OrderRepository` | Manages order history and creation | `getOrders, createOrder, cancelOrder` |
| `AddressRepository` | Manages saved shipping addresses | `getAddresses, create, setDefault` |
| `PaymentMethodRepository` | Manages saved payment methods | `getPaymentMethods, create, setDefault` |
| `UserRepository` | Manages user authentication | `getCurrentUser, login, logout, register` |

---

## Navigation Flow

```
BottomNavigation
  │
  ├─── [Home Tab] ──► Home
  │                     │
  │                     └─── (tap product) ──► Products + ProductDetail Sheet
  │
  ├─── [Products Tab] ──► Products
  │                         │
  │                         ├─── (tap product) ──► ProductDetail (Bottom Sheet)
  │                         │                        │
  │                         │                        └─── (add to cart) ──► Products (with snackbar)
  │                         │
  │                         └─── (tap cart icon) ──► Cart
  │                                                    │
  │                                                    └─── (proceed) ──► Shipping
  │                                                                         │
  │                                                                         └─── (continue) ──► Payment
  │                                                                                               │
  │                                                                                               └─── (review) ──► OrderSummary
  │                                                                                                                   │
  │                                                                                                                   └─── (place order) ──► OrderConfirmation
  │                                                                                                                                            │
  │                                                                                                                                            └─── (continue shopping) ──► Home
  │
  └─── [Profile Tab] ──► Profile
                          │
                          ├─── (login) ──► Login
                          │
                          ├─── (my orders) ──► Orders
                          │                      │
                          │                      └─── (tap order) ──► OrderDetail
                          │
                          ├─── (my addresses) ──► AddressList (reuse Shipping components)
                          │
                          └─── (payment methods) ──► PaymentMethodList (reuse Payment components)
```

---

## Authentication Requirements

**Authentication required for:**
- [ ] First app open
- [x] Proceeding to checkout (Shipping screen)
- [x] Accessing "My Orders"
- [x] Managing saved addresses
- [x] Managing payment methods

**Auth screen features:**
- [x] Login
- [x] Registration
- [x] Skip option (guest mode for browsing only)
- [x] Password reset
- [x] Social login (Google, Apple)

---

## Settings & Preferences

| Setting | Type | Options | Default |
|---------|------|---------|---------|
| Theme | Picker | Light, Dark, Auto | Auto |
| Language | Picker | Device Default, English, Spanish | Device Default |
| Notifications | Toggle | On, Off | On |
| Save Cart Locally | Toggle | On, Off | On |

---

## Sample Data

### Products

| Field | Example 1 | Example 2 | Example 3 |
|-------|-----------|-----------|-----------|
| `id` | `prod_001` | `prod_002` | `prod_003` |
| `title` | `Organic Bananas` | `Whole Milk 1 Gallon` | `Sourdough Bread` |
| `price` | `2.99` | `4.49` | `5.99` |
| `originalPrice` | `3.49` | `null` | `6.99` |
| `category` | `FRUITS` | `DAIRY` | `BAKERY` |
| `unit` | `bunch` | `gallon` | `loaf` |

### Promotions

| Field | Example 1 | Example 2 |
|-------|-----------|-----------|
| `id` | `promo_001` | `promo_002` |
| `title` | `Weekend Fresh Produce Sale` | `Daily Deal: Dairy Discounts` |
| `discountPercentage` | `20` | `15` |
| `promotionType` | `WEEKEND_DEAL` | `DAILY_OFFER` |

---

## Additional Features (Optional)

- [ ] Push notifications for order updates
- [ ] Offline support for browsing products
- [ ] Barcode scanner for quick product lookup
- [ ] Share product with friends
- [ ] Favorites/Wishlist
- [ ] Reorder from past orders
- [ ] Order tracking with map
- [ ] In-store navigation (for pickup)
- [ ] Loyalty points/rewards program

---

## Reference Samples

| Feature | Reference |
|---------|-----------|
| Checkout flow | `@apps/electronics/feature/checkout` |
| Product listing | `@apps/electronics/feature/listing` |
| Settings screen | `@apps/pricetrack/feature/account-detail` |
| Bottom sheet pattern | `@library/design-system` |

---

## Module Structure

```
apps/supermarket/
├── app/                          # Composition root
│   └── src/main/kotlin/com/buildkt/supermarket/app/
│       ├── SupermarketNavigation.kt
│       └── di/DataModule.kt
├── domain/                       # Domain models & repository interfaces
│   └── src/main/kotlin/com/buildkt/supermarket/domain/
│       ├── Product.kt
│       ├── CartItem.kt
│       ├── Promotion.kt
│       ├── Order.kt
│       ├── Address.kt
│       ├── PaymentMethod.kt
│       ├── User.kt
│       └── repository/
│           ├── ProductRepository.kt
│           ├── CartRepository.kt
│           ├── PromotionRepository.kt
│           ├── OrderRepository.kt
│           ├── AddressRepository.kt
│           ├── PaymentMethodRepository.kt
│           └── UserRepository.kt
├── data/                         # Repository implementations
│   └── src/main/kotlin/com/buildkt/supermarket/data/
│       ├── ProductRepositoryImpl.kt
│       ├── CartRepositoryImpl.kt
│       ├── PromotionRepositoryImpl.kt
│       ├── OrderRepositoryImpl.kt
│       └── local/
│           ├── SupermarketDatabase.kt
│           ├── ProductDao.kt
│           ├── CartItemDao.kt
│           ├── OrderDao.kt
│           └── entities/
└── feature/
    ├── home/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/home/
    │       ├── HomePane.kt
    │       ├── HomeUiState.kt
    │       ├── HomeIntent.kt
    │       └── HomeReducer.kt
    ├── products/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/products/
    │       ├── ProductsPane.kt
    │       ├── ProductsUiState.kt
    │       ├── ProductsIntent.kt
    │       ├── ProductsReducer.kt
    │       └── components/
    │           ├── ProductCard.kt
    │           ├── ProductDetailSheet.kt
    │           └── SearchBar.kt
    ├── cart/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/cart/
    │       ├── CartPane.kt
    │       ├── CartUiState.kt
    │       ├── CartIntent.kt
    │       └── CartReducer.kt
    ├── checkout/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/checkout/
    │       ├── shipping/
    │       │   ├── ShippingPane.kt
    │       │   ├── ShippingUiState.kt
    │       │   └── ShippingReducer.kt
    │       ├── payment/
    │       │   ├── PaymentPane.kt
    │       │   ├── PaymentUiState.kt
    │       │   └── PaymentReducer.kt
    │       ├── summary/
    │       │   ├── OrderSummaryPane.kt
    │       │   ├── OrderSummaryUiState.kt
    │       │   └── OrderSummaryReducer.kt
    │       └── confirmation/
    │           ├── OrderConfirmationPane.kt
    │           └── OrderConfirmationUiState.kt
    ├── profile/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/profile/
    │       ├── ProfilePane.kt
    │       ├── ProfileUiState.kt
    │       ├── ProfileIntent.kt
    │       └── ProfileReducer.kt
    ├── orders/
    │   └── src/main/kotlin/com/buildkt/supermarket/feature/orders/
    │       ├── OrdersPane.kt
    │       ├── OrdersUiState.kt
    │       ├── OrderDetailPane.kt
    │       └── OrderDetailUiState.kt
    └── auth/
        └── src/main/kotlin/com/buildkt/supermarket/feature/auth/
            ├── LoginPane.kt
            ├── LoginUiState.kt
            ├── LoginIntent.kt
            └── LoginReducer.kt
```

---

## Checklist Before Generation

Ensure you have provided:

- [x] App name and package
- [x] Bottom navigation structure (3 tabs)
- [x] All screens with routes, types, UI elements, and actions
- [x] Domain models with all fields
- [x] Repository interfaces with required methods
- [x] Navigation flow between screens
- [x] Authentication requirements
- [x] Settings/preferences
- [x] Sample data for main models
- [x] Reference samples for complex features
