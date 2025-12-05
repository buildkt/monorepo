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


//include(":app:playground")
// TODO include(":app:showcase-catalog")
//include(":app:showcase-delivery")

include(":core:design-system")
include(":core:mvi:core")
include(":core:mvi:android")
include(":core:mvi:annotation")
include(":core:mvi:annotation-processor")

//include(":samples:account")
//include(":samples:address")
//include(":samples:auth")
//include(":samples:billing-info")
//include(":samples:checkout")
//include(":samples:credit-card")
//include(":samples:product")
//include(":samples:restaurants")
//include(":samples:review")
//include(":samples:template")
