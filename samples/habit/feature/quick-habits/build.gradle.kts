plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.feature.quickhabits"
}

dependencies {
    implementation(projects.mvi.android)
    implementation(projects.samples.habit.domain)
    implementation(projects.samples.designSystem)
    implementation(projects.samples.designSystemBootstrap)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.mvi.annotationProcessor)
}
