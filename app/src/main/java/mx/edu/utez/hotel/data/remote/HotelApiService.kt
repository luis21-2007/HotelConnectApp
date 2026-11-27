package mx.edu.utez.hotel.data.remote

import mx.edu.utez.hotel.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface HotelApiService {
    @POST("usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("usuarios/registro")
    suspend fun registrarUsuario(@Body usuario: UsuarioDto): Response<UsuarioDto>

    @GET("habitaciones")
    suspend fun obtenerHabitaciones(): Response<List<HabitacionDto>>

    @POST("reservaciones")
    suspend fun crearReservacion(@Body reserva: ReservacionDto): Response<ReservacionDto>

    @PUT("reservaciones/{folio}/cancelar")
    suspend fun cancelarReservacionApi(@Path("folio") folio: String): Response<ReservacionDto>

    @PUT("habitaciones/{id}/checkout")
    suspend fun realizarCheckOutApi(@Path("id") idHabitacion: Int): Response<HabitacionDto>

    @POST("habitaciones")
    suspend fun crearHabitacionApi(@Body habitacion: HabitacionDto): Response<HabitacionDto>

    @DELETE("habitaciones/{id}")
    suspend fun eliminarHabitacionApi(@Path("id") id: Int): Response<Unit>

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuarioApi(
        @Path("id") id: Int,
        @Body usuario: UsuarioDto
    ): Response<UsuarioDto>
}