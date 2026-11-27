package mx.edu.utez.hotel.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf

object HotelNotificationHelper {
    private const val CHANNEL_ID = "hotel_connect_channel"

    fun mostrarNotificacion(context: Context, titulo: String, mensaje: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones Hotel Connect",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas de reservaciones y sincronización"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
    }

    fun programarNotificacionReserva(context: Context, folio: String, habitacion: String) {
        val data = workDataOf(
            "titulo" to "Reservación Confirmada ($folio)",
            "mensaje" to "Tu estancia en la habitación $habitacion está lista."
        )
        val workRequest = OneTimeWorkRequestBuilder<HotelNotificationWorker>()
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}

class HotelNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val titulo = inputData.getString("titulo") ?: "Hotel Connect"
        val mensaje = inputData.getString("mensaje") ?: "Operación sincronizada con éxito"
        HotelNotificationHelper.mostrarNotificacion(applicationContext, titulo, mensaje)
        return Result.success()
    }
}