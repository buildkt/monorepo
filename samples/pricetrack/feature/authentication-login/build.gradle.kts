plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.authenticationlogin"
}

dependencies {
    implementation(projects.library.googleSignIn)
}
