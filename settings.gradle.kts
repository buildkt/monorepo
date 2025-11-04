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

include(":libraries:config-annotations")
include(":libraries:config-processor")
include(":libraries:design-system")
include(":libraries:di-hilt")
include(":libraries:mvi")
include(":libraries:mvi-annotations")
include(":libraries:mvi-processor")

include(":forms:address")
include(":forms:billing-info")
include(":forms:credit-card")
include(":forms:review")

include(":forms:address-defaults")
include(":forms:billing-info-defaults")

include(":flows:account")

include(":flows:account-defaults")
