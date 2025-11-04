plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.billinginfo.defaults"
}

dependencies {
    implementation(projects.library.designSystem)

    implementation(projects.feature.addressApi)
    implementation(projects.feature.billingInfoApi)

    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
