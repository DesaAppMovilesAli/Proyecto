package cr.ac.utn.proyecto_plantcare

import android.app.Application
import cr.ac.utn.proyecto_plantcare.data.local.AppDatabase
import cr.ac.utn.proyecto_plantcare.data.local.PlantRoomRepository

class PlantCareApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val plantRepository: PlantRoomRepository by lazy {
        PlantRoomRepository(database.plantDao())
    }
}