plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productform"
}

dependencies {
    implementation(projects.library.barcodeScanner)
}
