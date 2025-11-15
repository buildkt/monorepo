plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.card"
}

dependencies {
    implementation(projects.library.designSystem)
    implementation(projects.library.mvi)

    api(projects.feature.creditCard.domain)
    api(projects.feature.creditCard.presentation)
    api(projects.feature.creditCard.data)

    implementation(libs.androidx.compose.runtime)
    implementation(libs.hilt.android)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}