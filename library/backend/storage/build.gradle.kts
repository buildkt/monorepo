plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    api(project(":library:backend:core"))

    testImplementation(libs.ktor.server.test.host)
}
