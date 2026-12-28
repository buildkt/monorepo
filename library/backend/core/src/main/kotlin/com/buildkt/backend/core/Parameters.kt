package com.buildkt.backend.core

import io.ktor.http.Parameters
import java.util.UUID

/** The path or query parameter [name] as a UUID; a 400 if it's missing or malformed. */
fun Parameters.uuid(name: String): UUID {
    val value = get(name) ?: throw ApiException.badRequest("Missing parameter '$name'")
    return runCatching { UUID.fromString(value) }.getOrNull()
        ?.takeIf { it.toString().equals(value, ignoreCase = true) }
        ?: throw ApiException.badRequest("Parameter '$name' must be a UUID")
}

/** The optional query parameter [name] as an Int within [range], [default] when absent; a 400 otherwise. */
fun Parameters.int(name: String, default: Int, range: IntRange): Int {
    val value = get(name) ?: return default
    return value.toIntOrNull()?.takeIf { it in range }
        ?: throw ApiException.badRequest("Parameter '$name' must be a number in $range")
}

/** The optional query parameter [name], `null` when absent or blank. */
fun Parameters.text(name: String): String? = get(name)?.trim()?.takeIf { it.isNotEmpty() }
