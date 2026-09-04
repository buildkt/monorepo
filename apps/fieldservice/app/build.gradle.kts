import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.convention.android.application)
}

extensions.configure<ApplicationExtension> {
    namespace = "com.buildkt.fieldservice"

    defaultConfig {
        applicationId = "com.buildkt.fieldservice"

        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(libs.bundles.android.app)

    implementation(projects.apps.fieldservice.domain)
    implementation(projects.apps.fieldservice.data)
    implementation(projects.apps.fieldservice.feature.jobs)
    implementation(projects.apps.fieldservice.feature.jobExecution)
    implementation(projects.apps.fieldservice.feature.adminDashboard)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
