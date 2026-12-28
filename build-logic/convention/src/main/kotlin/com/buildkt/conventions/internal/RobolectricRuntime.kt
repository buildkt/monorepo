package com.buildkt.conventions.internal

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.newInstance
import org.gradle.kotlin.dsl.register
import org.gradle.process.CommandLineArgumentProvider
import org.gradle.work.DisableCachingByDefault

private const val ROBOLECTRIC_GROUP = "org.robolectric"

/**
 * The `org.robolectric:android-all-instrumented` version of each SDK level the tests run on.
 *
 * Robolectric hard-codes these versions (`DefaultSdkProvider`), so update them together with the `robolectric` version,
 * and add an entry before using a new SDK level in `@Config(sdk = ...)`. A version missing here fails the test with
 * "no artifacts found for org.robolectric:android-all-instrumented:<version>", which names the one to add.
 */
private val androidAllVersions = mapOf(
    33 to "13-robolectric-9030017-i7", // The generated @Preview screenshot tests (Roborazzi's default)
    36 to "16-robolectric-13921718-i7", // Handwritten tests
)

/**
 * Resolves Robolectric's Android runtime jars through Gradle, for modules with Robolectric among their
 * [testDependencies] (`androidHostTestImplementation` in a multiplatform module). Pass the result to
 * [useRobolectricRuntime] for each test task.
 *
 * By default, each test JVM downloads the jars from Maven Central itself, outside Gradle's cache and retries, which
 * fails now and then when many modules' tests start at once.
 */
internal fun Project.registerRobolectricRuntime(
    testDependencies: String = "testImplementation",
): TaskProvider<RobolectricRuntimeTask> {
    // One configuration per SDK level: in a single one, Gradle would keep only the newest version of the module
    val androidAll = androidAllVersions.map { (sdk, version) ->
        configurations.create("robolectricAndroidAll$sdk") {
            description = "Robolectric's Android runtime for SDK $sdk."
            isCanBeConsumed = false
            isCanBeResolved = true
            isTransitive = false
            dependencies.addAllLater(
                provider {
                    val usesRobolectric = configurations.getByName(testDependencies).allDependencies
                        .any { it.group == ROBOLECTRIC_GROUP }
                    if (usesRobolectric) {
                        listOf(project.dependencies.create("$ROBOLECTRIC_GROUP:android-all-instrumented:$version"))
                    } else {
                        emptyList()
                    }
                }
            )
        }
    }

    return tasks.register<RobolectricRuntimeTask>("robolectricRuntime") {
        description = "Lists the Android runtime jars Gradle resolved for Robolectric."
        androidAll.forEach { configuration ->
            jars.from(configuration)
            jarPaths.putAll(
                configuration.incoming.artifacts.resolvedArtifacts.map { artifacts ->
                    artifacts.associate {
                        val module = it.id.componentIdentifier as ModuleComponentIdentifier
                        "${module.group}:${module.module}:${module.version}" to it.file.invariantSeparatorsPath
                    }
                }
            )
        }
        propertiesFile.set(layout.buildDirectory.file("robolectric/robolectric-deps.properties"))
    }
}

/** Makes Robolectric take its Android runtime from [runtime] only, never from the network. */
internal fun Test.useRobolectricRuntime(project: Project, runtime: TaskProvider<RobolectricRuntimeTask>) {
    dependsOn(runtime)
    jvmArgumentProviders.add(
        project.objects.newInstance<RobolectricRuntimeArguments>().apply {
            jars.from(runtime.map { it.jars })
            propertiesFile.set(runtime.flatMap { it.propertiesFile })
        }
    )
}

/**
 * Writes the file Robolectric's `robolectric-deps.properties` system property points to: each jar's Maven coordinates
 * and its path in Gradle's cache. The better known `robolectric.dependency.dir` needs all jars in one folder, which
 * would mean copying them (over 100 MB each) out of the cache.
 */
@DisableCachingByDefault(because = "Writes a small file with this machine's paths")
internal abstract class RobolectricRuntimeTask : DefaultTask() {

    @get:Internal
    abstract val jars: ConfigurableFileCollection

    @get:Input
    abstract val jarPaths: MapProperty<String, String>

    @get:OutputFile
    abstract val propertiesFile: RegularFileProperty

    @TaskAction
    fun write() {
        propertiesFile.get().asFile.writeText(robolectricDepsProperties(jarPaths.get()))
    }
}

/** [jarPaths] (Maven coordinates to file path) in the format `java.util.Properties` reads. */
internal fun robolectricDepsProperties(jarPaths: Map<String, String>): String =
    jarPaths.toSortedMap()
        .map { (coordinates, path) -> "${coordinates.escaped()}=${path.escaped()}\n" }
        .joinToString(separator = "")

private fun String.escaped() = map { char ->
    when {
        char in ":= #!\\" -> "\\$char"
        // Properties are read as ISO-8859-1, so anything else (in a user name, say) needs a Unicode escape
        char.code !in 0x20..0x7E -> "\\u%04x".format(char.code)
        else -> char.toString()
    }
}.joinToString(separator = "")

/** The jars' content is the test task's input, not their paths, so test results stay cacheable across machines. */
internal abstract class RobolectricRuntimeArguments : CommandLineArgumentProvider {

    @get:Classpath
    abstract val jars: ConfigurableFileCollection

    @get:Internal
    abstract val propertiesFile: RegularFileProperty

    override fun asArguments() = listOf("-Drobolectric-deps.properties=${propertiesFile.get().asFile.path}")
}
