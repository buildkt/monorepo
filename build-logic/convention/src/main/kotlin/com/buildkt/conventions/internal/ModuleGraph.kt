package com.buildkt.conventions.internal

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.attributes.Usage
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register

internal const val ASSERT_MODULE_GRAPH_TASK = "assertModuleGraph"
internal const val MODULE_GRAPH_USAGE = "buildkt-module-graph"
internal const val MODULE_GRAPH_ELEMENTS = "moduleGraphElements"
internal const val DEPENDENCY_ANALYSIS_PLUGIN = "com.autonomousapps.dependency-analysis"

/**
 * Registers `assertModuleGraph`, which fails if this module declares a project dependency that breaks the layer
 * rules in [ModuleGraphRules]. It runs as part of `check`.
 *
 * Each module checks only its own dependencies, so the check needs no cross-project configuration. The edges it
 * verified are published as the `moduleGraphElements` variant, which the root `generateModuleGraph` task collects.
 *
 * It also applies the Dependency Analysis Gradle Plugin, so the root `buildHealth` task covers this module.
 */
internal fun Project.configureModuleGraph() {
    pluginManager.apply(DEPENDENCY_ANALYSIS_PLUGIN)

    val modulePath = path
    val assert = tasks.register<AssertModuleGraphTask>(ASSERT_MODULE_GRAPH_TASK) {
        group = "verification"
        description = "Checks that this module's project dependencies follow the layer rules."
        projectPath.set(modulePath)
        edges.set(
            provider {
                configurations.flatMap { configuration ->
                    configuration.dependencies.withType(ProjectDependency::class.java).map { dependency ->
                        ProjectEdge(configuration.name, dependency.path).serialize()
                    }
                }.toSet()
            },
        )
        edgesFile.set(layout.buildDirectory.file("module-graph/edges.txt"))
    }

    pluginManager.withPlugin("base") {
        tasks.named("check") { dependsOn(assert) }
    }

    configurations.consumable(MODULE_GRAPH_ELEMENTS) {
        attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(MODULE_GRAPH_USAGE)) }
        outgoing.artifact(assert.flatMap { it.edgesFile })
    }
}

@CacheableTask
internal abstract class AssertModuleGraphTask : DefaultTask() {

    @get:Input
    abstract val projectPath: Property<String>

    /** Serialized [ProjectEdge]s: every project dependency declared in any configuration of the module. */
    @get:Input
    abstract val edges: SetProperty<String>

    @get:OutputFile
    abstract val edgesFile: RegularFileProperty

    @TaskAction
    fun assertLayers() {
        val path = projectPath.get()
        val declared = edges.get().map(ProjectEdge::parse)
        val violations = ModuleGraphRules.violations(path, declared)
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Module graph rule broken in $path:\n" + violations.joinToString("\n") { "  - $it" } +
                    "\nSee build-logic/README.md#module-graph for the rules.",
            )
        }
        edgesFile.get().asFile.writeText(
            (listOf("# $path") + declared.map(ProjectEdge::serialize).sorted()).joinToString("\n", postfix = "\n"),
        )
    }
}
