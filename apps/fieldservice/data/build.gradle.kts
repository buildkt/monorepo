import com.android.build.api.dsl.LibraryExtension

plugins {
    alias(libs.plugins.convention.android.data)
}

extensions.configure<LibraryExtension> {
    namespace = "com.buildkt.fieldservice.data"
}

dependencies {
    implementation(libs.bundles.android.data)
    implementation(libs.hilt.android)
    implementation(projects.apps.fieldservice.domain)

    ksp(libs.room.compiler)
    ksp(libs.hilt.android.compiler)
}
