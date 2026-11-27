package mx.edu.utez.hotel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import mx.edu.utez.hotel.navigation.AppNavGraph
import mx.edu.utez.hotel.ui.theme.HotelConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as HotelConnectApplication).container
        setContent {
            HotelConnectTheme {
                AppNavGraph(container = appContainer)
            }
        }
    }
}