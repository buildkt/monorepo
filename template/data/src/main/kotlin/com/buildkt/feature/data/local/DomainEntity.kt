package com.buildkt.feature.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.feature.domain.Domain

@Entity(tableName = "domains")
data class DomainEntity(
    @PrimaryKey val id: String,
    val field1: String,
) {
    fun toDomain(): Domain = Domain(
        id = id,
        field1 = field1,
    )
}

fun Domain.toEntity(): DomainEntity = DomainEntity(
    id = id,
    field1 = field1,
)
