plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.fabrik.mvi"

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.kotlinx.coroutines.test)
}
