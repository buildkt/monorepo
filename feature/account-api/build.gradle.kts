plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.flow.account"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(projects.annotation.config)
    implementation(projects.annotation.mvi)

    implementation(projects.library.designSystem)
    implementation(projects.library.mvi)

    implementation(projects.feature.addressApi)
    implementation(projects.feature.billingInfoApi)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.compiler.configKsp)
    ksp(projects.compiler.mviKsp)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.preview.scanner.compose)
    testImplementation(libs.preview.scanner.roborazzi)
    testImplementation(libs.robolectric)
}