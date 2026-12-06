package com.example.petcare.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VaccineDao {

    @Query("SELECT * FROM vaccines WHERE petId = :petId ORDER BY nextDueOn")
    fun observeForPet(petId: String): Flow<List<VaccineEntity>>

    @Query("SELECT * FROM vaccines WHERE nextDueOn <= :untilEpochDay")
    suspend fun dueBy(untilEpochDay: Long): List<VaccineEntity>

    @Query("""
        SELECT vaccines.*, pets.name AS petName
        FROM vaccines JOIN pets ON pets.id = vaccines.petId
        WHERE vaccines.nextDueOn <= :untilEpochDay
    """)
    suspend fun dueWithPet(untilEpochDay: Long): List<VaccineReminderRow>

    @Query("""
        SELECT vaccines.*, pets.name AS petName
        FROM vaccines JOIN pets ON pets.id = vaccines.petId
    """)
    fun observeAllWithPet(): Flow<List<VaccineReminderRow>>

    @Upsert
    suspend fun upsert(vaccine: VaccineEntity)

    @Delete
    suspend fun delete(vaccine: VaccineEntity)

    @Query("UPDATE vaccines SET lastNotifiedAt = :time WHERE id = :id")
    suspend fun markNotified(id: String, time: Long)
}

data class VaccineReminderRow(
    @Embedded val vaccine: VaccineEntity,
    val petName: String
)