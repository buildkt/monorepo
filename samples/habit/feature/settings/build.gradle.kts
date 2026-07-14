plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.feature.settings"
}

dependencies {
    implementation(projects.samples.habit.domain)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation.layout)

    debugImplementation(libs.androidx.ui.tooling)
}
