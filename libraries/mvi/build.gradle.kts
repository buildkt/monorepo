plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.fabrik.mvi"
}

dependencies {
    api(projects.libraries.udf)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.runtime.android)
}