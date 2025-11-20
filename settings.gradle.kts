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

/* region apps */
include(":app:playground")
include(":app:showcase-catalog")
include(":app:showcase-delivery")
/* endregion apps */

/* region annotations */
include(":annotation:config")
include(":annotation:mvi")
/* endregion annotations */

/* region core */
include(":core:design-system")
include(":core:mvi")
include(":core:mvi-android")
/* endregion core */

/* region catalog of flows */
include(":feature:account")
include(":feature:address")
include(":feature:auth")
include(":feature:billing-info")
include(":feature:checkout")
include(":feature:credit-card")
include(":feature:restaurants")
include(":feature:review")
include(":feature:template")
/* endregion features */
include(":catalog:account-flow")
include(":catalog:address-flow")
include(":catalog:auth-flow")
include(":catalog:billing-info-flow")
include(":catalog:credit-card-flow")
include(":catalog:review-flow")

/* region compilers */
include(":compiler:mvi-ksp")
include(":compiler:config-ksp")
/* endregion compilers */