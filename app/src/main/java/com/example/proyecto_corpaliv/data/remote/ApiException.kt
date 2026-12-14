package com.example.proyecto_corpaliv.data.remote

import java.io.IOException

class ApiException(
    val codigo: Int,
    mensaje: String
) : IOException(mensaje)