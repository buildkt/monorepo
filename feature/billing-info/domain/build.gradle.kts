plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.fabrik.feature.billinginfo"
}

dependencies {
    implementation(projects.feature.address.domain)
}
