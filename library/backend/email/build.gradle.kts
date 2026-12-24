plugins {
    alias(libs.plugins.convention.backend.library)
}

dependencies {
    implementation(libs.angus.mail)
    implementation(libs.slf4j.api)

    testImplementation(libs.greenmail)
}
