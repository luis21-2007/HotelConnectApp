package mx.edu.utez.hotel.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habitaciones")
data class HabitacionEntity(
    @PrimaryKey val idHabitacion: Int,
    val numero: String,
    val tipo: String,
    val precioNoche: Double,
    val capacidad: Int,
    val estado: String,
    val fotoUri: String? = null
)