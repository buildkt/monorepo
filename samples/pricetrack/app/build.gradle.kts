plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.buildkt.pricetrack"

    defaultConfig {
        applicationId = "com.buildkt.pricetrack"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.bundles.android.app)
    // androidx.hilt compiler, for HiltWorkerFactory (WorkManager sync)
    ksp(libs.hilt.compiler)
}

// The smoke test: the real app on Robolectric, with Hilt's test application and Compose UI test
dependencies {
    testImplementation(libs.bundles.test.unit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.androidx.work.testing)
    kspTest(libs.hilt.android.compiler)
    testRuntimeOnly(libs.junit.vintage.engine)
}
