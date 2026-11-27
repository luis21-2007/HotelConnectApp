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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.ui.viewmodels.AuthViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientProfileScreen(
    usuario: UsuarioEntity?,
    authViewModel: AuthViewModel,
    onSesionActualizada: (UsuarioEntity) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var nombre by remember(usuario) { mutableStateOf(usuario?.nombreCompleto ?: "") }
    var correo by remember(usuario) { mutableStateOf(usuario?.correoElectronico ?: "") }
    var nuevaContrasena by remember { mutableStateOf("") }
    var fotoUri by remember(usuario) {
        mutableStateOf(usuario?.fotoPerfilUri?.let { Uri.parse(it) })
    }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && tempCameraUri != null) {
            fotoUri = tempCameraUri
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val uri = crearUriTemporalPerfil(context)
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
            fotoUri = uri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {


            if (fotoUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(fotoUri),
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Sin foto",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (tienePermiso) {
                            val uri = crearUriTemporalPerfil(context)
                            tempCameraUri = uri
                            cameraLauncher.launch(uri)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                ) {
                    Text("Cambiar con Cámara")
                }

                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") }
                ) {
                    Text("Galería")
                }
            }

            HorizontalDivider()

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    errorValidacion = null
                },
                label = { Text("Nombre Completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    errorValidacion = null
                },
                label = { Text("Correo Electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nuevaContrasena,
                onValueChange = {
                    nuevaContrasena = it
                    errorValidacion = null
                },
                label = { Text("Nueva Contraseña (opcional)") },
                placeholder = { Text("Dejar vacío para mantener la actual") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Rol de cuenta: ${usuario?.rol ?: "CLIENTE"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )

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
                    if (usuario == null) return@Button
                    val nombreLimpio = nombre.trim()
                    val correoLimpio = correo.trim()

                    when {
                        nombreLimpio.isEmpty() -> {
                            errorValidacion = "El nombre no puede estar vacío."
                        }
                        correoLimpio.isEmpty() || !correoLimpio.contains("@") -> {
                            errorValidacion = "Ingresa un correo electrónico válido."
                        }
                        else -> {
                            val passFinal = if (nuevaContrasena.isNotBlank()) nuevaContrasena else usuario.contrasena
                            val usuarioEditado = usuario.copy(
                                nombreCompleto = nombreLimpio,
                                correoElectronico = correoLimpio,
                                contrasena = passFinal,
                                fotoPerfilUri = fotoUri?.toString()
                            )

                            authViewModel.actualizarPerfil(usuarioEditado) { actualizado ->
                                onSesionActualizada(actualizado)
                                Toast.makeText(
                                    context,
                                    "Perfil actualizado correctamente",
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
                Text("Guardar Cambios")
            }
        }
    }
}

private fun crearUriTemporalPerfil(context: Context): Uri {
    val directorio = File(context.cacheDir, "perfiles_fotos").apply { mkdirs() }
    val archivo = File.createTempFile("perfil_${System.currentTimeMillis()}_", ".jpg", directorio)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}