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
include(":library:mvi:android")
include(":library:mvi:annotation")
include(":library:mvi:annotation-processor")
include(":library:mvi:core")
include(":library:design-system")
include(":library:design-system-bootstrap")
/* endregion: library */

/* region: apps */

/* showcase app */
include(":apps:showcase-app")

/* playground app */
include(":apps:playground")

/* region: habit app */
include(":apps:habit:app")
include(":apps:habit:data")
include(":apps:habit:domain")
include(":apps:habit:feature:add-habit")
include(":apps:habit:feature:analytics")
include(":apps:habit:feature:habit-list")
include(":apps:habit:feature:quick-habits")
include(":apps:habit:feature:settings")
/* endregion: habit app */

/* restaurants app */
include(":apps:restaurants")

/* endregion: apps */

/* region: samples */
include(":samples:account")
include(":samples:address")
include(":samples:auth")
include(":samples:checkout")
include(":samples:credit-card")
include(":samples:product")
include(":samples:review")
include(":samples:user-info")
/* endregion: samples */

/* region: template */
include(":template:app")
include(":template:data")
include(":template:domain")
include(":template:feature:feature-a")
/* endregion: template */