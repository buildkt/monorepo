plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.review.integration"
}

dependencies {
    implementation(projects.forms.review)

    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
