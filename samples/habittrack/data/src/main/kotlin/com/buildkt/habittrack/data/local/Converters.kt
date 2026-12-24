package com.buildkt.habittrack.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate

internal class Converters {

    /** ISO text (`2026-12-24`), which sorts and compares correctly in SQL. */
    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(text: String): LocalDate = LocalDate.parse(text)

    @TypeConverter
    fun fromInstant(instant: Instant): Long = instant.toEpochMilli()

    @TypeConverter
    fun toInstant(epochMillis: Long): Instant = Instant.ofEpochMilli(epochMillis)

    @TypeConverter
    fun fromAmounts(amounts: List<Long>): String = amounts.joinToString(separator = ",")

    @TypeConverter
    fun toAmounts(text: String): List<Long> = if (text.isEmpty()) emptyList() else text.split(",").map(String::toLong)
}
