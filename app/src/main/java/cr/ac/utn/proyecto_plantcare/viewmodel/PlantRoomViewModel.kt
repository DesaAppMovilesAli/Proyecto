package cr.ac.utn.proyecto_plantcare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cr.ac.utn.proyecto_plantcare.PlantCareApp
import cr.ac.utn.proyecto_plantcare.data.local.PlantRoomRepository
import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class PlantRoomViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: PlantRoomRepository =
        (application as PlantCareApp).plantRepository

    val plants: StateFlow<List<Plant>> =
        repository.getPlants().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    suspend fun getPlantById(id: Int): Plant? {
        return repository.getById(id)
    }

    fun createPlant(
        plant: Plant,
        onComplete: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {

            try {

                if (!isValidPlant(plant) || plant.id != 0) {
                    onError()
                    return@launch
                }

                repository.addPlant(plant)
                onComplete()

            } catch (e: Exception) {
                onError()
            }
        }
    }

    fun updatePlant(
        plant: Plant,
        onComplete: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {

            try {

                if (!isValidPlant(plant) || plant.id <= 0) {
                    onError()
                    return@launch
                }

                if (repository.updatePlant(plant)) {
                    onComplete()
                } else {
                    onError()
                }

            } catch (e: Exception) {
                onError()
            }
        }
    }

    fun removePlant(
        id: Int,
        onComplete: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {

            try {

                if (id > 0 && repository.deletePlant(id)) {
                    onComplete()
                } else {
                    onError()
                }

            } catch (e: Exception) {
                onError()
            }
        }
    }

    private fun isValidPlant(plant: Plant): Boolean {

        return plant.name.isNotBlank() &&
                plant.name.length <= 80 &&
                plant.species.isNotBlank() &&
                plant.species.length <= 100 &&
                plant.notes.length <= 500 &&
                !plant.acquisitionDate.isAfter(LocalDate.now())
    }

    class Factory(
        private val application: Application
    ) : ViewModelProvider.Factory {

        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (modelClass.isAssignableFrom(
                    PlantRoomViewModel::class.java
                )
            ) {
                @Suppress("UNCHECKED_CAST")
                return PlantRoomViewModel(application) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}

