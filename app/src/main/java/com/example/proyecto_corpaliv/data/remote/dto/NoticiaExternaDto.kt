package com.example.proyecto_corpaliv.data.remote.dto


data class WikiResumenDto(
    val title: String,
    val extract: String
)

data class TasasCambioDto(
    val rates: Map<String, Double>
)