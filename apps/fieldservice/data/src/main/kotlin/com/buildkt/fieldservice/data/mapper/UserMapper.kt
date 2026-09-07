package com.buildkt.fieldservice.data.mapper

import com.buildkt.fieldservice.data.local.ProfileEntity
import com.buildkt.fieldservice.data.remote.ProfileDto
import com.buildkt.fieldservice.domain.Profile
import com.buildkt.fieldservice.domain.UserRole

fun ProfileDto.toEntity(): ProfileEntity = ProfileEntity(
    id = id,
    fullName = fullName,
    role = role
)

fun ProfileEntity.toDomain(): Profile = Profile(
    id = id,
    fullName = fullName,
    role = UserRole.valueOf(role.uppercase())
)

fun Profile.toEntity(): ProfileEntity = ProfileEntity(
    id = id,
    fullName = fullName,
    role = role.name.lowercase()
)
