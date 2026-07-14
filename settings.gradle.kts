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
include(":library:mvi:android")
include(":library:mvi:annotation")
include(":library:mvi:annotation-processor")
include(":library:mvi:core")
include(":library:design-system")
include(":library:design-system-bootstrap")
/* endregion: library */

/* region: apps */

/* showcase app */
include(":apps:showcase-app")

/* playground app */
include(":apps:playground")

/* region: supermarket app */
include(":apps:supermarket:app")
include(":apps:supermarket:data")
include(":apps:supermarket:domain")
include(":apps:supermarket:feature:auth")
include(":apps:supermarket:feature:cart")
include(":apps:supermarket:feature:checkout")
include(":apps:supermarket:feature:home")
include(":apps:supermarket:feature:orders")
include(":apps:supermarket:feature:products")
include(":apps:supermarket:feature:profile")
/* endregion: supermarket app */

/* restaurants app */
include(":apps:restaurants")

/* pricetrack standalone launcher */
include(":apps:pricetrack-launcher")

/* endregion: apps */

/* region: samples */
include(":samples:account")
include(":samples:address")
include(":samples:auth")
include(":samples:checkout")
include(":samples:credit-card")
include(":samples:product")
include(":samples:review")
include(":samples:user-info")

/* region: railguide sample */
include(":samples:railguide:app")
include(":samples:railguide:data")
include(":samples:railguide:domain")
include(":samples:railguide:feature:article-list")
include(":samples:railguide:feature:article-detail")
/* endregion: railguide sample */

/* region: pricetrack sample */
include(":samples:pricetrack:app")
include(":samples:pricetrack:data")
include(":samples:pricetrack:domain")
include(":samples:pricetrack:feature:product-list")
include(":samples:pricetrack:feature:product-detail")
include(":samples:pricetrack:feature:edit-product")
include(":samples:pricetrack:feature:supermarket-list")
include(":samples:pricetrack:feature:edit-supermarket")
include(":samples:pricetrack:feature:edit-price")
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

/* region: habit sample */
include(":samples:habit:app")
include(":samples:habit:data")
include(":samples:habit:domain")
include(":samples:habit:feature:add-habit")
include(":samples:habit:feature:analytics")
include(":samples:habit:feature:habit-list")
include(":samples:habit:feature:quick-habits")
include(":samples:habit:feature:settings")
/* endregion: habit sample */

/* endregion: samples */

/* region: template */
include(":template:app")
include(":template:data")
include(":template:domain")
include(":template:feature:feature-a")
/* endregion: template */
