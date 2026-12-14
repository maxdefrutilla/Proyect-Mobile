package com.example.proyecto_corpaliv.data.repository

import com.example.proyecto_corpaliv.data.remote.ApiException
import com.example.proyecto_corpaliv.data.remote.ApiService
import com.example.proyecto_corpaliv.data.remote.RetrofitInstance
import com.example.proyecto_corpaliv.data.remote.dto.ForgotPasswordRequest
import com.example.proyecto_corpaliv.data.remote.dto.ForgotPasswordResponse
import com.example.proyecto_corpaliv.data.remote.dto.LoginRequest
import com.example.proyecto_corpaliv.data.remote.dto.LoginResponse
import com.example.proyecto_corpaliv.data.remote.dto.MeResponse
import com.example.proyecto_corpaliv.data.remote.dto.RegisterRequest
import com.example.proyecto_corpaliv.data.remote.dto.RegisterResponse
import com.example.proyecto_corpaliv.data.remote.dto.ResetPasswordRequest
import com.example.proyecto_corpaliv.data.remote.dto.ResetPasswordResponse
import org.json.JSONObject
import retrofit2.Response

/**
 * Acceso al microservicio de autenticación (auth-service a través del gateway).
 */
class AuthRepository(
    private val apiService: ApiService = RetrofitInstance.apiService
) {

    suspend fun login(email: String, password: String): LoginResponse =
        apiService.login(LoginRequest(email.trim(), password)).cuerpo()

    /**
     * El backend responde HTTP 200 SIEMPRE, incluso cuando falla:
     *  - "Usuario registrado exitosamente!"
     *  - "Usuario ya existe!"
     *  - "Rol inválido!, Usar EMPRESA, DONANTE O VOLUNTARIO"
     *  - "No se puede registrar un usuario con rol ADMIN!"
     * Por eso hay que validar el mensaje, no solo el código HTTP.
     */
    suspend fun registrar(
        email: String,
        password: String,
        rol: String
    ): RegisterResponse {
        val respuesta = apiService
            .register(RegisterRequest(email.trim(), password, rol))
            .cuerpo()

        val mensaje = respuesta.message.orEmpty()
        val exitoso = mensaje.contains("exitosamente", ignoreCase = true)

        if (!exitoso) {
            throw ApiException(
                400,
                mensaje.ifBlank { "No se pudo registrar la cuenta" }
            )
        }

        return respuesta
    }

    suspend fun me(): MeResponse = apiService.me().cuerpo()

    suspend fun forgotPassword(email: String): ForgotPasswordResponse =
        apiService.forgotPassword(ForgotPasswordRequest(email.trim())).cuerpo()

    suspend fun resetPassword(
        email: String,
        codigo: String,
        nuevaPassword: String
    ): ResetPasswordResponse {
        val respuesta = apiService
            .resetPassword(
                ResetPasswordRequest(email.trim(), codigo.trim(), nuevaPassword)
            )
            .cuerpo()

        // Por si el backend devolviera 200 con un error lógico.
        respuesta.error?.let { throw ApiException(400, it) }
        return respuesta
    }

    private fun <T> Response<T>.cuerpo(): T {
        if (isSuccessful) {
            return body() ?: throw ApiException(
                code(),
                "El servidor devolvió una respuesta vacía"
            )
        }
        throw ApiException(code(), mensajeDeError())
    }

    /**
     * El gateway responde {"error": "..."} y auth-service a veces
     * {"message": "..."}. Leemos ambos.
     */
    private fun <T> Response<T>.mensajeDeError(): String {
        val detalle = runCatching {
            errorBody()?.string()?.let { texto ->
                runCatching {
                    val json = JSONObject(texto)
                    json.optString("error").ifBlank { json.optString("message") }
                }.getOrNull() ?: texto
            }
        }.getOrNull()

        if (!detalle.isNullOrBlank()) return detalle

        return when (code()) {
            401 -> "Tu sesión expiró o el token no es válido"
            403 -> "No tienes permisos para realizar esta acción"
            404 -> "El recurso solicitado no existe"
            409 -> "Ya existe una cuenta con ese correo"
            in 500..599 -> "Error del servidor (${code()}). Intenta más tarde"
            else -> "Error HTTP ${code()}"
        }
    }
}
