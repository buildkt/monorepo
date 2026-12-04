import com.android.build.api.dsl.LibraryExtension
import org.gradle.kotlin.dsl.configure

plugins {
    alias(libs.plugins.convention.android.data)
}

extensions.configure<LibraryExtension> {
    namespace = "com.buildkt.pricetrack.data"
}

dependencies {
    implementation(libs.bundles.android.data)
    implementation(libs.hilt.android)
    implementation(projects.samples.pricetrack.domain)
    ksp(libs.room.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.bundles.test.unit)
}
