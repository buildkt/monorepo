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

include(":libraries:design-system")
include(":libraries:di-hilt")
include(":libraries:mvi")
include(":libraries:mvi-annotations")
include(":libraries:mvi-processor")

include(":forms:address")
include(":forms:billing-info")
include(":forms:credit-card")
include(":forms:review-core")
include(":forms:review-mvi")
include(":forms:review-mvvm")

include(":flows:account")

// TODO remove
include(":libraries:udf")
