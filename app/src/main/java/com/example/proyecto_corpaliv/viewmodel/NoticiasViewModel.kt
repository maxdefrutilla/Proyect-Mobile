package com.example.proyecto_corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_corpaliv.data.remote.MonedaApiService
import com.example.proyecto_corpaliv.data.remote.WikiApiService
import com.example.proyecto_corpaliv.data.remote.dto.WikiResumenDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class NoticiasViewModel (

    private val wikiApi: WikiApiService = WikiApiService.instance,
    private val monedaApi: MonedaApiService = MonedaApiService.instance

) : ViewModel() {

    private val _articulo = MutableStateFlow<WikiResumenDto?>(null)
    val articulo: StateFlow<WikiResumenDto?> = _articulo.asStateFlow()

    private val _valorDolar = MutableStateFlow<Int?>(null)
    val valorDolar: StateFlow<Int?> = _valorDolar.asStateFlow()

    private val _valorEuro = MutableStateFlow<Int?>(null)
    val valorEuro: StateFlow<Int?> = _valorEuro.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    init {
        cargarDatosExternos()
    }

    fun cargarDatosExternos() {

        viewModelScope.launch {
            _cargando.value = true

            try {
                val resWiki = wikiApi.getResumenInclusion()
                if (resWiki.isSuccessful) {
                    _articulo.value = resWiki.body()
                }

                val resMoneda = monedaApi.getTasasCLP()
                if (resMoneda.isSuccessful) {
                    val rates = resMoneda.body()?.rates
                    rates?.get("USD")?.let { if (it > 0) _valorDolar.value = (1.0 / it).toInt() }
                    rates?.get("EUR")?.let { if (it > 0) _valorEuro.value = (1.0 / it).toInt() }
                }
            } catch (_: Exception) {

            } finally {
                _cargando.value = false
            }
        }

    }

}