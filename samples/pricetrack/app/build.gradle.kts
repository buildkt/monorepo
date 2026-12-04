import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.convention.android.application)
}

extensions.configure<ApplicationExtension> {
    namespace = "com.buildkt.pricetrack"

    defaultConfig {
        applicationId = "com.buildkt.pricetrack"

        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(libs.bundles.android.app)
    implementation(projects.samples.pricetrack.composition)
    debugImplementation(libs.androidx.ui.tooling)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
