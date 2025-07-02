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

include(":forms:address")
include(":forms:billing-info")
include(":forms:credit-card")

include(":libraries:design-system")
include(":libraries:di-hilt")
include(":libraries:mvi")
