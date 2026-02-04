plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.data"
}

dependencies {
    implementation(projects.samples.habit.domain)

    implementation(libs.kotlinx.coroutines.core)
}
