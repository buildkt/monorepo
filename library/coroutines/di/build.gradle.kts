import com.android.build.api.dsl.LibraryExtension
import org.gradle.kotlin.dsl.configure

plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.hilt)
}

extensions.configure<LibraryExtension> {
    namespace = "com.buildkt.coroutines.di"
}

dependencies {
    implementation(libs.hilt.android)
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
    implementation(projects.library.coroutines.core)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)

    testImplementation(libs.bundles.test.unit)
}
