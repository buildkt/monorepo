plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.account"
}

dependencies {
    implementation(projects.core.designSystem)
    implementation(projects.core.mvi.android)

    api(projects.feature.account)
    api(projects.feature.address)
    api(projects.feature.billingInfo)

    implementation(libs.androidx.compose.runtime)
    implementation(libs.hilt.android)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
