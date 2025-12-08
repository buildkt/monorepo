package com.buildkt.feature.userinfo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.feature.userinfo.domain.UserInfo
import kotlin.String

@Entity(tableName = "user_info")
data class UserInfoDto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val lastName: String,
)

internal fun UserInfo.toDto(): UserInfoDto = UserInfoDto(name = name, lastName = lastName)