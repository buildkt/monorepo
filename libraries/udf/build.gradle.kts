plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.fabrik.udf"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}