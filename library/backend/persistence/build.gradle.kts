plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    api(libs.exposed.core)
    api(libs.exposed.jdbc)
    api(libs.hikari)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(project(":library:backend:testing"))
}
