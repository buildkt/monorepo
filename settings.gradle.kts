enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version("0.9.0")
}

dependencyResolutionManagement {

    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
    }
}

/* region: library */
include(":library:barcode-scanner")

include(":library:coroutines:core")
include(":library:coroutines:di")

include(":library:design-system")

include(":library:mvi:android")
include(":library:mvi:annotation")
include(":library:mvi:annotation-processor")
include(":library:mvi:core")
/* endregion: library */

/* region: habit-tracker app */
include(":apps:habit-tracker:app")
include(":apps:habit-tracker:composition")
include(":apps:habit-tracker:data")
include(":apps:habit-tracker:domain")
include(":apps:habit-tracker:feature:auth")
include(":apps:habit-tracker:feature:habits")
include(":apps:habit-tracker:feature:habit-detail")
include(":apps:habit-tracker:feature:habit-editor")
include(":apps:habit-tracker:feature:profile")
/* endregion: habit-tracker app */

/* region: playground */
include(":apps:playground")
/* endregion: playground */

/* region: samples */
include(":samples:address")
include(":samples:checkout")
include(":samples:credit-card")
include(":samples:product")
include(":samples:review")
include(":samples:user-info")
include(":samples:restaurants")

/* region: railguide sample */
include(":samples:railguide:app")
include(":samples:railguide:data")
include(":samples:railguide:domain")
include(":samples:railguide:feature:article-list")
include(":samples:railguide:feature:article-detail")
/* endregion: railguide sample */

/* region: pricetrack sample */
include(":samples:pricetrack:app")
include(":samples:pricetrack:composition")
include(":samples:pricetrack:data")
include(":samples:pricetrack:domain")
include(":samples:pricetrack:feature:account-detail")
include(":samples:pricetrack:feature:account-menu")
include(":samples:pricetrack:feature:authentication-create")
include(":samples:pricetrack:feature:authentication-login")
include(":samples:pricetrack:feature:price-form")
include(":samples:pricetrack:feature:product-detail")
include(":samples:pricetrack:feature:product-form")
include(":samples:pricetrack:feature:product-list")
include(":samples:pricetrack:feature:product-search")
include(":samples:pricetrack:feature:supermarket-form")
include(":samples:pricetrack:feature:supermarket-list")
include(":samples:pricetrack:feature:supermarket-detail")
/* endregion: pricetrack sample */

/* region: electronics sample */
include(":samples:electronics:app")
include(":samples:electronics:data")
include(":samples:electronics:domain")
include(":samples:electronics:feature:auth")
include(":samples:electronics:feature:checkout")
include(":samples:electronics:feature:create-publication")
include(":samples:electronics:feature:detail")
include(":samples:electronics:feature:listing")
include(":samples:electronics:feature:profile")
/* endregion: electronics sample */

/* region: supermarket sample */
include(":samples:supermarket:app")
include(":samples:supermarket:data")
include(":samples:supermarket:domain")
include(":samples:supermarket:feature:auth")
include(":samples:supermarket:feature:cart")
include(":samples:supermarket:feature:checkout")
include(":samples:supermarket:feature:home")
include(":samples:supermarket:feature:orders")
include(":samples:supermarket:feature:products")
include(":samples:supermarket:feature:profile")
/* endregion: supermarket sample */

/* endregion: samples */

/* region: template */
include(":template:app")
include(":template:data")
include(":template:domain")
include(":template:feature:feature-a")
/* endregion: template */
