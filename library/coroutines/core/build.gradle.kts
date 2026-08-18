plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}
