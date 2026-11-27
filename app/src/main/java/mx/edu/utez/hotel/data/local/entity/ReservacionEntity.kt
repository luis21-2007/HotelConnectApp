package mx.edu.utez.hotel.data.local.entity



import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "reservaciones",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idCliente"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = HabitacionEntity::class,
            parentColumns = ["idHabitacion"],
            childColumns = ["idHabitacion"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReservacionEntity(
    @PrimaryKey(autoGenerate = true) val idReserva: Int = 0,
    val folioConfirmacion: String,
    val idCliente: Int,
    val idHabitacion: Int,
    val fechaCheckIn: String,
    val fechaCheckOut: String,
    val estadoReserva: String,
    val total: Double,
    val sincronizado: Boolean = false
)