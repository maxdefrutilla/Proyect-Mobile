package com.example.proyecto_corpaliv.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_corpaliv.data.remote.ApiException
import com.example.proyecto_corpaliv.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecuperarPasswordViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _codigo = MutableStateFlow("")
    val codigo = _codigo.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _confirmacion = MutableStateFlow("")
    val confirmacion = _confirmacion.asStateFlow()

    private val _paso = MutableStateFlow(1)
    val paso = _paso.asStateFlow()

    private val _codigoDemo = MutableStateFlow<String?>(null)
    val codigoDemo = _codigoDemo.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _volverLogin = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val volverLogin = _volverLogin.asSharedFlow()

    fun onEmailChange(valor: String) {
        _email.value = valor
        _error.value = null
    }

    fun onCodigoChange(valor: String) {
        _codigo.value = valor
        _error.value = null
    }

    fun onPasswordChange(valor: String) {
        _password.value = valor
        _error.value = null
    }

    fun onConfirmacionChange(valor: String) {
        _confirmacion.value = valor
        _error.value = null
    }

    fun volverPaso1() {
        _paso.value = 1
        _codigo.value = ""
        _password.value = ""
        _confirmacion.value = ""
        _codigoDemo.value = null
        _error.value = null
        _mensaje.value = null
    }

    /** Paso 1: POST /auth/forgot-password (el backend devuelve el code en modo demo). */
    fun enviarCodigo() {
        val correo = _email.value.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _error.value = "Ingresa un correo electrónico válido"
            return
        }

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                val respuesta = repository.forgotPassword(correo)

                _codigoDemo.value = respuesta.code
                if (!respuesta.code.isNullOrBlank()) {
                    _codigo.value = respuesta.code
                }
                _paso.value = 2
                _mensaje.value = respuesta.message
                    ?: "Si el correo existe, recibirás un código de recuperación."
            } catch (e: ApiException) {
                _error.value = e.message
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo conectar con el servidor"
            } finally {
                _cargando.value = false
            }
        }
    }

    /** Paso 2: POST /auth/reset-password */
    fun cambiarPassword() {
        val codigoLimpio = _codigo.value.trim()
        val nueva = _password.value

        when {
            codigoLimpio.isBlank() -> {
                _error.value = "Ingresa el código que recibiste"
                return
            }
            nueva.length < 6 -> {
                _error.value = "La nueva contraseña debe tener al menos 6 caracteres"
                return
            }
            nueva != _confirmacion.value -> {
                _error.value = "Las contraseñas no coinciden"
                return
            }
        }

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                val respuesta = repository.resetPassword(
                    email = _email.value.trim(),
                    codigo = codigoLimpio,
                    nuevaPassword = nueva
                )
                _mensaje.value = respuesta.message
                    ?: "Contraseña actualizada. Inicia sesión."
                _volverLogin.tryEmit(Unit)
            } catch (e: ApiException) {
                _error.value = e.message
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo conectar con el servidor"
            } finally {
                _cargando.value = false
            }
        }
    }
}