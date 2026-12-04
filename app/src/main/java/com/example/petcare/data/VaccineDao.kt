package com.example.petcare.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VaccineDao {
    @Query("SELECT * FROM vaccines WHERE petId = :petId ORDER BY nextDueOn")
    fun observeForPet(petId: String): Flow<List<VaccineEntity>>
    @Query("SELECT * FROM vaccines WHERE nextDueOn <= :untilEpochDay")
    suspend fun dueBy(untilEpochDay: Long): List<VaccineEntity>
    @Upsert
    suspend fun upsert(vaccine: VaccineEntity)
    @Delete
    suspend fun delete(vaccine: VaccineEntity)
    @Query("UPDATE vaccines SET lastNotifiedAt = :time WHERE id = :id")
    suspend fun markNotified(id: String, time: Long)
}