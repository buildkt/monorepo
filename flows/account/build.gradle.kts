plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.flow.account"
}

dependencies {
    implementation(projects.libraries.configAnnotations)
    implementation(projects.libraries.designSystem)
    implementation(projects.libraries.mvi)
    implementation(projects.libraries.mviAnnotations)

    implementation(projects.forms.address)
    implementation(projects.forms.billingInfo)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.libraries.configProcessor)
    ksp(projects.libraries.mviProcessor)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.preview.scanner.compose)
    testImplementation(libs.preview.scanner.roborazzi)
    testImplementation(libs.robolectric)
}