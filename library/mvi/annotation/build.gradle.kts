plugins {
    alias(libs.plugins.convention.kotlin.library)
    alias(libs.plugins.convention.publishing)
}

dependencies {
    testImplementation(libs.bundles.test.unit)
}

mavenPublishing {
    pom {
        name = "MVI Annotation Library"
        description =
            "Provides the KSP annotations (@MviScreen, @NavArgument) for the buildkt MVI framework's code generation engine."
    }
}
