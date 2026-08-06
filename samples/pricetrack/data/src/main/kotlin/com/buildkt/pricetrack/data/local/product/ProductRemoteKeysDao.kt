package com.buildkt.pricetrack.data.local.product

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductRemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKey: List<ProductRemoteKeysEntity>)

    @Query("SELECT * FROM product_remote_keys WHERE productId = :productId")
    suspend fun getRemoteKeysForProductId(productId: String): ProductRemoteKeysEntity?

    @Query("DELETE FROM product_remote_keys")
    suspend fun clearRemoteKeys()
}
