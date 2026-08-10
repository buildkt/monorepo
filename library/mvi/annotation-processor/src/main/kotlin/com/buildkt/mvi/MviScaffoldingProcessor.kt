package com.buildkt.mvi

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.Modifier as KspModifier
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FLOAT
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.asClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo
import java.util.Locale

class MviScaffoldingProcessor(private val codeGenerator: CodeGenerator, private val logger: KSPLogger) :
    SymbolProcessor {
    // Helper data class to hold nav argument info
    private data class NavArgumentInfo(val name: String, val typeName: TypeName)

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val paneSymbols = resolver.getSymbolsWithAnnotation(MviScreen::class.qualifiedName!!)
        val (validPaneSymbols, invalidPaneSymbols) = paneSymbols.partition { it.validate() }

        val sideEffectsSymbols = resolver.getSymbolsWithAnnotation("com.buildkt.mvi.MviSideEffects")

        validPaneSymbols
            .filterIsInstance<KSFunctionDeclaration>()
            .forEach { paneFunction ->
                try {
                    val mviConfig = getMviDeclarationsFromAnnotation(paneFunction)
                    val uiStateDeclaration = mviConfig.uiStateDeclaration
                    val intentDeclaration = mviConfig.intentDeclaration

                    validatePaneFunction(paneFunction, uiStateDeclaration, intentDeclaration)

                    val relevantIntents = collectAllIntentClasses(intentDeclaration)

                    val navArguments = findNavArguments(paneFunction)
                    val sideEffectMapClassName =
                        generateSideEffectMapInterface(
                            mviConfig.requiresInitialState,
                            paneFunction,
                            uiStateDeclaration,
                            intentDeclaration,
                            relevantIntents
                        )

                    val sideEffectBuilderClassName =
                        generateSideEffectBuilderClass(
                            paneFunction,
                            uiStateDeclaration,
                            intentDeclaration,
                            relevantIntents
                        )

                    val dslSideEffectMapClassName =
                        generateSideEffectMapClass(
                            mviConfig.requiresInitialState,
                            paneFunction,
                            uiStateDeclaration,
                            intentDeclaration,
                            relevantIntents
                        )

                    val configClassName =
                        generateConfigClass(
                            paneFunction,
                            uiStateDeclaration,
                            intentDeclaration,
                            sideEffectBuilderClassName,
                            dslSideEffectMapClassName,
                            relevantIntents,
                            mviConfig.requiresInitialState
                        )

                    // Find the class annotated with @MviSideEffects for this screen's state
                    val sideEffectsImplementation = sideEffectsSymbols
                        .filterIsInstance<KSClassDeclaration>()
                        .find { classDecl ->
                            classDecl.annotations.any { annotation ->
                                val annotationName = annotation.annotationType.resolve().declaration.qualifiedName?.asString()
                                val isMviSideEffects = annotationName == "com.buildkt.mvi.MviSideEffects" || annotationName == MviSideEffects::class.qualifiedName

                                if (!isMviSideEffects) return@any false

                                val uiStateArg = annotation.arguments.find { it.name?.asString() == "uiState" }
                                    ?: annotation.arguments.firstOrNull()

                                (uiStateArg?.value as? KSType)?.declaration?.qualifiedName?.asString() == uiStateDeclaration.qualifiedName?.asString()
                            }
                        }

                    var entryPointClassName: ClassName? = null
                    if (sideEffectsImplementation != null) {
                        entryPointClassName = generateMviHiltModule(
                            paneFunction,
                            sideEffectMapClassName,
                            sideEffectsImplementation.toClassName()
                        )
                    }

                    val (viewModelClassName, factoryClassName) = generateViewModel(
                        paneFunction,
                        uiStateDeclaration,
                        intentDeclaration,
                        sideEffectMapClassName,
                        configClassName
                    )

                    if (mviConfig.generateNavigation) {
                        generateNavigationForPane(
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
                } catch (e: Exception) {
                    logger.error(
                        "Failed to process @MviScreen on ${paneFunction.simpleName.asString()}: ${e.stackTraceToString()}",
                        paneFunction
                    )
                }
            }

        return invalidPaneSymbols
    }

    private fun collectAllIntentClasses(rootIntent: KSClassDeclaration): List<KSClassDeclaration> {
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

    private fun findNavArguments(paneFunction: KSFunctionDeclaration): List<NavArgumentInfo> {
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

    private data class MviScreenConfig(
        val uiStateDeclaration: KSClassDeclaration,
        val intentDeclaration: KSClassDeclaration,
        val requiresInitialState: Boolean,
        val generateNavigation: Boolean,
    )

    private fun getMviDeclarationsFromAnnotation(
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

    private fun validatePaneFunction(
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

        // Validate 'uiEvents' parameter
        val uiEventsParam = parameters["uiEvents"]
        val expectedUiEventsType = MEMBER_FLOW.parameterizedBy(MEMBER_UI_EVENT)
        if (uiEventsParam == null) {
            // It's optional, so we just warn the user.
            logger.warn(
                "Function '$functionName' annotated with @MviScreen does not have a 'uiEvents' parameter. One-shot UI events will not be collected.",
                paneFunction
            )
        } else if (uiEventsParam.type.toTypeName() != expectedUiEventsType) {
            logger.error(
                "Parameter 'uiEvents' in '$functionName' is of the wrong type. Expected: $expectedUiEventsType, Found: ${uiEventsParam.type.toTypeName()}",
                uiEventsParam
            )
        }
    }

    private fun generateSideEffectMapInterface(
        requiresInitialState: Boolean,
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        annotatedIntents: List<KSClassDeclaration>
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val sideEffectsRouterClassName = ClassName(packageName, "${baseName}SideEffectMap")

        val uiStateTypeName = uiStateDeclaration.toClassName()
        val intentTypeName = intentDeclaration.toClassName()
        val isUiStateConstructible = isConstructible(uiStateDeclaration)

        if (!requiresInitialState && !isUiStateConstructible) {
            logger.warn(
                "UI State '${uiStateDeclaration.simpleName.asString()}' is not constructible. " +
                    "You should either set 'requiresInitialState = true' in @MviScreen or " +
                    "ensure you provide an initial state in the 'config' block of the generated navigation function.",
                paneFunction
            )
        }
        val sideEffectInterface = MEMBER_SIDE_EFFECT.parameterizedBy(
            uiStateTypeName,
            intentTypeName
        )

        val fileBuilder = FileSpec.builder(
            sideEffectsRouterClassName.packageName,
            sideEffectsRouterClassName.simpleName
        )
        val interfaceBuilder =
            TypeSpec
                .classBuilder(sideEffectsRouterClassName)
                .addModifiers(KModifier.ABSTRACT)
                .addSuperinterface(
                    superinterface = MEMBER_SIDE_EFFECT_MAP.parameterizedBy(
                        uiStateTypeName,
                        intentTypeName
                    )
                )

        val getFunctionBody =
            FunSpec
                .builder("get")
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("intent", intentTypeName)
                .returns(sideEffectInterface.copy(nullable = true))
                .beginControlFlow("return when (intent)")

        val nullableSideEffectInterface = sideEffectInterface.copy(nullable = true)
        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            interfaceBuilder.addProperty(
                PropertySpec
                    .builder(propName, nullableSideEffectInterface)
                    .addModifiers(KModifier.OPEN)
                    .initializer("null")
                    .build()
            )
            getFunctionBody.addStatement("is %T -> %L", intentClass.toClassName(), propName)
        }

        getFunctionBody.addStatement("else -> null").endControlFlow()
        interfaceBuilder.addFunction(getFunctionBody.build())

        fileBuilder.addType(
            interfaceBuilder.build()
        ).build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return sideEffectsRouterClassName
    }

    private fun generateSideEffectBuilderClass(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        annotatedIntents: List<KSClassDeclaration>
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val builderClassName = ClassName(packageName, "${baseName}SideEffectBuilder")

        val sideEffectInterface = MEMBER_SIDE_EFFECT.parameterizedBy(
            uiStateDeclaration.toClassName(),
            intentDeclaration.toClassName()
        )

        val classBuilder = TypeSpec.classBuilder(builderClassName)
        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            classBuilder.addProperty(
                PropertySpec
                    .builder(propName, sideEffectInterface.copy(nullable = true))
                    .mutable(mutable = true)
                    .initializer("null")
                    .build()
            )
        }

        FileSpec
            .builder(packageName, builderClassName.simpleName)
            .addType(classBuilder.build())
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return builderClassName
    }

    private fun generateSideEffectMapClass(
        requiresInitialState: Boolean,
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        annotatedIntents: List<KSClassDeclaration>
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val sideEffectsRouterClassName = ClassName(packageName, "${baseName}DslSideEffectMap")

        val uiStateTypeName = uiStateDeclaration.toClassName()
        val intentTypeName = intentDeclaration.toClassName()

        val isUiStateConstructible = isConstructible(uiStateDeclaration)
        if (!requiresInitialState && !isUiStateConstructible) {
            logger.warn(
                "UI State '${uiStateDeclaration.simpleName.asString()}' is not constructible. " +
                    "You should either set 'requiresInitialState = true' in @MviScreen or " +
                    "ensure you provide an initial state in the 'config' block of the generated navigation function.",
                paneFunction
            )
        }
        val sideEffectInterface = MEMBER_SIDE_EFFECT.parameterizedBy(
            uiStateTypeName,
            intentTypeName
        )

        val fileBuilder = FileSpec.builder(
            sideEffectsRouterClassName.packageName,
            sideEffectsRouterClassName.simpleName
        )
        val classBuilder =
            TypeSpec
                .classBuilder(sideEffectsRouterClassName)
                .addSuperinterface(
                    superinterface = MEMBER_SIDE_EFFECT_MAP.parameterizedBy(
                        uiStateTypeName,
                        intentTypeName
                    )
                )

        val constructorBuilder = FunSpec.constructorBuilder()
        val getFunctionBody =
            FunSpec
                .builder("get")
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("intent", intentTypeName)
                .returns(sideEffectInterface.copy(nullable = true))
                .beginControlFlow("return when (intent)")

        val nullableSideEffectInterface = sideEffectInterface.copy(nullable = true)
        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            constructorBuilder.addParameter(
                ParameterSpec
                    .builder(propName, nullableSideEffectInterface)
                    .defaultValue("null")
                    .build()
            )
            classBuilder.addProperty(
                PropertySpec
                    .builder(propName, nullableSideEffectInterface, KModifier.PRIVATE)
                    .initializer(propName)
                    .build()
            )
            getFunctionBody.addStatement("is %T -> %L", intentClass.toClassName(), propName)
        }

        getFunctionBody.addStatement("else -> null").endControlFlow()
        classBuilder.primaryConstructor(constructorBuilder.build())
        classBuilder.addFunction(getFunctionBody.build())

        fileBuilder.addType(
            classBuilder.build()
        ).build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return sideEffectsRouterClassName
    }

    private fun generateConfigClass(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        sideEffectBuilderClassName: ClassName,
        sideEffectMapClassName: ClassName,
        annotatedIntents: List<KSClassDeclaration>,
        requiresInitialState: Boolean
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val configClassName = ClassName(packageName, "${baseName}Config")

        val uiStateTypeName = uiStateDeclaration.toClassName()
        val intentTypeName = intentDeclaration.toClassName()

        val isUiStateConstructible = isConstructible(uiStateDeclaration)
        if (!requiresInitialState && !isUiStateConstructible) {
            logger.warn(
                "UI State '${uiStateDeclaration.simpleName.asString()}' is not constructible. " +
                    "You should either set 'requiresInitialState = true' in @MviScreen or " +
                    "ensure you provide an initial state in the 'config' block of the generated navigation function.",
                paneFunction
            )
        }

        val reducerType = MEMBER_REDUCER.parameterizedBy(uiStateTypeName, intentTypeName)
        val middlewareType = MEMBER_MIDDLEWARE.parameterizedBy(uiStateTypeName, intentTypeName)
        val middlewareListType = ClassName(
            "kotlin.collections",
            "MutableList"
        ).parameterizedBy(middlewareType)

        val sideEffectProperties = annotatedIntents.map { getUniquePropName(it, intentDeclaration) }
        val sideEffectsRouterArgs = sideEffectProperties.joinToString(", ") { "$it = builder.$it" }

        val configClass =
            TypeSpec
                .classBuilder(configClassName)
                .addProperty(
                    PropertySpec
                        .builder("reducer", reducerType)
                        .mutable(true)
                        .initializer("%T { state, _ -> state }", MEMBER_REDUCER) // Default no-op
                        .build()
                ).addProperty(
                    PropertySpec
                        .builder("initialState", uiStateTypeName.copy(nullable = true))
                        .mutable(true)
                        .initializer("null")
                        .build()
                ).addFunction(
                    FunSpec
                        .builder("initialState")
                        .addModifiers(KModifier.PUBLIC)
                        .addParameter("state", uiStateTypeName)
                        .addStatement("this.initialState = state")
                        .build()
                ).addProperty(
                    PropertySpec
                        .builder("middlewares", middlewareListType)
                        .initializer("mutableListOf()")
                        .build()
                ).addFunction(
                    FunSpec
                        .builder("sideEffects")
                        .addParameter(
                            "block",
                            LambdaTypeName.get(
                                receiver = sideEffectBuilderClassName,
                                returnType = UNIT
                            )
                        ).addStatement("val builder = %T()", sideEffectBuilderClassName)
                        .addStatement("builder.block()")
                        .addStatement(
                            "this.dslSideEffects = %T($sideEffectsRouterArgs)",
                            sideEffectMapClassName
                        )
                        .build()
                ).addProperty(
                    PropertySpec
                        .builder(
                            "timeTravelDebugging",
                            ClassName("com.buildkt.mvi", "TimeTravelDebuggerConfig")
                                .parameterizedBy(uiStateTypeName, intentTypeName)
                                .copy(nullable = true)
                        ).mutable(mutable = true)
                        .initializer("null")
                        .build()
                ).addFunction(
                    FunSpec
                        .builder("timeTravelDebugging")
                        .addModifiers(KModifier.PUBLIC)
                        .addParameter(
                            "block",
                            LambdaTypeName.get(
                                receiver =
                                ClassName("com.buildkt.mvi", "TimeTravelDebuggerConfig")
                                    .parameterizedBy(uiStateTypeName, intentTypeName),
                                returnType = UNIT
                            )
                        ).addStatement(
                            "timeTravelDebugging = %T<%T, %T>().apply(block)",
                            ClassName("com.buildkt.mvi", "TimeTravelDebuggerConfig"),
                            uiStateTypeName,
                            intentTypeName
                        ).addStatement(
                            "timeTravelDebugging?.createMiddleware()?.let { middleware -> middlewares += middleware }"
                        )
                        .build()
                ).addProperty(
                    PropertySpec
                        .builder("dslSideEffects", sideEffectMapClassName, KModifier.PRIVATE)
                        .mutable(mutable = true)
                        .addModifiers(KModifier.LATEINIT)
                        .build()
                ).addFunction(
                    FunSpec
                        .builder("getSideEffects")
                        .returns(sideEffectMapClassName.copy(nullable = true))
                        .addStatement("return if (::dslSideEffects.isInitialized) dslSideEffects else null")
                        .build()
                ).build()

        FileSpec
            .builder(packageName, configClassName.simpleName)
            .addType(configClass)
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return configClassName
    }

    private fun generateViewModel(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        sideEffectMapClassName: ClassName,
        configClassName: ClassName
    ): Pair<ClassName, ClassName> {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val viewModelName = paneName.replace("Pane", "ViewModel")
        val viewModelClassName = ClassName(packageName, viewModelName)

        val uiState = uiStateDeclaration.toClassName()
        val intent = intentDeclaration.toClassName()

        val middlewareListType = List::class.asClassName().parameterizedBy(
            MEMBER_MIDDLEWARE.parameterizedBy(uiState, intent)
        )
        val reducerType = MEMBER_REDUCER.parameterizedBy(uiState, intent)

        val androidViewModelClassName =
            ClassName("com.buildkt.mvi.android", "ViewModel")
                .parameterizedBy(uiState, intent)

        val viewModelClass =
            TypeSpec
                .classBuilder(viewModelClassName)
                .addModifiers(KModifier.PUBLIC)
                .superclass(androidViewModelClassName)
                .primaryConstructor(
                    FunSpec
                        .constructorBuilder()
                        .addParameter("initialState", uiState)
                        .addParameter("reducer", reducerType)
                        .addParameter("sideEffects", MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent))
                        .addParameter("middlewares", middlewareListType)
                        .build()
                ).addSuperclassConstructorParameter("initialState = initialState")
                .addSuperclassConstructorParameter("reducer = reducer")
                .addSuperclassConstructorParameter("sideEffects = sideEffects")
                .addSuperclassConstructorParameter("middlewares = middlewares")
                .build()

        val factoryClassName = ClassName(packageName, "${viewModelName}Factory")

        val factoryClass =
            TypeSpec
                .classBuilder(factoryClassName)
                .addModifiers(KModifier.PUBLIC)
                .addSuperinterface(superinterface = MEMBER_VIEW_MODEL_PROVIDER_FACTORY)
                .primaryConstructor(
                    FunSpec
                        .constructorBuilder()
                        .addParameter("initialState", uiState)
                        .addParameter("reducer", reducerType)
                        .addParameter("sideEffects", MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent))
                        .addParameter("middlewares", middlewareListType)
                        .build()
                ).addProperty(
                    PropertySpec.builder(
                        "initialState",
                        uiState,
                        KModifier.PRIVATE
                    ).initializer("initialState").build()
                )
                .addProperty(
                    PropertySpec.builder(
                        "reducer",
                        reducerType,
                        KModifier.PRIVATE
                    ).initializer("reducer").build()
                )
                .addProperty(
                    PropertySpec.builder(
                        "sideEffects",
                        MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent),
                        KModifier.PRIVATE
                    ).initializer("sideEffects").build()
                ).addProperty(
                    PropertySpec.builder(
                        "middlewares",
                        middlewareListType,
                        KModifier.PRIVATE
                    ).initializer("middlewares").build()
                )
                .addFunction(
                    FunSpec
                        .builder("create")
                        .addModifiers(KModifier.OVERRIDE)
                        .addTypeVariable(
                            TypeVariableName(
                                "T",
                                ClassName("androidx.lifecycle", "ViewModel")
                            )
                        ).addParameter(
                            "modelClass",
                            Class::class.asClassName().parameterizedBy(TypeVariableName("T"))
                        )
                        .returns(TypeVariableName("T"))
                        .addStatement(
                            "return %T(initialState = initialState, reducer = reducer, sideEffects = sideEffects, middlewares = middlewares) as T",
                            viewModelClassName,
                        ).build()
                ).build()

        FileSpec
            .builder(packageName, viewModelName)
            .addImport("androidx.lifecycle", "ViewModelProvider")
            .addImport("com.buildkt.mvi", "Reducer")
            .addImport("com.buildkt.mvi", "SideEffectMap")
            .addImport("com.buildkt.mvi.android", "NavigationEvent")
            .addImport("com.buildkt.mvi.android", "UiEvent")
            .addImport("java.lang", "Class")
            .addImport("androidx.lifecycle", "ViewModel")
            .addType(viewModelClass)
            .addType(factoryClass)
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return Pair(viewModelClassName, factoryClassName)
    }

    private fun generateMviHiltModule(
        paneFunction: KSFunctionDeclaration,
        interfaceClassName: ClassName,
        implementationClassName: ClassName
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val moduleClassName = ClassName(packageName, "${baseName}MviModule")
        val entryPointClassName = ClassName(packageName, "${baseName}EntryPoint")

        val moduleSpec = TypeSpec.classBuilder(moduleClassName)
            .addModifiers(KModifier.ABSTRACT)
            .addAnnotation(ClassName("dagger", "Module"))
            .addAnnotation(
                AnnotationSpec.builder(ClassName("dagger.hilt", "InstallIn"))
                    .addMember("%T::class", ClassName("dagger.hilt.components", "SingletonComponent"))
                    .build()
            )
            .addFunction(
                FunSpec.builder("bindSideEffectMap")
                    .addModifiers(KModifier.ABSTRACT)
                    .addAnnotation(ClassName("dagger", "Binds"))
                    .addParameter("impl", implementationClassName)
                    .returns(interfaceClassName)
                    .build()
            )
            .build()

        val entryPointSpec = TypeSpec.interfaceBuilder(entryPointClassName)
            .addAnnotation(ClassName("dagger.hilt", "EntryPoint"))
            .addAnnotation(
                AnnotationSpec.builder(ClassName("dagger.hilt", "InstallIn"))
                    .addMember("%T::class", ClassName("dagger.hilt.components", "SingletonComponent"))
                    .build()
            )
            .addFunction(
                FunSpec.builder("get${baseName}SideEffectMap")
                    .returns(interfaceClassName)
                    .addModifiers(KModifier.ABSTRACT)
                    .build()
            )
            .build()

        FileSpec.builder(packageName, moduleClassName.simpleName)
            .addType(moduleSpec)
            .addType(entryPointSpec)
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return entryPointClassName
    }

    private fun generateNavigationForPane(
        paneFunction: KSFunctionDeclaration,
        viewModelClassName: ClassName,
        factoryClassName: ClassName,
        configClassName: ClassName,
        entryPointClassName: ClassName?,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        navArguments: List<NavArgumentInfo>,
        requiresInitialState: Boolean
    ) {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val baseName = paneName.removeSuffix("Pane")
        val navFunName = paneName.replaceFirstChar { it.lowercase(Locale.getDefault()) }

        val fileBuilder =
            FileSpec
                .builder(packageName, "${paneName}Navigation")
                .addImport("androidx.compose.foundation.layout", "padding")
                .addImport("androidx.compose.ui.unit", "dp")
                .addImport("androidx.compose.runtime", "getValue", "collectAsState")
                .addImport("androidx.compose.foundation.layout", "Box")
                .addImport("androidx.compose.foundation.layout", "fillMaxSize")
                .addImport("androidx.compose.ui", "Alignment", "Modifier")
                .addImport("androidx.compose.ui.platform", "LocalContext")
                .addImport("androidx.lifecycle", "viewModelScope")
                .addImport("androidx.lifecycle.viewmodel.compose", "viewModel")
                .addImport("androidx.navigation", "NavBackStackEntry")
                .addImport("androidx.navigation.compose", "composable")
                .addImport("dagger.hilt.android", "EntryPointAccessors")
                .addImport("com.buildkt.mvi", "SideEffectMap")
                .addImport("com.buildkt.mvi.android", "CollectNavigationEvents")
                .addImport("com.buildkt.mvi.android", "CollectUiEvents")
                .addImport("com.buildkt.mvi.android", "NavigationEvent")
                .addImport("com.buildkt.mvi.android", "TimeTravelOverlay")
                .addImport("com.buildkt.mvi.android", "UiEvent")
                .addImport("kotlinx.coroutines", "launch")

        val uiStateTypeName = uiStateDeclaration.toClassName()
        val intentTypeName = intentDeclaration.toClassName()

        val isUiStateConstructible = isConstructible(uiStateDeclaration)
        if (!requiresInitialState && !isUiStateConstructible) {
            logger.warn(
                "UI State '${uiStateDeclaration.simpleName.asString()}' is not constructible. " +
                    "You should either set 'requiresInitialState = true' in @MviScreen or " +
                    "ensure you provide an initial state in the 'config' block of the generated navigation function.",
                paneFunction
            )
        }

        val navFunBuilder =
            FunSpec
                .builder(navFunName)
                .receiver(MEMBER_NAV_GRAPH_BUILDER)
                .addParameter("navController", MEMBER_NAV_CONTROLLER)
                .addParameter("route", String::class)

        if (requiresInitialState) {
            navFunBuilder.addParameter("initialState", uiStateTypeName)
        }

        navFunBuilder.addParameter(
            "config",
            LambdaTypeName.get(
                receiver = configClassName,
                returnType = UNIT
            )
        )

        val argumentExtractionBlock =
            navArguments.joinToString("\n") { navArg ->
                val name = navArg.name
                val typeName = navArg.typeName
                val isNullable = typeName.isNullable
                val nonNullTypeName = typeName.copy(nullable = false)
                val basePath = "val $name = backStackEntry.arguments?.getString(\"$name\")"

                when (nonNullTypeName) {
                    STRING -> when {
                        isNullable -> basePath
                        else -> """$basePath ?: error("'$name' argument is required")"""
                    }

                    LONG -> if (isNullable) {
                        """val $name = backStackEntry.arguments?.getString("$name")?.toLongOrNull()"""
                    } else {
                        """$basePath?.toLongOrNull() ?: error("'$name' argument must be Long")"""
                    }

                    INT -> if (isNullable) {
                        """val $name = backStackEntry.arguments?.getString("$name")?.toIntOrNull()"""
                    } else {
                        """$basePath?.toIntOrNull() ?: error("'$name' argument must be Int")"""
                    }

                    BOOLEAN -> if (isNullable) {
                        """val $name = backStackEntry.arguments?.getString("$name")?.toBoolean()"""
                    } else {
                        """$basePath?.toBoolean() ?: error("'$name' argument must be Boolean")"""
                    }

                    FLOAT -> if (isNullable) {
                        """val $name = backStackEntry.arguments?.getString("$name")?.toFloatOrNull()"""
                    } else {
                        """$basePath?.toFloatOrNull() ?: error("'$name' argument must be Float")"""
                    }

                    else -> {
                        if (!isNullable) {
                            logger.warn(
                                "Unsupported NavArgument type '$typeName' for '$name'. Mapping as Parcelable."
                            )
                        }
                        if (isNullable) {
                            """val $name: $typeName = backStackEntry.arguments?.getParcelable("$name")"""
                        } else {
                            """val $name: $typeName = backStackEntry.arguments?.getParcelable("$name")!!"""
                        }
                    }
                }
            }

        val composableArgs = mutableListOf<String>()
        composableArgs.add("state = state")
        composableArgs.add("onIntent = viewModel::onIntent")

        val hasUiEventsParam = paneFunction.parameters.any { it.name?.asString() == "uiEvents" }
        if (hasUiEventsParam) {
            composableArgs.add("uiEvents = viewModel.uiEvents")
        }

        paneFunction.parameters.forEach { param ->
            if (param.type.toTypeName() == MEMBER_SAVED_STATE_HANDLE) {
                composableArgs.add("${param.name?.asString()} = backStackEntry.savedStateHandle")
            }
        }

        navArguments.forEach { navArg ->
            val argName = navArg.name
            composableArgs.add("$argName = $argName")
        }
        val composableArgsString = composableArgs.joinToString(separator = ",\n        ")

        val paneFunctionName = paneFunction.simpleName.asString()

        val snackbarHostStateProperty = uiStateDeclaration.getAllProperties().find {
            it.type.toTypeName() == MEMBER_SNACKBAR_HOST_STATE
        }?.simpleName?.asString()

        val collectUiEventsCode = if (snackbarHostStateProperty != null) {
            "\n|   CollectUiEvents(viewModel.uiEvents, state.$snackbarHostStateProperty)"
        } else {
            ""
        }

        val initialStateCode = if (requiresInitialState) {
            "val resolvedInitialState = config.initialState ?: initialState"
        } else if (isUiStateConstructible) {
            "val resolvedInitialState = config.initialState ?: %T()"
        } else {
            "val resolvedInitialState = config.initialState ?: error(\"Initial state for %T must be provided via the 'config' block because it is not constructible (e.g., it is a sealed class or interface).\")"
        }

        val hiltSideEffectsCode = if (entryPointClassName != null) {
            """
            |   val entryPoint = EntryPointAccessors.fromApplication(LocalContext.current, %T::class.java)
            |   val hiltSideEffects = entryPoint.get${baseName}SideEffectMap()
            """.trimMargin()
        } else {
            "   val hiltSideEffects = SideEffectMap<%T,%T> { null }"
        }

        val codeTemplate = """
            |composable(route = route) { backStackEntry ->
            |   val config = %T().apply(config)
            |$hiltSideEffectsCode
            |   val dslSideEffects = config.getSideEffects()
            |   val combinedSideEffects = SideEffectMap<%T,%T> { intent -> dslSideEffects?.get(intent) ?: hiltSideEffects.get(intent) ?: noOpSideEffect() }
            |
            |   $initialStateCode
            |   val viewModel: %T = viewModel(factory = %T(initialState = resolvedInitialState, reducer = config.reducer, sideEffects = combinedSideEffects, middlewares = config.middlewares))
            |   val state by viewModel.uiState.collectAsState()
            |
            |   CollectNavigationEvents(viewModel, navController)$collectUiEventsCode
            |
            |   $argumentExtractionBlock
            |
            |   Box(modifier = Modifier.fillMaxSize()) {
            |       $paneFunctionName(
            |            $composableArgsString
            |       )
            |
            |       if (config.timeTravelDebugging?.enableTimeTravelOverlayUi == true) {
            |           viewModel.getTimeTravelDebugger()?.let { timeTravelDebugger ->
            |               val stateHistoryStorage = config.timeTravelDebugging?.stateHistoryStorage
            |               Box(
            |                   modifier = Modifier.fillMaxSize()
            |               ) {
            |                   TimeTravelOverlay(
            |                       timeTravelDebugger = timeTravelDebugger,
            |                       modifier = Modifier.padding(16.dp).align(Alignment.BottomStart),
            |                       saveHistory = { history -> viewModel.viewModelScope.launch { stateHistoryStorage?.saveHistory(history) } }
            |                   )
            |               }
            |           }
            |       }
            |   }
            |}
        """.trimMargin()

        val args = mutableListOf<Any>()
        args.add(configClassName) // 1. %T for config initialization

        // 2. Arguments for hiltSideEffectsCode
        if (entryPointClassName != null) {
            args.add(entryPointClassName)
        } else {
            args.add(uiStateTypeName)
            args.add(intentTypeName)
        }

        // 3. Arguments for combinedSideEffects
        args.add(uiStateTypeName)
        args.add(intentTypeName)

        // 4. Argument for initialStateCode
        if (!requiresInitialState) {
            args.add(uiStateTypeName)
        }

        // 5. Arguments for viewModel and factory
        args.add(viewModelClassName)
        args.add(factoryClassName)

        navFunBuilder.addCode(codeTemplate, *args.toTypedArray())

        fileBuilder
            .addFunction(navFunBuilder.build())
            .addImport("com.buildkt.mvi", "noOpSideEffect")
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    private fun isConstructible(declaration: KSClassDeclaration): Boolean {
        val isAbstract = declaration.modifiers.contains(KspModifier.ABSTRACT) ||
            declaration.modifiers.contains(KspModifier.SEALED)
        if (isAbstract) return false
        if (declaration.classKind != ClassKind.CLASS) return false

        val constructors = declaration.declarations
            .filterIsInstance<KSFunctionDeclaration>()
            .filter { it.simpleName.asString() == "<init>" }
            .toList()

        if (constructors.isEmpty()) return true

        return constructors.any { constructor ->
            val isAccessible = !constructor.modifiers.contains(KspModifier.PRIVATE) &&
                !constructor.modifiers.contains(KspModifier.PROTECTED)

            isAccessible && constructor.parameters.all { it.hasDefault }
        }
    }

    private fun getUniquePropName(
        intentClass: KSClassDeclaration,
        rootIntent: KSClassDeclaration
    ): String {
        val nameParts = mutableListOf<String>()
        var current: KSClassDeclaration? = intentClass
        while (current != null && current != rootIntent) {
            nameParts.add(current.simpleName.asString())
            current = current.parentDeclaration as? KSClassDeclaration
        }
        return nameParts
            .reversed()
            .joinToString(separator = "")
            .replaceFirstChar { it.lowercase(Locale.getDefault()) }
    }

    companion object {
        val MEMBER_FLOW = ClassName("kotlinx.coroutines.flow", "Flow")
        val MEMBER_MIDDLEWARE = ClassName("com.buildkt.mvi", "Middleware")

        val MEMBER_NAV_CONTROLLER = ClassName("androidx.navigation", "NavController")
        val MEMBER_NAV_GRAPH_BUILDER = ClassName("androidx.navigation", "NavGraphBuilder")
        val MEMBER_REDUCER = ClassName("com.buildkt.mvi", "Reducer")

        val MEMBER_SAVED_STATE_HANDLE = ClassName("androidx.lifecycle", "SavedStateHandle")
        val MEMBER_SIDE_EFFECT = ClassName("com.buildkt.mvi", "SideEffect")
        val MEMBER_SIDE_EFFECT_MAP = ClassName("com.buildkt.mvi", "SideEffectMap")
        val MEMBER_SNACKBAR_HOST_STATE = ClassName("androidx.compose.material3", "SnackbarHostState")
        val MEMBER_UI_EVENT = ClassName("com.buildkt.mvi.android", "UiEvent")
        val MEMBER_VIEW_MODEL_PROVIDER_FACTORY =
            ClassName("androidx.lifecycle", "ViewModelProvider", "Factory")
    }
}
