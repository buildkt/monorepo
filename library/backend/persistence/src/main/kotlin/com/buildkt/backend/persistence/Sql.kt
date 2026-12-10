package com.buildkt.backend.persistence

import java.sql.SQLException

/** `true` if this (or a cause) is a PostgreSQL unique-constraint violation (SQLSTATE 23505). */
fun Throwable.isUniqueViolation(): Boolean = generateSequence(this) { it.cause }
    .filterIsInstance<SQLException>()
    .any { it.sqlState == "23505" }

/**
 * [text] as a `LIKE` pattern that matches it anywhere: `%`, `_` and `\` in [text] match themselves, so user input
 * can't widen a search.
 */
fun containsPattern(text: String): String {
    val escaped = text
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
    return "%$escaped%"
}
