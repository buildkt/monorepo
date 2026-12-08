plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productdetail"
}

dependencies {
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)
    implementation(libs.vico.core)
}
