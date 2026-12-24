package com.buildkt.conventions.internal

/**
 * The layers of the monorepo and which layers each one may depend on.
 *
 * A module's layer comes from its path, so the rules hold no matter which plugin or build file adds a dependency:
 *
 * | Path | Layer |
 * |------|-------|
 * | `:samples:<app>:app` | [APP] |
 * | `:samples:<app>:composition` | [COMPOSITION] |
 * | `:samples:<app>:desktop` | [COMPOSITION] (the desktop app is its own composition root and entry point) |
 * | `:samples:<app>:feature:<screen>` | [FEATURE] |
 * | `:samples:<app>:data` | [DATA] |
 * | `:samples:<app>:domain` | [DOMAIN] |
 * | `:samples:<app>:api-contract` | [API_CONTRACT] |
 * | `:samples:<app>:server` | [SERVER] |
 * | `:library:backend:…` | [BACKEND_LIBRARY] |
 * | `:library:…` | [LIBRARY] |
 *
 * Sample layers may only depend on modules of the same app. The backend (the server and the backend libraries) and
 * the Android modules share nothing but the app's API contract.
 */
internal enum class Layer(val label: String) {
    APP("app"),
    COMPOSITION("composition"),
    FEATURE("feature"),
    DATA("data"),
    DOMAIN("domain"),
    API_CONTRACT("api-contract"),
    SERVER("server"),
    LIBRARY("library"),
    BACKEND_LIBRARY("backend library"),
    ;

    val allowedDependencies: Set<Layer>
        get() = when (this) {
            APP -> setOf(COMPOSITION, LIBRARY)
            COMPOSITION -> setOf(FEATURE, DATA, DOMAIN, LIBRARY)
            FEATURE -> setOf(DOMAIN, LIBRARY)
            DATA -> setOf(DOMAIN, API_CONTRACT, LIBRARY)
            DOMAIN -> setOf(LIBRARY)
            API_CONTRACT -> emptySet()
            SERVER -> setOf(API_CONTRACT, BACKEND_LIBRARY)
            LIBRARY -> setOf(LIBRARY)
            BACKEND_LIBRARY -> setOf(BACKEND_LIBRARY)
        }
}

/** A declared dependency on another project: the configuration it is declared in and the target path. */
internal data class ProjectEdge(val configuration: String, val targetPath: String) {
    fun serialize() = "$configuration $targetPath"

    companion object {
        fun parse(line: String): ProjectEdge {
            val (configuration, targetPath) = line.trim().split(' ', limit = 2)
            return ProjectEdge(configuration, targetPath)
        }
    }
}

internal object ModuleGraphRules {

    fun layerOf(path: String): Layer? {
        val segments = path.removePrefix(":").split(':')
        return when {
            segments.first() == "library" && segments.size > 2 && segments[1] == "backend" -> Layer.BACKEND_LIBRARY
            segments.first() == "library" && segments.size > 1 -> Layer.LIBRARY
            segments.first() != "samples" || segments.size < 3 -> null
            segments.size == 3 -> when (segments[2]) {
                "app" -> Layer.APP
                "composition", "desktop" -> Layer.COMPOSITION
                "data" -> Layer.DATA
                "domain" -> Layer.DOMAIN
                "api-contract" -> Layer.API_CONTRACT
                "server" -> Layer.SERVER
                else -> null
            }
            segments.size == 4 && segments[2] == "feature" -> Layer.FEATURE
            else -> null
        }
    }

    /** The sample app a module belongs to (`:samples:<app>:…`), or `null` for modules outside `samples/`. */
    fun appOf(path: String): String? {
        val segments = path.removePrefix(":").split(':')
        return if (segments.first() == "samples" && segments.size >= 3) segments[1] else null
    }

    /** Every rule [edges] of the module at [path] breaks, as messages that name the fix. Empty if the module is fine. */
    fun violations(path: String, edges: Collection<ProjectEdge>): List<String> {
        val layer = layerOf(path)
            ?: return listOf("$path is in no known layer. ${pathHelp()}")

        return edges
            .filter { it.targetPath != path }
            .sortedWith(compareBy(ProjectEdge::targetPath, ProjectEdge::configuration))
            .mapNotNull { edge -> violation(path, layer, edge) }
    }

    private fun violation(path: String, layer: Layer, edge: ProjectEdge): String? {
        val target = edge.targetPath
        // The architecture lint checks are a build tool every module runs, not code it links against
        if (target == LINT_RULES_PROJECT && edge.configuration == "lintChecks") return null

        val targetLayer = layerOf(target)
            ?: return "$path depends on $target (${edge.configuration}), which is in no known layer. ${pathHelp()}"

        if (targetLayer !in layer.allowedDependencies) {
            val allowed = layer.allowedDependencies.joinToString { it.label }.ifEmpty { "nothing (it is a leaf)" }
            return "$path (${layer.label}) must not depend on $target (${targetLayer.label}) in " +
                "'${edge.configuration}'. A ${layer.label} module may only depend on: $allowed."
        }

        val app = appOf(path)
        val targetApp = appOf(target)
        if (targetApp != null && targetApp != app) {
            return "$path must not depend on $target (${edge.configuration}): sample apps can't depend on each other."
        }
        return null
    }

    private fun pathHelp() =
        "Put modules under :library:<name>, :library:backend:<name> or " +
            ":samples:<app>:{app,composition,desktop,data,domain,api-contract,server,feature:<screen>}."
}
