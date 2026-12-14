
package cr.ac.utn.proyecto_plantcare.data.local

import androidx.room.TypeConverter
import cr.ac.utn.proyecto_plantcare.domain.model.PlantLocation
import cr.ac.utn.proyecto_plantcare.domain.model.WateringFrequency
import java.time.LocalDate

class Converters {

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun fromPlantLocation(value: PlantLocation?): String? {
        return value?.name
    }

    @TypeConverter
    fun toPlantLocation(value: String?): PlantLocation? {
        return value?.let { PlantLocation.valueOf(it) }
    }

    @TypeConverter
    fun fromWateringFrequency(value: WateringFrequency?): String? {
        return value?.name
    }

    @TypeConverter
    fun toWateringFrequency(value: String?): WateringFrequency? {
        return value?.let { WateringFrequency.valueOf(it) }
    }
}
