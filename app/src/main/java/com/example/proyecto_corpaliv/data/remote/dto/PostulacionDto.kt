package com.example.proyecto_corpaliv.data.remote.dto

/**
 * Espejo de cl.duoc.corpaliv.alianza.Model.PostulacionModel (backend).
 *
 * Se usa en POST /api/postulaciones para VOLUNTARIO y DONANTE.
 * El backend ignora emailContacto y tipo del body y los toma del JWT.
 */
data class PostulacionDto(
    val id: Long? = null,
    val nombre: String,
    val emailContacto: String,
    val telefono: String,
    val cantidad: Int,
    val fechaDisponible: String,
    val requiereOrientacion: Boolean = false,
    val aceptaTerminos: Boolean = false,
    val tipo: String,
    val estado: String = "PENDIENTE"
)
