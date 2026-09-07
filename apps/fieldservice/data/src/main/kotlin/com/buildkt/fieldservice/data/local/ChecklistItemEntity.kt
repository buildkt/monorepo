package com.buildkt.fieldservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val description: String,
    val isCompleted: Boolean,
    val resultType: String,
    val textValue: String?,
    val photoUrl: String?,
    val isPendingSync: Boolean = false
)
