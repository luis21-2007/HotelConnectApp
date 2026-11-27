package mx.edu.utez.hotel


import android.content.Context
import mx.edu.utez.hotel.data.local.AppDatabase
import mx.edu.utez.hotel.data.local.SessionManager
import mx.edu.utez.hotel.data.remote.RetrofitClient
import mx.edu.utez.hotel.data.repository.HotelRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    val sessionManager = SessionManager(context)
    val hotelRepository = HotelRepository(database, RetrofitClient.apiService)
}