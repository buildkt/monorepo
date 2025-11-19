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
include(":apps:playground")
include(":apps:showcase-catalog")
/* endregion apps */

/* region showcase-delivery app */
include(":apps:showcase-delivery:app")
include(":apps:showcase-delivery:checkout")
include(":apps:showcase-delivery:restaurants")
/* endregion showcase-delivery app */

/* region annotations */
include(":annotation:config")
include(":annotation:mvi")
/* endregion annotations */

/* region libraries */
include(":library:design-system")
include(":library:mvi")
/* endregion libraries */

/* region feature */
include(":feature:account:data")
include(":feature:account:domain")
include(":feature:account:presentation")
include(":feature:account:template")

include(":feature:address:data")
include(":feature:address:domain")
include(":feature:address:presentation")
include(":feature:address:template")

include(":feature:auth:presentation")
include(":feature:auth:template")

include(":feature:billing-info:data")
include(":feature:billing-info:domain")
include(":feature:billing-info:presentation")
include(":feature:billing-info:template")

include(":feature:credit-card:data")
include(":feature:credit-card:domain")
include(":feature:credit-card:presentation")
include(":feature:credit-card:template")

include(":feature:review:data")
include(":feature:review:domain")
include(":feature:review:presentation")
include(":feature:review:template")

include(":feature:template:presentation")
/* endregion features */

/* region compilers */
include(":compiler:mvi-ksp")
include(":compiler:config-ksp")
/* endregion compilers */