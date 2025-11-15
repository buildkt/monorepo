plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.account"
}

dependencies {
    implementation(projects.library.designSystem)
    implementation(projects.library.mvi)

    api(projects.feature.address.domain)
    api(projects.feature.address.presentation)

    api(projects.feature.billingInfo.domain)
    api(projects.feature.billingInfo.presentation)
    
    api(projects.feature.account.data)
    api(projects.feature.account.domain)
    api(projects.feature.account.presentation)

    implementation(libs.androidx.compose.runtime)
    implementation(libs.hilt.android)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
