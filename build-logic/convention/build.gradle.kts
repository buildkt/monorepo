plugins {
    `kotlin-dsl`
    kotlin("jvm") version libs.versions.kotlin
}

dependencies {
    implementation(libs.android.tools.build.gradle)
    implementation(libs.android.kotlin.gradle.plugin)
    implementation(libs.compose.multiplatform.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.maven.publish.plugin)
    implementation(libs.roborazzi.plugin.lib)
    implementation(libs.room.gradle.plugin)
    implementation(libs.dependency.analysis.gradle.plugin)

    testImplementation(libs.kotlin.test.junit5)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.convention.android.application.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidApplicationPlugin"
        }
        register("androidComposition") {
            id = libs.plugins.convention.android.composition.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidCompositionPlugin"
        }
        register("androidData") {
            id = libs.plugins.convention.android.data.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidDataPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.convention.android.feature.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidFeaturePlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.convention.android.library.get().pluginId
            implementationClass = "com.buildkt.conventions.AndroidLibraryPlugin"
        }
        register("backendApplication") {
            id = libs.plugins.convention.backend.application.get().pluginId
            implementationClass = "com.buildkt.conventions.BackendApplicationPlugin"
        }
        register("backendLibrary") {
            id = libs.plugins.convention.backend.library.get().pluginId
            implementationClass = "com.buildkt.conventions.BackendLibraryPlugin"
        }
        register("desktopApplication") {
            id = libs.plugins.convention.desktop.application.get().pluginId
            implementationClass = "com.buildkt.conventions.DesktopApplicationPlugin"
        }
        register("kmpComposeLibrary") {
            id = libs.plugins.convention.kmp.compose.library.get().pluginId
            implementationClass = "com.buildkt.conventions.KmpComposeLibraryPlugin"
        }
        register("kmpFeature") {
            id = libs.plugins.convention.kmp.feature.get().pluginId
            implementationClass = "com.buildkt.conventions.KmpFeaturePlugin"
        }
        register("kmpData") {
            id = libs.plugins.convention.kmp.data.get().pluginId
            implementationClass = "com.buildkt.conventions.KmpDataPlugin"
        }
        register("kotlinLibrary") {
            id = "convention.kotlin.library"
            implementationClass = "com.buildkt.conventions.KotlinLibraryPlugin"
        }
        register("moduleGraph") {
            id = libs.plugins.convention.module.graph.get().pluginId
            implementationClass = "com.buildkt.conventions.ModuleGraphPlugin"
        }
        register("publishing") {
            id = libs.plugins.convention.publishing.get().pluginId
            implementationClass = "com.buildkt.conventions.PublishingPlugin"
        }
    }
}
