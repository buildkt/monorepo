# Implementation Plan - Price History Chart

Implement a "Price History" chart in the `product-detail` feature of the `pricetrack` app using the Vico library. This includes updating the data model to support historical data and the UI to display the chart.

## User Review Required

> [!IMPORTANT]
> The Vico library version `2.0.0-beta.3` will be used for Jetpack Compose Material 3 compatibility.
> I will also provide a SQL command to ensure the Supabase table `product_prices` supports historical records.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/54351/Documents/GitHub/monorepo/gradle/libs.versions.toml)
- Add Vico library version and artifacts.

#### [MODIFY] [build.gradle.kts](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/pricetrack/feature/product-detail/build.gradle.kts)
- Add Vico dependencies to the module.

---

### Data & Domain Layer

#### [NEW] [history_schema.sql](file:///C:/Users/54351/Documents/GitHub/monorepo/.artifacts/a6e4a0a5-10c3-48ac-a526-f6a60e5be90c/history_schema.sql)
- SQL command to drop the unique constraint on `product_prices` to allow historical data.

---

### Presentation Layer (`product-detail`)

#### [MODIFY] [ProductDetailUiState.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/pricetrack/feature/product-detail/src/main/kotlin/com/buildkt/pricetrack/feature/productdetail/ProductDetailUiState.kt)
- Add `chartData` property to hold the price points for the Vico chart.
- Add a mapper to convert domain prices to chart points.

#### [MODIFY] [ProductDetailReducer.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/pricetrack/feature/product-detail/src/main/kotlin/com/buildkt/pricetrack/feature/productdetail/ProductDetailReducer.kt)
- Sort and process prices to populate the chart data when loading is successful.

#### [MODIFY] [ProductDetailPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/pricetrack/feature/product-detail/src/main/kotlin/com/buildkt/pricetrack/feature/productdetail/ProductDetailPane.kt)
- Add a `PriceHistoryChart` composable using Vico.
- Integrate the chart into the `LazyColumn` of the product detail screen.

## Verification Plan

### Automated Tests
- Run existing unit tests for `ProductDetailReducer` (if any) and add a test case for chart data mapping.
- `./gradlew :apps:pricetrack:feature:product-detail:test`

### Manual Verification
- Deploy the app and navigate to a product detail screen.
- Verify that multiple prices for the same supermarket (added via "Add Price") appear as points on the chart.
- Verify the chart follows the BuildKT design system (colors and typography).

# Supabase Setup: Price History

To enable historical price tracking in PriceTrack, you need to modify your Supabase database schema to allow multiple price entries for the same product and supermarket.

## Steps to Apply Changes

1.  **Open Supabase Dashboard:** Go to your project at [app.supabase.com](https://app.supabase.com).
2.  **SQL Editor:** Select the **SQL Editor** from the left-hand sidebar.
3.  **New Query:** Click on **New Query**.
4.  **Paste & Run:** Copy the SQL command below, paste it into the editor, and click **Run**.

## SQL Commands

```sql
-- 1. Remove the unique constraint that prevents historical data
-- This constraint typically ensures only one price exists per product+supermarket.
-- We drop it to allow multiple entries at different timestamps.

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'product_prices_product_id_supermarket_id_key'
    ) THEN
        ALTER TABLE product_prices DROP CONSTRAINT product_prices_product_id_supermarket_id_key;
    END IF;
END $$;

-- 2. Create an index for performance
-- This ensures that fetching the history for a product remains fast as data grows.

CREATE INDEX IF NOT EXISTS idx_product_prices_product_id_recorded_at
ON product_prices (product_id, recorded_at_millis DESC);
```

> [!NOTE]
> The `id` column in your `product_prices` table should remain as the Primary Key (UUID) to uniquely identify each historical record.

## Verification

After running the command, you can verify it by:
- Adding a price for a product in the app.
- Adding *another* price for the same product at the same supermarket.
- The app should now show both points in the "Price History" chart.
