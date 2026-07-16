package com.buildkt.supermarket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AddressDao {

    @Query("SELECT * FROM addresses ORDER BY isDefault DESC, fullName ASC")
    suspend fun getAll(): List<AddressEntity>

    @Query("SELECT * FROM addresses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AddressEntity?

    @Query("SELECT * FROM addresses WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefault(): AddressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AddressEntity)

    @Update
    suspend fun update(entity: AddressEntity)

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE addresses SET isDefault = 0")
    suspend fun clearDefault()

    @Query("UPDATE addresses SET isDefault = 1 WHERE id = :id")
    suspend fun setDefault(id: String)
}
