plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.habittrack.composition"
}

dependencies {
    implementation(projects.samples.habittrack.feature.today)
}
