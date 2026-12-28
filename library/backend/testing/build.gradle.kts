plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    api(libs.embedded.postgres)
    api(libs.kotlin.test.junit5)
    runtimeOnly(libs.postgresql)
}
