plugins {
    alias(libs.plugins.convention.kotlin.library)
}

// The monorepo's architecture rules as Detekt rules. Every convention plugin adds this module to `detektPlugins`,
// so `./gradlew detekt` enforces the rules in every module.
dependencies {
    // Detekt provides its API, and the Kotlin Analysis API, at runtime
    compileOnly(libs.detekt.api)

    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
    testImplementation(libs.kotlin.analysis.api.standalone)
}
