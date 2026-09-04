package com.buildkt.fieldservice.domain

data class ChecklistItem(
    val id: String,
    val description: String,
    val isCompleted: Boolean = false,
    val resultType: ItemType,
    val textValue: String? = null,
    val photoUrl: String? = null
)

enum class ItemType {
    BOOLEAN,
    TEXT,
    PHOTO
}
