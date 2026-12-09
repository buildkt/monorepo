package com.buildkt.mvi

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.Modifier as KspModifier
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
import com.squareup.kotlinpoet.MemberName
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

internal class MviGenerator(private val codeGenerator: CodeGenerator, private val logger: KSPLogger) {

    fun generateSideEffectMapInterface(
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
            intentTypeName,
            MEMBER_NAVIGATION_EVENT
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
                        intentTypeName,
                        MEMBER_NAVIGATION_EVENT
                    )
                )

        val getFunctionBody =
            FunSpec
                .builder("get")
                .addAnnotation(
                    AnnotationSpec.builder(Suppress::class)
                        .addMember("%S", "REDUNDANT_ELSE_IN_WHEN")
                        .build()
                )
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("intent", intentTypeName)
                .returns(sideEffectInterface.copy(nullable = true))
                .beginControlFlow("return when (intent)")

        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            interfaceBuilder.addProperty(
                PropertySpec
                    .builder(propName, intentSideEffectType(uiStateTypeName, intentClass, intentTypeName))
                    .addModifiers(KModifier.OPEN)
                    .initializer("null")
                    .build()
            )
            getFunctionBody.addStatement(
                "is %T -> %L?.%M(intent)",
                intentClass.toClassName(),
                propName,
                MEMBER_BOUND_TO
            )
        }

        getFunctionBody.addStatement("else -> null").endControlFlow()
        interfaceBuilder.addFunction(getFunctionBody.build())

        fileBuilder.addType(
            interfaceBuilder.build()
        ).build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return sideEffectsRouterClassName
    }

    fun generateSideEffectBuilderClass(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        annotatedIntents: List<KSClassDeclaration>
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val builderClassName = ClassName(packageName, "${baseName}SideEffectBuilder")

        val classBuilder = TypeSpec.classBuilder(builderClassName)
        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            classBuilder.addProperty(
                PropertySpec
                    .builder(
                        propName,
                        intentSideEffectType(
                            uiStateDeclaration.toClassName(),
                            intentClass,
                            intentDeclaration.toClassName()
                        )
                    )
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

    fun generateSideEffectMapClass(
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
            intentTypeName,
            MEMBER_NAVIGATION_EVENT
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
                        intentTypeName,
                        MEMBER_NAVIGATION_EVENT
                    )
                )

        val constructorBuilder = FunSpec.constructorBuilder()
        val getFunctionBody =
            FunSpec
                .builder("get")
                .addAnnotation(
                    AnnotationSpec.builder(Suppress::class)
                        .addMember("%S", "REDUNDANT_ELSE_IN_WHEN")
                        .build()
                )
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("intent", intentTypeName)
                .returns(sideEffectInterface.copy(nullable = true))
                .beginControlFlow("return when (intent)")

        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, intentDeclaration)
            constructorBuilder.addParameter(
                ParameterSpec
                    .builder(propName, intentSideEffectType(uiStateTypeName, intentClass, intentTypeName))
                    .defaultValue("null")
                    .build()
            )
            classBuilder.addProperty(
                PropertySpec
                    .builder(
                        propName,
                        intentSideEffectType(uiStateTypeName, intentClass, intentTypeName),
                        KModifier.PRIVATE
                    )
                    .initializer(propName)
                    .build()
            )
            getFunctionBody.addStatement(
                "is %T -> %L?.%M(intent)",
                intentClass.toClassName(),
                propName,
                MEMBER_BOUND_TO
            )
        }

        getFunctionBody.addStatement("else -> null").endControlFlow()
        classBuilder.primaryConstructor(constructorBuilder.build())
        classBuilder.addFunction(getFunctionBody.build())

        fileBuilder.addType(
            classBuilder.build()
        ).build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return sideEffectsRouterClassName
    }

    fun generateConfigClass(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        sideEffectBuilderClassName: ClassName,
        sideEffectMapClassName: ClassName,
        annotatedIntents: List<KSClassDeclaration>,
        requiresInitialState: Boolean,
        reducer: MemberName?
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
                        .apply {
                            // The feature's @MviReducer, else a no-op the processor has already warned about
                            if (reducer != null) {
                                initializer("%M", reducer)
                            } else {
                                initializer("%T { state, _ -> state }", MEMBER_REDUCER)
                            }
                        }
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

    fun generateViewModel(
        paneFunction: KSFunctionDeclaration,
        uiStateDeclaration: KSClassDeclaration,
        intentDeclaration: KSClassDeclaration,
        sideEffectMapClassName: ClassName,
        configClassName: ClassName,
        reducer: MemberName?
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
                        .addParameter(
                            "sideEffects",
                            MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent, MEMBER_NAVIGATION_EVENT)
                        )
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
                        .addParameter(
                            ParameterSpec
                                .builder("reducer", reducerType)
                                .apply { if (reducer != null) defaultValue("%M", reducer) }
                                .build()
                        )
                        .addParameter(
                            "sideEffects",
                            MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent, MEMBER_NAVIGATION_EVENT)
                        )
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
                        MEMBER_SIDE_EFFECT_MAP.parameterizedBy(uiState, intent, MEMBER_NAVIGATION_EVENT),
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
                        .addAnnotation(
                            AnnotationSpec.builder(Suppress::class)
                                .addMember("%S", "UNCHECKED_CAST")
                                .build()
                        )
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
            .addImport("java.lang", "Class")
            .addImport("androidx.lifecycle", "ViewModel")
            .addType(viewModelClass)
            .addType(factoryClass)
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return Pair(viewModelClassName, factoryClassName)
    }

    fun generateMviHiltModule(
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

    fun generateNavigationForPane(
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
        val routeClassName = ClassName(packageName, "${baseName}Route")

        navArguments
            .filter { it.typeName.copy(nullable = false) !in SUPPORTED_NAV_ARGUMENT_TYPES }
            .forEach { navArg ->
                logger.error(
                    "@NavArgument '${navArg.name}' in '$paneName' has type ${navArg.typeName}; a route argument must " +
                        "be a String, Int, Long, Float or Boolean (nullable or not). Pass an ID and load the rest.",
                    paneFunction,
                )
            }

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
                .addImport("com.buildkt.mvi.android", "NavigationEvent")
                .addImport("com.buildkt.mvi.android", "TimeTravelOverlay")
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
                .addKdoc(
                    "Registers [%L] as the destination for [%T]; navigate to it with that route object.\n",
                    paneName,
                    routeClassName,
                ).addParameter("navController", MEMBER_NAV_CONTROLLER)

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

        // The pane reads its arguments from the typed route; a route without arguments has nothing to read.
        val argumentExtractionBlock = if (navArguments.isEmpty()) "" else "val route = backStackEntry.toRoute<%T>()"
        if (navArguments.isNotEmpty()) fileBuilder.addImport("androidx.navigation", "toRoute")

        val composableArgs = mutableListOf<String>()
        composableArgs.add("state = state")
        composableArgs.add("onIntent = viewModel::onIntent")

        paneFunction.parameters.forEach { param ->
            if (param.type.toTypeName() == MEMBER_SAVED_STATE_HANDLE) {
                composableArgs.add("${param.name?.asString()} = backStackEntry.savedStateHandle")
            }
        }

        navArguments.forEach { navArg ->
            val argName = navArg.name
            composableArgs.add("$argName = route.$argName")
        }

        val streams = streamParameters(paneFunction)
        streams.forEach { composableArgs.add("${it.name} = ${it.name}") }
        val streamEntryPointClassName = ClassName(packageName, "${baseName}StreamEntryPoint")
        val composableArgsString = composableArgs.joinToString(separator = ",\n        ")

        val paneFunctionName = paneFunction.simpleName.asString()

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
            "   val hiltSideEffects = SideEffectMap<%T,%T,NavigationEvent> { null }"
        }

        val codeTemplate = """
            |composable<%T> { backStackEntry ->
            |   val config = %T().apply(config)
            |$hiltSideEffectsCode
            |   val dslSideEffects = config.getSideEffects()
            |   val combinedSideEffects = SideEffectMap<%T,%T,NavigationEvent> { intent -> dslSideEffects?.get(intent) ?: hiltSideEffects.get(intent) ?: noOpSideEffect() }
            |
            |   $initialStateCode
            |   val viewModel: %T = viewModel(factory = %T(initialState = resolvedInitialState, reducer = config.reducer, sideEffects = combinedSideEffects, middlewares = config.middlewares))
            |   val state by viewModel.uiState.collectAsState()
            |${streamsCode(streams)}
            |   CollectNavigationEvents(viewModel, navController)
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
        args.add(routeClassName) // 0. %T for the destination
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

        // 6. Argument for the stream entry point
        if (streams.isNotEmpty()) args.add(streamEntryPointClassName)

        // 7. Argument for argumentExtractionBlock
        if (navArguments.isNotEmpty()) args.add(routeClassName)

        navFunBuilder.addCode(codeTemplate, *args.toTypedArray())

        if (streams.isNotEmpty()) {
            fileBuilder
                .addType(streamEntryPoint(streamEntryPointClassName, paneName, streams))
                .addImport("androidx.compose.runtime", "remember")
        }

        fileBuilder
            .addType(routeType(routeClassName, paneName, navArguments))
            .addFunction(navFunBuilder.build())
            .addImport("com.buildkt.mvi", "noOpSideEffect")
            .build()
            .writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    /** A Pane parameter fed by `@MviStream`: its name and the `StateStream` class that feeds it. */
    private class StreamParameter(val name: String, val streamClassName: ClassName)

    /**
     * The Pane's `@MviStream` parameters. A stream class that isn't a `StateStream` is an error; whether it streams
     * the parameter's type is left to the Kotlin compiler, which checks the generated `viewModel.stream(…)` call.
     */
    private fun streamParameters(paneFunction: KSFunctionDeclaration): List<StreamParameter> =
        paneFunction.parameters.mapNotNull { param ->
            val annotation = param.annotations.firstOrNull { it.shortName.asString() == "MviStream" }
                ?: return@mapNotNull null
            val streamType = annotation.arguments.first().value as? KSType ?: return@mapNotNull null
            val streamDeclaration = streamType.declaration as? KSClassDeclaration ?: return@mapNotNull null
            val isStateStream = streamDeclaration.getAllSuperTypes().any {
                it.declaration.qualifiedName?.asString() == "com.buildkt.mvi.StateStream"
            }
            if (!isStateStream) {
                logger.error(
                    "@MviStream '${param.name?.asString()}' in '${paneFunction.simpleName.asString()}' names " +
                        "${streamDeclaration.simpleName.asString()}, which doesn't implement StateStream.",
                    param,
                )
            }
            StreamParameter(param.name!!.asString(), streamDeclaration.toClassName())
        }

    /**
     * Opens each stream once per ViewModel; `remember` keeps the call from repeating on every recomposition. The
     * template's `%T` is the stream entry point.
     */
    private fun streamsCode(streams: List<StreamParameter>): String {
        if (streams.isEmpty()) return ""
        val opens = streams.joinToString(separator = "\n") {
            "|   val ${it.name} = remember(viewModel) { viewModel.stream(\"${it.name}\", streamEntryPoint.${it.getter}()) }"
        }
        val entryPoint = "EntryPointAccessors.fromApplication(LocalContext.current, %T::class.java)"
        return "\n|   val streamEntryPoint = $entryPoint\n$opens\n|"
    }

    private val StreamParameter.getter get() = "get${name.replaceFirstChar { it.uppercase(Locale.getDefault()) }}"

    /** The Hilt entry point the navigation code gets the Pane's `StateStream`s from. */
    private fun streamEntryPoint(className: ClassName, paneName: String, streams: List<StreamParameter>): TypeSpec =
        TypeSpec
            .interfaceBuilder(className)
            .addKdoc("Gets the `StateStream`s that feed [%L]'s `@MviStream` parameters.\n", paneName)
            .addAnnotation(ClassName("dagger.hilt", "EntryPoint"))
            .addAnnotation(
                AnnotationSpec
                    .builder(ClassName("dagger.hilt", "InstallIn"))
                    .addMember("%T::class", ClassName("dagger.hilt.components", "SingletonComponent"))
                    .build()
            ).addFunctions(
                streams.map {
                    FunSpec
                        .builder(it.getter)
                        .addModifiers(KModifier.ABSTRACT)
                        .returns(it.streamClassName)
                        .build()
                }
            ).build()

    /**
     * The screen's type-safe route: a `@Serializable` data object without nav arguments, else a data class with one
     * property per `@NavArgument`. Nullable arguments default to `null`, so an optional one can be left out.
     */
    private fun routeType(routeClassName: ClassName, paneName: String, navArguments: List<NavArgumentInfo>): TypeSpec {
        val serializable = AnnotationSpec.builder(MEMBER_SERIALIZABLE).build()
        val kdoc = "The type-safe navigation route to [$paneName], generated from its `@NavArgument` parameters.\n"

        if (navArguments.isEmpty()) {
            return TypeSpec
                .objectBuilder(routeClassName)
                .addModifiers(KModifier.DATA)
                .addAnnotation(serializable)
                .addKdoc(kdoc)
                .build()
        }

        val constructor = FunSpec.constructorBuilder()
        val properties = navArguments.map { navArg ->
            constructor.addParameter(
                ParameterSpec
                    .builder(navArg.name, navArg.typeName)
                    .apply { if (navArg.typeName.isNullable) defaultValue("null") }
                    .build()
            )
            PropertySpec.builder(navArg.name, navArg.typeName).initializer(navArg.name).build()
        }

        return TypeSpec
            .classBuilder(routeClassName)
            .addModifiers(KModifier.DATA)
            .addAnnotation(serializable)
            .addKdoc(kdoc)
            .primaryConstructor(constructor.build())
            .addProperties(properties)
            .build()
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

    /** The type of a side effect for one intent subtype: it receives that subtype and produces the screen's intents. */
    private fun intentSideEffectType(
        uiState: TypeName,
        intentClass: KSClassDeclaration,
        intent: TypeName
    ): TypeName = MEMBER_INTENT_SIDE_EFFECT
        .parameterizedBy(uiState, intentClass.toClassName(), intent, MEMBER_NAVIGATION_EVENT)
        .copy(nullable = true)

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
        val MEMBER_SERIALIZABLE = ClassName("kotlinx.serialization", "Serializable")

        // What Navigation's type-safe routes serialize without a custom NavType.
        val SUPPORTED_NAV_ARGUMENT_TYPES = setOf(STRING, INT, LONG, FLOAT, BOOLEAN)
        val MEMBER_SIDE_EFFECT = ClassName("com.buildkt.mvi", "SideEffect")
        val MEMBER_SIDE_EFFECT_MAP = ClassName("com.buildkt.mvi", "SideEffectMap")
        val MEMBER_INTENT_SIDE_EFFECT = ClassName("com.buildkt.mvi", "IntentSideEffect")
        val MEMBER_BOUND_TO = MemberName("com.buildkt.mvi", "boundTo")
        val MEMBER_NAVIGATION_EVENT = ClassName("com.buildkt.mvi.android", "NavigationEvent")
        val MEMBER_SNACKBAR_HOST_STATE = ClassName("androidx.compose.material3", "SnackbarHostState")
        val MEMBER_VIEW_MODEL_PROVIDER_FACTORY =
            ClassName("androidx.lifecycle", "ViewModelProvider", "Factory")
    }
}
