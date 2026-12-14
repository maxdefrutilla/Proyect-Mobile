package com.example.proyecto_corpaliv.viewmodel

import android.app.Application
import com.example.proyecto_corpaliv.data.local.SessionManager
import com.example.proyecto_corpaliv.data.remote.ApiException
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_corpaliv.data.AppDatabase
import com.example.proyecto_corpaliv.data.UsuarioDao
import com.example.proyecto_corpaliv.data.UsuarioEntity
import com.example.proyecto_corpaliv.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroErrores(
    val nombre: String? = null,
    val rut: String? = null,
    val telefono: String? = null,
    val correo: String? = null,
    val password: String? = null
) {
    val hayErrores: Boolean
        get() = nombre != null ||
            rut != null ||
            telefono != null ||
            correo != null ||
            password != null
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val session = SessionManager.also { it.init(application) }
    private val repository = AuthRepository()
    private val usuarioDao: UsuarioDao =
        AppDatabase.getDatabase(application).usuarioDao()

    // ---------------------------------------------------------------------
    // Login
    // ---------------------------------------------------------------------
    private val _email = MutableStateFlow(session.correo.orEmpty())
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _token = MutableStateFlow(session.token)
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _rol = MutableStateFlow(session.rol)
    val rol: StateFlow<String?> = _rol.asStateFlow()

    private val _correoAutenticado = MutableStateFlow(session.correo)
    val correoAutenticado: StateFlow<String?> = _correoAutenticado.asStateFlow()

    private val _sesionActiva = MutableStateFlow(session.haySesion)
    val sesionActiva: StateFlow<Boolean> = _sesionActiva.asStateFlow()

    private val _validandoSesion = MutableStateFlow(false)
    val validandoSesion: StateFlow<Boolean> = _validandoSesion.asStateFlow()

    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // ---------------------------------------------------------------------
    // Formulario de registro / edición de perfil
    // ---------------------------------------------------------------------
    private val _nombreRegistro = MutableStateFlow("")
    val nombreRegistro: StateFlow<String> = _nombreRegistro.asStateFlow()

    private val _rutRegistro = MutableStateFlow("")
    val rutRegistro: StateFlow<String> = _rutRegistro.asStateFlow()

    private val _telefonoRegistro = MutableStateFlow("")
    val telefonoRegistro: StateFlow<String> = _telefonoRegistro.asStateFlow()

    private val _correoRegistro = MutableStateFlow("")
    val correoRegistro: StateFlow<String> = _correoRegistro.asStateFlow()

    private val _passwordRegistro = MutableStateFlow("")

    private val _rolRegistro = MutableStateFlow(ROLES_PUBLICOS.first())
    val rolRegistro: StateFlow<String> = _rolRegistro.asStateFlow()

    val passwordRegistro: StateFlow<String> = _passwordRegistro.asStateFlow()

    private val _fotoUriRegistro = MutableStateFlow<String?>(null)
    val fotoUriRegistro: StateFlow<String?> = _fotoUriRegistro.asStateFlow()

    private val _erroresRegistro = MutableStateFlow(RegistroErrores())
    val erroresRegistro: StateFlow<RegistroErrores> = _erroresRegistro.asStateFlow()

    // ---------------------------------------------------------------------
    // Eventos de navegación
    // ---------------------------------------------------------------------
    private val _navegarAPerfil = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navegarAPerfil: SharedFlow<Unit> = _navegarAPerfil.asSharedFlow()

    private val _navegarALogin = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navegarALogin: SharedFlow<Unit> = _navegarALogin.asSharedFlow()

    init {
        validarSesionGuardada()
    }

    // ---------------------------------------------------------------------
    // Acciones de login
    // ---------------------------------------------------------------------
    fun onEmailChange(valor: String) {
        _email.value = valor
        limpiarMensajes()
    }

    fun onPasswordChange(valor: String) {
        _password.value = valor
        limpiarMensajes()
    }

    fun onRolChange(rol: String) {
        // Whitelist: ADMIN nunca se puede seleccionar desde la app.
        if (rol in ROLES_PUBLICOS) {
            _rolRegistro.value = rol
            limpiarMensajes()
        }
    }

    fun iniciarSesion() {
        if (!validarLogin()) return

        viewModelScope.launch {
            _cargando.value = true
            limpiarMensajes()
            try {
                val correo = _email.value.trim()
                val respuesta = repository.login(correo, _password.value)

                // Requisito: validar status == "ok", no solo el HTTP 200.
                if (!respuesta.status.equals("ok", ignoreCase = true) ||
                    respuesta.token.isNullOrBlank()
                ) {
                    _error.value = "Correo o contraseña incorrectos"
                    return@launch
                }

                val tokenRecibido = respuesta.token
                guardarSesion(correo.trim(), tokenRecibido, _rolRegistro.value)

                // El login del backend no devuelve el rol: lo obtenemos de /auth/me.
                actualizarRolDesdeServidor(correo)

                cargarPerfilLocal(correo)
                _password.value = ""
                _mensaje.value = "Sesión iniciada correctamente"
                _navegarAPerfil.emit(Unit)
            } catch (e: ApiException) {
                _error.value = when (e.codigo) {
                    401 -> "Correo o contraseña incorrectos"
                    403 -> "No tienes permisos para iniciar sesión"
                    404 -> "Servicio de autenticación no encontrado"
                    else -> e.message ?: "No se pudo iniciar sesión"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo conectar con el servidor"
            } finally {
                _cargando.value = false
            }
        }
    }

    // ---------------------------------------------------------------------
    // Acciones del formulario de registro / edición
    // ---------------------------------------------------------------------
    fun onNombreRegistroChange(valor: String) {
        _nombreRegistro.value = valor
        _erroresRegistro.update { it.copy(nombre = null) }
    }

    fun onRutRegistroChange(valor: String) {
        _rutRegistro.value = valor
        _erroresRegistro.update { it.copy(rut = null) }
    }

    fun onTelefonoRegistroChange(valor: String) {
        _telefonoRegistro.value = valor
        _erroresRegistro.update { it.copy(telefono = null) }
    }

    fun onCorreoRegistroChange(valor: String) {
        _correoRegistro.value = valor
        _erroresRegistro.update { it.copy(correo = null) }
    }

    fun onPasswordRegistroChange(valor: String) {
        _passwordRegistro.value = valor
        _erroresRegistro.update { it.copy(password = null) }
    }

    fun onFotoUriChange(valor: String?) {
        _fotoUriRegistro.value = valor
    }

    /**
     * Registro remoto + auto-login, o edición local si ya existe una sesión.
     */
    fun registrarPerfil(
        nombre: String,
        rut: String,
        telefono: String,
        correo: String,
        password: String,
        fotoUri: String?
    ) {
        val esEdicion = _sesionActiva.value
        val errores = validarRegistro(
            nombre = nombre,
            rut = rut,
            telefono = telefono,
            correo = correo,
            password = password,
            requierePassword = !esEdicion
        )
        _erroresRegistro.value = errores
        if (errores.hayErrores) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                if (!esEdicion) {
                    repository.registrar(
                        email = correo.trim(),
                        password = password,
                        rol = _rolRegistro.value
                    )

                    val login = repository.login(correo.trim(), password)
                    val tokenRecibido = login.token

                    if (!login.status.equals("ok", ignoreCase = true) ||
                        tokenRecibido.isNullOrBlank()
                    ) {
                        _error.value =
                            "La cuenta se creó, pero no se pudo iniciar sesión automáticamente"
                        return@launch
                    }

                    guardarSesion(correo.trim(), tokenRecibido, _rolRegistro.value)
                    actualizarRolDesdeServidor(correo.trim())
                }

                guardarDatosLocalesPerfil(
                    nombre = nombre,
                    rut = rut,
                    telefono = telefono,
                    correo = correo,
                    fotoUri = fotoUri
                )

                _passwordRegistro.value = ""
                _mensaje.value = if (esEdicion) {
                    "Perfil actualizado correctamente"
                } else {
                    "Registro exitoso"
                }
                _navegarAPerfil.emit(Unit)
            } catch (e: ApiException) {
                _error.value = e.message ?: "No se pudo completar el registro"
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo completar el registro"
            } finally {
                _cargando.value = false
            }
        }
    }

    private suspend fun guardarDatosLocalesPerfil(
        nombre: String,
        rut: String,
        telefono: String,
        correo: String,
        fotoUri: String?
    ) {
        val correoLimpio = correo.trim()
        val existente = usuarioDao.obtenerUsuarioPorCorreo(correoLimpio)
        val idActual = _usuarioActual.value?.id?.takeIf { it > 0 }
            ?: existente?.id
            ?: 0

        val entidad = UsuarioEntity(
            id = idActual,
            nombre = nombre.trim(),
            rut = rut.trim(),
            telefono = telefono.trim(),
            correo = correoLimpio,
            fotoUri = fotoUri
        )

        usuarioDao.insertarUsuario(entidad)
        val guardado = usuarioDao.obtenerUsuarioPorCorreo(correoLimpio) ?: entidad

        _usuarioActual.value = guardado
        _correoAutenticado.value = guardado.correo

        if (_sesionActiva.value) {
            val token = _token.value
            if (!token.isNullOrBlank()) {
                session.guardar(token, _rol.value, guardado.correo)
            }
            _email.value = guardado.correo
        }

        prefilarFormulario(guardado, guardado.correo)
    }

    fun refrescarPerfil() {
        val correo = _correoAutenticado.value
        if (correo.isNullOrBlank()) {
            _usuarioActual.value = null
            return
        }

        viewModelScope.launch {
            cargarPerfilLocal(correo)
        }
    }

    /**
     * Al abrir la app: si hay token guardado, lo valida con GET /auth/me.
     * - 200: refresca correo y rol.
     * - 401/403: cierra la sesión y vuelve al login.
     * - Sin red: conserva la sesión local.
     */
    private fun validarSesionGuardada() {
        val tokenGuardado = session.token
        if (tokenGuardado.isNullOrBlank()) {
            _sesionActiva.value = false
            return
        }

        viewModelScope.launch {
            _validandoSesion.value = true
            try {
                val me = repository.me()

                _token.value = tokenGuardado
                _sesionActiva.value = true
                _rol.value = me.role ?: session.rol
                _correoAutenticado.value = me.email ?: session.correo

                val correo = _correoAutenticado.value
                if (!correo.isNullOrBlank()) {
                    session.guardar(tokenGuardado, _rol.value, correo)
                    _email.value = correo
                    cargarPerfilLocal(correo)
                }
            } catch (e: ApiException) {
                when (e.codigo) {
                    401, 403 -> sesionExpirada()
                    else -> _error.value = e.message
                }
            } catch (e: Exception) {
                _error.value = "No se pudo validar la sesión (sin conexión)."
            } finally {
                _validandoSesion.value = false
            }
        }
    }

    /**
     * Completa correo/rol desde /auth/me después de un login o registro.
     * Si el token fuera rechazado, cierra la sesión.
     */
    private suspend fun actualizarRolDesdeServidor(correo: String) {
        try {
            val me = repository.me()
            _rol.value = me.role
            session.actualizarRol(me.role)

            val correoServidor = me.email
            if (!correoServidor.isNullOrBlank()) {
                _correoAutenticado.value = correoServidor
                _email.value = correoServidor

                val token = _token.value
                if (!token.isNullOrBlank()) {
                    session.guardar(token, me.role, correoServidor)
                }
            }
        } catch (e: ApiException) {
            if (e.codigo == 401 || e.codigo == 403) {
                sesionExpirada()
            }
        } catch (_: Exception) {
            // Sin conexión: se mantiene la sesión guardada y se reintenta al abrir.
        }
    }

    private fun sesionExpirada() {
        cerrarSesion()
        _mensaje.value = "Tu sesión expiró. Inicia sesión nuevamente."
    }

    private suspend fun cargarPerfilLocal(correo: String) {
        val usuario = usuarioDao.obtenerUsuarioPorCorreo(correo)
        _usuarioActual.value = usuario
        prefilarFormulario(usuario, correo)
    }

    private fun prefilarFormulario(
        usuario: UsuarioEntity?,
        correoFallback: String? = null
    ) {
        _nombreRegistro.value = usuario?.nombre.orEmpty()
        _rutRegistro.value = usuario?.rut.orEmpty()
        _telefonoRegistro.value = usuario?.telefono.orEmpty()
        _correoRegistro.value = usuario?.correo ?: correoFallback.orEmpty()
        _fotoUriRegistro.value = usuario?.fotoUri
        _passwordRegistro.value = ""
    }

    fun cerrarSesion() {
        session.limpiar()

        _token.value = null
        _rol.value = null
        _correoAutenticado.value = null
        _sesionActiva.value = false
        _validandoSesion.value = false
        _usuarioActual.value = null
        _password.value = ""
        _error.value = null
        _erroresRegistro.value = RegistroErrores()
        _rolRegistro.value = ROLES_PUBLICOS.first()
        limpiarFormularioRegistro()
        _mensaje.value = "Sesión cerrada"
        _navegarALogin.tryEmit(Unit)
    }

    private fun limpiarFormularioRegistro() {
        _nombreRegistro.value = ""
        _rutRegistro.value = ""
        _telefonoRegistro.value = ""
        _correoRegistro.value = ""
        _passwordRegistro.value = ""
        _fotoUriRegistro.value = null
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }

    fun limpiarErroresRegistro() {
        _erroresRegistro.value = RegistroErrores()
    }

    private fun guardarSesion(correo: String, token: String, rol: String?) {
        session.guardar(token, rol, correo)

        _token.value = token
        _rol.value = rol
        _correoAutenticado.value = correo
        _email.value = correo
        _sesionActiva.value = true
    }

    private fun validarLogin(): Boolean {
        return when {
            _email.value.isBlank() -> {
                _error.value = "Ingresa tu correo electrónico"
                false
            }

            !Patterns.EMAIL_ADDRESS.matcher(_email.value.trim()).matches() -> {
                _error.value = "Formato de correo no válido"
                false
            }

            _password.value.length < 6 -> {
                _error.value = "La contraseña debe tener al menos 6 caracteres"
                false
            }

            else -> true
        }
    }

    private fun validarRegistro(
        nombre: String,
        rut: String,
        telefono: String,
        correo: String,
        password: String,
        requierePassword: Boolean
    ): RegistroErrores {
        val nombreLimpio = nombre.trim()
        val rutLimpio = rut.trim()
        val telefonoLimpio = telefono.trim()
        val correoLimpio = correo.trim()

        val errorNombre = when {
            nombreLimpio.isBlank() ->
                "El nombre o razón social es obligatorio"

            nombreLimpio.length < 3 ->
                "El nombre o razón social debe tener al menos 3 caracteres"

            else -> null
        }

        val errorRut = when {
            rutLimpio.isBlank() ->
                "El RUT es obligatorio"

            !RUT_REGEX.matches(rutLimpio) ->
                "Formato de RUT no válido (ej: 12.345.678-9)"

            else -> null
        }

        val errorTelefono = when {
            telefonoLimpio.isBlank() ->
                "El teléfono de contacto es obligatorio"

            telefonoLimpio.length < 9 ->
                "El teléfono de contacto debe tener al menos 9 caracteres"

            else -> null
        }

        val errorCorreo = when {
            correoLimpio.isBlank() ->
                "El correo electrónico es obligatorio"

            !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() ->
                "Formato de correo no válido (ej: contacto@empresa.cl)"

            else -> null
        }

        val errorPassword = when {
            !requierePassword -> null
            password.isBlank() -> "La contraseña es obligatoria"
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }

        return RegistroErrores(
            nombre = errorNombre,
            rut = errorRut,
            telefono = errorTelefono,
            correo = errorCorreo,
            password = errorPassword
        )
    }

    companion object {
        val ROLES_PUBLICOS = listOf("EMPRESA", "DONANTE", "VOLUNTARIO")
        val RUT_REGEX = Regex("^\\d{1,2}\\.?\\d{3}\\.?\\d{3}-?[0-9kK]$")
    }
}
