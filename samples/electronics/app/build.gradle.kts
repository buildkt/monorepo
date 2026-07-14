plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.electronics.app"
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.samples.electronics.data)
    api(projects.samples.electronics.domain)
    api(projects.samples.electronics.feature.auth)
    api(projects.samples.electronics.feature.checkout)
    api(projects.samples.electronics.feature.createPublication)
    api(projects.samples.electronics.feature.detail)
    api(projects.samples.electronics.feature.listing)
    api(projects.samples.electronics.feature.profile)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
