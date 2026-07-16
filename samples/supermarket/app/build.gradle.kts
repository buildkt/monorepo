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
    implementation(projects.samples.supermarket.data)
    api(projects.samples.supermarket.domain)
    api(projects.samples.supermarket.feature.auth)
    api(projects.samples.supermarket.feature.cart)
    api(projects.samples.supermarket.feature.checkout)
    api(projects.samples.supermarket.feature.home)
    api(projects.samples.supermarket.feature.orders)
    api(projects.samples.supermarket.feature.products)
    api(projects.samples.supermarket.feature.profile)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
