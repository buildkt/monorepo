plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.supermarket.app"
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.apps.supermarket.data)
    api(projects.apps.supermarket.domain)
    api(projects.apps.supermarket.feature.auth)
    api(projects.apps.supermarket.feature.cart)
    api(projects.apps.supermarket.feature.checkout)
    api(projects.apps.supermarket.feature.home)
    api(projects.apps.supermarket.feature.orders)
    api(projects.apps.supermarket.feature.products)
    api(projects.apps.supermarket.feature.profile)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
