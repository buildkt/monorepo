plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.paging.common)

    testImplementation(libs.bundles.test.unit)
}
