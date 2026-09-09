plugins {
    id("convention.kotlin.library")
    alias(libs.plugins.ktlint)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.bundles.test.unit)
}
