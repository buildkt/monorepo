plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.fabrik.mvi.android"
}

dependencies {
    api(projects.core.mvi)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.runtime.android)
}