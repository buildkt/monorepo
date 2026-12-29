plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.habittrack.composition"
}

dependencies {
    implementation(projects.samples.habittrack.feature.habitDetail)
    implementation(projects.samples.habittrack.feature.habitForm)
    implementation(projects.samples.habittrack.feature.habitList)
    implementation(projects.samples.habittrack.feature.progress)
    implementation(projects.samples.habittrack.feature.settings)
    implementation(projects.samples.habittrack.feature.timer)
    implementation(projects.samples.habittrack.feature.today)

    implementation(libs.androidx.datastore.preferences)
}
