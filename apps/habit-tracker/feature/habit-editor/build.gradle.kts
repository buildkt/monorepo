plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.habittracker.feature.habiteditor"
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.bundles.android.feature)
    implementation(projects.apps.habitTracker.domain)

    ksp(libs.hilt.android.compiler)
}
