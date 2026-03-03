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

/* region: architecture */
include(":mvi:android")
include(":mvi:annotation")
include(":mvi:annotation-processor")
include(":mvi:core")
/* endregion: architecture */

/* region: apps */

/* showcase app */
include(":showcase-app")

/* region: habit app */
include(":samples:habit:app")
include(":samples:habit:data")
include(":samples:habit:domain")
include(":samples:habit:feature:add-habit")
include(":samples:habit:feature:analytics")
include(":samples:habit:feature:habit-list")
include(":samples:habit:feature:quick-habits")
include(":samples:habit:feature:settings")
/* endregion: habit app */

/* endregion: apps */

/* region: samples */
include(":samples:account")
include(":samples:address")
include(":samples:auth")
include(":samples:checkout")
include(":samples:credit-card")
include(":samples:design-system")
include(":samples:design-system-bootstrap")

include(":samples:product")
include(":samples:restaurants")
include(":samples:review")
include(":samples:user-info")
/* endregion: samples */

/* region: template */
include(":template:bootstrap")
include(":template:data")
include(":template:domain")
include(":template:feature-a")
/* endregion: template */