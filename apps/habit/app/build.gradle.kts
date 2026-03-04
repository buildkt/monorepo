plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.buildkt.habit.app"
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.apps.habit.data)
    api(projects.apps.habit.domain)
    api(projects.apps.habit.feature.addHabit)
    api(projects.apps.habit.feature.analytics)
    api(projects.apps.habit.feature.habitList)
    api(projects.apps.habit.feature.quickHabits)
    api(projects.apps.habit.feature.settings)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.room.runtime)

    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
