plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.buildkt.habittrack"

    defaultConfig {
        applicationId = "com.buildkt.habittrack"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.bundles.android.app)
}

// The smoke test: the real app on Robolectric, with Hilt's test application and Compose UI test
dependencies {
    testImplementation(libs.bundles.test.unit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.android.compiler)
    testRuntimeOnly(libs.junit.vintage.engine)
}
