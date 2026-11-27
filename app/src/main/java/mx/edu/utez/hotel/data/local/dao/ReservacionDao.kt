package mx.edu.utez.hotel.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import mx.edu.utez.hotel.data.local.entity.ReservacionEntity

@Dao
interface ReservacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservacion(reservacion: ReservacionEntity): Long

    @Query("SELECT * FROM reservaciones WHERE idCliente = :idCliente")
    fun getReservacionesByCliente(idCliente: Int): Flow<List<ReservacionEntity>>

    @Query("SELECT * FROM reservaciones")
    fun getAllReservaciones(): Flow<List<ReservacionEntity>>

    @Query("SELECT * FROM reservaciones WHERE sincronizado = 0")
    suspend fun getReservacionesPendientesSync(): List<ReservacionEntity>

    @Query("UPDATE reservaciones SET sincronizado = 1 WHERE idReserva = :id")
    suspend fun marcarSincronizada(id: Int)

    @Query("UPDATE reservaciones SET estadoReserva = :nuevoEstado WHERE folioConfirmacion = :folio")
    suspend fun actualizarEstadoPorFolio(folio: String, nuevoEstado: String)

    @Query("UPDATE reservaciones SET estadoReserva = 'FINALIZADA' WHERE idHabitacion = :idHabitacion AND estadoReserva = 'CONFIRMADA'")
    suspend fun finalizarReservaDeHabitacion(idHabitacion: Int)
}