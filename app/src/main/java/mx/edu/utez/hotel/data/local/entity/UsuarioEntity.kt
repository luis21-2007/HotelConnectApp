package mx.edu.utez.hotel.data.local.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val idUsuario: Int = 0,
    val nombreCompleto: String,
    val correoElectronico: String,
    val telefono: String,
    val contrasena: String,
    val rol: String,
    val fotoPerfilUri: String? = null
)