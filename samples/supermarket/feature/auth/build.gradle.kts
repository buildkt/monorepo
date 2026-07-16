plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.supermarket.feature.auth"
}

dependencies {
    implementation(projects.samples.supermarket.domain)
    implementation(projects.library.designSystemBootstrap)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)

    debugImplementation(libs.androidx.ui.tooling)

}
