plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
