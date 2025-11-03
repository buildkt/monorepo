package com.fabrik.config

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo
import javax.inject.Qualifier

@OptIn(KspExperimental::class)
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

        // Find the 'domain' property to generate qualifiers and hilt module from it
        val domainProperty = configClass.primaryConstructor?.parameters?.find { it.name?.asString() == "domain" }
        if (domainProperty != null) {
            val domainClass = domainProperty.type.resolve().declaration as KSClassDeclaration
            generateHiltModule(fileBuilder, configClassName, domainClass)
        }

        // 1. === Generate Top-Level DSL function ===
        fileBuilder.addFunction(
            FunSpec.builder(topLevelDslName)
                .addParameter("block", LambdaTypeName.get(receiver = ClassName(packageName, configBuilderName), returnType = UNIT))
                .returns(configClassName)
                .addStatement("return %T().apply(block).build()", ClassName(packageName, configBuilderName))
                .build()
        )

        // 2. === Generate nested builders for each property ===
        val configProperties = configClass.primaryConstructor!!.parameters
        configProperties.forEach { prop ->
            val propType = prop.type.resolve().declaration as KSClassDeclaration
            generateNestedBuilder(fileBuilder, propType)
        }

        // 3. === Generate the Main Configuration Builder ===
        val mainBuilderClass = TypeSpec.classBuilder(configBuilderName)

        // Add properties for each nested builder
        configProperties.forEach { prop ->
            val propTypeName = prop.type.toTypeName() as ClassName
            val nestedBuilderClassName = ClassName(packageName, "${propTypeName.simpleName}Builder")
            mainBuilderClass.addProperty(
                PropertySpec.builder(prop.name!!.asString(), nestedBuilderClassName, KModifier.PRIVATE)
                    .initializer("%T()", nestedBuilderClassName)
                    .build()
            )
            mainBuilderClass.addFunction(
                FunSpec.builder(prop.name!!.asString())
                    .addParameter("block", LambdaTypeName.get(receiver = nestedBuilderClassName, returnType = UNIT))
                    .addStatement("%N.apply(block)", prop.name!!.asString())
                    .build()
            )
        }

        // Add the build() method
        val buildFun = FunSpec.builder("build").returns(configClassName)
        val constructorArgs = configProperties.joinToString(",\n") { "    ${it.name!!.asString()} = ${it.name!!.asString()}.build()" }
        buildFun.addStatement("return %T(\n%L\n)", configClassName, constructorArgs)
        mainBuilderClass.addFunction(buildFun.build())

        fileBuilder.addType(mainBuilderClass.build())

        // 4. === Write the file ===
        fileBuilder.build().writeTo(codeGenerator, Dependencies(true, configClass.containingFile!!))
    }

    private fun generateHiltModule(
        fileBuilder: FileSpec.Builder,
        configClassName: ClassName,
        domainClass: KSClassDeclaration
    ) {
        val configPrefix = configClassName.simpleName.removeSuffix("Configuration")
        val useCaseProperties = domainClass.primaryConstructor?.parameters ?: return

        // --- 1. Generate Qualifiers ---
        val qualifiers = useCaseProperties.map { prop ->
            val useCaseName = prop.name!!.asString()
            val qualifierName = "$configPrefix${useCaseName.replaceFirstChar { it.uppercase() }}"
            val qualifierAnnotation = TypeSpec.annotationBuilder(qualifierName)
                .addAnnotation(Qualifier::class)
                .addAnnotation(
                    AnnotationSpec.builder(Retention::class)
                        .addMember("%T.BINARY", AnnotationRetention::class)
                        .build()
                )
                .build()

            fileBuilder.addType(qualifierAnnotation)
            qualifierName to prop
        }

        // --- 2. Generate EntryPoint Interface ---
        val entryPointName = "${configPrefix}EntryPoint"
        val entryPointBuilder = TypeSpec.interfaceBuilder(entryPointName)
            .addAnnotation(ClassName("dagger.hilt", "EntryPoint"))
            .addAnnotation(
                AnnotationSpec.builder(ClassName("dagger.hilt", "InstallIn"))
                    .addMember("%T::class", ClassName("dagger.hilt.android.components", "ActivityComponent"))
                    .build()
            )

        qualifiers.forEach { (qualifierName, useCaseProp) ->
            val getterName = "get$qualifierName"
            entryPointBuilder.addFunction(
                FunSpec.builder(getterName)
                    .addModifiers(KModifier.ABSTRACT)
                    .addAnnotation(ClassName(configClassName.packageName, qualifierName))
                    .returns(useCaseProp.type.toTypeName())
                    .build()
            )
        }
        fileBuilder.addType(entryPointBuilder.build())
    }


    private fun generateNestedBuilder(fileBuilder: FileSpec.Builder, nestedClass: KSClassDeclaration) {
        val packageName = nestedClass.packageName.asString()
        val nestedClassName = nestedClass.toClassName()
        val nestedBuilderName = "${nestedClassName.simpleName}Builder"

        // Avoid re-generating if already processed
        if (fileBuilder.members.any { it is TypeSpec && it.name == nestedBuilderName }) return

        val builderClass = TypeSpec.classBuilder(nestedBuilderName)
        val properties = nestedClass.primaryConstructor!!.parameters

        // Add mutable properties to the builder
        properties.forEach { prop ->
            var propTypeName = prop.type.toTypeName()
            prop.type.resolve().annotations.forEach { annotation ->
                val annotationClassName = annotation.annotationType.resolve().toClassName()
                if (annotationClassName.canonicalName == "androidx.compose.runtime.Composable") {
                    val functionType = propTypeName as LambdaTypeName
                    propTypeName = functionType.copy(annotations = listOf(AnnotationSpec.builder(annotationClassName).build()))
                }
            }
            val propertySpec = PropertySpec
                .builder(prop.name!!.asString(), propTypeName)
                .mutable(true)
                .addModifiers(KModifier.LATEINIT)
                .build()

            builderClass.addProperty(propertySpec)
        }

        // Add the build() method
        val buildFun = FunSpec.builder("build").returns(nestedClassName)
        val constructorArgs = properties.joinToString(",\n") { "    ${it.name!!.asString()} = ${it.name!!.asString()}" }
        buildFun.addStatement("return %T(\n%L\n)", nestedClassName, constructorArgs)
        builderClass.addFunction(buildFun.build())

        fileBuilder.addType(builderClass.build())
    }
}
