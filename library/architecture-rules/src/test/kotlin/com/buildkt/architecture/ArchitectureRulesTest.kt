package com.buildkt.architecture

import java.io.File
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArchitectureRulesTest {

    private val projectRootDir: File by lazy {
        var dir = File(System.getProperty("user.dir") ?: ".")
        while (dir.exists() && !File(dir, "settings.gradle.kts").exists()) {
            dir = dir.parentFile ?: break
        }
        dir
    }

    @Test
    fun `no direct usage of Dispatchers IO or Main in app or feature code`() {
        val violations = mutableListOf<String>()

        val searchDirs = listOf(
            File(projectRootDir, "samples"),
            File(projectRootDir, "library")
        )

        val allowedRelativePaths = listOf(
            "library/coroutines/di",
            "library/coroutines/core",
            "library/mvi/android",
            "library/architecture-rules"
        )

        searchDirs.forEach { root ->
            root.walkTopDown().filter { it.isFile && it.extension == "kt" }.filterNot { file ->
                val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
                allowedRelativePaths.any { relativePath.contains(it) }
            }.forEach { file ->
                val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
                file.useLines { lines ->
                    lines.forEachIndexed { index, line ->
                        val lineNo = index + 1
                        if (line.contains("Dispatchers.IO") || line.contains("Dispatchers.Main")) {
                            violations.add(
                                "$relativePath:$lineNo: Direct use of Dispatcher ($line). Use injected @IoDispatcher or @MainDispatcher instead."
                            )
                        }
                    }
                }
            }
        }

        assertTrue(
            violations.isEmpty(),
            "Found Dispatcher rule violations:\n" + violations.joinToString("\n")
        )
    }

    @Test
    fun `feature Pane composables must remain pure UI without inline IO or withContext`() {
        val violations = mutableListOf<String>()
        val appsDir = File(projectRootDir, "samples")

        appsDir.walkTopDown().filter { it.isFile && it.name.endsWith("Pane.kt") }.forEach { file ->
            val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
            file.useLines { lines ->
                lines.forEachIndexed { index, line ->
                    val lineNo = index + 1
                    if (
                        line.contains(
                            "withContext("
                        ) ||
                        line.contains(
                            "openInputStream"
                        ) ||
                        line.contains(
                            "readBytes()"
                        )
                    ) {
                        violations.add(
                            "$relativePath:$lineNo: Pane contains inline I/O or thread switching ($line). Delegate I/O to SideEffects."
                        )
                    }
                }
            }
        }

        assertTrue(
            violations.isEmpty(),
            "Found Pane purity rule violations:\n" + violations.joinToString("\n")
        )
    }

    @Test
    fun `domain layer must not import android SDK or data layer classes`() {
        val violations = mutableListOf<String>()
        val domainDirs = projectRootDir.walkTopDown()
            .filter { it.isDirectory && it.path.replace('\\', '/').endsWith("/domain/src/main/kotlin") }.toList()

        domainDirs.forEach { domainDir ->
            domainDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
                val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
                file.useLines { lines ->
                    lines.forEachIndexed { index, line ->
                        val lineNo = index + 1
                        val trimmed = line.trim()
                        if (trimmed.startsWith("import android.") && !trimmed.startsWith("import android.annotation")) {
                            violations.add("$relativePath:$lineNo: Domain file imports Android SDK ($trimmed).")
                        }
                        if (trimmed.startsWith(
                                "import "
                            ) &&
                            (
                                trimmed.contains(".data.") || trimmed.endsWith(".data")
                                )
                        ) {
                            violations.add("$relativePath:$lineNo: Domain file imports data layer ($trimmed).")
                        }
                    }
                }
            }
        }

        assertTrue(
            violations.isEmpty(),
            "Found Domain purity rule violations:\n" + violations.joinToString("\n")
        )
    }

    @Test
    fun `feature modules must not import data layer directly`() {
        val violations = mutableListOf<String>()
        val appsDir = File(projectRootDir, "samples")

        appsDir.walkTopDown()
            .filter { it.isDirectory && it.path.replace('\\', '/').contains("/feature/") && it.name == "kotlin" }
            .forEach { featureKotlinDir ->
                featureKotlinDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
                    val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
                    file.useLines { lines ->
                        lines.forEachIndexed { index, line ->
                            val lineNo = index + 1
                            val trimmed = line.trim()
                            if (trimmed.startsWith("import com.buildkt.") && trimmed.contains(".data.")) {
                                violations.add(
                                    "$relativePath:$lineNo: Feature imports data layer directly ($trimmed). Depend on domain repositories instead."
                                )
                            }
                        }
                    }
                }
            }

        assertTrue(
            violations.isEmpty(),
            "Found Feature boundary rule violations:\n" + violations.joinToString("\n")
        )
    }

    @Test
    fun `side effects must not instantiate AppError with hardcoded user strings`() {
        val violations = mutableListOf<String>()
        val appsDir = File(projectRootDir, "samples")

        appsDir.walkTopDown().filter { it.isFile && it.name.endsWith("SideEffects.kt") }.forEach { file ->
            val relativePath = file.relativeTo(projectRootDir).path.replace('\\', '/')
            file.useLines { lines ->
                lines.forEachIndexed { index, line ->
                    val lineNo = index + 1
                    if (line.contains("AppError.Unknown(Exception(\"")) {
                        violations.add(
                            "$relativePath:$lineNo: SideEffects contains hardcoded error string ($line). Extract to strings.xml or typed AppError."
                        )
                    }
                }
            }
        }

        assertTrue(
            violations.isEmpty(),
            "Found hardcoded string violations in SideEffects:\n" + violations.joinToString("\n")
        )
    }
}
