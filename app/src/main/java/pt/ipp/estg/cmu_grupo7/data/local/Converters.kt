package pt.ipp.estg.cmu_grupo7.data.local

import androidx.room.TypeConverter
import pt.ipp.estg.cmu_grupo7.domain.Estado

class Converters {

    @TypeConverter
    fun fromEstado(estado: Estado): String = estado.name

    @TypeConverter
    fun toEstado(value: String): Estado = Estado.valueOf(value)
}
