plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.app"
}

dependencies {
    api(projects.samples.habit.domain)
    api(projects.samples.habit.feature.addHabit)
    api(projects.samples.habit.feature.analytics)
    api(projects.samples.habit.feature.habitList)
    api(projects.samples.habit.feature.quickHabits)
    api(projects.samples.habit.feature.settings)

    implementation(projects.samples.habit.data)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.mvi.android)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
