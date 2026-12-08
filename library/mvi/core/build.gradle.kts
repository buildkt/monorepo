plugins {
    alias(libs.plugins.convention.kotlin.library)
    alias(libs.plugins.convention.publishing)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.bundles.test.unit)
}

mavenPublishing {
    pom {
        name = "MVI Core Library"
        description =
            "The platform-agnostic core of the buildkt MVI framework, providing fundamental components like Reducer, SideEffect, and Middleware."
    }
}
