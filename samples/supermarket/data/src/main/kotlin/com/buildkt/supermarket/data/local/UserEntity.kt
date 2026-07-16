package com.buildkt.supermarket.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val defaultAddressId: String?,
    val defaultPaymentMethodId: String?,
) {
    fun toDomain(): User = User(
        id = id,
        email = email,
        displayName = displayName,
        avatarUrl = avatarUrl,
        defaultAddressId = defaultAddressId,
        defaultPaymentMethodId = defaultPaymentMethodId,
    )
}

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    email = email,
    displayName = displayName,
    avatarUrl = avatarUrl,
    defaultAddressId = defaultAddressId,
    defaultPaymentMethodId = defaultPaymentMethodId,
)
