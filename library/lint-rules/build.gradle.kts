plugins {
    alias(libs.plugins.convention.kotlin.library)
}

// Custom Android Lint checks for the monorepo's architecture rules. Every convention plugin adds this module
// with `lintChecks(...)`, so `./gradlew lint` enforces the rules in every module.
dependencies {
    compileOnly(libs.lint.api)
    compileOnly(libs.lint.checks)

    testImplementation(libs.lint.api)
    testImplementation(libs.lint.tests)
    testImplementation(libs.bundles.test.unit)
}
