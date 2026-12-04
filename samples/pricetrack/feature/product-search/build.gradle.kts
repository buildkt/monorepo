plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productsearch"
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.bundles.android.feature)
    implementation(projects.samples.pricetrack.domain)
    ksp(libs.hilt.android.compiler)
    testImplementation(libs.bundles.test.screenshot)
    testImplementation(libs.bundles.test.unit)
}
