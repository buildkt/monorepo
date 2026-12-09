plugins {
    alias(libs.plugins.convention.kotlin.library)
    alias(libs.plugins.convention.publishing)
}

dependencies {
    implementation(projects.library.mvi.annotation)
    implementation(libs.ksp.poet)
    implementation(libs.ksp.symbol.processing.api)
    testImplementation(libs.bundles.test.unit)
    testImplementation(libs.kotlin.compile.testing.ksp)
    // So the test sources' Reducer resolves, as @MviReducer matching needs its type
    testImplementation(projects.library.mvi.core)
}

mavenPublishing {
    pom {
        name = "MVI Annotation Processor"
        description =
            "The KSP (Kotlin Symbol Processing) annotation processor that generates MVI boilerplate for the buildkt MVI framework."
    }
}

tasks.test {
    // `-PupdateSnapshots` rewrites the generator snapshots; see MviGeneratorSnapshotTest.
    systemProperty("mvi.updateSnapshots", providers.gradleProperty("updateSnapshots").isPresent)
}
