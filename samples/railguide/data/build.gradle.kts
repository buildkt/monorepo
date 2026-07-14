plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.railguide.data"
}

dependencies {
    implementation(projects.samples.railguide.domain)

    implementation(libs.kotlinx.coroutines.core)
}
