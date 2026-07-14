plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.railguide.app"
}

dependencies {
    implementation(projects.library.mvi.android)
    api(projects.samples.railguide.data)
    api(projects.samples.railguide.domain)
    api(projects.samples.railguide.feature.articleList)
    api(projects.samples.railguide.feature.articleDetail)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
