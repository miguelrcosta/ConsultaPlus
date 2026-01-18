package pt.ipp.estg.cmu_grupo7.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ConsultaEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ConsultasDatabase : RoomDatabase() {
    abstract fun consultasDao(): ConsultasDao

    companion object {
        @Volatile
        private var INSTANCE: ConsultasDatabase? = null

        fun getInstance(context: Context): ConsultasDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ConsultasDatabase::class.java,
                    "consultas_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
