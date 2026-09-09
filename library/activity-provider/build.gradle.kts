plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.buildkt.activityprovider"
}

dependencies {
    implementation(libs.javax.inject)

    testImplementation(libs.bundles.test.unit)
}
