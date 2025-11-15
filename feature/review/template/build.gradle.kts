plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.review"
}

dependencies {
    implementation(projects.library.designSystem)
    implementation(projects.library.mvi)

    api(projects.feature.review.domain)
    api(projects.feature.review.presentation)
    api(projects.feature.review.data)

    implementation(libs.androidx.compose.runtime)
    implementation(libs.hilt.android)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}