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

include(":showcase-app")

include(":samples:account")
include(":samples:address")
include(":samples:auth")
include(":samples:checkout")
include(":samples:credit-card")
include(":samples:design-system")
include(":samples:habit")
include(":samples:product")
include(":samples:restaurants")
include(":samples:review")
include(":samples:user-info")

include(":template:bootstrap")
include(":template:data")
include(":template:domain")
include(":template:feature-a")