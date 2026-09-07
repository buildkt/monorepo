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
include(":apps:playground")

/* region: fieldservice */
include(":apps:fieldservice:app")
include(":apps:fieldservice:composition")
include(":apps:fieldservice:data")
include(":apps:fieldservice:domain")
include(":apps:fieldservice:feature:jobs")
include(":apps:fieldservice:feature:job-execution")
include(":apps:fieldservice:feature:admin-dashboard")
/* endregion: fieldservice */

/* region: electronics sample */
include(":apps:electronics:app")
include(":apps:electronics:data")
include(":apps:electronics:domain")
include(":apps:electronics:feature:auth")
include(":apps:electronics:feature:checkout")
include(":apps:electronics:feature:create-publication")
include(":apps:electronics:feature:detail")
include(":apps:electronics:feature:listing")
include(":apps:electronics:feature:profile")
/* endregion: electronics sample */

/* region: supermarket sample */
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
/* endregion: supermarket sample */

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
