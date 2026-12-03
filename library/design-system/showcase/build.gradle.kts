plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.buildkt.material3.showcase"

    defaultConfig {
        applicationId = "com.buildkt.material3.showcase"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(projects.library.designSystem.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)
    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)

    debugImplementation(libs.androidx.ui.tooling)
}
