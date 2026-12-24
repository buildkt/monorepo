package com.buildkt.detekt

import org.jetbrains.kotlin.idea.references.KtReference
import org.jetbrains.kotlin.psi.KtSimpleNameExpression

/** This name as a Kotlin reference; `resolveToSymbol()` gives the declaration it refers to. */
internal val KtSimpleNameExpression.kotlinReference: KtReference?
    get() = references.firstNotNullOfOrNull { it as? KtReference }
