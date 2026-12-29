package com.buildkt.conventions

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

/**
 * Generates `BuildConfig`, which AGP only does for Android modules, with a constant for each of [stringFields].
 * Without any, it generates nothing.
 */
@CacheableTask
abstract class GenerateBuildConfigTask : DefaultTask() {

    @get:Input
    @get:Optional
    abstract val packageName: Property<String>

    @get:Input
    abstract val stringFields: MapProperty<String, String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val directory = outputDirectory.get().asFile
        directory.deleteRecursively()
        directory.mkdirs()
        val fields = stringFields.get()
        if (fields.isNotEmpty()) {
            directory.resolve("BuildConfig.kt").writeText(buildConfigSource(packageName.get(), fields))
        }
    }
}

internal fun buildConfigSource(packageName: String, stringFields: Map<String, String>): String = buildString {
    appendLine("package $packageName")
    appendLine()
    appendLine("internal object BuildConfig {")
    stringFields.toSortedMap().forEach { (name, value) ->
        appendLine("    const val $name: String = \"${value.escaped()}\"")
    }
    appendLine("}")
}

private fun String.escaped(): String =
    replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$").replace("\n", "\\n").replace("\r", "\\r")
