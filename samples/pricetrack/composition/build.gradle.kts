plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.pricetrack.composition"
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.samples.pricetrack.data)
    api(projects.samples.pricetrack.domain)
    api(projects.samples.pricetrack.feature.productList)
    api(projects.samples.pricetrack.feature.productDetail)
    api(projects.samples.pricetrack.feature.editProduct)
    api(projects.samples.pricetrack.feature.supermarketList)
    api(projects.samples.pricetrack.feature.editSupermarket)
    api(projects.samples.pricetrack.feature.editPrice)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
