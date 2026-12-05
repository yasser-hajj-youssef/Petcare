package com.example.petcare.data

import androidx.room.Dao
import androidx.room.Embedded
@Dao
interface VaccineDao {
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
}
data class VaccineReminderRow(
    @Embedded val vaccine: VaccineEntity,
    val petName: String
)