package com.fabrik.mvi

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import com.squareup.kotlinpoet.asClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo

@OptIn(KspExperimental::class)
class MviProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(NavigablePane::class.qualifiedName!!)
        val (validSymbols, invalidSymbols) = symbols.partition { it.validate() }

        validSymbols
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

        return invalidSymbols
    }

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
        val packageName = reducerDeclaration.packageName.asString()
        val reducerName = reducerDeclaration.simpleName.asString()
        val viewModelName = reducerName.replace("Reducer", "ViewModel")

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
        val generatedFunName = paneName.replaceFirstChar { it.lowercase() }
        val configClassName = ClassName(packageName, paneName.replace("Pane", "Configuration"))

        val reducerClassName = reducerDeclaration.toClassName()
        val viewModelName = reducerClassName.simpleName.replace("Reducer", "ViewModel")
        val viewModelType = ClassName(reducerClassName.packageName, viewModelName)

        val fileBuilder = FileSpec.builder(packageName, "${paneName}Navigation")
            .addFileComment("Generated by MviProcessor.")
            // NEW: Add the required import for the 'by' delegate
            .addImport("androidx.compose.runtime", "getValue")

        val funBuilder = FunSpec.builder(generatedFunName)
            .addModifiers(KModifier.PUBLIC)
            .receiver(NAV_GRAPH_BUILDER)
            .addParameter("navController", NAV_CONTROLLER)
            .addParameter("configuration", configClassName)


        val standardParams = setOf("state", "onIntent", "modifier")
        val navArgs = paneFunction.parameters.filter { it.name?.asString() !in standardParams }

        val codeBlock = CodeBlock.builder()
            .beginControlFlow("%M(configuration.route) { backStackEntry ->", MEMBER_COMPOSABLE)
            .addStatement(
                """
                val viewModel = %M<%T>(
                    factory = %T.Factory(sideEffects = configuration.sideEffects)
                )
                """.trimIndent(),
                MEMBER_COMPOSE_VIEWMODEL,
                viewModelType,
                viewModelType
            )
            .addStatement(
                """
                %M(key1 = true) {
                    viewModel.%M(navController)
                }
                """.trimIndent(),
                MEMBER_COMPOSE_LAUNCHED_EFFECT,
                MEMBER_COLLECT_NAV_EVENTS
            )
            .addStatement("val state by viewModel.state.%M()", MEMBER_COLLECT_AS_STATE)
            .addStatement("")

        // Build the list of arguments to pass to the Pane function
        val paneArgs = mutableListOf<String>()
        paneArgs.add("state = state")
        paneArgs.add("onIntent = viewModel::onIntent")

        navArgs.forEach { arg ->
            val argName = arg.name!!.asString()
            val getArgumentCode = getArgumentExtractionCode(argName, arg)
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

    private fun getArgumentExtractionCode(argName: String, arg: KSValueParameter): String {
        return when (arg.type.resolve().toClassName().canonicalName) {
            "kotlin.String" -> "val $argName = backStackEntry.arguments?.getString(\"$argName\") ?: \"\""
            "kotlin.Int" -> "val $argName = backStackEntry.arguments?.getInt(\"$argName\") ?: 0"
            "kotlin.Long" -> "val $argName = backStackEntry.arguments?.getLong(\"$argName\") ?: 0L"
            "kotlin.Boolean" -> "val $argName = backStackEntry.arguments?.getBoolean(\"$argName\") ?: false"
            "kotlin.Float" -> "val $argName = backStackEntry.arguments?.getFloat(\"$argName\") ?: 0f"
            else -> "val $argName = backStackEntry.arguments?.getString(\"$argName\") ?: \"\" // Defaulting to String for unknown type"
        }
    }

    companion object {
        private val NAV_GRAPH_BUILDER = ClassName("androidx.navigation", "NavGraphBuilder")
        private val NAV_CONTROLLER = ClassName("androidx.navigation", "NavController")
        private val MEMBER_COMPOSE_VIEWMODEL = MemberName("androidx.lifecycle.viewmodel.compose", "viewModel")
        private val MEMBER_COMPOSE_LAUNCHED_EFFECT = MemberName("androidx.compose.runtime", "LaunchedEffect")
        private val MEMBER_COMPOSABLE = MemberName("androidx.navigation.compose", "composable")
        private val MEMBER_COLLECT_AS_STATE = MemberName("androidx.compose.runtime", "collectAsState")
        private val MEMBER_COLLECT_NAV_EVENTS = MemberName("com.fabrik.mvi.android", "collectNavEventsAndNavigate")
    }
}
