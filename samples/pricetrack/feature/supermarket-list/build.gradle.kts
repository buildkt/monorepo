plugins {
    alias(libs.plugins.convention.android.feature)
}

android {
    namespace = "com.buildkt.pricetrack.feature.supermarketlist"

    kotlinOptions {
        freeCompilerArgs = listOf("-XXLanguage:+PropertyParamAnnotationDefaultTargetMode")
    }
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.bundles.android.feature)
    implementation(projects.samples.pricetrack.domain)

    ksp(libs.hilt.android.compiler)
}
