package cr.ac.utn.proyecto_plantcare.data.local

import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlantRoomRepository(
    private val plantDao: PlantDao
) {

    fun getPlants(): Flow<List<Plant>> {
        return plantDao.getAllPlants().map { entities ->
            entities.map { it.toPlant() }
        }
    }

    suspend fun getById(id: Int): Plant? {
        return plantDao.getPlantById(id)?.toPlant()
    }

    suspend fun addPlant(plant: Plant): Long {
        return plantDao.insertPlant(plant.toEntity())
    }

    suspend fun updatePlant(plant: Plant): Boolean {
        return plantDao.updatePlant(plant.toEntity()) > 0
    }

    suspend fun deletePlant(id: Int): Boolean {
        return plantDao.deletePlantById(id) > 0
    }
}

