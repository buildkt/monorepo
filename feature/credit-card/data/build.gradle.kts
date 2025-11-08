plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.fabrik.feature.card"

    testOptions {
        unitTests {
            isIncludeAndroidResources = true

            all { test -> test.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware" }
        }
    }
}

dependencies {
    implementation(projects.feature.creditCard.domain)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    ksp(libs.room.compiler)
}
