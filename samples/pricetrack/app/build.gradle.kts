import com.buildkt.conventions.localSetting
import java.net.URI

plugins {
    alias(libs.plugins.convention.android.application)
}

/** The host of the links in the server's emails: the API's (see `composition`), when it has HTTPS. */
val linksHost: String = run {
    val apiBaseUrl = localSetting("pricetrack.api.baseUrl", "PRICETRACK_API_BASE_URL")
    apiBaseUrl?.let(::URI)?.takeIf { it.scheme == "https" }?.host ?: "pricetrack.invalid"
}

android {
    namespace = "com.buildkt.pricetrack"

    defaultConfig {
        applicationId = "com.buildkt.pricetrack"
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders["linksHost"] = linksHost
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
