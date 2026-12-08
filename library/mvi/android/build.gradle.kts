plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.publishing)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.buildkt.mvi.android"
}

dependencies {
    api(projects.library.mvi.annotation)
    api(projects.library.mvi.core)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.core)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.navigation.runtime.android)
    testImplementation(libs.bundles.test.unit)
    testImplementation(libs.robolectric)
}

mavenPublishing {
    pom {
        name = "MVI Android Library"
        description =
            "The Android-specific module for the buildkt MVI framework, providing the base ViewModel, navigation extensions, and UI event collectors."
    }
}
