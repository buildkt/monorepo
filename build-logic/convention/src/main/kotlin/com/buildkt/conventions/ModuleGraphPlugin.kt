package com.buildkt.conventions

import com.buildkt.conventions.internal.MODULE_GRAPH_USAGE
import com.buildkt.conventions.internal.ModuleGraphRenderer
import com.buildkt.conventions.internal.ProjectEdge
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.attributes.Usage
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.work.DisableCachingByDefault

/**
 * Root project only: renders the sample apps' module graph into the root README.
 *
 * - `./gradlew generateModuleGraph` rewrites the graph between the README's module graph markers.
 * - `./gradlew checkModuleGraph` fails if the README graph is out of date (run in CI).
 *
 * Both run every module's `assertModuleGraph` first, so the graph only ever shows allowed edges.
 */
class ModuleGraphPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        check(this == rootProject) { "convention.module.graph is for the root project only." }

        val modules = configurations.dependencyScope("moduleGraph")
        val moduleGraph = configurations.resolvable("moduleGraphClasspath") {
            extendsFrom(modules.get())
            attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(MODULE_GRAPH_USAGE)) }
        }
        // Every module with a build file applies a convention plugin, and so publishes its edges.
        subprojects
            .filter { it.projectDir.resolve("build.gradle.kts").isFile }
            .forEach { dependencies.add(modules.name, dependencies.project(mapOf("path" to it.path))) }

        val readme = layout.projectDirectory.file("README.md")

        tasks.register<GenerateModuleGraphTask>("generateModuleGraph") {
            group = "documentation"
            description = "Writes the sample apps' module graph into README.md."
            edgeFiles.from(moduleGraph)
            this.readme.set(readme)
        }
        tasks.register<CheckModuleGraphTask>("checkModuleGraph") {
            group = "verification"
            description = "Fails if the module graph in README.md is out of date."
            edgeFiles.from(moduleGraph)
            this.readme.set(readme)
        }
        Unit
    }
}

@DisableCachingByDefault(because = "Edits README.md in place")
abstract class ModuleGraphTask : DefaultTask() {

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val edgeFiles: ConfigurableFileCollection

    protected fun renderedReadme(current: String): String {
        val edgesByModule = edgeFiles.files.associate { file ->
            val lines = file.readLines().filter { it.isNotBlank() }
            val path = lines.first().removePrefix("# ").trim()
            path to lines.drop(1).map(ProjectEdge::parse)
        }
        return ModuleGraphRenderer.replaceSection(current, ModuleGraphRenderer.mermaid(edgesByModule))
    }
}

@DisableCachingByDefault(because = "Edits README.md in place")
abstract class GenerateModuleGraphTask : ModuleGraphTask() {

    @get:Internal
    abstract val readme: RegularFileProperty

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun generate() {
        val file = readme.get().asFile
        val updated = renderedReadme(file.readText())
        if (updated != file.readText()) file.writeText(updated)
    }
}

@DisableCachingByDefault(because = "Cheap comparison")
abstract class CheckModuleGraphTask : ModuleGraphTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val readme: RegularFileProperty

    @TaskAction
    fun verify() {
        val current = readme.get().asFile.readText()
        if (renderedReadme(current) != current) {
            throw GradleException(
                "The module graph in README.md is out of date. Run ./gradlew generateModuleGraph and commit the result.",
            )
        }
    }
}
