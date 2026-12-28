plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.buildkt.material3.showcase.android"

    defaultConfig {
        applicationId = "com.buildkt.material3.showcase"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(projects.library.designSystem.showcase.shared)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
}
