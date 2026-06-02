plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.pricetrack.app"
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.apps.pricetrack.data)
    api(projects.apps.pricetrack.domain)
    api(projects.apps.pricetrack.feature.productList)
    api(projects.apps.pricetrack.feature.productDetail)
    api(projects.apps.pricetrack.feature.editProduct)
    api(projects.apps.pricetrack.feature.supermarketList)
    api(projects.apps.pricetrack.feature.editSupermarket)
    api(projects.apps.pricetrack.feature.editPrice)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
