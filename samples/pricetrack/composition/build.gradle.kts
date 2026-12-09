import java.util.Properties

plugins {
    alias(libs.plugins.convention.android.composition)
}

/**
 * The Supabase publishable key, kept out of source: `pricetrack.supabase.apiKey` in the git-ignored
 * `local.properties`, else the `PRICETRACK_SUPABASE_API_KEY` environment variable (for CI). Without either the app
 * still builds, but its Supabase requests fail authentication.
 */
val supabaseApiKey: String = run {
    val localProperties = Properties()
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { localProperties.load(it) }
    localProperties.getProperty("pricetrack.supabase.apiKey")
        ?: providers.environmentVariable("PRICETRACK_SUPABASE_API_KEY").orNull
        ?: "".also {
            logger.warn(
                "PriceTrack: no Supabase API key. Set pricetrack.supabase.apiKey in local.properties " +
                    "(see samples/pricetrack/README.md) or PRICETRACK_SUPABASE_API_KEY.",
            )
        }
}

android {
    namespace = "com.buildkt.pricetrack.composition"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "SUPABASE_API_KEY", "\"$supabaseApiKey\"")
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
