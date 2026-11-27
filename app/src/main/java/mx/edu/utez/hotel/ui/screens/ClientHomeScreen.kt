package mx.edu.utez.hotel.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import mx.edu.utez.hotel.data.local.entity.HabitacionEntity
import mx.edu.utez.hotel.data.local.entity.ReservacionEntity
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.ui.viewmodels.HotelViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientHomeScreen(
    usuario: UsuarioEntity?,
    hotelViewModel: HotelViewModel,
    onLogout: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val context = LocalContext.current
    val habitaciones by hotelViewModel.habitaciones.collectAsState()
    val misReservas by hotelViewModel.obtenerReservasCliente(usuario?.idUsuario ?: 0)
        .collectAsState(initial = emptyList())


    var queryBusqueda by remember { mutableStateOf("") }
    var filtroSeleccionado by remember { mutableStateOf("Disponibles") }
    val opcionesFiltro = listOf("Todas", "Disponibles", "Suite", "Doble", "Sencilla")


    var habitacionSeleccionada by remember { mutableStateOf<HabitacionEntity?>(null) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    val dateRangeState = rememberDateRangePickerState()

    val sdf = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    val checkIn = dateRangeState.selectedStartDateMillis?.let { sdf.format(Date(it)) } ?: "2026-12-01"
    val checkOut = dateRangeState.selectedEndDateMillis?.let { sdf.format(Date(it)) } ?: "2026-12-03"
    val nochesCalculadas = remember(dateRangeState.selectedStartDateMillis, dateRangeState.selectedEndDateMillis) {
        val start = dateRangeState.selectedStartDateMillis
        val end = dateRangeState.selectedEndDateMillis
        if (start != null && end != null && end > start) {
            TimeUnit.MILLISECONDS.toDays(end - start).toInt().coerceAtLeast(1)
        } else {
            2
        }
    }

    var incluirSpa by remember { mutableStateOf(false) }


    var reservaACancelar by remember { mutableStateOf<ReservacionEntity?>(null) }


    val habitacionesFiltradas = remember(habitaciones, queryBusqueda, filtroSeleccionado) {
        habitaciones.filter { hab ->
            val cumpleChip = when (filtroSeleccionado) {
                "Todas" -> true
                "Disponibles" -> hab.estado == "DISPONIBLE"
                else -> hab.tipo.contains(filtroSeleccionado, ignoreCase = true)
            }
            val q = queryBusqueda.trim()
            val precioMax = q.toDoubleOrNull()
            val cumpleBusqueda = if (q.isEmpty()) {
                true
            } else if (precioMax != null && precioMax > 500.0) {
                hab.precioNoche <= precioMax || hab.numero.contains(q, ignoreCase = true)
            } else {
                hab.numero.contains(q, ignoreCase = true) ||
                        hab.tipo.contains(q, ignoreCase = true)
            }
            cumpleChip && cumpleBusqueda
        }
    }


    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Aplicar Fechas")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangeState,
                title = {
                    Text(
                        text = "Selecciona Check-In y Check-Out",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                modifier = Modifier.height(460.dp)
            )
        }
    }


    reservaACancelar?.let { reserva ->
        val habAsociada = habitaciones.find { it.idHabitacion == reserva.idHabitacion }
        AlertDialog(
            onDismissRequest = { reservaACancelar = null },
            title = { Text("Cancelar Reservación") },
            text = {
                Text("¿Seguro que deseas cancelar la reserva con folio ${reserva.folioConfirmacion}? La habitación volverá a estar disponible.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        hotelViewModel.cancelarReservacion(
                            context = context,
                            folio = reserva.folioConfirmacion,
                            idHabitacion = reserva.idHabitacion,
                            numeroHabitacion = habAsociada?.numero ?: "${reserva.idHabitacion}",
                            nombreCliente = usuario?.nombreCompleto ?: "Huésped"
                        )
                        reservaACancelar = null
                        Toast.makeText(context, "Reservación cancelada", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Sí, cancelar")
                }
            },
            dismissButton = {
                TextButton(onClick = { reservaACancelar = null }) {
                    Text("Volver")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigateToProfile() }
                    ) {
                        if (usuario?.fotoPerfilUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(Uri.parse(usuario.fotoPerfilUri)),
                                contentDescription = "Perfil",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Hola, ${usuario?.nombreCompleto ?: "Huésped"}")
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateToProfile) { Text("Perfil") }
                    TextButton(onClick = onLogout) { Text("Salir") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Catálogo de Habitaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))


                OutlinedTextField(
                    value = queryBusqueda,
                    onValueChange = { queryBusqueda = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar # hab., tipo o precio máx. (ej. 1500)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    trailingIcon = {
                        if (queryBusqueda.isNotEmpty()) {
                            IconButton(onClick = { queryBusqueda = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    opcionesFiltro.forEach { opcion ->
                        FilterChip(
                            selected = filtroSeleccionado == opcion,
                            onClick = { filtroSeleccionado = opcion },
                            label = { Text(opcion) }
                        )
                    }
                }
            }

            if (habitacionesFiltradas.isEmpty()) {
                item {
                    Text(
                        text = "No se encontraron habitaciones con ese filtro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            items(habitacionesFiltradas) { hab ->
                val estaDisponible = hab.estado == "DISPONIBLE"
                val listaFotos = remember(hab.fotoUri) {
                    hab.fotoUri?.split("|||")?.filter { it.isNotBlank() } ?: emptyList()
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (habitacionSeleccionada?.idHabitacion == hab.idHabitacion)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        if (listaFotos.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listaFotos.forEachIndexed { idx, uriStr ->
                                    Image(
                                        painter = rememberAsyncImagePainter(Uri.parse(uriStr)),
                                        contentDescription = "Foto ${idx + 1} Habitación ${hab.numero}",
                                        modifier = Modifier
                                            .width(if (listaFotos.size == 1) 280.dp else 210.dp)
                                            .height(145.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Habitación #${hab.numero} - ${hab.tipo}", fontWeight = FontWeight.Bold)
                                Text("Capacidad: ${hab.capacidad} personas")
                                Text("$${hab.precioNoche} MXN / noche", color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Estado: ${hab.estado}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (estaDisponible) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                enabled = estaDisponible,
                                onClick = { habitacionSeleccionada = hab }
                            ) {
                                Text(
                                    when {
                                        !estaDisponible -> "No disp."
                                        habitacionSeleccionada?.idHabitacion == hab.idHabitacion -> "Seleccionada"
                                        else -> "Cotizar"
                                    }
                                )
                            }
                        }
                    }
                }
            }


            habitacionSeleccionada?.let { hab ->
                item {
                    val totalCotizado = hotelViewModel.cotizarTotal(hab.precioNoche, nochesCalculadas, incluirSpa)

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Cotización y Reserva - Hab. #${hab.numero}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = { mostrarDatePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = "Calendario")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Entrada: $checkIn  |  Salida: $checkOut")
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Estancia calculada: $nochesCalculadas ${if (nochesCalculadas == 1) "noche" else "noches"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = incluirSpa, onCheckedChange = { incluirSpa = it })
                                Text("Paquete Promocional Spa & Desayuno (+$450)")
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                "Total con IVA (16%): $${String.format(Locale.getDefault(), "%.2f", totalCotizado)} MXN",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (usuario != null) {
                                        hotelViewModel.confirmarReservacion(
                                            idCliente = usuario.idUsuario,
                                            nombreCliente = usuario.nombreCompleto,
                                            habitacion = hab,
                                            checkIn = checkIn,
                                            checkOut = checkOut,
                                            total = totalCotizado,
                                            context = context
                                        ) { folio ->
                                            habitacionSeleccionada = null
                                            Toast.makeText(context, "¡Reserva confirmada! Folio: $folio", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Confirmar Reservación")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mis Reservaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            items(misReservas) { res ->
                val esActiva = res.estadoReserva == "CONFIRMADA"
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Folio: ${res.folioConfirmacion}", fontWeight = FontWeight.Bold)
                            Text(
                                text = res.estadoReserva,
                                fontWeight = FontWeight.Bold,
                                color = when (res.estadoReserva) {
                                    "CONFIRMADA" -> Color(0xFF2E7D32)
                                    "CANCELADA" -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Entrada: ${res.fechaCheckIn} | Salida: ${res.fechaCheckOut}")
                        Text("Total pagado: $${String.format(Locale.getDefault(), "%.2f", res.total)} MXN")

                        if (esActiva) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { reservaACancelar = res },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Cancelar Reservación")
                            }
                        }
                    }
                }
            }
        }
    }
}