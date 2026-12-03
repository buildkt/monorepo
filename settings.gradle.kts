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
include(":library:architecture-rules")
include(":library:barcode-scanner")

include(":library:coroutines:core")
include(":library:coroutines:di")

include(":library:design-system:compose")
include(":library:design-system:showcase")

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
