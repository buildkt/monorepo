package com.buildkt.mvi

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.asClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo
import java.util.Locale

class MviScaffoldingProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val paneSymbols = resolver.getSymbolsWithAnnotation(NavigableComposable::class.qualifiedName!!)
        val (validPaneSymbols, invalidPaneSymbols) = paneSymbols.partition { it.validate() }

        val sideEffectIntents = resolver.getSymbolsWithAnnotation(WithSideEffect::class.qualifiedName!!)
        val (validSideEffectIntentSymbols, invalidSideEffectIntentSymbols) = sideEffectIntents.partition { it.validate() }

        validPaneSymbols
            .filterIsInstance<KSFunctionDeclaration>()
            .forEach { paneFunction ->
                try {
                    validatePaneFunction(paneFunction)

                    val (reducerDeclaration, intentDeclaration) = getMviDeclarationsFromAnnotation(paneFunction)
                    val relevantIntents = validSideEffectIntentSymbols
                        .filterIsInstance<KSClassDeclaration>()
                        .filter { intent -> intentDeclaration.asStarProjectedType().isAssignableFrom(intent.asStarProjectedType()) }

                    val sideEffectHandlerClassName = generateSideEffectHandlerClass(paneFunction, reducerDeclaration, annotatedIntents = relevantIntents, rootIntent = intentDeclaration)
                    generateViewModel(paneFunction, reducerDeclaration, sideEffectHandlerClassName)
                    generateNavigationForPane(paneFunction, reducerDeclaration, sideEffectHandlerClassName, annotatedIntents = relevantIntents, rootIntent = intentDeclaration)
                } catch (e: Exception) {
                    logger.error("Failed to process @NavigablePane on ${paneFunction.simpleName.asString()}: ${e.stackTraceToString()}", paneFunction)
                }
            }

        return invalidPaneSymbols + invalidSideEffectIntentSymbols
    }

    private fun validatePaneFunction(paneFunction: KSFunctionDeclaration) {
        val functionName = paneFunction.simpleName.asString()
        val parameters = paneFunction.parameters.associateBy { it.name!!.asString() }

        // 1. Get the expected State and Intent types from the Reducer
        val (reducerDeclaration, _) = getMviDeclarationsFromAnnotation(paneFunction)
        val reducerSuperType = reducerDeclaration.superTypes.map { it.resolve() }.first()
        val expectedStateTypeName = reducerSuperType.arguments[0].toTypeName()
        val expectedIntentTypeName = reducerSuperType.arguments[1].toTypeName()

        // 2. Validate 'state' parameter
        val stateParam = parameters["state"]
        if (stateParam == null) {
            logger.error("Function '$functionName' annotated with @NavigablePane must have a 'state' parameter.", paneFunction)
        } else if (stateParam.type.toTypeName() != expectedStateTypeName) {
            logger.error("Parameter 'state' in '$functionName' is of the wrong type. Expected: $expectedStateTypeName, Found: ${stateParam.type.toTypeName()}", stateParam)
        }

        // 3. Validate 'onIntent' parameter
        val onIntentParam = parameters["onIntent"]
        val expectedOnIntentType = LambdaTypeName.get(parameters = arrayOf(expectedIntentTypeName), returnType = UNIT)

        if (onIntentParam == null) {
            logger.error("Function '$functionName' annotated with @NavigablePane must have an 'onIntent' parameter.", paneFunction)
        } else if (onIntentParam.type.toTypeName() != expectedOnIntentType) {
            logger.error("Parameter 'onIntent' in '$functionName' is of the wrong type. Expected: $expectedOnIntentType, Found: ${onIntentParam.type.toTypeName()}", onIntentParam)
        }

        // 4. Validate 'uiEvents' parameter
        val uiEventsParam = parameters["uiEvents"]
        val expectedUiEventsType = MEMBER_FLOW.parameterizedBy(MEMBER_UI_EVENT)
        if (uiEventsParam == null) {
            logger.error("Function '$functionName' annotated with @NavigablePane must have a 'uiEvents' parameter.", paneFunction)
        } else if (uiEventsParam.type.toTypeName() != expectedUiEventsType) {
            logger.error("Parameter 'uiEvents' in '$functionName' is of the wrong type. Expected: $expectedUiEventsType, Found: ${uiEventsParam.type.toTypeName()}", uiEventsParam)
        }
    }

    private fun getMviDeclarationsFromAnnotation(paneFunction: KSFunctionDeclaration): Pair<KSClassDeclaration, KSClassDeclaration> {
        val annotation = paneFunction.annotations.first { it.shortName.asString() == NavigableComposable::class.simpleName }
        val reducerArgument = annotation.arguments.first { it.name?.asString() == "reducer" }
        val reducerType = reducerArgument.value as KSType
        val reducerClass = reducerType.declaration as KSClassDeclaration

        val reducerSuperType = reducerClass.superTypes.map { it.resolve() }.first()
        val intentType = reducerSuperType.arguments[1].type!!
        val intentClass = intentType.resolve().declaration as KSClassDeclaration

        return Pair(reducerClass, intentClass)
    }

    private fun generateSideEffectHandlerClass(
        paneFunction: KSFunctionDeclaration,
        reducerDeclaration: KSClassDeclaration,
        annotatedIntents: List<KSClassDeclaration>,
        rootIntent: KSClassDeclaration
    ): ClassName {
        val packageName = paneFunction.packageName.asString()
        val baseName = paneFunction.simpleName.asString().removeSuffix("Pane")
        val sideEffectsClassName = ClassName(packageName, "${baseName}SideEffectHandler")

        val reducerSuperType = reducerDeclaration.superTypes.map { it.resolve() }.first()
        val uiStateTypeName = reducerSuperType.arguments[0].toTypeName()
        val intentTypeName = reducerSuperType.arguments[1].toTypeName()
        val sideEffectInterface = MEMBER_SIDE_EFFECT.parameterizedBy(uiStateTypeName, intentTypeName)

        val fileBuilder = FileSpec.builder(sideEffectsClassName.packageName, sideEffectsClassName.simpleName)
        val classBuilder = TypeSpec.classBuilder(sideEffectsClassName)
            .addSuperinterface(MEMBER_SIDE_EFFECTS_INTERFACE.parameterizedBy(uiStateTypeName, intentTypeName))

        val constructorBuilder = FunSpec.constructorBuilder()
        val getFunctionBody = CodeBlock.builder().beginControlFlow("return when (intent)")

        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, rootIntent)
            constructorBuilder.addParameter(
                ParameterSpec.builder(propName, sideEffectInterface)
                    .defaultValue("%M()", MEMBER_NO_OP_SIDE_EFFECT)
                    .build()
            )
            classBuilder.addProperty(
                PropertySpec.builder(propName, sideEffectInterface, KModifier.PRIVATE)
                    .initializer(propName)
                    .build()
            )
            getFunctionBody.addStatement("is %T -> %L", intentClass.toClassName(), propName)
        }

        getFunctionBody.addStatement("else -> null").endControlFlow()
        classBuilder.primaryConstructor(constructorBuilder.build())
        classBuilder.addFunction(
            FunSpec.builder("get")
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("intent", intentTypeName)
                .returns(sideEffectInterface.copy(nullable = true))
                .addCode(getFunctionBody.build())
                .build()
        )

        fileBuilder.addType(classBuilder.build()).build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))

        return sideEffectsClassName
    }

    /**
     * Creates a unique, flattened property name for a nested sealed intent class.
     * e.g., SaveAddressResult.Success -> "saveAddressResultSuccess"
     */
    private fun getUniquePropName(intentClass: KSClassDeclaration, rootIntent: KSClassDeclaration): String {
        val nameParts = mutableListOf<String>()
        var current: KSClassDeclaration? = intentClass
        while (current != null && current != rootIntent) {
            nameParts.add(current.simpleName.asString())
            current = current.parentDeclaration as? KSClassDeclaration
        }
        return nameParts.reversed().joinToString(separator = "")
            .replaceFirstChar { it.lowercase(Locale.getDefault()) }
    }


    private fun generateViewModel(
        paneFunction: KSFunctionDeclaration,
        reducerDeclaration: KSClassDeclaration,
        sideEffectHandlerClassName: ClassName
    ) {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val viewModelName = paneName.replace("Pane", "ViewModel")

        val reducerSuperType = reducerDeclaration.superTypes.map { it.resolve() }.first()
        val uiState = reducerSuperType.arguments[0].toTypeName()
        val intent = reducerSuperType.arguments[1].toTypeName()

        val fileBuilder = FileSpec.builder(packageName, viewModelName)
        val viewModelSuperClass = MEMBER_MVI_VIEWMODEL.parameterizedBy(uiState, intent)

        val middlewareListType = List::class.asClassName().parameterizedBy(MEMBER_MIDDLEWARE.parameterizedBy(uiState, intent))

        val viewModelClass = TypeSpec.classBuilder(viewModelName)
            .superclass(viewModelSuperClass)
            .primaryConstructor(
                FunSpec.constructorBuilder()
                    .addParameter("reducer", reducerDeclaration.toClassName())
                    .addParameter("sideEffects", sideEffectHandlerClassName)
                    .addParameter("middlewares", middlewareListType)
                    .build()
            )
            .addSuperclassConstructorParameter("initialState = %T()", uiState)
            .addSuperclassConstructorParameter("reducer = reducer")
            .addSuperclassConstructorParameter("sideEffects = sideEffects")
            .addSuperclassConstructorParameter("middlewares = middlewares")

        val factoryClass = TypeSpec.classBuilder("Factory")
            .addSuperinterface(MEMBER_VIEWMODEL_FACTORY)
            .primaryConstructor(
                FunSpec.constructorBuilder()
                    .addParameter("sideEffects", sideEffectHandlerClassName)
                    .addParameter("middlewares", middlewareListType)
                    .build()
            )
            .addProperty(PropertySpec.builder("sideEffects", sideEffectHandlerClassName, KModifier.PRIVATE).initializer("sideEffects").build())
            .addProperty(PropertySpec.builder("middlewares", middlewareListType, KModifier.PRIVATE).initializer("middlewares").build())
            .addFunction(
                FunSpec.builder("create")
                    .addModifiers(KModifier.OVERRIDE)
                    .addTypeVariable(TypeVariableName("T", MEMBER_LIFECYCLE_VIEWMODEL))
                    .addParameter("modelClass", Class::class.asClassName().parameterizedBy(TypeVariableName("T")))
                    .returns(TypeVariableName("T"))
                    .addAnnotation(AnnotationSpec.builder(Suppress::class).addMember("%S", "UNCHECKED_CAST").build())
                    .addStatement("val reducer = %T()", reducerDeclaration.toClassName())
                    .addStatement("return %N(reducer, sideEffects, middlewares) as T", viewModelName)
                    .build()
            )
            .build()

        viewModelClass.addType(factoryClass)
        fileBuilder.addType(viewModelClass.build())
        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    private fun generateNavigationForPane(
        paneFunction: KSFunctionDeclaration,
        reducerDeclaration: KSClassDeclaration,
        sideEffectHandlerClassName: ClassName,
        annotatedIntents: List<KSClassDeclaration>,
        rootIntent: KSClassDeclaration
    ) {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val generatedFunName = paneName.replaceFirstChar { it.lowercase(Locale.getDefault()) }

        val viewModelName = paneName.replace("Pane", "ViewModel")
        val viewModelType = ClassName(packageName, viewModelName)

        val reducerSuperType = reducerDeclaration.superTypes.map { it.resolve() }.first()
        val uiState = reducerSuperType.arguments[0].toTypeName()
        val intent = reducerSuperType.arguments[1].toTypeName()

        val sideEffectsBuilderType = ClassName(packageName = sideEffectHandlerClassName.packageName, "${sideEffectHandlerClassName.simpleName}Builder")
        val middlewaresType = ClassName(packageName, "${paneName.removeSuffix("Pane")}Middlewares")
        val mainDslBlock = LambdaTypeName.get(receiver = middlewaresType, returnType = UNIT)

        generateSideEffectsBuilder(sideEffectsBuilderType, annotatedIntents, reducerDeclaration, rootIntent, sideEffectHandlerClassName)
        generateMiddlewaresDsl(middlewaresType, sideEffectsBuilderType, uiState, intent)

        val fileBuilder = FileSpec.builder(packageName, "${paneName}Navigation")
            .addFileComment("Generated by MviScaffoldingProcessor.")
            .addImport("androidx.compose.runtime", "getValue")
            .addImport("androidx.navigation", "NavType")
            .addImport("androidx.navigation", "navArgument")

        val funBuilder = FunSpec.builder(generatedFunName)
            .addModifiers(KModifier.PUBLIC)
            .receiver(NAV_GRAPH_BUILDER)
            .addParameter("navController", NAV_CONTROLLER)
            .addParameter("route", String::class)
            .addParameter("block", mainDslBlock.copy(nullable = true))

        val standardParams = setOf("state", "onIntent", "modifier", "uiEvents")
        val navArgs = paneFunction.parameters.filter { it.name?.asString() !in standardParams }

        val argumentsBlock = navArgs.joinToString(separator = ",\n") { arg ->
            val argName = arg.name!!.asString()
            val argType = arg.type.resolve()
            val navType = if (argType.isMarkedNullable) "NavType.StringType" else when (argType.toClassName().canonicalName) {
                "kotlin.String" -> "NavType.StringType"
                "kotlin.Int" -> "NavType.IntType"
                "kotlin.Long" -> "NavType.LongType"
                "kotlin.Boolean" -> "NavType.BoolType"
                "kotlin.Float" -> "NavType.FloatType"
                else -> "NavType.StringType"
            }
            """navArgument("$argName") { type = $navType; nullable = ${argType.isMarkedNullable}; ${if (argType.isMarkedNullable) "defaultValue = null" else ""} }"""
        }

        val codeBlock = CodeBlock.builder()
            .addStatement("val dsl = %T()", middlewaresType)
            .addStatement("block?.invoke(dsl)")
            .beginControlFlow("%M(route = route, arguments = listOf(\n%L\n)) { backStackEntry ->", MEMBER_COMPOSABLE, argumentsBlock)
            .addStatement(
                "val viewModel: %T = %M(factory = %T.Factory(sideEffects = dsl.sideEffectsBuilder.build(), middlewares = dsl.middlewares))",
                viewModelType,
                MEMBER_COMPOSE_VIEWMODEL,
                viewModelType
            )
            .addStatement("%M(key1 = true) { viewModel.%M(navController) }", MEMBER_COMPOSE_LAUNCHED_EFFECT, MEMBER_COLLECT_NAV_EVENTS)
            .addStatement("val state by viewModel.uiState.%M()", MEMBER_COLLECT_AS_STATE)
            .addStatement("")
            .apply { navArgs.forEach { arg -> addStatement(getArgumentExtractionCode(arg)) } }
            .addStatement("")
            .apply {
                val paneArgs = mutableListOf(
                    "state = state",
                    "onIntent = viewModel::onIntent",
                    "uiEvents = viewModel.uiEvents"
                )
                navArgs.forEach { paneArgs.add("${it.name!!.asString()} = ${it.name!!.asString()}") }
                addStatement("%N(${paneArgs.joinToString()})", paneName)
            }
            .endControlFlow()
            .build()

        funBuilder.addCode(codeBlock)
        fileBuilder.addFunction(funBuilder.build())
        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    private fun generateSideEffectsBuilder(
        builderClassName: ClassName,
        annotatedIntents: List<KSClassDeclaration>,
        reducerDeclaration: KSClassDeclaration,
        rootIntent: KSClassDeclaration,
        sideEffectsClassName: ClassName
    ) {
        val fileBuilder = FileSpec.builder(builderClassName.packageName, builderClassName.simpleName)
        val builderSpec = TypeSpec.classBuilder(builderClassName)

        val reducerSuperType = reducerDeclaration.superTypes.map { it.resolve() }.first()
        val uiStateTypeName = reducerSuperType.arguments[0].toTypeName()
        val intentTypeName = reducerSuperType.arguments[1].toTypeName()
        val sideEffectInterface = MEMBER_SIDE_EFFECT.parameterizedBy(uiStateTypeName, intentTypeName)

        annotatedIntents.forEach { intentClass ->
            val propName = getUniquePropName(intentClass, rootIntent)

            builderSpec.addProperty(
                PropertySpec
                    .builder(propName, type = sideEffectInterface)
                    .initializer("%M()", MEMBER_NO_OP_SIDE_EFFECT)
                    .mutable(mutable = true)
                    .build()
            )
        }

        val buildFunction = FunSpec.builder("build")
            .returns(returnType = sideEffectsClassName)

        val buildArguments = StringBuilder()
        annotatedIntents.forEachIndexed { index, intentClass ->
            val propName = getUniquePropName(intentClass, rootIntent)

            buildArguments.append("$propName = this.$propName,")
            if (index < annotatedIntents.lastIndex) buildArguments.append("\n")
        }
        buildFunction.addStatement("return %T(\n%L\n)", sideEffectsClassName, buildArguments)
        builderSpec.addFunction(funSpec = buildFunction.build())

        fileBuilder.addType(builderSpec.build())
        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, reducerDeclaration.containingFile!!))
    }

    private fun generateMiddlewaresDsl(middlewaresType: ClassName, sideEffectsBuilderType: ClassName, uiState: TypeName, intent: TypeName) {
        val fileBuilder = FileSpec.builder(middlewaresType.packageName, middlewaresType.simpleName)
        val middlewareListType = MutableList::class.asClassName().parameterizedBy(MEMBER_MIDDLEWARE.parameterizedBy(uiState, intent))
        val sideEffectsBuilderLambda = LambdaTypeName.get(receiver = sideEffectsBuilderType, returnType = UNIT)

        val dslClass = TypeSpec.classBuilder(middlewaresType)
            .addProperty(PropertySpec.builder("middlewares", middlewareListType).initializer("mutableListOf()").mutable(mutable = true).build())
            .addProperty(PropertySpec.builder("sideEffectsBuilder", sideEffectsBuilderType, KModifier.INTERNAL).initializer("%T()", sideEffectsBuilderType).build())
            .addFunction(
                FunSpec.builder("sideEffects")
                    .addParameter("block", sideEffectsBuilderLambda)
                    .addStatement("sideEffectsBuilder.block()")
                    .build()
            )
            .build()

        fileBuilder.addType(dslClass)
        fileBuilder.build().writeTo(codeGenerator, Dependencies(false))
    }

    private fun getArgumentExtractionCode(arg: KSValueParameter): String {
        val argName = arg.name!!.asString()
        val argType = arg.type.resolve()
        val code = when (argType.toClassName().canonicalName) {
            "kotlin.String" -> "val $argName = backStackEntry.arguments?.getString(\"$argName\")"
            "kotlin.Int" -> "val $argName = backStackEntry.arguments?.getInt(\"$argName\", 0) ?: 0"
            "kotlin.Long" -> "val $argName = backStackEntry.arguments?.getLong(\"$argName\", 0) ?: 0L"
            "kotlin.Boolean" -> "val $argName = backStackEntry.arguments?.getBoolean(\"$argName\", 0) ?: 0L"
            "kotlin.Float" -> "val $argName = backStackEntry.arguments?.getFloat(\"$argName\", 0.0) ?: 0.0"
            else -> "val $argName = backStackEntry.arguments?.getString(\"$argName\")"
        }

        return if (!argType.isMarkedNullable) {
            val defaultValue = when (argType.toClassName().canonicalName) {
                "kotlin.String" -> "\"\""
                "kotlin.Int" -> "0"
                "kotlin.Long" -> "0L"
                "kotlin.Boolean" -> "false"
                "kotlin.Float" -> "0f"
                else -> "error(\"Unsupported non-nullable argument type '${argType.toClassName().canonicalName}' for '$argName'\")"
            }
            if (defaultValue.startsWith("error")) code else "$code ?: $defaultValue"
        } else {
            code
        }
    }

    companion object {
        val NAV_GRAPH_BUILDER = ClassName("androidx.navigation", "NavGraphBuilder")
        val NAV_CONTROLLER = ClassName("androidx.navigation", "NavController")
        val MEMBER_COMPOSABLE = MemberName("androidx.navigation.compose", "composable")
        val MEMBER_COMPOSE_VIEWMODEL = MemberName("androidx.lifecycle.viewmodel.compose", "viewModel")
        val MEMBER_COMPOSE_LAUNCHED_EFFECT = MemberName("androidx.compose.runtime", "LaunchedEffect")
        val MEMBER_COLLECT_AS_STATE = MemberName("androidx.compose.runtime", "collectAsState")
        val MEMBER_COLLECT_NAV_EVENTS = MemberName("com.buildkt.mvi.android", "collectNavEventsAndNavigate")
        val MEMBER_FLOW = ClassName("kotlinx.coroutines.flow", "Flow")
        val MEMBER_MVI_VIEWMODEL = ClassName("com.buildkt.mvi.android", "ViewModel")
        val MEMBER_LIFECYCLE_VIEWMODEL = ClassName("androidx.lifecycle", "ViewModel")
        val MEMBER_VIEWMODEL_FACTORY = ClassName("androidx.lifecycle", "ViewModelProvider", "Factory")
        val MEMBER_SIDE_EFFECTS_INTERFACE = ClassName("com.buildkt.mvi", "SideEffectHandler")
        val MEMBER_SIDE_EFFECT = ClassName("com.buildkt.mvi", "SideEffect")
        val MEMBER_NO_OP_SIDE_EFFECT = MemberName("com.buildkt.mvi", "noOpSideEffect")
        val MEMBER_MIDDLEWARE = ClassName("com.buildkt.mvi", "Middleware")
        val MEMBER_UI_EVENT = ClassName("com.buildkt.mvi.android", "UiEvent")
    }
}
