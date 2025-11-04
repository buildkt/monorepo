package com.fabrik.feature.billinginfo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fabrik.form.billinginfo.domain.BuyerInfo
import kotlin.String

@Entity(tableName = "buyers")
data class BuyerInfoDto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val lastName: String,
)

internal fun BuyerInfo.toDto(): BuyerInfoDto = BuyerInfoDto(name = name, lastName = lastName)