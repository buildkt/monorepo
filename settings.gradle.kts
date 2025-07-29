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

include(":forms:review-core")
include(":forms:review-mvi-hilt")
include(":forms:review-mvvm-hilt")

include(":libraries:design-system")

include(":libraries:di-hilt")

include(":libraries:mvi")
include(":libraries:udf")
