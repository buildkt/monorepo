plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.form.review.mvvm"
}

dependencies {
    implementation(projects.forms.reviewCore)
    implementation(projects.libraries.udf)

    implementation(libs.hilt.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
