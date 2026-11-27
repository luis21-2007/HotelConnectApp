package mx.edu.utez.hotel

import android.app.Application

class HotelConnectApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}