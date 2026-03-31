# Milestone 7: Test Coverage

## Objective
Establish baseline unit test coverage for reducers across apps and samples, using the existing test as a template.

## Context
Currently only 1 test file exists: `apps/habit/feature/habit-list/src/test/kotlin/com/buildkt/habit/feature/habitlist/HabitListReducerTest.kt`

Reducers are pure functions (state + intent → new state), making them ideal candidates for unit testing.

---

## Task 7.1: Study Existing Test as Template

### File
`apps/habit/feature/habit-list/src/test/kotlin/com/buildkt/habit/feature/habitlist/HabitListReducerTest.kt`

### Action
Read and understand the testing pattern:
- Test setup
- Naming conventions
- Assertion style
- Test organization

### Expected Pattern
```kotlin
class {ScreenName}ReducerTest {
    
    private val reducer = {ScreenName}Reducer
    
    @Test
    fun `intent X produces expected state change`() {
        // Given
        val initialState = {ScreenName}UiState(/* ... */)
        
        // When
        val newState = reducer.reduce(initialState, {ScreenName}Intent.X)
        
        // Then
        assertEquals(expectedValue, newState.property)
    }
}
```

---

## Task 7.2: Add Test Template to template/feature

### File to Create
`template/feature/feature-a/src/test/kotlin/com/buildkt/template/feature/featurea/FeatureAReducerTest.kt`

### Content
```kotlin
package com.buildkt.template.feature.featurea

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FeatureAReducerTest {
    
    private val reducer = FeatureAReducer
    
    @Test
    fun `PaneLaunched sets isLoading to true`() {
        val initialState = FeatureAUiState()
        
        val newState = reducer.reduce(initialState, FeatureAIntent.PaneLaunched)
        
        assertTrue(newState.isLoading)
    }
    
    @Test
    fun `LoadResult Success updates items and clears loading`() {
        val initialState = FeatureAUiState(isLoading = true)
        val items = listOf(/* test items */)
        
        val newState = reducer.reduce(
            initialState, 
            FeatureAIntent.LoadResult.Success(items)
        )
        
        assertFalse(newState.isLoading)
        assertEquals(items, newState.items)
        assertNull(newState.error)
    }
    
    @Test
    fun `LoadResult Failure sets error and clears loading`() {
        val initialState = FeatureAUiState(isLoading = true)
        val errorMessage = "Network error"
        
        val newState = reducer.reduce(
            initialState,
            FeatureAIntent.LoadResult.Failure(errorMessage)
        )
        
        assertFalse(newState.isLoading)
        assertEquals(errorMessage, newState.error)
    }
    
    @Test
    fun `FieldChanged updates field value and clears error`() {
        val initialState = FeatureAUiState(
            fieldValue = "",
            fieldError = "Required"
        )
        
        val newState = reducer.reduce(
            initialState,
            FeatureAIntent.FieldChanged("new value")
        )
        
        assertEquals("new value", newState.fieldValue)
        assertNull(newState.fieldError)
    }
}
```

### Also Update
`template/feature/feature-a/build.gradle.kts` to include test dependencies if not present:

```kotlin
dependencies {
    // ... existing dependencies
    testImplementation(libs.kotlin.test)
    testImplementation(libs.junit)
}
```

---

## Task 7.3: Add Reducer Tests for Electronics App

### Files to Create

1. `apps/electronics/feature/auth/src/test/kotlin/.../AuthReducerTest.kt`
2. `apps/electronics/feature/checkout/src/test/kotlin/.../CheckoutReducerTest.kt`
3. `apps/electronics/feature/create-publication/src/test/kotlin/.../CreatePublicationReducerTest.kt`
4. `apps/electronics/feature/detail/src/test/kotlin/.../DetailReducerTest.kt`
5. `apps/electronics/feature/listing/src/test/kotlin/.../ListingReducerTest.kt`
6. `apps/electronics/feature/profile/src/test/kotlin/.../ProfileReducerTest.kt`

### For Each Test File

1. Read the corresponding Reducer.kt file
2. Identify all intents handled
3. Write test for each intent:
   - Test initial state transformation
   - Test state transitions
   - Test edge cases (empty lists, null values, etc.)

### Template Pattern
```kotlin
package com.buildkt.electronics.feature.{featurename}

import org.junit.Test
import kotlin.test.assertEquals
// ... other imports

class {ScreenName}ReducerTest {
    
    private val reducer = {ScreenName}Reducer
    
    // Test for each intent case
    @Test
    fun `{intent name} produces expected state`() {
        // Given
        val state = {ScreenName}UiState(/* setup */)
        
        // When
        val result = reducer.reduce(state, {Intent})
        
        // Then
        assertEquals(expected, result.property)
    }
}
```

### Verification
```bash
./gradlew :apps:electronics:feature:auth:test
./gradlew :apps:electronics:feature:checkout:test
# ... etc
```

---

## Task 7.4: Add Reducer Tests for Samples

### Priority Samples (more complex)
1. `samples/address/` - 3 screens
2. `samples/product/` - 4 screens
3. `samples/credit-card/` - 4 screens

### Files to Create
For each screen in each sample, create:
`samples/{sample}/src/test/kotlin/com/buildkt/feature/{name}/{Screen}ReducerTest.kt`

### Action
1. Read each Reducer
2. Create corresponding test file
3. Test all intent cases

### Verification
```bash
./gradlew :samples:address:test
./gradlew :samples:product:test
./gradlew :samples:credit-card:test
```

---

## Task 7.5: Update template/TESTING_GUIDE.md

### File
`template/TESTING_GUIDE.md`

### Action
Add or update section on reducer testing:

```markdown
## Reducer Testing

Reducers are pure functions, making them ideal for unit testing.

### Test Structure

```kotlin
class {Screen}ReducerTest {
    
    private val reducer = {Screen}Reducer
    
    @Test
    fun `{intent} produces {expected result}`() {
        // Given - initial state
        val state = UiState(/* ... */)
        
        // When - apply intent
        val result = reducer.reduce(state, Intent.SomeIntent)
        
        // Then - verify new state
        assertEquals(expected, result.property)
    }
}
```

### What to Test

1. **Each intent case** - Every branch in the when expression
2. **Initial state** - Default state + first intent
3. **State transitions** - Loading → Loaded, etc.
4. **Edge cases** - Empty lists, null values, boundary conditions
5. **Derived properties** - If UiState has computed properties

### Naming Convention

Use backtick syntax with descriptive names:
- `` `PaneLaunched sets isLoading to true` ``
- `` `LoadResult Success clears error` ``
- `` `FieldChanged with empty string sets validation error` ``

### Running Tests

```bash
# Single module
./gradlew :apps:habit:feature:habit-list:test

# All tests
./gradlew test
```
```

---

## Summary of Files

| Action | File |
|--------|------|
| Read | `apps/habit/feature/habit-list/src/test/.../HabitListReducerTest.kt` |
| Create | `template/feature/feature-a/src/test/.../FeatureAReducerTest.kt` |
| Create | `apps/electronics/feature/*/src/test/.../*ReducerTest.kt` (6 files) |
| Create | `samples/address/src/test/.../*ReducerTest.kt` (3 files) |
| Create | `samples/product/src/test/.../*ReducerTest.kt` (4 files) |
| Create | `samples/credit-card/src/test/.../*ReducerTest.kt` (4 files) |
| Update | `template/TESTING_GUIDE.md` |

## Final Verification

```bash
# Run all tests
./gradlew test

# Should see significantly more test classes than before
```

## Notes for Agent

- Focus on testing state transformations, not side effects
- Each intent case in the reducer should have at least one test
- Use descriptive test names that explain what's being tested
- Don't test trivial cases (e.g., `BackClicked` that doesn't change state)
- Prioritize testing business logic (validation, calculations)
