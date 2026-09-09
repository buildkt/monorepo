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
    implementation(projects.apps.electronics.data)
    api(projects.apps.electronics.domain)
    api(projects.apps.electronics.feature.auth)
    api(projects.apps.electronics.feature.checkout)
    api(projects.apps.electronics.feature.createPublication)
    api(projects.apps.electronics.feature.detail)
    api(projects.apps.electronics.feature.listing)
    api(projects.apps.electronics.feature.profile)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
