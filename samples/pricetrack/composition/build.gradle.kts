import java.util.Properties

plugins {
    alias(libs.plugins.convention.android.composition)
}

/**
 * Where the PriceTrack API runs: `pricetrack.api.baseUrl` in the git-ignored `local.properties`, else the
 * `PRICETRACK_API_BASE_URL` environment variable (for CI), else the server on the development machine as an emulator
 * sees it (`./gradlew :samples:pricetrack:server:runDev`). Must end with `/`.
 */
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val apiBaseUrl: String = run {
    val url = localProperties.getProperty("pricetrack.api.baseUrl")
        ?: providers.environmentVariable("PRICETRACK_API_BASE_URL").orNull
        ?: "http://10.0.2.2:8080/"
    require(url.endsWith("/")) { "pricetrack.api.baseUrl must end with '/': $url" }
    url
}

/**
 * The OAuth client id of type "web application" the server checks Google sign-ins against: `pricetrack.google.webClientId`
 * in `local.properties`, else `PRICETRACK_GOOGLE_WEB_CLIENT_ID`. Without one, the app hides "Continue with Google".
 */
val googleWebClientId: String? = localProperties.getProperty("pricetrack.google.webClientId")
    ?: providers.environmentVariable("PRICETRACK_GOOGLE_WEB_CLIENT_ID").orNull

android {
    namespace = "com.buildkt.pricetrack.composition"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", googleWebClientId?.let { "\"$it\"" } ?: "null")
    }
}

dependencies {
    implementation(projects.library.googleSignIn)

    implementation(projects.samples.pricetrack.feature.authenticationCreate)
    implementation(projects.samples.pricetrack.feature.authenticationEmailVerify)
    implementation(projects.samples.pricetrack.feature.authenticationLogin)
    implementation(projects.samples.pricetrack.feature.authenticationPasswordForgot)
    implementation(projects.samples.pricetrack.feature.authenticationPasswordReset)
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

    testImplementation(libs.androidx.datastore.preferences)
}
