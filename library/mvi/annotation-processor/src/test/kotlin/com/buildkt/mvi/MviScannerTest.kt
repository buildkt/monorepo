package com.buildkt.mvi

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.STRING
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MviScannerTest {

    @Test
    fun `NavArgumentInfo holds name and typeName correctly`() {
        val info = NavArgumentInfo(name = "productId", typeName = STRING)
        assertEquals("productId", info.name)
        assertEquals(STRING, info.typeName)
    }

    @Test
    fun `MviScreenConfig holds configuration properties`() {
        val config = MviScreenConfig(
            uiStateDeclaration = allocateInstance<KSClassDeclaration>(),
            intentDeclaration = allocateInstance<KSClassDeclaration>(),
            requiresInitialState = true,
            generateNavigation = true
        )

        assertTrue(config.requiresInitialState)
        assertTrue(config.generateNavigation)
    }

    inline fun <reified T : Any> allocateInstance(): T = Proxy.newProxyInstance(
        T::class.java.classLoader,
        arrayOf(T::class.java)
    ) { _, method, _ ->
        when (method.returnType) {
            Boolean::class.javaPrimitiveType -> false
            Byte::class.javaPrimitiveType -> 0.toByte()
            Short::class.javaPrimitiveType -> 0.toShort()
            Char::class.javaPrimitiveType -> 0.toChar()
            Int::class.javaPrimitiveType -> 0
            Long::class.javaPrimitiveType -> 0L
            Float::class.javaPrimitiveType -> 0f
            Double::class.javaPrimitiveType -> 0.0
            else -> null
        }
    } as T
}
