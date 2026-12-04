plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.pricetrack.composition"
}

dependencies {
    implementation(libs.bundles.android.composition)
    implementation(projects.library.activityProvider)
    implementation(projects.samples.pricetrack.data)
    implementation(projects.samples.pricetrack.domain)
    implementation(projects.samples.pricetrack.feature.authenticationCreate)
    implementation(projects.samples.pricetrack.feature.authenticationLogin)
    implementation(projects.samples.pricetrack.feature.accountMenu)
    implementation(projects.samples.pricetrack.feature.accountDetail)
    implementation(projects.samples.pricetrack.feature.priceForm)
    implementation(projects.samples.pricetrack.feature.productDetail)
    implementation(projects.samples.pricetrack.feature.productForm)
    implementation(projects.samples.pricetrack.feature.productList)
    implementation(projects.samples.pricetrack.feature.productSearch)
    implementation(projects.samples.pricetrack.feature.supermarketDetail)
    implementation(projects.samples.pricetrack.feature.supermarketForm)
    implementation(projects.samples.pricetrack.feature.supermarketList)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.bundles.test.unit)
    testImplementation(libs.bundles.test.screenshot)
}
