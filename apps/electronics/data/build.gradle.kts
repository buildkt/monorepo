plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.electronics.data"
}

dependencies {
    implementation(projects.apps.electronics.domain)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.room.compiler)

    testImplementation(libs.bundles.test.unit)
}
