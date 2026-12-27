package com.example.petcare.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.petcare.PetCareApplication
import com.example.petcare.data.CareRepository
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.VaccineEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodayViewModel(
    private val careRepository: CareRepository
) : ViewModel() {

    val items: StateFlow<List<TodayItem>> = combine(
        careRepository.observeTasksWithPet(),
        careRepository.observeVaccinesWithPet(),
        careRepository.observeSuppliesWithPet()
    ) { tasks, vaccines, supplies ->

        buildTodayItems(
            tasks,
            vaccines,
            supplies,
            System.currentTimeMillis()
        )

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    // Complete a care task
    fun markDone(task: CareTaskEntity) {

        viewModelScope.launch {
            careRepository.completeTask(task)
        }
    }

    // Complete a vaccination
    fun completeVaccine(
        vaccine: VaccineEntity,
        nextDueOn: Long
    ) {

        val today = LocalDate.now().toEpochDay()

        if (nextDueOn <= today) return

        viewModelScope.launch {

            careRepository.saveVaccine(
                vaccine.copy(
                    givenOn = today,
                    nextDueOn = nextDueOn,
                    lastNotifiedAt = null
                )
            )
        }
    }

    companion object {

        val Factory = viewModelFactory {

            initializer {

                val app =
                    this[APPLICATION_KEY] as PetCareApplication

                TodayViewModel(
                    app.container.careRepository
                )
            }
        }
    }
}