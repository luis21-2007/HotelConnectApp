package mx.edu.utez.hotel.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.hotel.data.local.AppDatabase
import mx.edu.utez.hotel.data.local.entity.*
import mx.edu.utez.hotel.data.remote.HotelApiService
import mx.edu.utez.hotel.data.remote.dto.HabitacionDto
import mx.edu.utez.hotel.data.remote.dto.LoginRequest
import mx.edu.utez.hotel.data.remote.dto.ReservacionDto
import mx.edu.utez.hotel.data.remote.dto.UsuarioDto
import java.text.SimpleDateFormat
import java.util.*

class HotelRepository(
    private val db: AppDatabase,
    private val api: HotelApiService
) {
    val habitaciones: Flow<List<HabitacionEntity>> = db.habitacionDao().getAllHabitaciones()
    val movimientos: Flow<List<MovimientoEntity>> = db.movimientoDao().getAllMovimientos()
    val todasLasReservaciones: Flow<List<ReservacionEntity>> = db.reservacionDao().getAllReservaciones()

    suspend fun registrarUsuario(usuario: UsuarioEntity): Long {
        var usuarioAGuardar = usuario
        try {
            val resp = api.registrarUsuario(
                UsuarioDto(
                    idUsuario = 0,
                    nombreCompleto = usuario.nombreCompleto,
                    correoElectronico = usuario.correoElectronico,
                    telefono = usuario.telefono,
                    rol = usuario.rol,
                    contrasena = usuario.contrasena,
                    fotoPerfilUri = usuario.fotoPerfilUri
                )
            )
            if (resp.isSuccessful && resp.body() != null) {
                usuarioAGuardar = usuario.copy(idUsuario = resp.body()!!.idUsuario)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val id = db.usuarioDao().insertUsuario(usuarioAGuardar)
        registrarLog("USUARIO_REGISTRADO", usuarioAGuardar.nombreCompleto, "Nuevo registro como ${usuarioAGuardar.rol}")
        return id
    }

    suspend fun autenticar(correo: String, pass: String): UsuarioEntity? {
        try {
            val resp = api.login(LoginRequest(correo = correo, contrasena = pass))
            if (resp.isSuccessful && resp.body() != null) {
                val dto = resp.body()!!
                val remoto = UsuarioEntity(
                    idUsuario = dto.idUsuario,
                    nombreCompleto = dto.nombreCompleto,
                    correoElectronico = dto.correoElectronico,
                    telefono = dto.telefono ?: "",
                    contrasena = pass,
                    rol = dto.rol,
                    fotoPerfilUri = dto.fotoPerfilUri
                )
                db.usuarioDao().insertUsuario(remoto)
                return remoto
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return db.usuarioDao().login(correo, pass)
    }

    suspend fun sincronizarHabitacionesDesdeApi() {
        try {
            val response = api.obtenerHabitaciones()
            if (response.isSuccessful) {
                response.body()?.let { listaDto ->
                    val entities = listaDto.map {
                        HabitacionEntity(
                            idHabitacion = it.idHabitacion,
                            numero = it.numero,
                            tipo = it.tipo,
                            precioNoche = it.precioNoche,
                            capacidad = it.capacidad,
                            estado = it.estado,
                            fotoUri = it.fotoUri
                        )
                    }
                    db.habitacionDao().insertAll(entities)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun crearReservacion(reserva: ReservacionEntity, nombreCliente: String) {
        val id = db.reservacionDao().insertReservacion(reserva).toInt()
        registrarLog(
            "RESERVA_CREADA",
            nombreCliente,
            "Folio ${reserva.folioConfirmacion} | Habitación ID ${reserva.idHabitacion} | Total: $${reserva.total}"
        )
        try {
            val resp = api.crearReservacion(
                ReservacionDto(
                    reserva.folioConfirmacion,
                    reserva.idCliente,
                    reserva.idHabitacion,
                    reserva.fechaCheckIn,
                    reserva.fechaCheckOut,
                    reserva.total
                )
            )
            if (resp.isSuccessful) {
                db.reservacionDao().marcarSincronizada(id)
            }
        } catch (_: Exception) { }
    }

    suspend fun registrarLog(tipo: String, responsable: String, detalle: String) {
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        db.movimientoDao().registrarMovimiento(
            MovimientoEntity(
                fechaHora = fecha,
                tipoEvento = tipo,
                usuarioResponsable = responsable,
                detallesOperacion = detalle
            )
        )
    }

    fun getReservacionesCliente(idCliente: Int): Flow<List<ReservacionEntity>> =
        db.reservacionDao().getReservacionesByCliente(idCliente)

    suspend fun getUsuarioPorId(id: Int): UsuarioEntity? = db.usuarioDao().getUsuarioById(id)

    suspend fun precargarHabitacionesSiEstaVacio() {
    }

    suspend fun cambiarEstadoHabitacion(habitacion: HabitacionEntity, nuevoEstado: String, adminNombre: String) {
        val actualizada = habitacion.copy(estado = nuevoEstado)
        db.habitacionDao().updateHabitacion(actualizada)
        registrarLog(
            "HABITACION_ACTUALIZADA",
            adminNombre,
            "Habitación #${habitacion.numero} (${habitacion.tipo}) cambió a $nuevoEstado"
        )
    }

    suspend fun cancelarReservacion(
        folio: String,
        idHabitacion: Int,
        numeroHabitacion: String,
        nombreCliente: String = "Huésped"
    ) {
        db.reservacionDao().actualizarEstadoPorFolio(folio, "CANCELADA")
        db.habitacionDao().actualizarEstado(idHabitacion, "DISPONIBLE")
        registrarLog(
            tipo = "CANCELACION",
            responsable = nombreCliente,
            detalle = "Reserva $folio cancelada. Habitación #$numeroHabitacion liberada."
        )
        try {
            api.cancelarReservacionApi(folio)
        } catch (_: Exception) { }
    }

    suspend fun realizarCheckOut(
        idHabitacion: Int,
        numeroHabitacion: String,
        adminNombre: String = "Administrador"
    ) {
        db.habitacionDao().actualizarEstado(idHabitacion, "DISPONIBLE")
        db.reservacionDao().finalizarReservaDeHabitacion(idHabitacion)
        registrarLog(
            tipo = "CHECK_OUT",
            responsable = adminNombre,
            detalle = "Check-Out operativo en habitación #$numeroHabitacion. Estado: DISPONIBLE."
        )
        try {
            api.realizarCheckOutApi(idHabitacion)
        } catch (_: Exception) { }
    }

    suspend fun agregarNuevaHabitacion(
        numero: String,
        tipo: String,
        precioNoche: Double,
        capacidad: Int,
        estado: String,
        fotoUri: String? = null,
        adminNombre: String
    ) {
        val listaActual = db.habitacionDao().getAllHabitacionesList()
        var nuevoId = (listaActual.maxOfOrNull { it.idHabitacion } ?: 0) + 1

        try {
            val resp = api.crearHabitacionApi(
                HabitacionDto(
                    idHabitacion = 0,
                    numero = numero,
                    tipo = tipo,
                    precioNoche = precioNoche,
                    capacidad = capacidad,
                    estado = estado,
                    fotoUri = fotoUri
                )
            )
            if (resp.isSuccessful && resp.body() != null) {
                nuevoId = resp.body()!!.idHabitacion
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val nuevaHabitacion = HabitacionEntity(
            idHabitacion = nuevoId,
            numero = numero,
            tipo = tipo,
            precioNoche = precioNoche,
            capacidad = capacidad,
            estado = estado,
            fotoUri = fotoUri
        )

        db.habitacionDao().insertAll(listOf(nuevaHabitacion))
        registrarLog(
            tipo = "HABITACION_CREADA",
            responsable = adminNombre,
            detalle = "Nueva habitación #$numero ($tipo) agregada | $$precioNoche MXN/noche"
        )
    }

    suspend fun eliminarHabitacion(habitacion: HabitacionEntity, adminNombre: String) {
        db.habitacionDao().deleteHabitacion(habitacion)
        registrarLog(
            "HABITACION_ELIMINADA",
            adminNombre,
            "Habitación #${habitacion.numero} (${habitacion.tipo}) eliminada del inventario"
        )
        try {
            api.eliminarHabitacionApi(habitacion.idHabitacion)
        } catch (_: Exception) { }
    }

    suspend fun actualizarPerfilUsuario(usuarioActualizado: UsuarioEntity) {
        db.usuarioDao().updateUsuario(usuarioActualizado)
        registrarLog(
            tipo = "PERFIL_ACTUALIZADO",
            responsable = usuarioActualizado.nombreCompleto,
            detalle = "El usuario actualizó sus datos de perfil (${usuarioActualizado.correoElectronico})"
        )
        try {
            api.actualizarUsuarioApi(
                id = usuarioActualizado.idUsuario,
                usuario = UsuarioDto(
                    idUsuario = usuarioActualizado.idUsuario,
                    nombreCompleto = usuarioActualizado.nombreCompleto,
                    correoElectronico = usuarioActualizado.correoElectronico,
                    telefono = usuarioActualizado.telefono,
                    rol = usuarioActualizado.rol,
                    contrasena = usuarioActualizado.contrasena,
                    fotoPerfilUri = usuarioActualizado.fotoPerfilUri
                )
            )
        } catch (_: Exception) { }
    }
}