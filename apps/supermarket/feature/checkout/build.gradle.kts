plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.supermarket.feature.checkout"
}

dependencies {
    implementation(projects.apps.supermarket.domain)
    implementation(projects.library.designSystem)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.coil.compose)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.bundles.test.unit)
}
