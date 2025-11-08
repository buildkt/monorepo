plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.billinginfo"
}

dependencies {
    implementation(projects.feature.address.domain)
    implementation(projects.feature.billingInfo.domain)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    ksp(libs.room.compiler)
}
