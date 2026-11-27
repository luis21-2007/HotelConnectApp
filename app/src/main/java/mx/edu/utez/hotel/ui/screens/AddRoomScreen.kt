package mx.edu.utez.hotel.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.ui.viewmodels.HotelViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoomScreen(
    admin: UsuarioEntity?,
    hotelViewModel: HotelViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val habitacionesExistentes by hotelViewModel.habitaciones.collectAsState()

    var numero by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf("Sencilla") }
    val tiposDisponibles = listOf("Sencilla", "Doble", "Suite")

    var precioText by remember { mutableStateOf("") }
    var capacidadText by remember { mutableStateOf("2") }
    var estadoSeleccionado by remember { mutableStateOf("DISPONIBLE") }
    val estadosDisponibles = listOf("DISPONIBLE", "MANTENIMIENTO")


    val fotos = remember { mutableStateListOf<Uri?>(null, null, null) }
    var indiceActivo by remember { mutableIntStateOf(0) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val etiquetasFotos = listOf(
        "Foto 1 (Vista Principal) *",
        "Foto 2 (Cama / Interior) *",
        "Foto 3 (Baño / Amenidades) *"
    )


    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && tempCameraUri != null) {
            fotos[indiceActivo] = tempCameraUri
            errorValidacion = null
        }
    }


    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val uri = crearUriTemporalFotoHabitacion(context, indiceActivo)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }


    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            fotos[indiceActivo] = uri
            errorValidacion = null
        }
    }

    val cantidadFotosCargadas = fotos.count { it != null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Habitación") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evidencia Fotográfica (Obligatorio)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$cantidadFotosCargadas / 3 fotos",
                    fontWeight = FontWeight.Bold,
                    color = if (cantidadFotosCargadas == 3) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                )
            }


            etiquetasFotos.forEachIndexed { index, etiqueta ->
                val uriActual = fotos[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = etiqueta,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uriActual != null) {
                            Image(
                                painter = rememberAsyncImagePainter(uriActual),
                                contentDescription = etiqueta,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Pendiente de capturar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    indiceActivo = index
                                    val tienePermiso = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (tienePermiso) {
                                        val uri = crearUriTemporalFotoHabitacion(context, index)
                                        tempCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cámara")
                            }

                            OutlinedButton(
                                onClick = {
                                    indiceActivo = index
                                    galleryLauncher.launch("image/*")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Galería")
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Datos de la Habitación",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = numero,
                onValueChange = {
                    numero = it
                    errorValidacion = null
                },
                label = { Text("Número de Habitación (ej. 301)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de Habitación", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tiposDisponibles.forEach { tipo ->
                    FilterChip(
                        selected = tipoSeleccionado == tipo,
                        onClick = {
                            tipoSeleccionado = tipo
                            capacidadText = when (tipo) {
                                "Sencilla" -> "2"
                                "Doble" -> "4"
                                "Suite" -> "4"
                                else -> "2"
                            }
                        },
                        label = { Text(tipo) }
                    )
                }
            }

            OutlinedTextField(
                value = precioText,
                onValueChange = {
                    precioText = it
                    errorValidacion = null
                },
                label = { Text("Precio por Noche (MXN)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = capacidadText,
                onValueChange = {
                    capacidadText = it
                    errorValidacion = null
                },
                label = { Text("Capacidad Máxima (Personas)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Estado Inicial", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                estadosDisponibles.forEach { estado ->
                    FilterChip(
                        selected = estadoSeleccionado == estado,
                        onClick = { estadoSeleccionado = estado },
                        label = { Text(estado) }
                    )
                }
            }

            errorValidacion?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val numLimpio = numero.trim()
                    val precio = precioText.toDoubleOrNull()
                    val capacidad = capacidadText.toIntOrNull()

                    when {
                        fotos.any { it == null } -> {
                            errorValidacion = "Debes capturar o seleccionar las 3 fotografías obligatorias ($cantidadFotosCargadas/3)."
                        }
                        numLimpio.isEmpty() -> {
                            errorValidacion = "Ingresa el número de habitación."
                        }
                        habitacionesExistentes.any { it.numero.equals(numLimpio, ignoreCase = true) } -> {
                            errorValidacion = "Ya existe una habitación con el número #$numLimpio."
                        }
                        precio == null || precio <= 0.0 -> {
                            errorValidacion = "Ingresa un precio válido mayor a $0."
                        }
                        capacidad == null || capacidad <= 0 -> {
                            errorValidacion = "Ingresa una capacidad válida (mínimo 1 persona)."
                        }
                        else -> {

                            val tresFotosConcatenadas = fotos.filterNotNull().joinToString("|||") { it.toString() }

                            hotelViewModel.registrarNuevaHabitacion(
                                context = context,
                                numero = numLimpio,
                                tipo = tipoSeleccionado,
                                precioNoche = precio,
                                capacidad = capacidad,
                                estado = estadoSeleccionado,
                                fotoUri = tresFotosConcatenadas,
                                adminNombre = admin?.nombreCompleto ?: "Administrador"
                            ) {
                                Toast.makeText(
                                    context,
                                    "Habitación #$numLimpio con 3 fotos agregada correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onNavigateBack()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Guardar Habitación (3 Fotos)")
            }
        }
    }
}

private fun crearUriTemporalFotoHabitacion(context: Context, index: Int): Uri {
    val directorio = File(context.cacheDir, "habitaciones_fotos").apply { mkdirs() }
    val archivo = File.createTempFile("hab_${index}_${System.currentTimeMillis()}_", ".jpg", directorio)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}