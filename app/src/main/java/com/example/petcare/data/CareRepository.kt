package com.example.petcare.data
import kotlinx.coroutines.flow.Flow
class CareRepository( private val dao: CareDao,
                      private val vaccineDao: VaccineDao,
                      private val supplyDao: SupplyDao) {
    fun observeTasks(petId: String): Flow<List<CareTaskEntity>> = dao.observeTasks(petId)
    fun observeLogs(petId: String): Flow<List<CareLogEntity>> = dao.observeLogs(petId)
    suspend fun addTask(petId: String, title: String, frequencyDays: Int) {
        dao.upsertTask(
            CareTaskEntity(petId = petId, title = title.trim(), frequencyDays = frequencyDays)
        )
    }
    suspend fun completeTask(task: CareTaskEntity, now: Long = System.currentTimeMillis()) {
        dao.completeTask(task, now)
    }
    suspend fun setReminder(taskId: String, time: String?) {
        dao.setReminder(taskId, time)
    }
    fun observeVaccines(petId: String): Flow<List<VaccineEntity>> = vaccineDao.observeForPet(petId)
    suspend fun saveVaccine(vaccine: VaccineEntity) = vaccineDao.upsert(vaccine)
    suspend fun deleteVaccine(vaccine: VaccineEntity) = vaccineDao.delete(vaccine)

    fun observeSupplies(petId: String): Flow<List<SupplyEntity>> = supplyDao.observeForPet(petId)
    suspend fun saveSupply(supply: SupplyEntity) = supplyDao.upsert(supply)
    suspend fun deleteSupply(supply: SupplyEntity) = supplyDao.delete(supply)
    suspend fun updateTask(task: CareTaskEntity, title: String, frequencyDays: Int) {
        dao.upsertTask(task.copy(title = title.trim(), frequencyDays = frequencyDays))
    }

    suspend fun deleteTask(task: CareTaskEntity) {
        dao.deleteTask(task)
    }
}