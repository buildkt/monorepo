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

    // The showcase renders sample content to demo components, like a gallery of previews.
    lint { disable += "HardcodedUiText" }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)
}
