plugins {
    alias(libs.plugins.convention.kotlin.domain)
}

dependencies {
    implementation(libs.androidx.paging.common)
    testImplementation(libs.bundles.test.unit)
}
