plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.feature.data"
}

dependencies {
    implementation(projects.template.domain)

    implementation(libs.androidx.paging.runtime)
}
