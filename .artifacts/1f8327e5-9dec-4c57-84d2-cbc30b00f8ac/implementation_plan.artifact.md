# Add Supermarket Detail Feature

Add a new feature module `supermarket-detail` to the `pricetrack` sample, navigate to it from `supermarket-list`, and move the map button there.

## User Review Required

> [!NOTE]
> The "Open Map" button will be moved from the list items in `supermarket-list` to the new `supermarket-detail` screen.

## Proposed Changes

### [Pricetrack Sample]

#### [MODIFY] [settings.gradle.kts](file:///C:/Users/54351/Documents/GitHub/monorepo/settings.gradle.kts)
- Add `:samples:pricetrack:feature:supermarket-detail` to the projects list.

#### [MODIFY] [Routes.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/composition/src/main/kotlin/com/buildkt/pricetrack/composition/navigation/Routes.kt)
- Add `SupermarketDetail` route.

#### [MODIFY] [Navigation.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/composition/src/main/kotlin/com/buildkt/pricetrack/composition/navigation/Navigation.kt)
- Wire `supermarketDetailPane`.
- Update `supermarketListPane` to navigate to `SupermarketDetail` instead of `EditSupermarket` on click.
- Add `editSupermarket` to `supermarketDetailPane` side effects.

#### [MODIFY] [SupermarketListPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-list/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketlist/SupermarketListPane.kt)
- Remove the "Open Website/Map" button from the `ListItem`.

#### [MODIFY] [SupermarketListIntent.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-list/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketlist/SupermarketListIntent.kt)
- Remove `OpenSupermarketWebsite` intent.

#### [MODIFY] [SupermarketListSideEffects.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-list/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketlist/SupermarketListSideEffects.kt)
- Remove `openSupermarketWebsite` side effect.

---

### [Supermarket Detail Feature] [NEW]

#### [NEW] [build.gradle.kts](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/build.gradle.kts)
- Feature module configuration.

#### [NEW] [SupermarketDetailUiState.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketdetail/SupermarketDetailUiState.kt)
- State for the detail screen.

#### [NEW] [SupermarketDetailIntent.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketdetail/SupermarketDetailIntent.kt)
- Intents for loading, navigation, and opening map.

#### [NEW] [SupermarketDetailReducer.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketdetail/SupermarketDetailReducer.kt)
- State transitions.

#### [NEW] [SupermarketDetailSideEffects.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketdetail/SupermarketDetailSideEffects.kt)
- Loading data from `SupermarketRepository` and launching the map intent.

#### [NEW] [SupermarketDetailPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/supermarket-detail/src/main/kotlin/com/buildkt/pricetrack/feature/supermarketdetail/SupermarketDetailPane.kt)
- UI implementation using `ScreenScaffold` and `ListItem`.

## Verification Plan

### Automated Tests
- Create `SupermarketDetailReducerTest` and `SupermarketDetailSideEffectsTest`.
- Run `./gradlew :samples:pricetrack:feature:supermarket-detail:test`.

### Manual Verification
- Deploy the `pricetrack` app.
- Navigate to the supermarket list.
- Click on a supermarket and verify it navigates to the detail screen.
- Verify the "Open Map" button is present and works on the detail screen.
- Verify the "Open Map" button is removed from the list screen.
