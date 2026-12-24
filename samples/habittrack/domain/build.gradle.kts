plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.bundles.test.unit)
}
