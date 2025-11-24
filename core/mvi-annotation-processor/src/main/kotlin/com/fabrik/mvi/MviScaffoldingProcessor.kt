package com.fabrik.mvi

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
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
        // --- Round 1: Process Configurations to generate DSL builders first ---
        val configSymbols = resolver.getSymbolsWithAnnotation(annotationName = GenerateConfigurationDsl::class.qualifiedName!!)
        val (validConfigSymbols, invalidConfigSymbols) = configSymbols.partition { it.validate() }

        validConfigSymbols
            .filterIsInstance<KSClassDeclaration>()
            .forEach { classDeclaration ->
                try {
                    processConfiguration(classDeclaration)
                } catch (e: Exception) {
                    logger.error("Failed to process @GenerateConfigurationDsl on ${classDeclaration.simpleName.asString()}: ${e.stackTraceToString()}", classDeclaration)
                }
            }

        // --- Round 2: Process Panes to generate ViewModels and Navigation ---
        val paneSymbols = resolver.getSymbolsWithAnnotation(annotationName = NavigablePane::class.qualifiedName!!)
        val (validPaneSymbols, invalidPaneSymbols) = paneSymbols.partition { it.validate() }

        validPaneSymbols
            .filterIsInstance<KSFunctionDeclaration>()
            .forEach { paneFunction ->
                try {
                    val reducerDeclaration = getReducerDeclarationFromAnnotation(paneFunction)
                    generateViewModel(reducerDeclaration, paneFunction)
                    generateNavigationForPane(paneFunction, reducerDeclaration)
                } catch (e: Exception) {
                    logger.error("Failed to process @NavigablePane on ${paneFunction.simpleName.asString()}: ${e.stackTraceToString()}", paneFunction)
                }
            }

        return invalidConfigSymbols + invalidPaneSymbols
    }

    // =================================================================================
    // region Logic from NavigablePane
    // =================================================================================

    private fun getReducerDeclarationFromAnnotation(paneFunction: KSFunctionDeclaration): KSClassDeclaration {
        val navigablePaneAnnotation = paneFunction.annotations.first {
            it.shortName.asString() == NavigablePane::class.simpleName
        }
        val reducerArgument = navigablePaneAnnotation.arguments.first {
            it.name?.asString() == "reducer"
        }
        val reducerType = reducerArgument.value as KSType
        return reducerType.declaration as KSClassDeclaration
    }

    private fun generateViewModel(reducerDeclaration: KSClassDeclaration, paneFunction: KSFunctionDeclaration) {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val viewModelName = paneName.replace("Pane", "ViewModel")

        val reducerName = reducerDeclaration.simpleName.asString()
        val reducerSuperType = reducerDeclaration.superTypes
            .map { it.resolve() }
            .firstOrNull { (it.declaration as? KSClassDeclaration)?.qualifiedName?.asString() == "com.fabrik.mvi.Reducer" }
            ?: throw IllegalStateException("$reducerName must extend com.fabrik.mvi.Reducer")

        val uiState = reducerSuperType.arguments[0].toTypeName()
        val intent = reducerSuperType.arguments[1].toTypeName()
        val initialState = CodeBlock.of("%T()", uiState)

        val constructor = reducerDeclaration.primaryConstructor
            ?: throw IllegalStateException("$reducerName must have a primary constructor")

        val sideEffectsParam = constructor.parameters.firstOrNull()
            ?: throw IllegalStateException("$reducerName's constructor must have one parameter for the SideEffects object.")

        val sideEffectsParamName = sideEffectsParam.name!!.asString()
        val sideEffectsParamType = sideEffectsParam.type.toTypeName()

        val fileBuilder = FileSpec.builder(packageName, viewModelName)
        val viewModelSuperClass = ClassName("com.fabrik.mvi.android", "ViewModel").parameterizedBy(uiState, intent)

        val viewModelClass = TypeSpec.classBuilder(viewModelName)
            .superclass(viewModelSuperClass)
            .primaryConstructor(
                FunSpec.constructorBuilder()
                    .addParameter("reducer", reducerDeclaration.toClassName())
                    .build()
            )
            .addSuperclassConstructorParameter("initialState = %L", initialState)
            .addSuperclassConstructorParameter("reducer = reducer")

        val factoryClass = TypeSpec.classBuilder("Factory")
            .addSuperinterface(ClassName("androidx.lifecycle", "ViewModelProvider", "Factory"))
            .primaryConstructor(
                FunSpec.constructorBuilder()
                    .addParameter(sideEffectsParamName, sideEffectsParamType)
                    .build()
            )
            .addProperty(
                PropertySpec.builder(sideEffectsParamName, sideEffectsParamType, KModifier.PRIVATE)
                    .initializer(sideEffectsParamName)
                    .build()
            )
            .addFunction(
                FunSpec.builder("create")
                    .addModifiers(KModifier.OVERRIDE)
                    .addTypeVariable(TypeVariableName("T", ClassName("androidx.lifecycle", "ViewModel")))
                    .addParameter("modelClass", Class::class.asClassName().parameterizedBy(TypeVariableName("T")))
                    .returns(TypeVariableName("T"))
                    .addAnnotation(AnnotationSpec.builder(Suppress::class).addMember("%S", "UNCHECKED_CAST").build())
                    .addStatement("val reducer = %T(%N = this.%N)", reducerDeclaration.toClassName(), sideEffectsParamName, sideEffectsParamName)
                    .addStatement("return %N(reducer) as T", viewModelName)
                    .build()
            )
            .build()

        viewModelClass.addType(factoryClass)
        fileBuilder.addType(viewModelClass.build())

        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    private fun generateNavigationForPane(paneFunction: KSFunctionDeclaration, reducerDeclaration: KSClassDeclaration) {
        val packageName = paneFunction.packageName.asString()
        val paneName = paneFunction.simpleName.asString()
        val generatedFunName = paneName.replaceFirstChar { it.lowercase(Locale.getDefault()) }

        val reducerClassName = reducerDeclaration.toClassName()
        val reducerName = reducerDeclaration.simpleName.asString()

        val configClassName = ClassName(packageName, reducerName.replace(oldValue = "Reducer", newValue = "Configuration"))

        val viewModelName = paneName.replace("Pane", "ViewModel")
        val viewModelType = ClassName(reducerClassName.packageName, viewModelName)

        val fileBuilder = FileSpec.builder(packageName, fileName = "${paneName}Navigation")
            .addFileComment("Generated by ScaffoldingProcessor.")
            .addImport("androidx.compose.runtime", "getValue")
            .addImport("androidx.compose.ui", "Modifier")
            .addImport("androidx.navigation", "NavType")
            .addImport("androidx.navigation", "navArgument")
            .addImport("androidx.hilt.navigation.compose", "hiltViewModel")

        val funBuilder = FunSpec.builder(generatedFunName)
            .addModifiers(KModifier.PUBLIC)
            .receiver(NAV_GRAPH_BUILDER)
            .addParameter("navController", NAV_CONTROLLER)
            .addParameter("configuration", configClassName)

        val standardParams = setOf("state", "onIntent", "modifier")
        val navArgs = paneFunction.parameters.filter { it.name?.asString() !in standardParams }

        val argumentsBlock = navArgs.joinToString(",\n") { arg ->
            val argName = arg.name!!.asString()
            val argType = arg.type.resolve()
            val navType = if (argType.isMarkedNullable) {
                "NavType.StringType"
            } else {
                // For non-nullable types, use the specific type.
                when (argType.toClassName().canonicalName) {
                    "kotlin.String" -> "NavType.StringType"
                    "kotlin.Int" -> "NavType.IntType"
                    "kotlin.Long" -> "NavType.LongType"
                    "kotlin.Boolean" -> "NavType.BoolType"
                    "kotlin.Float" -> "NavType.FloatType"
                    else -> "NavType.StringType" // Default for safety
                }
            }
            // All query parameters must be defined as arguments in the composable block
            """
            navArgument("$argName") {
                type = $navType
                nullable = ${argType.isMarkedNullable}
                ${if (argType.isMarkedNullable) "defaultValue = null" else ""}
            }
            """.trimIndent()
        }

        val codeBlock = CodeBlock.builder()
            .beginControlFlow(
                "%M(route = configuration.route, arguments = listOf(\n%L\n)) { backStackEntry ->",
                MEMBER_COMPOSABLE, argumentsBlock
            )
            .addStatement(
                """
                val viewModel: %T = %M(
                    factory = %T.Factory(sideEffects = configuration.sideEffects)
                )
                """.trimIndent(),
                viewModelType,
                MemberName(packageName = "androidx.lifecycle.viewmodel.compose", simpleName = "viewModel"),
                viewModelType
            )
            .addStatement(
                """
                %M(key1 = true) {
                    viewModel.%M(navController)
                }
                """.trimIndent(),
                MemberName(packageName = "androidx.compose.runtime", simpleName = "LaunchedEffect"),
                MemberName(packageName = "com.fabrik.mvi.android", simpleName = "collectNavEventsAndNavigate")
            )
            .addStatement("val state by viewModel.state.%M()", MEMBER_COLLECT_AS_STATE)
            .addStatement("")

        val paneArgs = mutableListOf<String>()
        paneArgs.add("state = state")
        paneArgs.add("onIntent = viewModel::onIntent")

        navArgs.forEach { arg ->
            val argName = arg.name!!.asString()
            val getArgumentCode = getArgumentExtractionCode(arg)
            codeBlock.addStatement(getArgumentCode)
            paneArgs.add("$argName = $argName")
        }

        codeBlock.addStatement("")
        codeBlock.addStatement("%N(${paneArgs.joinToString()})", paneName)
        codeBlock.endControlFlow()

        funBuilder.addCode(codeBlock.build())
        fileBuilder.addFunction(funBuilder.build())
        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, paneFunction.containingFile!!))
    }

    private fun getArgumentExtractionCode(arg: KSValueParameter): String {
        val argName = arg.name!!.asString()
        val argType = arg.type.resolve()
        val isNullable = argType.isMarkedNullable
        val canonicalName = argType.declaration.qualifiedName?.asString()

        return when (canonicalName) {
            "kotlin.String" -> if (isNullable) {
                "val $argName = backStackEntry.arguments?.getString(\"$argName\", \"\") ?: \"\""
            } else {
                "val $argName = backStackEntry.arguments?.getString(\"$argName\")?: \"\""
            }
            "kotlin.Int" -> if (isNullable) {
                "val $argName = backStackEntry.arguments?.getInt(\"$argName\") ?: 0"
            } else {
                "val $argName = backStackEntry.arguments?.getInt(\"$argName\", 0) ?: 0"
            }
            "kotlin.Long" -> if (isNullable) {
                "val $argName = backStackEntry.arguments?.getLong(\"$argName\") ?: 0L"
            } else {
                "val $argName = backStackEntry.arguments?.getLong(\"$argName\", 0L) ?: 0L"
            }
            "kotlin.Boolean" -> if (isNullable) {
                "val $argName = backStackEntry.arguments?.getBoolean(\"$argName\") ?: false"
            } else {
                "val $argName = backStackEntry.arguments?.getBoolean(\"$argName\", false) ?: false"
            }
            "kotlin.Float" -> if (isNullable) {
                "val $argName = backStackEntry.arguments?.getFloat(\"$argName\") ?: 0f"
            } else {
                "val $argName = backStackEntry.arguments?.getFloat(\"$argName\", 0f) ?: 0f"
            }
            else -> {
                logger.warn("Unsupported argument type for '$argName': ${argType.toClassName().simpleName}. Defaulting to nullable String.", arg)
                "val $argName = backStackEntry.arguments?.getString(\"$argName\") ?: \"\""
            }
        }
    }


    // =================================================================================
    // region Logic from GenerateConfigurationDsl
    // =================================================================================
    private fun processConfiguration(configClass: KSClassDeclaration) {
        if (Modifier.DATA !in configClass.modifiers) {
            logger.error("@GenerateConfigurationDsl can only be applied to data classes.", configClass)
            return
        }

        val packageName = configClass.packageName.asString()
        val configClassName = configClass.toClassName()
        val configBuilderName = "${configClassName.simpleName}Builder"
        val topLevelDslName = configClassName.simpleName.replaceFirstChar { it.lowercase(Locale.getDefault()) }
        val dslFileName = "${configClassName.simpleName}Generated"
        val fileBuilder = FileSpec.builder(packageName, dslFileName)

        fileBuilder.addFunction(
            FunSpec.builder(topLevelDslName)
                .addParameter("route", String::class)
                .addParameter("block", LambdaTypeName.get(receiver = ClassName(packageName, configBuilderName), returnType = UNIT))
                .returns(configClassName)
                .addStatement("return %T(route).apply(block).build()", ClassName(packageName, configBuilderName))
                .build()
        )

        val configProperties = configClass.primaryConstructor!!.parameters
        val mainBuilderClass = TypeSpec.classBuilder(configBuilderName)
            .primaryConstructor(FunSpec.constructorBuilder().addParameter("route", String::class).build())
            .addProperty(PropertySpec.builder("route", String::class, KModifier.PRIVATE).initializer("route").build())

        configProperties
            .filter { it.name?.asString() != "route" }
            .forEach { prop ->
                val propName = prop.name!!.asString()
                val propType = prop.type.resolve()
                val propDeclaration = propType.declaration

                val isNestedFlowConfig = propDeclaration is KSClassDeclaration &&
                        Modifier.DATA in propDeclaration.modifiers &&
                        propDeclaration.primaryConstructor?.parameters?.any { it.name?.asString() == "route" } == true

                if (isNestedFlowConfig) {
                    val nestedConfigClassName = propType.toTypeName() as ClassName
                    val nestedConfigBuilderName = "${nestedConfigClassName.simpleName}Builder"
                    val nestedConfigDslName = nestedConfigClassName.simpleName.replaceFirstChar { it.lowercase(Locale.getDefault()) }
                    val nestedConfigDslMember = MemberName(nestedConfigClassName.packageName, nestedConfigDslName)

                    mainBuilderClass.addProperty(
                        PropertySpec.builder(propName, nestedConfigClassName.copy(nullable = true))
                            .mutable(true)
                            .initializer("null")
                            .build()
                    )

                    mainBuilderClass.addFunction(
                        FunSpec.builder(propName)
                            .addParameter("route", String::class)
                            .addParameter("block", LambdaTypeName.get(receiver = ClassName(nestedConfigClassName.packageName, nestedConfigBuilderName), returnType = UNIT))
                            .addStatement("this.%N = %M(route, block)", propName, nestedConfigDslMember)
                            .build()
                    )
                } else if (propDeclaration is KSClassDeclaration && propDeclaration.classKind == ClassKind.CLASS && Modifier.DATA in propDeclaration.modifiers) {
                    generateNestedBuilder(fileBuilder, prop, propDeclaration)

                    val propTypeName = prop.type.toTypeName() as ClassName
                    val nestedBuilderClassName = ClassName(propTypeName.packageName, "${propTypeName.simpleName}Builder")

                    mainBuilderClass.addProperty(
                        PropertySpec.builder(propName, nestedBuilderClassName, KModifier.PRIVATE)
                            .initializer("%T()", nestedBuilderClassName)
                            .build()
                    )

                    mainBuilderClass.addFunction(
                        FunSpec.builder(propName)
                            .addParameter("block", LambdaTypeName.get(receiver = nestedBuilderClassName, returnType = UNIT))
                            .addStatement("%N.apply(block)", propName)
                            .build()
                    )
                }
            }

        val buildFun = FunSpec.builder("build").returns(configClassName)
        val constructorArgs = configProperties.joinToString(",\n") { prop ->
            val propName = prop.name!!.asString()
            val propDeclaration = prop.type.resolve().declaration

            val isNestedFlowConfig = propDeclaration is KSClassDeclaration &&
                    propDeclaration.primaryConstructor?.parameters?.any { it.name?.asString() == "route" } == true

            when {
                propName == "route" -> "    $propName = this.$propName"
                isNestedFlowConfig -> "    $propName = this.$propName!!"
                propDeclaration is KSClassDeclaration && propDeclaration.classKind == ClassKind.CLASS -> "    $propName = this.$propName.build()"
                else -> "    $propName = this.$propName"
            }
        }
        buildFun.addStatement("return %T(\n%L\n)", configClassName, constructorArgs)
        mainBuilderClass.addFunction(buildFun.build())

        fileBuilder.addType(mainBuilderClass.build())

        configClass.containingFile?.let {
            fileBuilder.build().writeTo(codeGenerator, Dependencies(true, it))
        }
    }

    private fun generateNestedBuilder(
        fileBuilder: FileSpec.Builder,
        parentProperty: KSValueParameter,
        nestedClass: KSClassDeclaration
    ) {
        val nestedClassName = nestedClass.toClassName()
        val nestedBuilderName = "${nestedClassName.simpleName}Builder"

        if (fileBuilder.members.any { it is TypeSpec && it.name == nestedBuilderName }) return

        val builderClass = TypeSpec.classBuilder(nestedBuilderName)
        val properties = nestedClass.primaryConstructor?.parameters ?: emptyList()

        if (properties.isEmpty()) {
            builderClass.addFunction(FunSpec.builder("build").returns(nestedClassName).addStatement("return %T()", nestedClassName).build())
            fileBuilder.addType(builderClass.build())
            return
        }

        val isSideEffectsBuilder = parentProperty.name?.asString() == "sideEffects"

        if (isSideEffectsBuilder) {
            val hasDefaultConstructor = properties.all { it.hasDefault }
            if (!hasDefaultConstructor) {
                logger.error("The data class `${nestedClassName.simpleName}` must provide default values for all its properties to be used as sideEffects.", nestedClass)
                builderClass.addFunction(
                    FunSpec.builder("build").returns(nestedClassName)
                        .addStatement("error(%S)", "Class `${nestedClassName.simpleName}` is missing default values.")
                        .build()
                )
                fileBuilder.addType(builderClass.build())
                return
            }

            properties.forEach { prop ->
                val propName = prop.name!!.asString()
                val propTypeName = prop.type.toTypeName()
                builderClass.addProperty(
                    PropertySpec.builder(propName, propTypeName.copy(nullable = true))
                        .mutable(true)
                        .initializer("null")
                        .build()
                )
            }
            val defaultsInstanceName = "defaults"
            val initBlock = CodeBlock.builder()
                .addStatement("val %N = %T()", defaultsInstanceName, nestedClassName)
            properties.forEach { prop ->
                val propName = prop.name!!.asString()
                initBlock.addStatement("this.%N = %N.%N", propName, defaultsInstanceName, propName)
            }
            builderClass.addInitializerBlock(initBlock.build())

        } else {
            properties.forEach { prop ->
                val propName = prop.name!!.asString()
                var propTypeName = prop.type.toTypeName()
                val isComposable = prop.type.resolve().annotations.any { annotation ->
                    annotation.annotationType.resolve().toClassName().canonicalName == "androidx.compose.runtime.Composable"
                }

                if (isComposable && propTypeName is LambdaTypeName) {
                    propTypeName = propTypeName.copy(annotations = listOf(AnnotationSpec.builder(COMPOSE_RUNTIME).build()))
                }

                builderClass.addProperty(
                    PropertySpec.builder(propName, propTypeName)
                        .mutable(true)
                        .addModifiers(KModifier.LATEINIT)
                        .build()
                )
            }
        }

        val buildFun = FunSpec.builder("build").returns(nestedClassName)
        val buildArgs = properties.joinToString(",\n") { prop ->
            val propName = prop.name!!.asString()
            val accessor = if (isSideEffectsBuilder) "$propName!!" else propName
            "    $propName = $accessor"
        }
        buildFun.addStatement("return %T(\n%L\n)", nestedClassName, buildArgs)
        builderClass.addFunction(buildFun.build())

        fileBuilder.addType(builderClass.build())
    }

    companion object {
        private val COMPOSE_RUNTIME = ClassName("androidx.compose.runtime", "Composable")
        val NAV_GRAPH_BUILDER = ClassName("androidx.navigation", "NavGraphBuilder")
        val NAV_CONTROLLER = ClassName("androidx.navigation", "NavController")
        val MEMBER_COMPOSABLE = MemberName("androidx.navigation.compose", "composable")
        val MEMBER_COLLECT_AS_STATE = MemberName("androidx.compose.runtime", "collectAsState")
    }
}
