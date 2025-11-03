plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.billinginfo.defaults"
}

dependencies {
    implementation(projects.libraries.designSystem)

    implementation(projects.forms.address)
    implementation(projects.forms.billingInfo)

    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
