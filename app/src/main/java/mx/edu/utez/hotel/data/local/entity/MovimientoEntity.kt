package mx.edu.utez.hotel.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class MovimientoEntity(
    @PrimaryKey(autoGenerate = true) val idMovimiento: Int = 0,
    val fechaHora: String,
    val tipoEvento: String,
    val usuarioResponsable: String,
    val detallesOperacion: String
)