plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    api(project(":library:backend:core"))
    api(project(":library:backend:email"))
    api(project(":library:backend:persistence"))
    api(libs.ktor.server.auth)
    api(libs.ktor.server.auth.jwt)
    implementation(libs.password4j)
    testImplementation(libs.password4j)

    testImplementation(project(":library:backend:testing"))
    testImplementation(libs.ktor.server.test.host)
}
