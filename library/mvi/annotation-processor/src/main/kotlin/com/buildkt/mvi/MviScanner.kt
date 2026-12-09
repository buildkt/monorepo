package com.buildkt.mvi

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.Modifier as KspModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName

internal class MviScanner(private val logger: KSPLogger) {

    fun collectAllIntentClasses(rootIntent: KSClassDeclaration): List<KSClassDeclaration> {
        if (!rootIntent.modifiers.contains(KspModifier.SEALED)) {
            logger.warn(
                "Intent '${rootIntent.simpleName.asString()}' is not sealed; side effect DSL will be empty.",
                rootIntent
            )
            return emptyList()
        }

        val result = mutableListOf<KSClassDeclaration>()

        fun collect(sealedClass: KSClassDeclaration) {
            sealedClass.getSealedSubclasses().forEach { subclass ->
                if (subclass.modifiers.contains(KspModifier.SEALED)) {
                    collect(subclass)
                } else {
                    result.add(subclass)
                }
            }
        }

        collect(rootIntent)
        return result
    }

    fun findNavArguments(paneFunction: KSFunctionDeclaration): List<NavArgumentInfo> {
        val navArgumentAnnotationName = NavArgument::class.qualifiedName!!

        return paneFunction.parameters
            .filter { param ->
                param.annotations.any {
                    it.annotationType
                        .resolve()
                        .declaration.qualifiedName
                        ?.asString() ==
                        navArgumentAnnotationName
                }
            }.map { param ->
                NavArgumentInfo(
                    name = param.name!!.asString(),
                    typeName = param.type.toTypeName()
                )
            }.toList()
    }

    fun getMviDeclarationsFromAnnotation(
        paneFunction: KSFunctionDeclaration
    ): MviScreenConfig {
        val annotation = paneFunction.annotations.first {
            it.shortName.asString() ==
                MviScreen::class.simpleName
        }
        val uiStateArgument = annotation.arguments.first { it.name?.asString() == "uiState" }
        val intentArgument = annotation.arguments.first { it.name?.asString() == "intent" }
        val requiresInitialStateArgument = annotation.arguments.find { it.name?.asString() == "requiresInitialState" }
        val generateNavigationArgument = annotation.arguments.find { it.name?.asString() == "generateNavigation" }

        val uiStateType = uiStateArgument.value as KSType
        val intentType = intentArgument.value as KSType
        val requiresInitialState = (requiresInitialStateArgument?.value as? Boolean) ?: false
        val generateNavigation = (generateNavigationArgument?.value as? Boolean) ?: true

        return MviScreenConfig(
            uiStateDeclaration = uiStateType.declaration as KSClassDeclaration,
            intentDeclaration = intentType.declaration as KSClassDeclaration,
            requiresInitialState = requiresInitialState,
            generateNavigation = generateNavigation,
        )
    }

    fun validatePaneFunction(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration
    ) {
        val functionName = paneFunction.simpleName.asString()
        val parameters = paneFunction.parameters.associateBy { it.name!!.asString() }

        val expectedStateTypeName = uiStateDeclaration.toClassName()
        val expectedIntentTypeName = intentDeclaration.toClassName()

        // Validate 'state' parameter
        val stateParam = parameters["state"]
        if (stateParam == null) {
            logger.error(
                "Function '$functionName' annotated with @MviScreen must have a 'state' parameter.",
                paneFunction
            )
        } else if (stateParam.type.toTypeName() != expectedStateTypeName) {
            logger.error(
                "Parameter 'state' in '$functionName' is of the wrong type. Expected: $expectedStateTypeName, Found: ${stateParam.type.toTypeName()}",
                stateParam
            )
        }

        // Validate 'onIntent' parameter
        val onIntentParam = parameters["onIntent"]
        val expectedOnIntentType = LambdaTypeName.get(
            parameters = arrayOf(expectedIntentTypeName),
            returnType = UNIT
        )

        if (onIntentParam == null) {
            logger.error(
                "Function '$functionName' annotated with @MviScreen must have an 'onIntent' parameter.",
                paneFunction
            )
        } else if (onIntentParam.type.toTypeName() != expectedOnIntentType) {
            logger.error(
                "Parameter 'onIntent' in '$functionName' is of the wrong type. Expected: $expectedOnIntentType, Found: ${onIntentParam.type.toTypeName()}",
                onIntentParam
            )
        }
    }

    /**
     * The top-level `@MviReducer` property typed `Reducer<UiState, Intent>` for this screen, or `null` when there's
     * none. More than one for the same screen, or one that isn't a top-level property, is an error.
     */
    fun findReducer(
        reducerSymbols: Sequence<KSAnnotated>,
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration
    ): KSPropertyDeclaration? {
        val expectedTypes = listOf(uiStateDeclaration, intentDeclaration).map { it.qualifiedName?.asString() }

        val matches = reducerSymbols
            .filterIsInstance<KSPropertyDeclaration>()
            .filter { property ->
                val type = property.type.resolve()
                type.declaration.qualifiedName?.asString() == MviReducerNames.REDUCER &&
                    type.arguments.map { it.type?.resolve()?.declaration?.qualifiedName?.asString() } == expectedTypes
            }.toList()

        matches.filter { it.parentDeclaration != null }.forEach { property ->
            logger.error("@MviReducer '${property.simpleName.asString()}' must be a top-level property.", property)
        }
        if (matches.size > 1) {
            logger.error(
                "More than one @MviReducer for '${paneFunction.simpleName.asString()}': " +
                    matches.joinToString { it.simpleName.asString() },
                paneFunction
            )
        }
        return matches.singleOrNull()?.takeIf { it.parentDeclaration == null }
    }

    fun findSideEffectsImplementation(
        sideEffectsSymbols: Sequence<KSAnnotated>,
        uiStateDeclaration: KSClassDeclaration
    ): KSClassDeclaration? {
        return sideEffectsSymbols
            .filterIsInstance<KSClassDeclaration>()
            .find { classDecl ->
                classDecl.annotations.any { annotation ->
                    val annotationName = annotation.annotationType.resolve().declaration.qualifiedName?.asString()
                    val isMviSideEffects =
                        annotationName == "com.buildkt.mvi.MviSideEffects" ||
                            annotationName == MviSideEffects::class.qualifiedName

                    if (!isMviSideEffects) return@any false

                    val uiStateArg = annotation.arguments.find { it.name?.asString() == "uiState" }
                        ?: annotation.arguments.firstOrNull()

                    (uiStateArg?.value as? KSType)?.declaration?.qualifiedName?.asString() ==
                        uiStateDeclaration.qualifiedName?.asString()
                }
            }
    }
}

/** Qualified names the scanner matches reducers against. */
internal object MviReducerNames {
    const val REDUCER = "com.buildkt.mvi.Reducer"
}
