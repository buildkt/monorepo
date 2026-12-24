package com.buildkt.detekt

import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.LightVirtualFile
import dev.detekt.api.Rule
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.toPath
import kotlin.test.assertEquals
import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
import org.jetbrains.kotlin.analysis.api.components.KaDiagnosticCheckerFilter
import org.jetbrains.kotlin.analysis.api.components.collectDiagnostics
import org.jetbrains.kotlin.analysis.api.diagnostics.KaSeverity
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.standalone.buildStandaloneAnalysisAPISession
import org.jetbrains.kotlin.analysis.project.structure.builder.buildKtLibraryModule
import org.jetbrains.kotlin.analysis.project.structure.builder.buildKtSdkModule
import org.jetbrains.kotlin.analysis.project.structure.builder.buildKtSourceModule
import org.jetbrains.kotlin.config.LanguageVersionSettingsImpl
import org.jetbrains.kotlin.platform.jvm.JvmPlatforms
import org.jetbrains.kotlin.psi.KtFile

/** The Kotlin standard library's jar, for the code snippets to compile against. */
internal val stdlib: Path = Unit::class.java.protectionDomain.codeSource.location.toURI().toPath()

/** What a rule reported: the source [text] it points at, and its [message]. */
internal data class Report(val text: String, val message: String)

/**
 * Runs the rule on [code] as a file named [fileName], with types resolved against [stubs] and the standard library.
 *
 * Detekt's own `lintWithContext` names every snippet `dummy.kt`, while most of these rules key on the file's name.
 * The snippet must compile: a rule finds nothing in a reference it can't resolve, so a typo would look like a pass.
 */
@OptIn(KaExperimentalApi::class)
internal fun Rule.lint(fileName: String, code: String, vararg stubs: String): List<Report> {
    val disposable = Disposer.newDisposable()
    try {
        val session = buildStandaloneAnalysisAPISession(disposable) {
            buildKtModuleProvider {
                platform = JvmPlatforms.defaultJvmPlatform
                val jdk = buildKtSdkModule {
                    addBinaryRootsFromJdkHome(Path(System.getProperty("java.home")), isJre = true)
                    platform = JvmPlatforms.defaultJvmPlatform
                    libraryName = "jdk"
                }
                val library = buildKtLibraryModule {
                    addBinaryRoot(stdlib)
                    platform = JvmPlatforms.defaultJvmPlatform
                    libraryName = "stdlib"
                }
                addModule(
                    buildKtSourceModule {
                        addRegularDependency(jdk)
                        addRegularDependency(library)
                        addSourceVirtualFile(LightVirtualFile(fileName, code.trimIndent()))
                        stubs.forEachIndexed { index, stub ->
                            addSourceVirtualFile(LightVirtualFile("Stub$index.kt", stub.trimIndent()))
                        }
                        platform = JvmPlatforms.defaultJvmPlatform
                        moduleName = "source"
                    },
                )
            }
        }
        val file = session.modulesWithFiles.values.flatten().filterIsInstance<KtFile>().single { it.name == fileName }
        val errors = analyze(file) {
            file.collectDiagnostics(KaDiagnosticCheckerFilter.ONLY_COMMON_CHECKERS)
                .filter { it.severity == KaSeverity.ERROR }
                .map { it.defaultMessage }
        }
        assertEquals(emptyList(), errors, "The snippet doesn't compile")
        // Read the source text now: it is gone once the session is disposed
        return visitFile(file, LanguageVersionSettingsImpl.DEFAULT).map { Report(it.entity.ktElement.text, it.message) }
    } finally {
        Disposer.dispose(disposable)
    }
}

/** The source text each report points at, in order. */
internal val List<Report>.flagged: List<String> get() = map { it.text }
