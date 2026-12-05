package com.medicerca.app

import android.net.Uri

data class BusquedaMedicamentoUiState(
    val inputActual: String = "",
    val medicamentosSeleccionados: List<String> = emptyList(),
    val pendientesReceta: List<String> = emptyList(),
    val tamanoLote: Int = 5,
    val mensajeLimite: String? = null,
    val fotoRecetaUri: Uri? = null,
    val candidatosReceta: List<String> = emptyList(),
    val procesandoReceta: Boolean = false,
    val buscandoEnIa: Boolean = false,
    val errorMensaje: String? = null
)