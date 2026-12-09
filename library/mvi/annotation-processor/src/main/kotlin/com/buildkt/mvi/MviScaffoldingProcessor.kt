package com.buildkt.mvi

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.ksp.toClassName

// Helper data class to hold nav argument info
internal data class NavArgumentInfo(val name: String, val typeName: TypeName)

internal data class MviScreenConfig(
    val uiStateDeclaration: KSClassDeclaration,
    val intentDeclaration: KSClassDeclaration,
    val requiresInitialState: Boolean,
    val generateNavigation: Boolean,
)

/**
 * The core Symbol Processor for the BuildKt MVI framework.
 *
 * This processor scans for `@MviScreen` and `@MviSideEffects` annotations and generates the
 * infrastructure required to run the MVI loop on Android.
 */
class MviScaffoldingProcessor(codeGenerator: CodeGenerator, private val logger: KSPLogger) : SymbolProcessor {

    private val scanner = MviScanner(logger)
    private val generator = MviGenerator(codeGenerator, logger)

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val paneSymbols = resolver.getSymbolsWithAnnotation(MviScreen::class.qualifiedName!!)
        val (validPaneSymbols, invalidPaneSymbols) = paneSymbols.partition { it.validate() }

        val sideEffectsSymbols = resolver.getSymbolsWithAnnotation("com.buildkt.mvi.MviSideEffects")
        val reducerSymbols = resolver.getSymbolsWithAnnotation(MviReducer::class.qualifiedName!!)

        validPaneSymbols
            .filterIsInstance<KSFunctionDeclaration>()
            .forEach { paneFunction ->
                try {
                    processPane(paneFunction, sideEffectsSymbols, reducerSymbols)
                } catch (e: Exception) {
                    logger.error(
                        "Failed to process @MviScreen on ${paneFunction.simpleName.asString()}: ${e.stackTraceToString()}",
                        paneFunction
                    )
                }
            }

        return invalidPaneSymbols
    }

    private fun processPane(
        paneFunction: KSFunctionDeclaration,
        sideEffectsSymbols: Sequence<KSAnnotated>,
        reducerSymbols: Sequence<KSAnnotated>
    ) {
        val mviConfig = scanner.getMviDeclarationsFromAnnotation(paneFunction)
        val uiStateDeclaration = mviConfig.uiStateDeclaration
        val intentDeclaration = mviConfig.intentDeclaration

        scanner.validatePaneFunction(paneFunction, uiStateDeclaration, intentDeclaration)

        val relevantIntents = scanner.collectAllIntentClasses(intentDeclaration)
        val navArguments = scanner.findNavArguments(paneFunction)
        val reducer = scanner
            .findReducer(reducerSymbols, paneFunction, uiStateDeclaration, intentDeclaration)
            ?.let { MemberName(it.packageName.asString(), it.simpleName.asString()) }
        if (reducer == null) {
            logger.warn(
                "No @MviReducer for '${paneFunction.simpleName.asString()}': the generated default reducer ignores " +
                    "every intent, so set 'reducer' wherever the screen is wired.",
                paneFunction
            )
        }

        val sideEffectMapClassName = generator.generateSideEffectMapInterface(
            mviConfig.requiresInitialState,
            paneFunction,
            uiStateDeclaration,
            intentDeclaration,
            relevantIntents
        )

        val sideEffectBuilderClassName = generator.generateSideEffectBuilderClass(
            paneFunction,
            uiStateDeclaration,
            intentDeclaration,
            relevantIntents
        )

        val dslSideEffectMapClassName = generator.generateSideEffectMapClass(
            mviConfig.requiresInitialState,
            paneFunction,
            uiStateDeclaration,
            intentDeclaration,
            relevantIntents
        )

        val configClassName = generator.generateConfigClass(
            paneFunction,
            uiStateDeclaration,
            intentDeclaration,
            sideEffectBuilderClassName,
            dslSideEffectMapClassName,
            relevantIntents,
            mviConfig.requiresInitialState,
            reducer
        )

        val sideEffectsImplementation = scanner.findSideEffectsImplementation(
            sideEffectsSymbols,
            uiStateDeclaration
        )

        var entryPointClassName: ClassName? = null
        if (sideEffectsImplementation != null) {
            entryPointClassName = generator.generateMviHiltModule(
                paneFunction,
                sideEffectMapClassName,
                sideEffectsImplementation.toClassName()
            )
        }

        val (viewModelClassName, factoryClassName) = generator.generateViewModel(
            paneFunction,
            uiStateDeclaration,
            intentDeclaration,
            sideEffectMapClassName,
            configClassName,
            reducer
        )

        if (mviConfig.generateNavigation) {
            generator.generateNavigationForPane(
                paneFunction,
                viewModelClassName,
                factoryClassName,
                configClassName,
                entryPointClassName,
                uiStateDeclaration,
                intentDeclaration,
                navArguments,
                mviConfig.requiresInitialState
            )
        }
    }
}
