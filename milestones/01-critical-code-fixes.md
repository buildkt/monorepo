# Milestone 1: Critical Code Fixes

## Objective
Fix critical code issues in the apps module: remove commented-out code, fix hardcoded values, resolve TODOs, and fix dependency injection issues.

## Context
The apps module has accumulated technical debt including commented-out code blocks, hardcoded values that should be dynamic, unresolved TODO comments, and incorrect dependency injection patterns.

---

## Task 1.1: Remove Commented-Out Code in Supermarket

### File
`apps/supermarket/app/src/main/kotlin/com/buildkt/supermarket/app/SupermarketNavigation.kt`

### Problem
There are 5 blocks of commented-out code related to the checkout flow navigation (shipping, payment, summary, confirmation). This code is either dead or represents incomplete implementation.

### Action
1. Read the file to understand the context
2. Remove all commented-out code blocks related to:
   - `continueClicked` handler for shipping
   - Payment navigation
   - Summary navigation  
   - Confirmation navigation
3. If the functionality appears intentionally incomplete, leave a single `// TODO: Implement checkout flow` comment at the appropriate location

### Verification
- File compiles without errors
- No large blocks of commented code remain
- App still builds: `./gradlew :apps:supermarket:app:assemble`

---

## Task 1.2: Fix Hardcoded orderId

### File
`apps/supermarket/app/src/main/kotlin/com/buildkt/supermarket/app/SupermarketNavigation.kt`

### Problem
Around line 253, there's a hardcoded value:
```kotlin
val orderId = "12"// backStackEntry.arguments?.getString("orderId") ?: ""
```

### Action
Replace with:
```kotlin
val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
```

### Verification
- Code compiles
- The orderId is properly extracted from navigation arguments

---

## Task 1.3: Fix TODO in Electronics ProfilePane

### File
`apps/electronics/feature/profile/src/main/kotlin/com/buildkt/electronics/feature/profile/ProfilePane.kt`

### Problem
Around line 289, there's a TODO comment:
```kotlin
IconBox(icon = icon) /* TODO , tint = tint */
```

### Action
1. Read the file to understand the `IconBox` composable signature
2. Either:
   - Add the `tint` parameter if the `IconBox` component supports it
   - Remove the TODO comment if tint is not needed/supported
3. Check other usages of `IconBox` in the codebase to understand the expected pattern

### Verification
- No TODO comment remains
- UI renders correctly (no visual regression)

---

## Task 1.4: Fix TODO in Showcase App Navigation

### File
`apps/showcase-app/src/main/kotlin/com/buildkt/app/DeliveryAppNavigation.kt`

### Problem
Around line 55, there's a TODO:
```kotlin
// TODO use menuItemId
```

### Action
1. Read the file to understand what `menuItemId` is and how it should be used
2. Implement the menuItemId usage OR remove the TODO if it's no longer needed
3. Check the context to understand the navigation pattern

### Verification
- No TODO comment remains
- Navigation works correctly

---

## Task 1.5: Fix Repository Injection in Restaurants

### File
`apps/restaurants/src/main/kotlin/com/buildkt/feature/restaurants/RestaurantsNavigation.kt`

### Problem
Around line 44, a new repository instance is created instead of using the injected one:
```kotlin
loadRestaurantInfo(repository = RestaurantRepositoryImpl()),
```

### Action
1. Read the file to find the injected `restaurantRepository` parameter
2. Replace `RestaurantRepositoryImpl()` with the injected parameter (likely `restaurantRepository`)

### Expected Change
```kotlin
// Before
loadRestaurantInfo(repository = RestaurantRepositoryImpl()),

// After
loadRestaurantInfo(repository = restaurantRepository),
```

### Verification
- Code compiles
- The injected repository is used consistently throughout the file
- App builds: `./gradlew :apps:restaurants:assemble`

---

## Summary of Files to Modify

| File | Line(s) | Change |
|------|---------|--------|
| `apps/supermarket/app/.../SupermarketNavigation.kt` | ~193-253 | Remove commented code, fix hardcoded orderId |
| `apps/electronics/feature/profile/.../ProfilePane.kt` | ~289 | Fix IconBox TODO |
| `apps/showcase-app/.../DeliveryAppNavigation.kt` | ~55 | Fix menuItemId TODO |
| `apps/restaurants/.../RestaurantsNavigation.kt` | ~44 | Use injected repository |

## Final Verification

After all changes:
```bash
./gradlew :apps:supermarket:app:assemble
./gradlew :apps:electronics:app:assemble
./gradlew :apps:showcase-app:assemble
./gradlew :apps:restaurants:assemble
```

All builds should succeed.
