package mx.edu.utez.hotel.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import mx.edu.utez.hotel.data.local.AppDatabase
import mx.edu.utez.hotel.data.remote.RetrofitClient
import mx.edu.utez.hotel.data.remote.dto.ReservacionDto

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(applicationContext)
        val api = RetrofitClient.apiService
        val pendientes = db.reservacionDao().getReservacionesPendientesSync()

        return try {
            for (res in pendientes) {
                val response = api.crearReservacion(
                    ReservacionDto(res.folioConfirmacion, res.idCliente, res.idHabitacion, res.fechaCheckIn, res.fechaCheckOut, res.total)
                )
                if (response.isSuccessful) {
                    db.reservacionDao().marcarSincronizada(res.idReserva)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}