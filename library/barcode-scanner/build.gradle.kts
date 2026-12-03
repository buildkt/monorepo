plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.buildkt.barcode"

    buildFeatures {
        compose = true
    }
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.core)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.camerax.core)
    implementation(libs.camerax.compose)
    implementation(libs.mlkit.barcode.scanning)
    implementation(projects.library.designSystem.compose)
    testImplementation(libs.bundles.test.unit)
}
