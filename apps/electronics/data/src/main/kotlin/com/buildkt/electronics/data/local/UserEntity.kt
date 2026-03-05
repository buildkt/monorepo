package com.buildkt.electronics.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.electronics.domain.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val passwordHash: String,
) {
    fun toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        avatarUrl = avatarUrl,
    )
}

fun User.toEntity(passwordHash: String): UserEntity = UserEntity(
    id = id,
    name = name,
    email = email,
    avatarUrl = avatarUrl,
    passwordHash = passwordHash,
)
