plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.supermarket.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
