package com.example.petcare.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplyDao {

    @Query("SELECT * FROM supplies WHERE petId = :petId ORDER BY name COLLATE NOCASE")
    fun observeForPet(petId: String): Flow<List<SupplyEntity>>

    @Query("SELECT * FROM supplies")
    suspend fun getAll(): List<SupplyEntity>

    @Upsert
    suspend fun upsert(supply: SupplyEntity)

    @Delete
    suspend fun delete(supply: SupplyEntity)

    @Query("UPDATE supplies SET lastNotifiedAt = :time WHERE id = :id")
    suspend fun markNotified(id: String, time: Long)
}