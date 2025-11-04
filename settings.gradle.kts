enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {

    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
    }
}

include(":app")

include(":annotation:config")
include(":annotation:mvi")

include(":library:design-system")
include(":library:di-hilt")
include(":library:mvi")

include(":feature:account-api")
include(":feature:account-data")
include(":feature:address-api")
include(":feature:address-data")
include(":feature:billing-info-api")
include(":feature:billing-info-data")
include(":feature:credit-card-api")
include(":feature:review-api")

include(":compiler:mvi-ksp")
include(":compiler:config-ksp")
