plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.address.defaults"
}

dependencies {
    implementation(projects.libraries.designSystem)

    implementation(projects.forms.address)

    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
