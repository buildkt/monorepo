import java.util.Properties

plugins {
    alias(libs.plugins.convention.android.composition)
}

/**
 * Where the PriceTrack API runs: `pricetrack.api.baseUrl` in the git-ignored `local.properties`, else the
 * `PRICETRACK_API_BASE_URL` environment variable (for CI), else the server on the development machine as an emulator
 * sees it (`./gradlew :samples:pricetrack:server:runDev`). Must end with `/`.
 */
val apiBaseUrl: String = run {
    val localProperties = Properties()
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { localProperties.load(it) }
    val url = localProperties.getProperty("pricetrack.api.baseUrl")
        ?: providers.environmentVariable("PRICETRACK_API_BASE_URL").orNull
        ?: "http://10.0.2.2:8080/"
    require(url.endsWith("/")) { "pricetrack.api.baseUrl must end with '/': $url" }
    url
}

android {
    namespace = "com.buildkt.pricetrack.composition"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }
}

dependencies {
    implementation(projects.samples.pricetrack.feature.authenticationCreate)
    implementation(projects.samples.pricetrack.feature.authenticationLogin)
    implementation(projects.samples.pricetrack.feature.accountMenu)
    implementation(projects.samples.pricetrack.feature.accountDetail)
    implementation(projects.samples.pricetrack.feature.priceForm)
    implementation(projects.samples.pricetrack.feature.productDetail)
    implementation(projects.samples.pricetrack.feature.productForm)
    implementation(projects.samples.pricetrack.feature.productList)
    implementation(projects.samples.pricetrack.feature.productSearch)
    implementation(projects.samples.pricetrack.feature.supermarketDetail)
    implementation(projects.samples.pricetrack.feature.supermarketForm)
    implementation(projects.samples.pricetrack.feature.supermarketList)

    testImplementation(libs.ktor.client.mock)
}
