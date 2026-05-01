plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.electronics.feature.checkout"

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.apps.electronics.domain)
    implementation(projects.library.designSystem)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.coil.compose)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.library.mvi.annotationProcessor)

    testImplementation(libs.kotlin.test.junit5)
}
