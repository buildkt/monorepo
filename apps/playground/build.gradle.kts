plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.playground"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.buildkt.playground"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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

    implementation(projects.samples.account)
    implementation(projects.samples.address)
    implementation(projects.samples.auth)
    implementation(projects.samples.checkout)
    implementation(projects.samples.creditCard)
    implementation(projects.samples.product)
    implementation(projects.samples.review)
    implementation(projects.samples.userInfo)

    implementation(projects.apps.electronics.app)
    implementation(projects.apps.railguide.app)
    implementation(projects.apps.supermarket.app)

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

    debugImplementation(libs.androidx.ui.tooling)
}
