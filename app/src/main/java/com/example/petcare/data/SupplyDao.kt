package com.example.petcare.data

import androidx.room.Dao

@Dao
interface SupplyDao {
    @Query("""
        SELECT supplies.*, pets.name AS petName
        FROM supplies JOIN pets ON pets.id = supplies.petId
    """)
    suspend fun allWithPet(): List<SupplyReminderRow>
    @Query("""
        SELECT supplies.*, pets.name AS petName
        FROM supplies JOIN pets ON pets.id = supplies.petId
    """)
    fun observeAllWithPet(): Flow<List<SupplyReminderRow>>
}
data class SupplyReminderRow(
    @Embedded val supply: SupplyEntity,
    val petName: String
)