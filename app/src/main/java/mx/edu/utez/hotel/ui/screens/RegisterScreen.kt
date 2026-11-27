package mx.edu.utez.hotel.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.ui.components.CameraProfileCapture

@Composable
fun RegisterScreen(
    onRegisterSubmit: (UsuarioEntity) -> Unit,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("CLIENTE") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear Cuenta - Hotel Connect", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))


        CameraProfileCapture(
            imageUri = fotoUri,
            onImageCaptured = { uri -> fotoUri = uri }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre Completo") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo Electrónico") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))


        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = rolSeleccionado == "CLIENTE", onClick = { rolSeleccionado = "CLIENTE" })
            Text("Huésped (Cliente)")
            Spacer(modifier = Modifier.width(16.dp))
            /*
            RadioButton(selected = rolSeleccionado == "ADMIN", onClick = { rolSeleccionado = "ADMIN" })
            Text("Administrador")
            */
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (nombre.isNotBlank() && correo.isNotBlank() && contrasena.isNotBlank()) {
                    onRegisterSubmit(
                        UsuarioEntity(
                            nombreCompleto = nombre,
                            correoElectronico = correo,
                            telefono = telefono,
                            contrasena = contrasena,
                            rol = rolSeleccionado,
                            fotoPerfilUri = fotoUri?.toString()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar Cuenta")
        }

        TextButton(onClick = onNavigateBack) {
            Text("Ya tengo cuenta, iniciar sesión")
        }
    }
}