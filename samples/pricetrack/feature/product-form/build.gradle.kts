plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productform"
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.bundles.android.feature)
    implementation(projects.library.barcodeScanner)
    implementation(projects.samples.pricetrack.domain)
    ksp(libs.hilt.android.compiler)
    testImplementation(libs.bundles.test.screenshot)
    testImplementation(libs.bundles.test.unit)
}
