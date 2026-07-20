plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.pricetrack.composition"
}

dependencies {
    implementation(projects.samples.pricetrack.data)
    implementation(projects.samples.pricetrack.domain)
    implementation(projects.samples.pricetrack.feature.productList)
    implementation(projects.samples.pricetrack.feature.productDetail)
    implementation(projects.samples.pricetrack.feature.editProduct)
    implementation(projects.samples.pricetrack.feature.supermarketList)
    implementation(projects.samples.pricetrack.feature.editSupermarket)
    implementation(projects.samples.pricetrack.feature.editPrice)
}
