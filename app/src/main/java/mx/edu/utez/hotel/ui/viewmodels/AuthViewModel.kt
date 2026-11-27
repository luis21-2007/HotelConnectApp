package mx.edu.utez.hotel.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity
import mx.edu.utez.hotel.data.repository.HotelRepository

class AuthViewModel(private val repository: HotelRepository) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual

    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje

    fun iniciarSesion(correo: String, contrasena: String, onSuccess: (UsuarioEntity) -> Unit) {
        viewModelScope.launch {
            val user = repository.autenticar(correo.trim(), contrasena)
            if (user != null) {
                _usuarioActual.value = user
                _errorMensaje.value = null
                onSuccess(user)
            } else {
                _errorMensaje.value = "Correo o contraseña incorrectos"
            }
        }
    }

    fun registrarUsuario(usuario: UsuarioEntity, onSuccess: (UsuarioEntity) -> Unit) {
        viewModelScope.launch {
            val nuevoId = repository.registrarUsuario(usuario).toInt()
            val creado = usuario.copy(idUsuario = nuevoId)
            _usuarioActual.value = creado
            onSuccess(creado)
        }
    }

    fun cargarUsuario(id: Int) {
        viewModelScope.launch {
            _usuarioActual.value = repository.getUsuarioPorId(id)
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }

    fun actualizarPerfil(
        usuarioActualizado: UsuarioEntity,
        onPerfilGuardado: (UsuarioEntity) -> Unit
    ) {
        viewModelScope.launch {
            repository.actualizarPerfilUsuario(usuarioActualizado)
            _usuarioActual.value = usuarioActualizado
            onPerfilGuardado(usuarioActualizado)
        }
    }
}

class AuthViewModelFactory(private val repository: HotelRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repository) as T
    }
}