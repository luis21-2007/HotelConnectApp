package mx.edu.utez.hotel.data.remote.dto

data class LoginRequest(val correo: String, val contrasena: String)

data class UsuarioDto(
    val idUsuario: Int,
    val nombreCompleto: String,
    val correoElectronico: String,
    val telefono: String = "",
    val rol: String,
    val contrasena: String = "",
    val fotoPerfilUri: String? = null
)
data class HabitacionDto(
    val idHabitacion: Int = 0,
    val numero: String,
    val tipo: String,
    val precioNoche: Double,
    val capacidad: Int,
    val estado: String,
    val fotoUri: String? = null
)

data class ReservacionDto(
    val folioConfirmacion: String,
    val idCliente: Int,
    val idHabitacion: Int,
    val fechaCheckIn: String,
    val fechaCheckOut: String,
    val total: Double
)