plugins {
    alias(libs.plugins.convention.android.feature)
    kotlin("plugin.parcelize")
}

android {
    namespace = "com.buildkt.pricetrack.feature.productlist"
}

dependencies {
    implementation(projects.samples.pricetrack.domain)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)

    debugImplementation(libs.androidx.ui.tooling)
}
