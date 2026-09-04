import com.android.build.api.dsl.LibraryExtension
import org.gradle.kotlin.dsl.configure

plugins {
    alias(libs.plugins.convention.android.data)
}

extensions.configure<LibraryExtension> {
    namespace = "com.buildkt.habittracker.data"
}

dependencies {
    implementation(libs.bundles.android.data)
    implementation(libs.hilt.android)
    implementation(projects.apps.habitTracker.domain)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.datetime)

    ksp(libs.room.compiler)
}
