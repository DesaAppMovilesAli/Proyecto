package cr.ac.utn.proyecto_plantcare.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import cr.ac.utn.proyecto_plantcare.domain.model.PlantLocation
import cr.ac.utn.proyecto_plantcare.domain.model.WateringFrequency
import java.time.LocalDate

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val species: String,
    val location: PlantLocation,
    val wateringFrequency: WateringFrequency,
    val notes: String,
    val photo: String,
    val acquisitionDate: LocalDate,
    val locationName: String,
    val latitude: Double?,
    val longitude: Double?
)

fun PlantEntity.toPlant(): Plant {
    return Plant(
        id = id,
        name = name,
        species = species,
        location = location,
        wateringFrequency = wateringFrequency,
        notes = notes,
        photo = photo,
        acquisitionDate = acquisitionDate,
        locationName = locationName,
        latitude = latitude,
        longitude = longitude
    )
}

fun Plant.toEntity(): PlantEntity {
    return PlantEntity(
        id = id,
        name = name,
        species = species,
        location = location,
        wateringFrequency = wateringFrequency,
        notes = notes,
        photo = photo,
        acquisitionDate = acquisitionDate,
        locationName = locationName,
        latitude = latitude,
        longitude = longitude
    )
}
