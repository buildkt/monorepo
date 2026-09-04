package com.buildkt.habittracker.data.mapper

import com.buildkt.habittracker.data.local.entity.HabitEntryEntity
import com.buildkt.habittracker.data.remote.dto.HabitEntryDto
import com.buildkt.habittracker.domain.HabitTrackingEntry
import kotlinx.datetime.Instant

fun HabitEntryEntity.toDomain() = HabitTrackingEntry(id, habitId, value, Instant.fromEpochMilliseconds(timestamp))

fun HabitTrackingEntry.toEntity() = HabitEntryEntity(id, habitId, value, timestamp.toEpochMilliseconds())

fun HabitEntryDto.toEntity() = HabitEntryEntity(id, habit_id, value, Instant.parse(timestamp).toEpochMilliseconds())
