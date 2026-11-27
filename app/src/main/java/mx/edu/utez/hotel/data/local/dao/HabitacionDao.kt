package mx.edu.utez.hotel.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import mx.edu.utez.hotel.data.local.entity.HabitacionEntity

@Dao
interface HabitacionDao {
    @Query("SELECT * FROM habitaciones")
    fun getAllHabitaciones(): Flow<List<HabitacionEntity>>

    @Query("SELECT * FROM habitaciones WHERE estado = 'DISPONIBLE'")
    fun getHabitacionesDisponibles(): Flow<List<HabitacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habitaciones: List<HabitacionEntity>)

    @Update
    suspend fun updateHabitacion(habitacion: HabitacionEntity)

    @Query("UPDATE habitaciones SET estado = :nuevoEstado WHERE idHabitacion = :idHabitacion")
    suspend fun actualizarEstado(idHabitacion: Int, nuevoEstado: String)

    @Query("SELECT * FROM habitaciones")
    suspend fun getAllHabitacionesList(): List<HabitacionEntity>

    @Delete
    suspend fun deleteHabitacion(habitacion: HabitacionEntity)
}