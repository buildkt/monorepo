package com.buildkt.fieldservice.domain

data class Profile(
    val id: String,
    val fullName: String,
    val role: UserRole
)

enum class UserRole {
    ADMIN,
    TECHNICIAN
}
