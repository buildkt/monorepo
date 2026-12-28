plugins {
    alias(libs.plugins.convention.android.data)
}

android {
    namespace = "com.buildkt.pricetrack.data"
}

dependencies {
    testImplementation(libs.ktor.client.mock)
}
