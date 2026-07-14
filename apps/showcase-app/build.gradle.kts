plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.app"

    defaultConfig {
        applicationId = "com.buildkt.app"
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

    implementation(projects.samples.account)
    implementation(projects.samples.address)
    implementation(projects.samples.auth)
    implementation(projects.samples.checkout)
    implementation(projects.samples.creditCard)
    implementation(projects.library.designSystem)
    implementation(projects.samples.product)
    implementation(projects.apps.restaurants)
    implementation(projects.samples.review)
    implementation(projects.samples.userInfo)
    implementation(projects.samples.habit.app)
    implementation(projects.samples.pricetrack.app)
    implementation(projects.samples.railguide.app)

    implementation(projects.template.app)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.expressive)
    implementation(libs.androidx.material3.icons.core)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.compose.shimmer)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.library.mvi.annotationProcessor)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
    ksp(libs.room.compiler)

    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.preview.scanner.compose)
    testImplementation(libs.preview.scanner.roborazzi)
    testImplementation(libs.robolectric)
}
