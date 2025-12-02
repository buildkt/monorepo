package com.buildkt.conventions

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.options.Option
import org.gradle.kotlin.dsl.register

class CreateNewFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.tasks.register<CreateNewFeatureTask>("createNewFeature")
    }
}

abstract class CreateNewFeatureTask : DefaultTask() {

    private lateinit var featureName: String
    private var featurePath: String = "feature"

    @Option(
        option = "featureName",
        description = "Define the base used for taking the screenshots, if null uses the current one."
    )
    open fun setFeatureName(featureName: String) {
        this.featureName = featureName
    }

    @Option(
        option = "featurePath",
        description = "Define the base used for taking the screenshots, if null uses the current one."
    )
    open fun setFeaturePath(featurePath: String) {
        if (featurePath.isNotBlank()) {
            this.featurePath = featurePath
        }
    }

    init {
        group = "features"
        description = "Creates a new feature module from the 'template' module."
    }

    @TaskAction
    fun createFeature() {
        val templateDir = project.rootProject.projectDir.resolve("feature/template")
        val featureDir = project.rootProject.projectDir.resolve("$featurePath/$featureName")

        if (featureDir.exists()) {
            error("Module directory '$featurePath/$featureName' already exists.")
        }
        if (!templateDir.exists()) {
            error("Template module 'feature/template/presentation' not found.")
        }

        project.logger.lifecycle("Creating new module: '$featureName' at path '$featurePath'")

        // Step 1: Copy template directory
        project.copy {
            from(templateDir)
            into(featureDir)
        }
        project.logger.lifecycle("-> Copied template to $featurePath/$featureName")

        // Step 2: Update build.gradle.kts
        val buildGradleFile = featureDir.resolve("build.gradle.kts")
        var content = buildGradleFile.readText()
        val newNamespace = "com.buildkt.feature.$featureName"
        content = content.replace("com.buildkt.feature.featureName", newNamespace)
        buildGradleFile.writeText(content)
        project.logger.lifecycle("-> Updated namespace and roborazzi packages to '$newNamespace'")

        // Step 3: Update source package name (directory structure)
        val templatePackageDir = featureDir.resolve("src/main/kotlin/com/buildkt/feature/featureName")
        if (templatePackageDir.exists()) {
            // Create the new path structure, e.g., src/main/kotlin/com/buildkt/feature/login
            val newPackageDir = templatePackageDir.resolve(featureName)
            templatePackageDir.renameTo(newPackageDir)

            // Clean up old empty parent directories
            featureDir.resolve("src/main/kotlin/com/buildkt/feature").deleteRecursively()
            project.logger.lifecycle("-> Renamed source package directory")
        }

        // Step 4: Add the new module to settings.gradle.kts
        val settingsFile = project.rootProject.projectDir.resolve("settings.gradle.kts")
        // Construct the module path dynamically, e.g., :feature:login:presentation or :apps:showcase-delivery:presentation
        val modulePath = ":$featurePath:$featureName"
        settingsFile.appendText("\ninclude(\"$modulePath\")\n")
        project.logger.lifecycle("-> Added '$modulePath' to settings.gradle.kts")

        project.logger.lifecycle("✅ Successfully created module '$featureName'. Please sync your project.")
    }
}
