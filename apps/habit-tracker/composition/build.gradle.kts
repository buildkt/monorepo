plugins {
    alias(libs.plugins.convention.android.composition)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.habittracker.composition"
}

dependencies {
    implementation(libs.bundles.android.composition)

    implementation(projects.apps.habitTracker.data)
    implementation(projects.apps.habitTracker.domain)
    implementation(projects.apps.habitTracker.feature.auth)
    implementation(projects.apps.habitTracker.feature.habits)
    implementation(projects.apps.habitTracker.feature.habitDetail)
    implementation(projects.apps.habitTracker.feature.habitEditor)
    implementation(projects.apps.habitTracker.feature.profile)

    ksp(libs.hilt.android.compiler)
}
