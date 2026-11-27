package mx.edu.utez.hotel.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import mx.edu.utez.hotel.data.local.entity.MovimientoEntity

@Dao
interface MovimientoDao {
    @Insert
    suspend fun registrarMovimiento(movimiento: MovimientoEntity)

    @Query("SELECT * FROM movimientos ORDER BY idMovimiento DESC")
    fun getAllMovimientos(): Flow<List<MovimientoEntity>>
}