plugins {
    alias(libs.plugins.convention.backend.application)
}

application {
    mainClass.set("com.buildkt.pricetrack.server.ApplicationKt")
}

// Local development without Docker: the server on an embedded, throwaway PostgreSQL (see DevServer.kt)
tasks.register<JavaExec>("runDev") {
    group = "application"
    description = "Runs the server on an embedded PostgreSQL for local development."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.buildkt.pricetrack.server.DevServerKt")
}

dependencies {
    implementation(project(":library:backend:auth"))
    implementation(project(":library:backend:email"))
    implementation(project(":library:backend:persistence"))
    implementation(project(":library:backend:storage"))
    implementation(project(":library:backend:storage-s3"))
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.rate.limit)
}
