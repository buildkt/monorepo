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
include(":library:activity-provider")
include(":library:barcode-scanner")

include(":library:coroutines:core")
include(":library:coroutines:di")

include(":library:design-system")

include(":library:mvi:android")
include(":library:mvi:annotation")
include(":library:mvi:annotation-processor")
include(":library:mvi:core")
/* endregion: library */

/* region: apps */
/* region: pricetrack app */
include(":apps:pricetrack:app")
include(":apps:pricetrack:composition")
include(":apps:pricetrack:data")
include(":apps:pricetrack:domain")
include(":apps:pricetrack:feature:account-detail")
include(":apps:pricetrack:feature:account-menu")
include(":apps:pricetrack:feature:authentication-create")
include(":apps:pricetrack:feature:authentication-login")
include(":apps:pricetrack:feature:price-form")
include(":apps:pricetrack:feature:product-detail")
include(":apps:pricetrack:feature:product-form")
include(":apps:pricetrack:feature:product-list")
include(":apps:pricetrack:feature:product-search")
include(":apps:pricetrack:feature:supermarket-form")
include(":apps:pricetrack:feature:supermarket-list")
include(":apps:pricetrack:feature:supermarket-detail")
/* endregion: pricetrack app */

/* endregion: apps */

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
