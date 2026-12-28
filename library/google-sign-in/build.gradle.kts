plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.buildkt.googlesignin"
}

dependencies {
    implementation(project(":library:activity-provider"))

    api(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.google.identity.googleid)

    testImplementation(libs.bundles.test.unit)
}
