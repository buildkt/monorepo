package com.buildkt.supermarket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PaymentMethodDao {

    @Query("SELECT * FROM payment_methods ORDER BY isDefault DESC, cardholderName ASC")
    suspend fun getAll(): List<PaymentMethodEntity>

    @Query("SELECT * FROM payment_methods WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PaymentMethodEntity?

    @Query("SELECT * FROM payment_methods WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefault(): PaymentMethodEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PaymentMethodEntity)

    @Query("DELETE FROM payment_methods WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE payment_methods SET isDefault = 0")
    suspend fun clearDefault()

    @Query("UPDATE payment_methods SET isDefault = 1 WHERE id = :id")
    suspend fun setDefault(id: String)
}
