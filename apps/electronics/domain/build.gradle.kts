plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.electronics.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
