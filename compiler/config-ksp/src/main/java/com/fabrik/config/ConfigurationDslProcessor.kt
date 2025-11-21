package com.fabrik.config

import com.fabrik.mvi.GenerateConfigurationDsl
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo

class ConfigurationDslProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(GenerateConfigurationDsl::class.qualifiedName!!)
        val (validSymbols, invalidSymbols) = symbols.partition { it.validate() }

        validSymbols
            .filterIsInstance<KSClassDeclaration>()
            .forEach { classDeclaration ->
                try {
                    processConfiguration(classDeclaration)
                } catch (e: Exception) {
                    logger.error("Failed to process ${classDeclaration.simpleName.asString()}: ${e.stackTraceToString()}", classDeclaration)
                }
            }
        return invalidSymbols
    }

    private fun processConfiguration(configClass: KSClassDeclaration) {
        if (Modifier.DATA !in configClass.modifiers) {
            logger.error("@GenerateConfigurationDsl can only be applied to data classes.", configClass)
            return
        }

        val packageName = configClass.packageName.asString()
        val configClassName = configClass.toClassName()
        val configBuilderName = "${configClassName.simpleName}Builder"
        val topLevelDslName = configClassName.simpleName.replaceFirstChar { it.lowercase() }
        val dslFileName = "${configClassName.simpleName}Generated"
        val fileBuilder = FileSpec.builder(packageName, dslFileName)

        // Generate Top-Level DSL function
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

        // --- NEW LOGIC: Differentiate between screen and flow configurations ---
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
                    // --- STRATEGY FOR FLOW BUILDER (e.g., BillingInfoConfiguration) ---
                    val nestedConfigClassName = propType.toTypeName() as ClassName
                    val nestedConfigBuilderName = "${nestedConfigClassName.simpleName}Builder"
                    // START of the fix
                    val nestedConfigDslName = nestedConfigClassName.simpleName.replaceFirstChar { it.lowercase() }
                    val nestedConfigDslMember = MemberName(nestedConfigClassName.packageName, nestedConfigDslName)
                    // END of the fix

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
                            // Use the MemberName to ensure the import is added
                            .addStatement("this.%N = %M(route, block)", propName, nestedConfigDslMember)
                            .build()
                    )

                } else if (propDeclaration is KSClassDeclaration && propDeclaration.classKind == ClassKind.CLASS && Modifier.DATA in propDeclaration.modifiers) {
                    // --- STRATEGY FOR SCREEN BUILDER (e.g., BuyerInfoConfiguration) ---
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

        // --- Generate build() method ---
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
            // --- "Defaults Object" strategy for SideEffects ---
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
            // --- "Lateinit" strategy for UI and other builders ---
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

        // --- Build() method ---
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
        val COMPOSE_RUNTIME = ClassName("androidx.compose.runtime", "Composable")
    }
}
