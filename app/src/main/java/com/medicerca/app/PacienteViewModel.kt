package com.medicerca.app

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CompraPacienteItem(
    val id: String = "",
    val codigoOrden: String = "",
    val farmacia: String = "",
    val medicamento: String = "",
    val cantidad: Int = 1,
    val precioOriginal: Double = 0.0,
    val precioFinal: Double = 0.0,
    val ahorro: Double = 0.0,
    val fechaMillis: Long = 0L,
    val estado: String = "En camino",
    val tiempoLlegadaEstimado: String = "20 min",
    val deliveryAceptado: Boolean = false,
    val confirmadoPorCliente: Boolean = false
)

data class OfertaMedicamentoPaciente(
    val medicamento: String,
    val farmacia: String,
    val precioOriginal: Double,
    val precioOferta: Double,
    val etiqueta: String
)

data class NotificacionPaciente(
    val id: String,
    val titulo: String,
    val mensaje: String,
    val hora: String,
    val esOferta: Boolean = false,
    val pedidoId: String? = null,
    val estadoPedido: String = "",
    val deliveryAceptado: Boolean = false,
    val confirmadoPorCliente: Boolean = false
)

data class ResultadoBusquedaMedicamento(
    val medicamento: String,
    val farmacia: String,
    val precioOriginal: Double,
    val precioFinal: Double,
    val ahorro: Double,
    val encontradoEnCatalogo: Boolean,
    val error: String? = null
)

data class DetalleMedicamentoFarmacia(
    val medicamento: String,
    val precioOriginal: Double,
    val precioFinal: Double,
    val ahorro: Double,
    val disponible: Boolean
)

data class ResumenCompraFarmacia(
    val farmacia: String,
    val distrito: String = "",
    val direccion: String = "",
    val tieneDelivery: Boolean = false,
    val costoDelivery: Double = 0.0,
    val costoDeliveryDisponible: Double = 0.0,
    val deliveryAceptado: Boolean = false,
    val incluyeDeliveryEnTotal: Boolean = false,
    val items: List<DetalleMedicamentoFarmacia>,
    val totalOriginal: Double,
    val totalProductosFinal: Double = totalOriginal,
    val totalFinal: Double,
    val ahorroTotal: Double,
    val noEncontrados: List<String>
)

class PacienteViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    var compras by mutableStateOf(listOf<CompraPacienteItem>())
        private set

    var busquedaState by mutableStateOf(BusquedaMedicamentoUiState())
        private set

    var resultadosBusqueda by mutableStateOf(listOf<ResultadoBusquedaMedicamento>())
        private set

    var resumenFarmaciaActual by mutableStateOf<ResumenCompraFarmacia?>(null)
        private set

    private var opcionesFarmaciasOrdenadas: List<ResumenCompraFarmacia> = emptyList()
    private var indiceFarmaciaActual: Int = 0

    private val preciosBaseRespaldo = mapOf(
        "paracetamol" to (4.50 to "Farmacia San Carlos"),
        "ibuprofeno" to (6.00 to "Mifarma"),
        "losartan" to (19.00 to "Farmacia San Carlos"),
        "amoxicilina" to (14.50 to "Inkafarma"),
        "omeprazol" to (9.00 to "Farmacia San Carlos")
    )

    val ofertasDisponibles: List<OfertaMedicamentoPaciente> = listOf(
        "paracetamol" to "Farmacia San Carlos",
        "ibuprofeno" to "Mifarma",
        "losartan" to "Farmacia San Carlos"
    ).map { (med, farm) ->
        val base = when (med) {
            "paracetamol" -> 4.50
            "ibuprofeno" -> 6.00
            else -> 19.00
        }
        val negociado = IAEngine.negociar(base)
        OfertaMedicamentoPaciente(
            medicamento = med.replaceFirstChar { it.uppercase() },
            farmacia = farm,
            precioOriginal = base,
            precioOferta = negociado,
            etiqueta = "Ahorra S/ ${String.format(Locale.US, "%.2f", (base - negociado).coerceAtLeast(0.0))}"
        )
    }

    var notificaciones by mutableStateOf(
        listOf(
            NotificacionPaciente(
                id = "n1",
                titulo = "Oferta IA activa hoy",
                mensaje = "Paracetamol y Losartán con descuento negociado en farmacias cercanas.",
                hora = "Hoy",
                esOferta = true
            )
        )
    )
        private set

    init {
        observarComprasPaciente()
    }

    fun agregarMedicamento(nombreCrudo: String) {
        val partes = nombreCrudo
            .split(",", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (partes.isEmpty()) return

        val actuales = busquedaState.medicamentosSeleccionados.toMutableList()
        var aviso: String? = null

        for (nombre in partes) {
            val claveNueva = normalizarTexto(nombre)
            if (actuales.any { normalizarTexto(it) == claveNueva }) {
                aviso = "Algunos medicamentos ya estaban en la lista"
                continue
            }
            if (actuales.size >= busquedaState.tamanoLote) {
                aviso = "Límite de ${busquedaState.tamanoLote} medicamentos por búsqueda"
                break
            }
            actuales.add(nombre)
        }

        busquedaState = busquedaState.copy(
            medicamentosSeleccionados = actuales,
            mensajeLimite = aviso,
            errorMensaje = null
        )
    }

    fun quitarMedicamento(nombre: String) {
        val clave = normalizarTexto(nombre)
        busquedaState = busquedaState.copy(
            medicamentosSeleccionados = busquedaState.medicamentosSeleccionados.filterNot {
                normalizarTexto(it) == clave
            },
            mensajeLimite = null
        )
    }

    fun prepararCapturaReceta(uri: Uri) {
        busquedaState = busquedaState.copy(
            fotoRecetaUri = uri,
            procesandoReceta = true,
            errorMensaje = null,
            mensajeLimite = null
        )
    }

    fun cancelarCapturaReceta() {
        busquedaState = busquedaState.copy(
            procesandoReceta = false
        )
    }

    fun procesarFotoReceta(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val farmaciasSnap = db.collection("farmacias").get().await()
                val nombresExtra = mutableListOf<String>()

                for (farmDoc in farmaciasSnap.documents) {
                    val prodsSnap = farmDoc.reference.collection("productos").get().await()
                    for (pDoc in prodsSnap.documents) {
                        listOf("nombre", "nombre_comun", "nombre_comercial").forEach { campo ->
                            pDoc.getString(campo)?.trim()?.takeIf { it.isNotEmpty() }?.let {
                                nombresExtra.add(it)
                            }
                        }
                    }
                }

                val detectados = ExtractorReceta.extraerCandidatos(
                    context = context,
                    imageUri = uri,
                    medicamentosExtra = nombresExtra.distinct()
                )

                val cupoDisponible = (busquedaState.tamanoLote - busquedaState.medicamentosSeleccionados.size)
                    .coerceAtLeast(0)
                val primerosEnLote = detectados.take(cupoDisponible)
                val sobrantes = detectados.drop(cupoDisponible)

                busquedaState = busquedaState.copy(
                    medicamentosSeleccionados = busquedaState.medicamentosSeleccionados + primerosEnLote,
                    pendientesReceta = busquedaState.pendientesReceta + sobrantes,
                    candidatosReceta = detectados,
                    procesandoReceta = false,
                    mensajeLimite = if (sobrantes.isNotEmpty()) {
                        "Se cargaron ${primerosEnLote.size} en este lote y ${sobrantes.size} quedaron pendientes"
                    } else null
                )
            } catch (_: Exception) {
                busquedaState = busquedaState.copy(
                    procesandoReceta = false,
                    errorMensaje = "No se pudo leer la receta. Intenta con buena luz."
                )
            }
        }
    }

    fun registrarCompraYape(
        codigoOperacion: String,
        nombreFarmacia: String,
        distritoFarmacia: String,
        montoTotal: Double,
        deliveryAceptado: Boolean,
        medicamentos: List<String>,
        ahorroTotal: Double = 0.0
    ) {
        val medicamentosTexto = if (medicamentos.isNotEmpty()) {
            medicamentos.joinToString(", ") { med -> med.replaceFirstChar { it.uppercase() } }
        } else {
            "Medicamentos de receta"
        }

        val entregaTexto = if (deliveryAceptado) {
            if (distritoFarmacia.isNotBlank()) "Delivery (30-45 min • $distritoFarmacia)" else "Delivery (30-45 min)"
        } else {
            "Retiro en farmacia"
        }

        val farmaciaLimpia = nombreFarmacia.trim().ifBlank { "Farmacia San Carlos" }
        val farmaciaEtiqueta = if (distritoFarmacia.isNotBlank()) "$farmaciaLimpia ($distritoFarmacia)" else farmaciaLimpia
        val precioOrigEstimado = montoTotal + ahorroTotal
        val ahora = System.currentTimeMillis()
        val idPedido = "yape_$ahora"

        val pedidoFirestore = hashMapOf(
            "codigoOrden" to codigoOperacion,
            "farmacia" to farmaciaLimpia,
            "distritoFarmacia" to distritoFarmacia,
            "medicamento" to medicamentosTexto,
            "cantidad" to medicamentos.size.coerceAtLeast(1),
            "precioOriginal" to precioOrigEstimado,
            "precioFinal" to montoTotal,
            "fecha" to ahora,
            "estado" to "Pendiente",
            "aprobadoPorFarmacia" to false,
            "modalidad" to if (deliveryAceptado) "MediCerca IA • Delivery" else "MediCerca IA • Retiro en farmacia",
            "deliveryAceptado" to deliveryAceptado,
            "confirmadoPorCliente" to false,
            "avisoRecepcionFarmacia" to ""
        )

        db.collection("pedidos").document(idPedido).set(pedidoFirestore)

        val nuevaCompra = CompraPacienteItem(
            id = idPedido,
            codigoOrden = codigoOperacion,
            medicamento = medicamentosTexto,
            farmacia = farmaciaEtiqueta,
            cantidad = medicamentos.size.coerceAtLeast(1),
            precioOriginal = precioOrigEstimado,
            precioFinal = montoTotal,
            ahorro = ahorroTotal,
            estado = "Pendiente",
            tiempoLlegadaEstimado = entregaTexto,
            fechaMillis = ahora,
            deliveryAceptado = deliveryAceptado,
            confirmadoPorCliente = false
        )

        compras = listOf(nuevaCompra) + compras
    }

    fun confirmarPedidoRecibido(pedidoId: String) {
        if (pedidoId.isBlank()) return
        db.collection("pedidos").document(pedidoId)
            .update(
                mapOf(
                    "confirmadoPorCliente" to true,
                    "avisoRecepcionFarmacia" to "Doña Rosa confirmó que recibió su pedido"
                )
            )
        compras = compras.map {
            if (it.id == pedidoId) it.copy(confirmadoPorCliente = true) else it
        }
        notificaciones = notificaciones.map {
            if (it.pedidoId == pedidoId) it.copy(confirmadoPorCliente = true) else it
        }
    }

    fun alternarCandidatoReceta(candidato: String) {
        val yaEsta = busquedaState.medicamentosSeleccionados.any {
            normalizarTexto(it) == normalizarTexto(candidato)
        }
        if (yaEsta) {
            quitarMedicamento(candidato)
        } else {
            agregarMedicamento(candidato)
        }
    }

    fun cargarSiguienteLotePendientes() {
        val pendientes = busquedaState.pendientesReceta
        if (pendientes.isEmpty()) return

        val lote = pendientes.take(busquedaState.tamanoLote)
        val resto = pendientes.drop(busquedaState.tamanoLote)

        busquedaState = busquedaState.copy(
            medicamentosSeleccionados = lote,
            pendientesReceta = resto,
            mensajeLimite = null,
            errorMensaje = null
        )
        buscarLoteMedicamentos()
    }

    fun buscarOtrasOfertas() {
        if (opcionesFarmaciasOrdenadas.size > 1) {
            indiceFarmaciaActual = (indiceFarmaciaActual + 1) % opcionesFarmaciasOrdenadas.size
            resumenFarmaciaActual = opcionesFarmaciasOrdenadas[indiceFarmaciaActual]
        } else {
            buscarLoteMedicamentos()
        }
    }

    fun actualizarAceptacionDelivery(aceptado: Boolean) {
        val actual = resumenFarmaciaActual ?: return
        val costoEnvio = if (aceptado && actual.tieneDelivery) {
            actual.costoDelivery.takeIf { it > 0.0 } ?: actual.costoDeliveryDisponible
        } else {
            0.0
        }
        val actualizado = actual.copy(
            deliveryAceptado = aceptado,
            incluyeDeliveryEnTotal = aceptado && actual.tieneDelivery,
            costoDelivery = costoEnvio,
            totalFinal = actual.totalProductosFinal + costoEnvio
        )
        resumenFarmaciaActual = actualizado
        if (opcionesFarmaciasOrdenadas.isNotEmpty() && indiceFarmaciaActual in opcionesFarmaciasOrdenadas.indices) {
            val copiaLista = opcionesFarmaciasOrdenadas.toMutableList()
            copiaLista[indiceFarmaciaActual] = actualizado
            opcionesFarmaciasOrdenadas = copiaLista
        }
    }

    fun buscarLoteMedicamentos(
        distritoOpcional: String = "",
        conDelivery: Boolean = false
    ) {
        val lote = busquedaState.medicamentosSeleccionados.take(busquedaState.tamanoLote)
        if (lote.isEmpty()) return

        val distritoBuscado = normalizarTexto(distritoOpcional)

        viewModelScope.launch {
            busquedaState = busquedaState.copy(buscandoEnIa = true, errorMensaje = null)
            try {
                val farmaciasSnap = db.collection("farmacias").get().await()
                val resumenes = mutableListOf<ResumenCompraFarmacia>()

                for (farmDoc in farmaciasSnap.documents) {
                    val nombreFarmacia = farmDoc.getString("nombreComercial")?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: farmDoc.getString("nombre")?.trim()?.takeIf { it.isNotEmpty() }
                        ?: farmDoc.id
                    val distritoFarmacia = farmDoc.getString("distrito")?.trim().orEmpty()
                    val direccionFarmacia = farmDoc.getString("direccion")?.trim().orEmpty()
                    val tieneDelivery = farmDoc.getBoolean("tiene_delivery")
                        ?: (farmDoc.get("servicios") as? Map<*, *>)?.get("delivery") as? Boolean
                        ?: false
                    val costoDelivery = farmDoc.getDouble("costo_delivery") ?: 0.0

                    if (conDelivery && !tieneDelivery) continue

                    val prodsSnap = farmDoc.reference.collection("productos").get().await()
                    val mejorPrecioPorClave = mutableMapOf<String, Double>()

                    for (pDoc in prodsSnap.documents) {
                        val stock = (pDoc.getLong("cantidad_disponible")
                            ?: pDoc.getLong("stock")
                            ?: 1L).toInt()
                        if (stock <= 0) continue

                        val precio = pDoc.getDouble("precio") ?: continue
                        val etiquetas = listOfNotNull(
                            pDoc.getString("nombre"),
                            pDoc.getString("nombre_comun"),
                            pDoc.getString("nombre_comercial"),
                            pDoc.getString("medicamento")
                        ).map { normalizarTexto(it) }.filter { it.isNotEmpty() }.distinct()

                        for (clave in etiquetas) {
                            val actual = mejorPrecioPorClave[clave]
                            if (actual == null || precio < actual) {
                                mejorPrecioPorClave[clave] = precio
                            }
                        }
                    }

                    val detalles = mutableListOf<DetalleMedicamentoFarmacia>()
                    val faltantes = mutableListOf<String>()

                    for (medBuscado in lote) {
                        val clave = normalizarTexto(medBuscado)
                        val precioOrig = mejorPrecioPorClave[clave]
                            ?: preciosBaseRespaldo.entries.firstOrNull { normalizarTexto(it.key) == clave }?.value?.first

                        if (precioOrig != null) {
                            val precioFin = IAEngine.negociar(precioOrig)
                            val ahorroItem = (precioOrig - precioFin).coerceAtLeast(0.0)
                            detalles.add(
                                DetalleMedicamentoFarmacia(
                                    medicamento = medBuscado.trim(),
                                    precioOriginal = precioOrig,
                                    precioFinal = precioFin,
                                    ahorro = ahorroItem,
                                    disponible = true
                                )
                            )
                        } else {
                            faltantes.add(medBuscado.trim())
                        }
                    }

                    if (detalles.isNotEmpty()) {
                        val totalOrig = detalles.sumOf { it.precioOriginal }
                        val totalProdsFin = detalles.sumOf { it.precioFinal }
                        val envioAplicado = if (conDelivery && tieneDelivery) costoDelivery else 0.0
                        val totalFin = totalProdsFin + envioAplicado
                        val ahorroTot = (totalOrig - totalProdsFin).coerceAtLeast(0.0)

                        resumenes.add(
                            ResumenCompraFarmacia(
                                farmacia = nombreFarmacia,
                                distrito = distritoFarmacia,
                                direccion = direccionFarmacia,
                                tieneDelivery = tieneDelivery,
                                costoDelivery = costoDelivery,
                                costoDeliveryDisponible = costoDelivery,
                                deliveryAceptado = conDelivery && tieneDelivery,
                                incluyeDeliveryEnTotal = conDelivery && tieneDelivery,
                                items = detalles,
                                totalOriginal = totalOrig,
                                totalProductosFinal = totalProdsFin,
                                totalFinal = totalFin,
                                ahorroTotal = ahorroTot,
                                noEncontrados = faltantes
                            )
                        )
                    }
                }

                val ordenados = resumenes.sortedWith(
                    compareByDescending<ResumenCompraFarmacia> { it.items.size }
                        .thenByDescending { r ->
                            distritoBuscado.isNotEmpty() && normalizarTexto(r.distrito) == distritoBuscado
                        }
                        .thenBy { it.totalFinal }
                )

                opcionesFarmaciasOrdenadas = ordenados
                indiceFarmaciaActual = 0
                resumenFarmaciaActual = ordenados.firstOrNull()
                resultadosBusqueda = ordenados.firstOrNull()?.items?.map {
                    ResultadoBusquedaMedicamento(
                        medicamento = it.medicamento,
                        farmacia = ordenados.firstOrNull()?.farmacia ?: "-",
                        precioOriginal = it.precioOriginal,
                        precioFinal = it.precioFinal,
                        ahorro = it.ahorro,
                        encontradoEnCatalogo = true
                    )
                } ?: lote.map {
                    ResultadoBusquedaMedicamento(
                        medicamento = it,
                        farmacia = "-",
                        precioOriginal = 0.0,
                        precioFinal = 0.0,
                        ahorro = 0.0,
                        encontradoEnCatalogo = false,
                        error = if (conDelivery) {
                            "No hay farmacias con delivery para este medicamento"
                        } else {
                            "Medicamento no encontrado en el catálogo"
                        }
                    )
                }

                busquedaState = busquedaState.copy(buscandoEnIa = false)
            } catch (_: Exception) {
                busquedaState = busquedaState.copy(
                    buscandoEnIa = false,
                    errorMensaje = "Error al consultar las farmacias y productos"
                )
            }
        }
    }

    private fun normalizarTexto(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinTildes.lowercase(Locale.getDefault()).replace(Regex("\\s+"), " ")
    }

    private fun observarComprasPaciente() {
        val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())
        db.collection("pedidos")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val lista = snapshot.documents.mapNotNull { doc ->
                    val med = doc.getString("medicamento") ?: return@mapNotNull null
                    val farm = doc.getString("farmacia") ?: "Farmacia San Carlos"
                    val cant = (doc.getLong("cantidad") ?: 1L).toInt().coerceAtLeast(1)
                    val pOrig = doc.getDouble("precioOriginal") ?: 0.0
                    val pFin = doc.getDouble("precioFinal") ?: pOrig
                    val ahorroCalc = (pOrig - pFin).coerceAtLeast(0.0)
                    val fecha = doc.getLong("fecha") ?: System.currentTimeMillis()
                    val estado = doc.getString("estado") ?: "Pendiente"
                    val delivery = doc.getBoolean("deliveryAceptado") ?: false
                    val confirmadoCliente = doc.getBoolean("confirmadoPorCliente") ?: false
                    val codigoGuardado = doc.getString("codigoOrden")?.takeIf { it.isNotBlank() }
                        ?: "#ORD-${doc.id.takeLast(6).uppercase()}"
                    val tiempo = when (estado) {
                        "Completado", "Entregado" -> "Completado"
                        "En camino" -> "15 - 20 min"
                        else -> "Preparando pedido (25 min)"
                    }

                    CompraPacienteItem(
                        id = doc.id,
                        codigoOrden = codigoGuardado,
                        farmacia = farm,
                        medicamento = med,
                        cantidad = cant,
                        precioOriginal = pOrig,
                        precioFinal = pFin,
                        ahorro = ahorroCalc,
                        fechaMillis = fecha,
                        estado = estado,
                        tiempoLlegadaEstimado = tiempo,
                        deliveryAceptado = delivery,
                        confirmadoPorCliente = confirmadoCliente
                    )
                }.sortedByDescending { it.fechaMillis }

                compras = lista

                val avisosPedidos = lista.take(5).map { compra ->
                    val detalleEstado = when (compra.estado) {
                        "Completado", "Entregado" -> "Tu pedido ${compra.codigoOrden} de ${compra.medicamento} fue completado."
                        "En camino" -> "Tu pedido ${compra.codigoOrden} está en camino desde ${compra.farmacia}. Toca aquí cuando lo recibas."
                        else -> "Pedido ${compra.codigoOrden} recibido por ${compra.farmacia}. Tiempo estimado: ${compra.tiempoLlegadaEstimado}."
                    }
                    NotificacionPaciente(
                        id = "ped_${compra.id}",
                        titulo = "${compra.codigoOrden} • ${compra.estado}",
                        mensaje = detalleEstado,
                        hora = formatoHora.format(Date(compra.fechaMillis)),
                        esOferta = false,
                        pedidoId = compra.id,
                        estadoPedido = compra.estado,
                        deliveryAceptado = compra.deliveryAceptado,
                        confirmadoPorCliente = compra.confirmadoPorCliente
                    )
                }

                val avisosOfertas = ofertasDisponibles.mapIndexed { idx, oferta ->
                    NotificacionPaciente(
                        id = "of_$idx",
                        titulo = "Oferta: ${oferta.medicamento}",
                        mensaje = "${oferta.farmacia} de S/ ${String.format(Locale.US, "%.2f", oferta.precioOriginal)} a S/ ${String.format(Locale.US, "%.2f", oferta.precioOferta)} (${oferta.etiqueta}).",
                        hora = "Oferta",
                        esOferta = true
                    )
                }

                notificaciones = avisosPedidos + avisosOfertas
            }
    }
}