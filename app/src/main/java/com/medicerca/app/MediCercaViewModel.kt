package com.medicerca.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.medicerca.app.data.Farmacia
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MediCercaViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    var textoBusqueda by mutableStateOf("")
        private set
    var resultados by mutableStateOf(listOf<Farmacia>())
        private set
    var buscando by mutableStateOf(false)
        private set
    var progreso by mutableStateOf(0f)
        private set
    var mejorOferta by mutableStateOf<Farmacia?>(null)
        private set
    var precioNegociado by mutableStateOf(0.0)
        private set
    var ahorro by mutableStateOf(0.0)
        private set
    var mensajeError by mutableStateOf("")
        private set

    fun actualizarTexto(nuevoTexto: String) {
        textoBusqueda = nuevoTexto
    }

    fun buscarConIA() {
        if (textoBusqueda.isBlank()) return
        buscando = true
        progreso = 0f
        mejorOferta = null
        resultados = emptyList()
        mensajeError = ""

        viewModelScope.launch {
            try {
                delay(500)
                progreso = 0.5f
                val snapshot = db.collection("farmacias")
                    .whereEqualTo("medicamento", textoBusqueda.lowercase())
                    .get()
                    .await()

                val listaFarmacias = snapshot.documents.mapNotNull { doc ->
                    val nombre = doc.getString("nombre")
                    val medicamento = doc.getString("medicamento")
                    val precio = doc.getDouble("precio")
                    if (nombre != null && medicamento != null && precio != null) {
                        Farmacia(nombre, medicamento, precio)
                    } else null
                }

                if (listaFarmacias.isEmpty()) {
                    mensajeError = "No se encontraron farmacias con ese medicamento en la nube."
                } else {
                    resultados = listaFarmacias
                    val oferta = listaFarmacias.minByOrNull { it.precio }
                    if (oferta != null) {
                        precioNegociado = IAEngine.negociar(oferta.precio)
                        ahorro = oferta.precio - precioNegociado
                        mejorOferta = oferta
                    }
                }
                progreso = 1f
                buscando = false
            } catch (e: Exception) {
                mensajeError = "Error: ${e.message}"
                buscando = false
            }
        }
    }

    // FUNCIÓN PARA GUARDAR LA COMPRA
    fun confirmarCompra(onExito: () -> Unit) {
        val oferta = mejorOferta ?: return
        val pedido = hashMapOf(
            "farmacia" to oferta.nombre,
            "medicamento" to oferta.medicamento,
            "precioOriginal" to oferta.precio,
            "precioFinal" to precioNegociado,
            "fecha" to System.currentTimeMillis()
        )
        db.collection("pedidos").add(pedido)
            .addOnSuccessListener { onExito() }
    }
}