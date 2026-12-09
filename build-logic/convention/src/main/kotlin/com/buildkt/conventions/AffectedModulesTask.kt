package com.buildkt.conventions

import com.buildkt.conventions.internal.Affected
import com.buildkt.conventions.internal.AffectedModules
import com.buildkt.conventions.internal.ProjectEdge
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import org.gradle.work.DisableCachingByDefault

/**
 * Writes the modules affected by the changes since [baseRef] to [outputFile]: `ALL` on its first line when the build
 * itself changed, otherwise one module path per line (none when only docs changed). CI's PR runs read it to check only
 * those modules; see `.github/scripts/affected-gradle.sh`.
 *
 * "Changes" are everything between the merge base with [baseRef] and the working tree, untracked files included, so
 * it works the same on a CI checkout and locally before committing.
 */
@DisableCachingByDefault(because = "Depends on the git working tree, which isn't a declared input")
abstract class AffectedModulesTask : DefaultTask() {

    /** The ref to compare with, such as `origin/main`. Set with `-PaffectedBase=…`. */
    @get:Input
    abstract val baseRef: Property<String>

    /** Every module's path to its directory, relative to [repositoryDir]. */
    @get:Input
    abstract val moduleDirs: MapProperty<String, String>

    /** The modules' published dependency edges (see `assertModuleGraph`). */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val edgeFiles: ConfigurableFileCollection

    @get:Internal
    abstract val repositoryDir: DirectoryProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @get:Inject
    protected abstract val exec: ExecOperations

    init {
        // The result depends on git, so it's never up to date
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun computeAffected() {
        val mergeBase = git("merge-base", baseRef.get(), "HEAD").single()
        val changedFiles = git("diff", "--name-only", mergeBase) + git("ls-files", "--others", "--exclude-standard")

        val affected = AffectedModules.compute(changedFiles, moduleDirs.get(), dependencies())

        val lines = when (affected) {
            is Affected.All -> listOf("ALL")
            is Affected.Modules -> affected.paths.sorted()
        }
        outputFile.get().asFile.writeText(lines.joinToString(separator = "\n", postfix = "\n"))

        when (affected) {
            is Affected.All -> logger.lifecycle("Affected: every module (${affected.because} changed)")
            is Affected.Modules -> logger.lifecycle(
                "Affected: ${affected.paths.size} of ${moduleDirs.get().size} modules, from ${changedFiles.size} " +
                    "changed files since $mergeBase" + affected.paths.sorted().joinToString("") { "\n  $it" },
            )
        }
    }

    private fun dependencies(): Map<String, List<String>> = edgeFiles.files.associate { file ->
        val lines = file.readLines().filter { it.isNotBlank() }
        lines.first().removePrefix("# ").trim() to lines.drop(1).map { ProjectEdge.parse(it).targetPath }
    }

    private fun git(vararg args: String): List<String> {
        val output = ByteArrayOutputStream()
        exec.exec {
            workingDir = repositoryDir.get().asFile
            commandLine(listOf("git") + args)
            standardOutput = output
        }
        return output.toString(Charsets.UTF_8).lines().map { it.trim() }.filter { it.isNotEmpty() }
    }
}
