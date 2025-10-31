package com.fabrik.mvi

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.ksp.*

class ViewModelProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(annotationName = GenerateViewModel::class.qualifiedName!!)
        val (validSymbols, invalidSymbols) = symbols.partition { it.validate() }

        validSymbols
            .filterIsInstance<KSClassDeclaration>()
            .forEach { classDeclaration ->
                try {
                    processReducer(reducerDeclaration = classDeclaration)
                } catch (e: Exception) {
                    logger.error(
                        message = "Error processing ${classDeclaration.simpleName.asString()}: ${e.message ?: e.stackTraceToString()}",
                        symbol = classDeclaration
                    )
                }
            }

        return invalidSymbols
    }

    @OptIn(KspExperimental::class)
    private fun processReducer(reducerDeclaration: KSClassDeclaration) {
        val packageName = reducerDeclaration.packageName.asString()
        val reducerName = reducerDeclaration.simpleName.asString()
        val viewModelName = reducerName.replace(oldValue = "Reducer", newValue = "ViewModel")

        // Find the generic types (UiState, Intent) from the Reducer<...> supertype
        val reducerSuperType = reducerDeclaration
            .superTypes
            .firstOrNull { (it.resolve().declaration as? KSClassDeclaration)?.qualifiedName?.asString() == "com.fabrik.mvi.Reducer" }
            ?: throw IllegalStateException("$reducerName must extend com.fabrik.mvi.Reducer")

        val uiState = reducerSuperType.resolve().arguments[0].toTypeName()
        val intent = reducerSuperType.resolve().arguments[1].toTypeName()
        val initialState = CodeBlock.of("%T()", uiState)

        // Find @Assisted parameters to pass to the ViewModel factory
        val constructor = reducerDeclaration
            .primaryConstructor
            ?: throw IllegalStateException("$reducerName must have a primary constructor")

        val assistedParams = constructor
            .parameters
            .filter { param ->
                param.annotations.any { it.shortName.asString() == "Assisted" && it.annotationType.resolve().declaration.qualifiedName?.asString() == "dagger.assisted.Assisted" }
            }

        val fileBuilder = FileSpec.builder(packageName, viewModelName)

        // --- 1. ViewModel Class ---
        val viewModelSuperClass = ClassName("com.fabrik.mvi", "ViewModel")
            .parameterizedBy(uiState, intent)

        val viewModelBuilder = TypeSpec.classBuilder(viewModelName)
            .superclass(viewModelSuperClass) // Use the constructed ParameterizedTypeName
            .primaryConstructor(
                FunSpec.constructorBuilder()
                    .addAnnotation(ClassName("dagger.assisted", "AssistedInject"))
                    .addParameter("reducerFactory", ClassName(packageName, reducerName, "Factory"))
                    .apply {
                        assistedParams.forEach { param ->
                            addParameter(
                                ParameterSpec.builder(param.name!!.asString(), param.type.toTypeName())
                                    .addAnnotation(ClassName("dagger.assisted", "Assisted"))
                                    .build()
                            )
                        }
                    }
                    .build()
            )
            .addSuperclassConstructorParameter("initialState = %L", initialState)
            .addSuperclassConstructorParameter(
                "reducer = reducerFactory.create(%L)",
                assistedParams.joinToString(", ") { it.name!!.asString() }
            )

        // --- 2. ViewModel.Factory Interface ---
        val factoryInterface = TypeSpec.interfaceBuilder("Factory")
            .addAnnotation(ClassName("dagger.assisted", "AssistedFactory"))
            .addFunction(
                FunSpec.builder("create")
                    .addModifiers(KModifier.ABSTRACT)
                    .apply {
                        assistedParams.forEach { param ->
                            addParameter(param.name!!.asString(), param.type.toTypeName())
                        }
                    }
                    .returns(ClassName(packageName, viewModelName))
                    .build()
            )
            .build()
        viewModelBuilder.addType(factoryInterface)

        // --- 3. ViewModel.Companion Object with provideFactory ---
        val companionObject = TypeSpec.companionObjectBuilder()
            .addFunction(
                FunSpec.builder("provideFactory")
                    .addParameter("factory", ClassName(packageName, viewModelName, "Factory"))
                    .apply {
                        assistedParams.forEach { param ->
                            addParameter(param.name!!.asString(), param.type.toTypeName())
                        }
                    }
                    .returns(ClassName("androidx.lifecycle", "ViewModelProvider", "Factory"))
                    .addCode(
                        """
                        |return object : androidx.lifecycle.ViewModelProvider.Factory {
                        |    @Suppress("UNCHECKED_CAST")
                        |    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        |        return factory.create(%L) as T
                        |    }
                        |}
                        """.trimMargin(),
                        assistedParams.joinToString(", ") { it.name!!.asString() }
                    )
                    .build()
            )
            .build()
        viewModelBuilder.addType(companionObject)

        fileBuilder.addType(viewModelBuilder.build())

        // --- 4. Hilt ViewModelFactoryProvider EntryPoint ---
        val entryPointName = "${viewModelName}FactoryProvider"
        val entryPointFactoryMethodName = "${viewModelName.replaceFirstChar { it.lowercase() }}Factory"
        val entryPoint = TypeSpec.interfaceBuilder(entryPointName)
            .addAnnotation(ClassName("dagger.hilt", "EntryPoint"))
            .addAnnotation(
                AnnotationSpec.builder(ClassName("dagger.hilt", "InstallIn"))
                    .addMember("%T::class", ClassName("dagger.hilt.android.components", "ActivityComponent"))
                    .build()
            )
            .addFunction(
                FunSpec.builder(entryPointFactoryMethodName)
                    .addModifiers(KModifier.ABSTRACT)
                    .returns(ClassName(packageName, viewModelName, "Factory"))
                    .build()
            )
            .build()
        fileBuilder.addType(entryPoint)

        // --- 5. Composable 'rememberViewModel' helper function ---
        val rememberViewModelFunc = FunSpec.builder("remember$viewModelName")
            .addAnnotation(ClassName("androidx.compose.runtime", "Composable"))
            .apply {
                assistedParams.forEach { param ->
                    addParameter(param.name!!.asString(), param.type.toTypeName())
                }
            }
            .returns(ClassName(packageName, viewModelName))
            // FIX: Use MemberName correctly to reference LocalContext.current
            .addStatement("val activity = %M.current as %T", MemberName("androidx.compose.ui.platform", "LocalContext"), ClassName("android.app", "Activity"))
            .addStatement(
                "val factory = %T.fromActivity(activity, %T::class.java).%L()",
                ClassName("dagger.hilt.android", "EntryPointAccessors"),
                ClassName(packageName, entryPointName),
                entryPointFactoryMethodName
            )
            .addStatement(
                "return %M(factory = %T.provideFactory(factory, %L))",
                MemberName("androidx.lifecycle.viewmodel.compose", "viewModel"),
                ClassName(packageName, viewModelName),
                assistedParams.joinToString(", ") { it.name!!.asString() }
            )
            .build()

        fileBuilder.addFunction(rememberViewModelFunc)

        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, reducerDeclaration.containingFile!!))
    }
}
