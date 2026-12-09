package com.buildkt.conventions.internal

/** Which modules a change affects: all of them, or a set of module paths (possibly none). */
internal sealed interface Affected {

    /** A change to the build itself (build logic, the version catalog, root build files): everything is affected. */
    data class All(val because: String) : Affected

    data class Modules(val paths: Set<String>) : Affected
}

/**
 * Maps changed files to the modules they affect, from the module graph `assertModuleGraph` publishes.
 *
 * A changed file belongs to the module whose directory most closely contains it. That module is affected, and so is
 * every module that depends on it, directly or not, in any configuration (`testImplementation` and `ksp` included):
 * its build or its tests could change with it. A file under no module (docs, the root README) affects nothing, except
 * the files that make up the build itself ([BUILD_FILES]), which affect everything.
 */
internal object AffectedModules {

    /**
     * Repository paths (`/`-separated, relative to the root) whose change affects every module: a prefix ending in `/`
     * matches the files under it, anything else matches exactly.
     */
    val BUILD_FILES = listOf(
        "build-logic/",
        "gradle/",
        "build.gradle.kts",
        "settings.gradle.kts",
        "gradle.properties",
        "gradlew",
        "gradlew.bat",
        ".github/workflows/build.yml",
    )

    /**
     * @param changedFiles Repository paths of the changed files.
     * @param moduleDirs Every module's path (`:samples:pricetrack:data`) to its directory, relative to the root.
     * @param dependencies Every module's path to the paths of the modules it depends on.
     */
    fun compute(
        changedFiles: Collection<String>,
        moduleDirs: Map<String, String>,
        dependencies: Map<String, Collection<String>>,
    ): Affected {
        val files = changedFiles.map { it.replace('\\', '/').trimStart('/') }.filter { it.isNotBlank() }

        files.firstOrNull(::isBuildFile)?.let { return Affected.All(because = it) }

        val dirs = moduleDirs.mapValues { (_, dir) -> dir.replace('\\', '/').trim('/') + "/" }
        val changed = files.mapNotNull { file ->
            dirs.filterValues { dir -> file.startsWith(dir) }.maxByOrNull { (_, dir) -> dir.length }?.key
        }.toSet()

        return Affected.Modules(changed + dependentsOf(changed, dependencies))
    }

    private fun isBuildFile(file: String) =
        BUILD_FILES.any { if (it.endsWith("/")) file.startsWith(it) else file == it }

    /** Every module that depends on one of [modules], directly or through others. */
    private fun dependentsOf(modules: Set<String>, dependencies: Map<String, Collection<String>>): Set<String> {
        val dependents = mutableMapOf<String, MutableSet<String>>()
        dependencies.forEach { (module, targets) ->
            targets.forEach { target -> dependents.getOrPut(target) { mutableSetOf() } += module }
        }

        val found = mutableSetOf<String>()
        val queue = ArrayDeque(modules)
        while (queue.isNotEmpty()) {
            dependents[queue.removeFirst()].orEmpty().filter(found::add).forEach(queue::addLast)
        }
        return found
    }
}
