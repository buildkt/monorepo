enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "monorepo"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version("1.0.0")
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

include(":library:backend:auth")
include(":library:backend:core")
include(":library:backend:email")
include(":library:backend:persistence")
include(":library:backend:storage")
include(":library:backend:storage-s3")
include(":library:backend:testing")

include(":library:coroutines:core")
include(":library:coroutines:di")

include(":library:design-system:compose")
include(":library:design-system:showcase:android")
include(":library:design-system:showcase:desktop")
include(":library:design-system:showcase:shared")

include(":library:detekt-rules")

include(":library:google-sign-in")

include(":library:mvi:android")
include(":library:mvi:annotation")
include(":library:mvi:annotation-processor")
include(":library:mvi:core")
/* endregion: library */

/* region: samples */
/* region: habittrack sample */
include(":samples:habittrack:app")
include(":samples:habittrack:composition")
include(":samples:habittrack:data")
include(":samples:habittrack:domain")
include(":samples:habittrack:feature:habit-detail")
include(":samples:habittrack:feature:habit-form")
include(":samples:habittrack:feature:habit-list")
include(":samples:habittrack:feature:progress")
include(":samples:habittrack:feature:settings")
include(":samples:habittrack:feature:timer")
include(":samples:habittrack:feature:today")
/* endregion: habittrack sample */

/* region: pricetrack sample */
include(":samples:pricetrack:api-contract")
include(":samples:pricetrack:app")
include(":samples:pricetrack:composition")
include(":samples:pricetrack:data")
include(":samples:pricetrack:desktop")
include(":samples:pricetrack:domain")
include(":samples:pricetrack:feature:account-detail")
include(":samples:pricetrack:feature:account-menu")
include(":samples:pricetrack:feature:authentication-create")
include(":samples:pricetrack:feature:authentication-email-verify")
include(":samples:pricetrack:feature:authentication-login")
include(":samples:pricetrack:feature:authentication-password-forgot")
include(":samples:pricetrack:feature:authentication-password-reset")
include(":samples:pricetrack:feature:price-form")
include(":samples:pricetrack:feature:product-detail")
include(":samples:pricetrack:feature:product-form")
include(":samples:pricetrack:feature:product-list")
include(":samples:pricetrack:feature:product-search")
include(":samples:pricetrack:feature:supermarket-form")
include(":samples:pricetrack:feature:supermarket-list")
include(":samples:pricetrack:feature:supermarket-detail")
include(":samples:pricetrack:server")
/* endregion: pricetrack sample */
/* endregion: samples */
