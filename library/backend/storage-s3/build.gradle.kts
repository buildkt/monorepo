plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    api(project(":library:backend:storage"))
    implementation(libs.aws.s3)
    implementation(libs.aws.url.connection.client)
}
