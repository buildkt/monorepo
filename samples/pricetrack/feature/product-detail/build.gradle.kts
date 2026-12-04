plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productdetail"
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.bundles.android.feature)
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)
    implementation(libs.vico.core)
    implementation(projects.samples.pricetrack.domain)
    ksp(libs.hilt.android.compiler)
    testImplementation(libs.bundles.test.screenshot)
    testImplementation(libs.bundles.test.unit)
}
