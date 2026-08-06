plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.pricetrack.data"
}

dependencies {
    implementation(projects.samples.pricetrack.domain)

    implementation(libs.bundles.android.data)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.room.compiler)
}
