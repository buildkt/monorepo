plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.pricetrack.composition"
}

dependencies {
    implementation(libs.bundles.android.composition)
    implementation(projects.library.activityProvider)
    implementation(projects.apps.pricetrack.data)
    implementation(projects.apps.pricetrack.domain)
    implementation(projects.apps.pricetrack.feature.authenticationCreate)
    implementation(projects.apps.pricetrack.feature.authenticationLogin)
    implementation(projects.apps.pricetrack.feature.accountMenu)
    implementation(projects.apps.pricetrack.feature.accountDetail)
    implementation(projects.apps.pricetrack.feature.priceForm)
    implementation(projects.apps.pricetrack.feature.productDetail)
    implementation(projects.apps.pricetrack.feature.productForm)
    implementation(projects.apps.pricetrack.feature.productList)
    implementation(projects.apps.pricetrack.feature.productSearch)
    implementation(projects.apps.pricetrack.feature.supermarketDetail)
    implementation(projects.apps.pricetrack.feature.supermarketForm)
    implementation(projects.apps.pricetrack.feature.supermarketList)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.bundles.test.unit)
    testImplementation(libs.bundles.test.screenshot)
}
