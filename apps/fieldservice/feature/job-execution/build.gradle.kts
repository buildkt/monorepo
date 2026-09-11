plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.fieldservice.feature.jobexecution"
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.bundles.android.feature)
    implementation(projects.apps.fieldservice.domain)

    testImplementation(libs.kotlin.test.junit5)
}
