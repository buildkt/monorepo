plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.fabrik.feature.account"
}

dependencies {
    implementation(projects.feature.address.domain)
    implementation(projects.feature.billingInfo.domain)
}
