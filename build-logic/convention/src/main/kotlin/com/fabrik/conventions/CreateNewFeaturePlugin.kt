package com.fabrik.conventions

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register
import kotlin.text.replaceFirstChar

class CreateNewFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) {
        // Register the custom task with the root project.
        project.tasks.register<CreateNewFeatureTask>("createNewFeature")
    }
}

abstract class CreateNewFeatureTask : DefaultTask() {

    @get:Input
    abstract val featureName: Property<String>

    init {
        group = "fabrik"
        description = "Creates a new feature module from the 'template' module."
    }

    @TaskAction
    fun createFeature() {
        val name = featureName.get()
        val capitalizedName = name.replaceFirstChar { it.uppercase() }
        val templateDir = project.rootProject.projectDir.resolve("feature/template/presentation")
        val featureDir = project.rootProject.projectDir.resolve("feature/$name")
        val newPresentationDir = featureDir.resolve("presentation")

        if (featureDir.exists()) {
            error("Feature module 'feature/$name' already exists.")
        }
        if (!templateDir.exists()) {
            error("Template module 'feature/template/presentation' not found.")
        }

        project.logger.lifecycle("Creating new feature module: '$name'")

        // Step 1: Copy template directory
        project.copy {
            from(templateDir)
            into(newPresentationDir)
        }
        project.logger.lifecycle("-> Copied template to feature/$name/presentation")

        // Step 2: Update build.gradle.kts
        val buildGradleFile = newPresentationDir.resolve("build.gradle.kts")
        var content = buildGradleFile.readText()
        content = content.replace("com.fabrik.feature.featureName", "com.fabrik.feature.$name")
        buildGradleFile.writeText(content)
        project.logger.lifecycle("-> Updated namespace and roborazzi packages in build.gradle.kts")

        // Bonus Step 3: Update source package name (directory structure)
        val templatePackageDir = newPresentationDir.resolve("src/main/kotlin/com/fabrik/feature/featureName")
        if (templatePackageDir.exists()) {
            val newPackageDir = newPresentationDir.resolve("src/main/kotlin/com/fabrik/feature/$name")
            templatePackageDir.renameTo(newPackageDir)
            // Clean up old empty parent directories if any
            newPresentationDir.resolve("src/main/kotlin/com/fabrik/feature").delete()
            project.logger.lifecycle("-> Renamed source package directory")
        }

        // Bonus: Also add the new module to settings.gradle.kts
        val settingsFile = project.rootProject.projectDir.resolve("settings.gradle.kts")
        settingsFile.appendText("\ninclude(\":feature:$name:presentation\")\n")
        project.logger.lifecycle("-> Added ':feature:$name:presentation' to settings.gradle.kts")

        project.logger.lifecycle("✅ Successfully created feature '$name'. Please sync your project.")
    }
}
