plugins {
    `kotlin-dsl`
    kotlin("jvm") version libs.versions.kotlin
}

dependencies {
    implementation(libs.android.tools.build.gradle)
    implementation(libs.android.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = libs.plugins.convention.android.library.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidLibraryPlugin"
        }

        register("createNewFeature") {
            id = libs.plugins.convention.create.feature.get().pluginId
            implementationClass = "com.buildkt.conventions.CreateNewFeaturePlugin"
        }
    }
}
