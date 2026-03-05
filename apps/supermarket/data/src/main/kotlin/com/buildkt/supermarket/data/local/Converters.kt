package com.buildkt.supermarket.data.local

import androidx.room.TypeConverter
import com.buildkt.supermarket.domain.CardType
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.OrderStatus
import com.buildkt.supermarket.domain.ProductCategory
import com.buildkt.supermarket.domain.PromotionType

class Converters {

    @TypeConverter
    fun fromProductCategory(value: ProductCategory): String = value.name

    @TypeConverter
    fun toProductCategory(value: String): ProductCategory = ProductCategory.valueOf(value)

    @TypeConverter
    fun fromPromotionType(value: PromotionType): String = value.name

    @TypeConverter
    fun toPromotionType(value: String): PromotionType = PromotionType.valueOf(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)

    @TypeConverter
    fun fromDeliveryMethod(value: DeliveryMethod): String = value.name

    @TypeConverter
    fun toDeliveryMethod(value: String): DeliveryMethod = DeliveryMethod.valueOf(value)

    @TypeConverter
    fun fromCardType(value: CardType): String = value.name

    @TypeConverter
    fun toCardType(value: String): CardType = CardType.valueOf(value)

    @TypeConverter
    fun fromStringList(value: List<String>?): String? = value?.joinToString(",")

    @TypeConverter
    fun toStringList(value: String?): List<String>? = value?.split(",")?.filter { it.isNotEmpty() }

    @TypeConverter
    fun fromOrderItemsJson(value: String): List<OrderItemData> {
        if (value.isEmpty()) return emptyList()
        return value.split("|").map { itemStr ->
            val parts = itemStr.split(";")
            OrderItemData(
                productId = parts[0],
                productTitle = parts[1],
                productImageUrl = parts[2],
                quantity = parts[3].toInt(),
                unitPrice = parts[4].toDouble(),
            )
        }
    }

    @TypeConverter
    fun toOrderItemsJson(items: List<OrderItemData>): String {
        return items.joinToString("|") { item ->
            "${item.productId};${item.productTitle};${item.productImageUrl};${item.quantity};${item.unitPrice}"
        }
    }
}

data class OrderItemData(
    val productId: String,
    val productTitle: String,
    val productImageUrl: String,
    val quantity: Int,
    val unitPrice: Double,
)
