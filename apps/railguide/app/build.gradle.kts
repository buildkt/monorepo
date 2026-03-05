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
    api(projects.apps.railguide.data)
    api(projects.apps.railguide.domain)
    api(projects.apps.railguide.feature.articleList)
    api(projects.apps.railguide.feature.articleDetail)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
