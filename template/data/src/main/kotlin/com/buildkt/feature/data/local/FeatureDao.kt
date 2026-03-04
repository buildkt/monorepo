package com.buildkt.feature.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface FeatureDao {

    @Query("SELECT * FROM domains ORDER BY field1 ASC")
    suspend fun getAll(): List<DomainEntity>

    @Query("SELECT * FROM domains WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DomainEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DomainEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DomainEntity>)

    @Update
    suspend fun update(entity: DomainEntity)

    @Query("DELETE FROM domains WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM domains")
    suspend fun count(): Int
}
