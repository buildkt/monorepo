plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    testImplementation(libs.bundles.test.unit)
}

// The rules scan the Kotlin sources of other modules. Declare them as task inputs so Gradle
// re-runs the rules whenever those sources change, instead of reporting the task as
// UP-TO-DATE or restoring a stale result from the build cache.
tasks.withType<Test>().configureEach {
    listOf("samples", "library").forEach { dir ->
        inputs.files(
            fileTree(rootDir.resolve(dir)) {
                include("**/*.kt")
                exclude("**/build/**")
            }
        )
            .withPropertyName("architectureSources-$dir")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }
}
