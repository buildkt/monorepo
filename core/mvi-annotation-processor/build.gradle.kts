plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(jdkVersion = 11)
}

dependencies {
    implementation(projects.core.mviAnnotation)

    implementation(libs.ksp.poet)
    implementation(libs.ksp.symbol.processing.api)
}
