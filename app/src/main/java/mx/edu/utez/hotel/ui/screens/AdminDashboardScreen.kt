package mx.edu.utez.hotel.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.edu.utez.hotel.data.local.entity.HabitacionEntity
import mx.edu.utez.hotel.data.local.entity.ReservacionEntity
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.ui.viewmodels.HotelViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    admin: UsuarioEntity?,
    hotelViewModel: HotelViewModel,
    onLogout: () -> Unit,
    onNavigateToAddRoom: () -> Unit
) {
    val context = LocalContext.current
    val habitaciones by hotelViewModel.habitaciones.collectAsState()
    val movimientos by hotelViewModel.movimientos.collectAsState()
    val reservaciones by hotelViewModel.todasReservaciones.collectAsState()


    var habitacionAEliminar by remember { mutableStateOf<HabitacionEntity?>(null) }

    val disponibles = habitaciones.count { it.estado == "DISPONIBLE" }
    val ocupadas = habitaciones.count { it.estado == "OCUPADA" }
    val mantenimiento = habitaciones.count { it.estado == "MANTENIMIENTO" }


    val ingresosTotales = remember(reservaciones) {
        reservaciones
            .filter { it.estadoReserva != "CANCELADA" }
            .sumOf { it.total }
    }
    val porcentajeOcupacion = remember(habitaciones, ocupadas) {
        if (habitaciones.isEmpty()) 0 else ((ocupadas.toFloat() / habitaciones.size.toFloat()) * 100).toInt()
    }

    habitacionAEliminar?.let { hab ->
        AlertDialog(
            onDismissRequest = { habitacionAEliminar = null },
            title = {
                Text(
                    text = "Confirmar Eliminación",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar permanentemente la Habitación #${hab.numero} (${hab.tipo})? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        hotelViewModel.eliminarHabitacion(
                            habitacion = hab,
                            adminNombre = admin?.nombreCompleto ?: "Admin"
                        )
                        Toast.makeText(
                            context,
                            "Habitación #${hab.numero} eliminada",
                            Toast.LENGTH_SHORT
                        ).show()
                        habitacionAEliminar = null
                    }
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { habitacionAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Admin - Hotel Connect") },
                actions = {
                    TextButton(onClick = onLogout) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddRoom,
                icon = { Icon(Icons.Default.Add, contentDescription = "Agregar") },
                text = { Text("Nueva Habitación") }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Ingresos Acumulados", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$${String.format(Locale.getDefault(), "%.2f", ingresosTotales)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("MXN (IVA inc.)", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Tasa de Ocupación", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$porcentajeOcupacion%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text("$ocupadas de ${habitaciones.size} habs.", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }


            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Disponibles", fontWeight = FontWeight.Bold)
                            Text("$disponibles", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ocupadas", fontWeight = FontWeight.Bold)
                            Text("$ocupadas", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Mantenimiento", fontWeight = FontWeight.Bold)
                            Text("$mantenimiento", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                GraficaHabitacionesReservadas(
                    habitaciones = habitaciones,
                    reservaciones = reservaciones
                )
            }

            item {
                Text("Inventario y Operación de Habitaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(habitaciones) { hab ->
                val estaOcupada = hab.estado == "OCUPADA"
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hab. #${hab.numero} (${hab.tipo})",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hab.estado,
                                fontWeight = FontWeight.Bold,
                                color = when (hab.estado) {
                                    "DISPONIBLE" -> Color(0xFF2E7D32)
                                    "OCUPADA" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (estaOcupada) {
                                Button(
                                    onClick = {
                                        hotelViewModel.realizarCheckOut(
                                            context = context,
                                            idHabitacion = hab.idHabitacion,
                                            numeroHabitacion = hab.numero,
                                            adminNombre = admin?.nombreCompleto ?: "Admin"
                                        )
                                        Toast.makeText(
                                            context,
                                            "Check-Out registrado en Hab. #${hab.numero}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                ) {
                                    Text("Registrar Check-Out")
                                }
                            } else {
                                OutlinedButton(
                                    enabled = hab.estado != "DISPONIBLE",
                                    onClick = {
                                        hotelViewModel.actualizarEstadoHabitacion(
                                            hab,
                                            "DISPONIBLE",
                                            admin?.nombreCompleto ?: "Admin"
                                        )
                                    }
                                ) {
                                    Text("Disponible")
                                }
                            }

                            OutlinedButton(
                                enabled = hab.estado != "MANTENIMIENTO" && !estaOcupada,
                                onClick = {
                                    hotelViewModel.actualizarEstadoHabitacion(
                                        hab,
                                        "MANTENIMIENTO",
                                        admin?.nombreCompleto ?: "Admin"
                                    )
                                }
                            ) {
                                Text("Mantenimiento")
                            }

                            OutlinedButton(
                                enabled = !estaOcupada,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                onClick = {
                                    // Abre el modal de confirmación en lugar de borrar directo
                                    habitacionAEliminar = hab
                                }
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }


            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Bitácora de Movimientos Operativos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(movimientos) { mov ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("[${mov.fechaHora}] ${mov.tipoEvento}", fontWeight = FontWeight.Bold)
                        Text("Responsable: ${mov.usuarioResponsable}")
                        Text(mov.detallesOperacion, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun GraficaHabitacionesReservadas(
    habitaciones: List<HabitacionEntity>,
    reservaciones: List<ReservacionEntity>
) {
    val conteoPorHabitacion = remember(habitaciones, reservaciones) {
        habitaciones.map { hab ->
            val totalReservas = reservaciones.count {
                it.idHabitacion == hab.idHabitacion && it.estadoReserva != "CANCELADA"
            }
            hab.numero to totalReservas
        }
    }

    val maxReservas = (conteoPorHabitacion.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Demanda por Habitación (Reservas Activas/Históricas)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (conteoPorHabitacion.isEmpty()) {
                Text("Sin datos de habitaciones aún.", style = MaterialTheme.typography.bodySmall)
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val totalBarras = conteoPorHabitacion.size
                    val espacioEntreBarras = 24.dp.toPx()
                    val anchoDisponible = size.width - (espacioEntreBarras * (totalBarras + 1))
                    val anchoBarra = (anchoDisponible / totalBarras).coerceAtLeast(16.dp.toPx())
                    val alturaMaxima = size.height

                    conteoPorHabitacion.forEachIndexed { index, (_, cantidad) ->
                        val left = espacioEntreBarras + index * (anchoBarra + espacioEntreBarras)

                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(anchoBarra, alturaMaxima),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )

                        val proporcion = cantidad.toFloat() / maxReservas.toFloat()
                        val alturaBarra = (alturaMaxima * proporcion).coerceAtLeast(
                            if (cantidad > 0) 12.dp.toPx() else 0f
                        )
                        if (alturaBarra > 0f) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(left, alturaMaxima - alturaBarra),
                                size = Size(anchoBarra, alturaBarra),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    conteoPorHabitacion.forEach { (numero, cantidad) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("#$numero", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("$cantidad res.", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}