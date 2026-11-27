package mx.edu.utez.hotel.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.hotel.data.local.entity.HabitacionEntity
import mx.edu.utez.hotel.data.local.entity.MovimientoEntity
import mx.edu.utez.hotel.data.local.entity.ReservacionEntity
import mx.edu.utez.hotel.data.repository.HotelRepository
import mx.edu.utez.hotel.workers.HotelNotificationHelper

class HotelViewModel(private val repository: HotelRepository) : ViewModel() {

    val habitaciones: StateFlow<List<HabitacionEntity>> = repository.habitaciones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movimientos: StateFlow<List<MovimientoEntity>> = repository.movimientos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todasReservaciones: StateFlow<List<ReservacionEntity>> = repository.todasLasReservaciones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.precargarHabitacionesSiEstaVacio()
            repository.sincronizarHabitacionesDesdeApi()
        }
    }

    fun obtenerReservasCliente(idCliente: Int) = repository.getReservacionesCliente(idCliente)

    fun cotizarTotal(precioNoche: Double, noches: Int, incluirPaqueteSpa: Boolean): Double {
        val nochesValidas = if (noches < 1) 1 else noches
        val subtotal: Double = precioNoche * nochesValidas
        val extra: Double = if (incluirPaqueteSpa) 450.0 else 0.0
        val impuestos: Double = (subtotal + extra) * 0.16
        return subtotal + extra + impuestos
    }

    fun confirmarReservacion(
        idCliente: Int,
        nombreCliente: String,
        habitacion: HabitacionEntity,
        checkIn: String,
        checkOut: String,
        total: Double,
        context: Context? = null,
        onReservaCreada: (String) -> Unit
    ) {
        viewModelScope.launch {
            val numeroFolio = (100000..999999).random()
            val folio = "HC-$numeroFolio"
            val nuevaReserva = ReservacionEntity(
                folioConfirmacion = folio,
                idCliente = idCliente,
                idHabitacion = habitacion.idHabitacion,
                fechaCheckIn = checkIn,
                fechaCheckOut = checkOut,
                estadoReserva = "CONFIRMADA",
                total = total
            )
            repository.crearReservacion(nuevaReserva, nombreCliente)
            repository.cambiarEstadoHabitacion(habitacion, "OCUPADA", nombreCliente)

            context?.let {
                HotelNotificationHelper.programarNotificacionReserva(it, folio, habitacion.numero)
            }

            onReservaCreada(folio)
        }
    }

    fun cancelarReservacion(
        context: Context,
        folio: String,
        idHabitacion: Int,
        numeroHabitacion: String,
        nombreCliente: String
    ) {
        viewModelScope.launch {
            repository.cancelarReservacion(folio, idHabitacion, numeroHabitacion, nombreCliente)
            HotelNotificationHelper.mostrarNotificacion(
                context,
                "Reservación Cancelada",
                "Se canceló el folio $folio y se liberó la habitación #$numeroHabitacion."
            )
        }
    }

    fun realizarCheckOut(
        context: Context,
        idHabitacion: Int,
        numeroHabitacion: String,
        adminNombre: String
    ) {
        viewModelScope.launch {
            repository.realizarCheckOut(idHabitacion, numeroHabitacion, adminNombre)
            HotelNotificationHelper.mostrarNotificacion(
                context,
                "Check-Out Completado",
                "La habitación #$numeroHabitacion ya está disponible para nuevos huéspedes."
            )
        }
    }

    fun actualizarEstadoHabitacion(habitacion: HabitacionEntity, nuevoEstado: String, adminNombre: String) {
        viewModelScope.launch {
            repository.cambiarEstadoHabitacion(habitacion, nuevoEstado, adminNombre)
        }
    }
    fun eliminarHabitacion(habitacion: HabitacionEntity, adminNombre: String) {
        viewModelScope.launch {
            repository.eliminarHabitacion(habitacion, adminNombre)
        }
    }
    fun registrarNuevaHabitacion(
        context: Context,
        numero: String,
        tipo: String,
        precioNoche: Double,
        capacidad: Int,
        estado: String,
        fotoUri: String? = null,
        adminNombre: String,
        onHabitacionCreada: () -> Unit
    ) {
        viewModelScope.launch {
            repository.agregarNuevaHabitacion(
                numero = numero,
                tipo = tipo,
                precioNoche = precioNoche,
                capacidad = capacidad,
                estado = estado,
                fotoUri = fotoUri,
                adminNombre = adminNombre
            )
            HotelNotificationHelper.mostrarNotificacion(
                context,
                "Habitación #$numero Registrada",
                "Se dio de alta la habitación $tipo ($${precioNoche} MXN/noche)."
            )
            onHabitacionCreada()
        }
    }
}

class HotelViewModelFactory(private val repository: HotelRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HotelViewModel(repository) as T
    }
}