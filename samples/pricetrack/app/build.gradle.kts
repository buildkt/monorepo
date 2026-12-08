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
