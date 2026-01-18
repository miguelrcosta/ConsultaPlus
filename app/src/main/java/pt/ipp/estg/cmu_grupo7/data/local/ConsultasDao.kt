package pt.ipp.estg.cmu_grupo7.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsultasDao {

    @Query("SELECT * FROM consultas ORDER BY data ASC, hora ASC")
    fun getAllFlow(): Flow<List<ConsultaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ConsultaEntity)

    @Query("DELETE FROM consultas WHERE id = :id")
    suspend fun deleteById(id: String)
}
