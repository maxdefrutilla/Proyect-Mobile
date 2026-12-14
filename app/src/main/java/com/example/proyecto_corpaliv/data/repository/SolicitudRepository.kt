package com.example.proyecto_corpaliv.data.repository

import com.example.proyecto_corpaliv.data.local.SolicitudDao
import com.example.proyecto_corpaliv.data.model.SolicitudAlianza
import com.example.proyecto_corpaliv.data.remote.ApiException
import com.example.proyecto_corpaliv.data.remote.ApiService
import com.example.proyecto_corpaliv.data.remote.RetrofitInstance
import com.example.proyecto_corpaliv.data.remote.dto.PostulacionDto
import com.example.proyecto_corpaliv.data.remote.dto.SolicitudDto
import kotlinx.coroutines.flow.Flow
import java.io.IOException

/**
 * Coordina la persistencia local (Room) con el microservicio de alianzas (Retrofit).
 * El servidor es la fuente de verdad para el listado; Room guarda una copia de respaldo.
 */
class SolicitudRepository(
    private val solicitudDao: SolicitudDao,
    private val apiService: ApiService = RetrofitInstance.apiService
) {

    val todasLasSolicitudes: Flow<List<SolicitudAlianza>> =
        solicitudDao.obtenerTodasLasSolicitudes()

    suspend fun insertar(solicitud: SolicitudAlianza) {
        solicitudDao.insertarSolicitud(solicitud)
    }

    // --- Operaciones remotas ---

    suspend fun listarRemotas(): List<SolicitudDto> {
        val response = apiService.getSolicitudes()
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo cargar el listado (HTTP ${response.code()})")
        }
        return response.body().orEmpty()
    }

    suspend fun crearRemota(solicitud: SolicitudDto): SolicitudDto {
        val response = apiService.crearSolicitud(solicitud)
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo enviar la solicitud (HTTP ${response.code()})")
        }
        return response.body()
            ?: throw IOException("El servidor no devolvió la solicitud creada")
    }

    suspend fun listarPostulacionesRemotas(): List<PostulacionDto> {
        val response = apiService.getPostulaciones()
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo cargar el listado (HTTP ${response.code()})")
        }
        return response.body().orEmpty()
    }

    suspend fun crearPostulacionRemota(postulacion: PostulacionDto): PostulacionDto {
        val response = apiService.crearPostulacion(postulacion)
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo enviar la postulación (HTTP ${response.code()})")
        }
        return response.body()
            ?: throw IOException("El servidor no devolvió la postulación creada")
    }

    suspend fun actualizarRemota(id: Long, solicitud: SolicitudDto): SolicitudDto {
        val response = apiService.actualizarSolicitud(id, solicitud)
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo actualizar el estado (HTTP ${response.code()})")
        }
        return response.body()
            ?: throw IOException("El servidor no devolvió la solicitud actualizada")
    }

    suspend fun eliminarRemota(id: Long) {
        val response = apiService.eliminarSolicitud(id)
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo eliminar la solicitud (HTTP ${response.code()})")
        }
    }

    /** PUT /api/postulaciones/{id}: el backend acepta solo {"estado": "..."}. */
    suspend fun actualizarPostulacionRemota(id: Long, estado: String): PostulacionDto {
        val response = apiService.actualizarPostulacion(id, mapOf("estado" to estado))
        if (!response.isSuccessful) {
            throw ApiException(response.code(), "No se pudo actualizar la postulación (HTTP ${response.code()})")
        }
        return response.body()
            ?: throw IOException("El servidor no devolvió la postulación actualizada")
    }
}
