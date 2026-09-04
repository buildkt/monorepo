package com.buildkt.habittracker.data.mapper

import com.buildkt.habittracker.data.local.entity.HabitEntity
import com.buildkt.habittracker.data.remote.dto.HabitDto
import com.buildkt.habittracker.domain.Habit

fun HabitEntity.toDomain() = Habit(id, name, unit, colorHex, isPreset)

fun Habit.toEntity() = HabitEntity(id, name, unit, colorHex, isPreset)

fun HabitDto.toEntity() = HabitEntity(id, name, unit, color_hex, is_preset)

fun HabitEntity.toDto() = HabitDto(id, name, unit, colorHex, isPreset)
