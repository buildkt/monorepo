plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.fieldservice.composition"
}

dependencies {
    implementation(libs.bundles.android.composition)

    implementation(projects.apps.fieldservice.data)
    implementation(projects.apps.fieldservice.domain)
    implementation(projects.apps.fieldservice.feature.jobs)
    implementation(projects.apps.fieldservice.feature.jobExecution)
    implementation(projects.apps.fieldservice.feature.adminDashboard)

    ksp(libs.hilt.android.compiler)
}
