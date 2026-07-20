plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.buildkt.playground"

    defaultConfig {
        applicationId = "com.buildkt.playground"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.library.designSystem)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    implementation(projects.samples.account)
    implementation(projects.samples.address)
    implementation(projects.samples.auth)
    implementation(projects.samples.checkout)
    implementation(projects.samples.creditCard)
    implementation(projects.samples.product)
    implementation(projects.samples.railguide.app)
    implementation(projects.samples.review)
    implementation(projects.samples.userInfo)

    implementation(projects.samples.electronics.app)
    implementation(projects.samples.pricetrack.composition)
    implementation(projects.samples.pricetrack.data)
    implementation(projects.samples.supermarket.app)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.core)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    debugImplementation(libs.androidx.ui.tooling)
}
