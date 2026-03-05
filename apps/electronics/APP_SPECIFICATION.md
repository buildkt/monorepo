# Electronics Marketplace App Specification

> Use this specification in conjunction with `template/FEATURE_GENERATION.md` to generate the app.

## App Overview

**Name:** Electronics  
**Package:** `com.buildkt.electronics`  
**Description:** A marketplace app for displaying, buying, and selling electronic devices like TVs, laptops, phones, and other electronics.

---

## Navigation Structure

### Bottom Navigation Tabs

| Tab | Icon | Description |
|-----|------|-------------|
| Browse | `Icons.Outlined.Home` | Product listing (start destination) |
| Sell | `Icons.Outlined.AddBox` | Create a publication to sell an item |
| Profile | `Icons.Outlined.AccountCircle` | User settings and account management |

---

## Screens

### 1. Listing (Browse Tab)
- **Route:** `electronics/listing`
- **Type:** List with Grid Layout
- **Description:** Displays all available electronic products

**UI Elements:**
- Search bar with text filtering
- Category filter chips (TV, Laptop, Phone, Tablet, Audio, Gaming, Accessories)
- Sort dropdown (Price Low-High, Price High-Low, Name A-Z, Name Z-A, Newest)
- Product grid (2 columns)
- Each product card shows: image, name, short description, price, favorite button, buy button

**User Actions:**
- Search by text → Filter products in real-time
- Select category → Filter by category
- Select sort option → Reorder products
- Tap favorite icon → Toggle favorite (requires auth)
- Tap product card → Navigate to Detail screen
- Tap buy button → Navigate to Checkout screen
- Tap Sell tab → Navigate to Create Publication
- Tap Profile tab → Navigate to Profile

---

### 2. Detail
- **Route:** `electronics/detail/{productId}`
- **Type:** Detail
- **Description:** Shows full product information

**UI Elements:**
- Full-width product image
- Price (prominent)
- Category chip
- Product name
- Seller name
- Full description
- Favorite button (in app bar)
- "Buy Now" button
- "Contact Seller" button

**User Actions:**
- Tap back → Return to listing
- Tap favorite → Toggle favorite
- Tap Buy Now → Navigate to Checkout
- Tap Contact Seller → (Future: messaging feature)

---

### 3. Checkout
- **Route:** `electronics/checkout/{productId}`
- **Type:** Form/Summary
- **Description:** Complete purchase of a product

**UI Elements:**
- Product summary card (image, name, price)
- Delivery details section (address, phone, delivery time)
- Payment method selector
- Order summary (subtotal, service fee, total)
- "Place Order" button

**User Actions:**
- Tap address → Edit delivery address
- Tap phone → Edit phone number
- Tap payment method → Select payment method
- Tap Place Order → Create order and navigate back to listing
- Tap back → Return to previous screen

---

### 4. Create Publication (Sell Tab)
- **Route:** `electronics/create`
- **Type:** Form
- **Description:** Create a new product listing to sell

**UI Elements:**
- Product name text field (required, 3-100 chars)
- Description text field (required, 10-1000 chars, multiline)
- Price text field (required, numeric, > 0)
- Category dropdown (required)
- Image URL text field (optional)
- "Publish Item" button

**Validation:**
- Name: required, min 3 chars, max 100 chars
- Description: required, min 10 chars, max 1000 chars
- Price: required, valid number, > 0, < 1,000,000
- Category: required selection

**User Actions:**
- Fill form fields → Validate on change
- Select category → Update selection
- Tap Publish → Create product (requires auth) and navigate to listing
- Tap Browse tab → Navigate to Listing
- Tap Profile tab → Navigate to Profile

---

### 5. Profile (Profile Tab)
- **Route:** `electronics/profile`
- **Type:** Settings/List
- **Description:** User account settings and management

**UI Elements:**
- User header (avatar, name, email OR "Guest" with sign in button)
- **My Account section** (only when logged in):
  - Favorites (with count)
  - My Orders (with count)
  - My Items for Sale (with count)
- **Settings section:**
  - Theme (Light/Dark/Auto) with bottom sheet picker
  - Language (Device Default/English/Spanish) with bottom sheet picker
- Log Out button (only when logged in)

**User Actions:**
- Tap Sign In → Navigate to Auth screen
- Tap Favorites → (Future: navigate to favorites list)
- Tap My Orders → (Future: navigate to orders list)
- Tap My Items → (Future: navigate to my items list)
- Tap Theme → Show theme picker bottom sheet
- Tap Language → Show language picker bottom sheet
- Tap Log Out → Log out and refresh UI
- Tap Browse tab → Navigate to Listing
- Tap Sell tab → Navigate to Create Publication

---

### 6. Auth
- **Route:** `electronics/auth`
- **Type:** Form
- **Description:** User authentication (login/registration)

**UI Elements:**
- App logo and title
- Mode toggle (Sign In / Create Account)
- **Login mode:**
  - Email text field
  - Password text field (with visibility toggle)
- **Register mode:**
  - Name text field
  - Email text field
  - Password text field
  - Confirm password text field
- Submit button ("Sign In" or "Create Account")
- Toggle mode link
- "Skip for now" link

**Validation:**
- Name: required, 2-50 chars (register only)
- Email: required, valid email format
- Password: required, min 6 chars
- Confirm Password: must match password (register only)

**User Actions:**
- Toggle mode → Switch between login/register
- Fill fields → Validate on change
- Tap Submit → Authenticate and navigate to listing
- Tap Skip → Navigate to listing without auth
- Tap back → Return to previous screen

---

## Domain Models

```kotlin
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: ProductCategory,
    val sellerId: String,
    val createdAtMillis: Long,
)

enum class ProductCategory(val displayName: String) {
    TV("TVs"),
    LAPTOP("Laptops"),
    PHONE("Phones"),
    TABLET("Tablets"),
    AUDIO("Audio"),
    GAMING("Gaming"),
    ACCESSORIES("Accessories"),
}

data class Order(
    val id: String,
    val productId: String,
    val productName: String,
    val productImageUrl: String,
    val productPrice: Double,
    val buyerId: String,
    val sellerId: String,
    val status: OrderStatus,
    val createdAtMillis: Long,
)

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
)

data class Favorite(
    val productId: String,
    val userId: String,
    val addedAtMillis: Long,
)

enum class ThemeMode { Light, Dark, Auto }

enum class Language { DeviceDefault, English, Spanish }
```

---

## Repository Interfaces

```kotlin
interface ProductRepository {
    suspend fun getAll(): List<Product>
    suspend fun getById(id: String): Product?
    suspend fun getByCategory(category: ProductCategory): List<Product>
    suspend fun search(query: String): List<Product>
    suspend fun getBySellerId(sellerId: String): List<Product>
    suspend fun create(product: Product): Product
    suspend fun update(product: Product)
    suspend fun delete(id: String)
}

interface OrderRepository {
    suspend fun getByBuyerId(buyerId: String): List<Order>
    suspend fun getBySellerId(sellerId: String): List<Order>
    suspend fun getById(id: String): Order?
    suspend fun create(order: Order): Order
    suspend fun updateStatus(orderId: String, status: OrderStatus)
}

interface UserRepository {
    fun observeCurrentUser(): Flow<User?>
    suspend fun getCurrentUser(): User?
    suspend fun isLoggedIn(): Boolean
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun updateProfile(user: User)
}

interface FavoriteRepository {
    suspend fun getFavorites(userId: String): List<Favorite>
    suspend fun getFavoriteProducts(userId: String): List<Product>
    suspend fun isFavorite(userId: String, productId: String): Boolean
    suspend fun addFavorite(userId: String, productId: String)
    suspend fun removeFavorite(userId: String, productId: String)
    suspend fun toggleFavorite(userId: String, productId: String)
}

interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
    fun observeLanguage(): Flow<Language>
    suspend fun setLanguage(language: Language)
}
```

---

## Navigation Flow

```
Auth ─────────────────────────────────────────────────────┐
  │ (skip or success)                                     │
  ▼                                                       │
Listing ◄──────────────────────────────────────────────┐  │
  │                                                    │  │
  ├─── (product click) ──► Detail                      │  │
  │                          │                         │  │
  │                          ├─── (buy) ──► Checkout ──┤  │
  │                          │               │         │  │
  │                          └─── (back) ────┘         │  │
  │                                                    │  │
  ├─── (buy click) ──────────────────► Checkout ───────┤  │
  │                                                    │  │
  ├─── (sell tab) ──► CreatePublication ───────────────┤  │
  │                     │                              │  │
  │                     └─── (requires auth) ──────────┼──┘
  │                                                    │
  └─── (profile tab) ──► Profile                       │
                           │                           │
                           ├─── (login click) ──► Auth─┘
                           │
                           └─── (logout) ──► (refresh)
```

---

## Authentication Requirements

Authentication is required for:
1. **First app open** - Show auth screen with option to skip
2. **When buying** - Redirect to auth if not logged in
3. **When selling** - Redirect to auth if not logged in
4. **Profile options** - Favorites, Orders, My Items require auth

---

## Module Structure

```
apps/electronics/
├── app/                          # Composition root
├── domain/                       # Domain models & repository interfaces
├── data/                         # Repository implementations, Room DB
└── feature/
    ├── listing/                  # Product listing
    ├── detail/                   # Product detail
    ├── checkout/                 # Checkout flow
    ├── create-publication/       # Sell item form
    ├── profile/                  # Settings & account
    └── auth/                     # Authentication
```
