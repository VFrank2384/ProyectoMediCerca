package com.medicerca.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

data class CompraHistorialCliente(
    val medicamento: String,
    val fecha: String,
    val hora: String,
    val cantidad: Int,
    val paraQueSirve: String
)

data class ProductoFarmacia(
    val id: String = "",
    val medicamento: String = "",
    val nombreComun: String = "",
    val nombreComercial: String = "",
    val presentacion: String = "Caja x 10 tabletas",
    val paraQueSirve: String = "",
    val precio: Double = 0.0,
    val stock: Int = 20,
    val disponible: Boolean = true
)

data class PedidoFarmacia(
    val id: String = "",
    val medicamento: String = "",
    val cantidad: Int = 1,
    val precioOriginal: Double = 0.0,
    val precioFinal: Double = 0.0,
    val fecha: Long = 0L,
    val estado: String = "Pendiente",
    val modalidad: String = "MediCerca IA • Delivery",
    val aprobadoPorFarmacia: Boolean = false,
    val confirmadoPorCliente: Boolean = false,
    val avisoRecepcionFarmacia: String = ""
)

data class ClienteFarmacia(
    val id: String = "",
    val nombre: String = "",
    val telefono: String = "",
    val distrito: String = "Lima",
    val medicacionFrecuente: String = "",
    val tipo: String = "Crónico",
    val historialCompras: List<CompraHistorialCliente> = emptyList()
)

object CatalogoFarmaceutico {
    fun describirUso(nombreMedicamento: String): String {
        val clave = nombreMedicamento.lowercase()
        return when {
            "losartan" in clave -> "Antihipertensivo utilizado para controlar la presión arterial alta y proteger los riñones."
            "metformina" in clave -> "Antidiabético oral que ayuda a regular los niveles de glucosa en sangre en diabetes tipo 2."
            "paracetamol" in clave -> "Analgésico y antipirético indicado para aliviar dolor leve a moderado y bajar la fiebre."
            "ibuprofeno" in clave -> "Antiinflamatorio no esteroideo (AINE) para dolor, inflamación, malestar dental o muscular y fiebre."
            "salbutamol" in clave || "inhalador" in clave -> "Broncodilatador que relaja las vías respiratorias y alivia crisis de asma o broncoespasmo."
            "clonazepam" in clave -> "Ansiolítico y anticonvulsivante indicado bajo control médico para crisis de ansiedad o trastornos neurológicos."
            "atorvastatina" in clave -> "Estatina utilizada para reducir el colesterol LDL y disminuir el riesgo cardiovascular."
            "aspirina" in clave -> "Antiagregante plaquetario y analgésico usado en prevención cardiovascular o dolor leve."
            else -> "Medicamento dispensado en farmacia; verificar indicación, dosis y frecuencia con el químico farmacéutico."
        }
    }

    fun sugerirNombreComun(medicamento: String): String {
        val limpio = medicamento.trim()
        if (limpio.isBlank()) return "Principio activo"
        return limpio.split(" ").take(2).joinToString(" ").replaceFirstChar { it.uppercase() }
    }

    fun sugerirNombreComercial(medicamento: String): String {
        val clave = medicamento.lowercase()
        return when {
            "paracetamol" in clave -> "Panadol / Kitadol"
            "ibuprofeno" in clave -> "Advil / Dolofarm"
            "losartan" in clave -> "Cozaar / Losartán MK"
            "metformina" in clave -> "Glucophage / Metformina Genfar"
            "salbutamol" in clave -> "Ventolin / Salbutamol Inhalador"
            "clonazepam" in clave -> "Rivotril"
            else -> "${medicamento.trim().replaceFirstChar { it.uppercase() }} Comercial"
        }
    }
}

class FarmaciaViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var nombreFarmacia by mutableStateOf("")
        private set
    var errorPerfil by mutableStateOf<String?>(null)
        private set

    private var listenerProductos: ListenerRegistration? = null
    private var listenerPedidos: ListenerRegistration? = null
    private var uidActivo: String? = null
    private var activo = true

    var productos by mutableStateOf(listOf<ProductoFarmacia>())
        private set

    var pedidos by mutableStateOf(listOf<PedidoFarmacia>())
        private set

    var clientes by mutableStateOf(
        listOf(
            ClienteFarmacia(
                id = "1",
                nombre = "Doña Rosa Huamán",
                telefono = "987 654 321",
                distrito = "Breña",
                medicacionFrecuente = "Losartán 50 mg, Metformina 850 mg",
                tipo = "Crónico",
                historialCompras = listOf(
                    CompraHistorialCliente(
                        medicamento = "Losartán 50 mg",
                        fecha = "18/11/2026",
                        hora = "09:45",
                        cantidad = 2,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Losartán")
                    ),
                    CompraHistorialCliente(
                        medicamento = "Metformina 850 mg",
                        fecha = "18/11/2026",
                        hora = "09:48",
                        cantidad = 1,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Metformina")
                    ),
                    CompraHistorialCliente(
                        medicamento = "Paracetamol 500 mg",
                        fecha = "04/11/2026",
                        hora = "17:20",
                        cantidad = 1,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Paracetamol")
                    )
                )
            ),
            ClienteFarmacia(
                id = "2",
                nombre = "Sra. Patricia Mendoza",
                telefono = "912 345 678",
                distrito = "San Miguel",
                medicacionFrecuente = "Inhalador Salbutamol, Losartán 50 mg",
                tipo = "Cuidadora",
                historialCompras = listOf(
                    CompraHistorialCliente(
                        medicamento = "Inhalador Salbutamol",
                        fecha = "20/11/2026",
                        hora = "12:35",
                        cantidad = 1,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Salbutamol")
                    ),
                    CompraHistorialCliente(
                        medicamento = "Ibuprofeno 400 mg",
                        fecha = "12/11/2026",
                        hora = "18:10",
                        cantidad = 2,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Ibuprofeno")
                    )
                )
            ),
            ClienteFarmacia(
                id = "3",
                nombre = "Juan Ramírez",
                telefono = "945 112 233",
                distrito = "Lince",
                medicacionFrecuente = "Clonazepam 2 mg, Suplementos",
                tipo = "Frecuente",
                historialCompras = listOf(
                    CompraHistorialCliente(
                        medicamento = "Clonazepam 2 mg",
                        fecha = "15/11/2026",
                        hora = "16:05",
                        cantidad = 1,
                        paraQueSirve = CatalogoFarmaceutico.describirUso("Clonazepam")
                    )
                )
            )
        )
    )
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    val pedidosPendientesCount: Int
        get() = pedidos.count { it.estado == "Pendiente" }

    val productosStockBajoCount: Int
        get() = productos.count { it.stock <= 5 }

    val ventasHoyTexto: String
        get() {
            val total = 1250.00 + pedidos.sumOf { it.precioFinal }
            return "S/ ${String.format(Locale.US, "%,.2f", total)}"
        }

    init {
        inicializarSesionActual(nombreInicialSugerido = "")
    }

    fun inicializarSesionActual(nombreInicialSugerido: String = "") {
        val usuarioActual = auth.currentUser
        val uid = usuarioActual?.uid
        if (uid == null) {
            errorPerfil = "Inicia sesión para consultar tu farmacia."
            return
        }

        if (uidActivo == uid && nombreFarmacia.isNotBlank()) {
            return
        }

        uidActivo = uid
        errorPerfil = null
        listenerProductos?.remove()
        listenerPedidos?.remove()

        if (nombreInicialSugerido.isNotBlank()) {
            nombreFarmacia = nombreInicialSugerido.trim()
            cargarProductos()
            cargarPedidos()
        }

        db.collection("farmacias_registro").document(uid).get()
            .addOnSuccessListener { docRegistro ->
                if (!activo || auth.currentUser?.uid != uid) return@addOnSuccessListener
                val nombreRegistro = docRegistro.getString("nombreComercial")
                    ?.takeIf { it.isNotBlank() }
                    ?: docRegistro.getString("nombre")?.takeIf { it.isNotBlank() }

                if (nombreRegistro != null) {
                    nombreFarmacia = nombreRegistro.trim()
                    cargarProductos()
                    cargarPedidos()
                } else {
                    db.collection("farmacias").whereEqualTo("uid", uid).limit(1).get()
                        .addOnSuccessListener { snapFarm ->
                            if (!activo || auth.currentUser?.uid != uid) return@addOnSuccessListener
                            val docFarm = snapFarm.documents.firstOrNull()
                            val nombreFarm = docFarm?.getString("nombreComercial")
                                ?.takeIf { it.isNotBlank() }
                                ?: docFarm?.getString("nombre")?.takeIf { it.isNotBlank() }
                                ?: nombreInicialSugerido.takeIf { it.isNotBlank() }

                            if (nombreFarm.isNullOrBlank()) {
                                errorPerfil = "La cuenta no tiene un nombre comercial registrado."
                            } else {
                                nombreFarmacia = nombreFarm.trim()
                                cargarProductos()
                                cargarPedidos()
                            }
                        }
                        .addOnFailureListener {
                            errorPerfil = "No se pudo cargar el perfil de la farmacia."
                        }
                }
            }
            .addOnFailureListener {
                errorPerfil = "No se pudo cargar el perfil de la farmacia."
            }
    }

    override fun onCleared() {
        activo = false
        listenerProductos?.remove()
        listenerPedidos?.remove()
        super.onCleared()
    }

    private fun cargarProductos() {
        listenerProductos?.remove()
        if (nombreFarmacia.isBlank()) return
        listenerProductos = db.collection("farmacias")
            .whereEqualTo("nombre", nombreFarmacia)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                productos = snapshot.documents.mapNotNull { doc ->
                    val med = doc.getString("medicamento") ?: return@mapNotNull null
                    val precio = doc.getDouble("precio") ?: 0.0
                    val stock = (doc.getLong("stock") ?: 25L).toInt()
                    val disp = doc.getBoolean("disponible") ?: (stock > 0)
                    val nombreComun = doc.getString("nombreComun")
                        ?.takeIf { it.isNotBlank() }
                        ?: CatalogoFarmaceutico.sugerirNombreComun(med)
                    val nombreComercial = doc.getString("nombreComercial")
                        ?.takeIf { it.isNotBlank() }
                        ?: CatalogoFarmaceutico.sugerirNombreComercial(med)
                    val presentacion = doc.getString("presentacion")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Caja x 20 unidades"
                    val paraQueSirve = doc.getString("paraQueSirve")
                        ?.takeIf { it.isNotBlank() }
                        ?: CatalogoFarmaceutico.describirUso(med)

                    ProductoFarmacia(
                        id = doc.id,
                        medicamento = med,
                        nombreComun = nombreComun,
                        nombreComercial = nombreComercial,
                        presentacion = presentacion,
                        paraQueSirve = paraQueSirve,
                        precio = precio,
                        stock = stock,
                        disponible = disp
                    )
                }
            }
    }

    private fun cargarPedidos() {
        listenerPedidos?.remove()
        if (nombreFarmacia.isBlank()) return
        listenerPedidos = db.collection("pedidos")
            .whereEqualTo("farmacia", nombreFarmacia)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                pedidos = snapshot.documents.mapNotNull { doc ->
                    val cant = (doc.getLong("cantidad") ?: 1L).toInt().coerceAtLeast(1)
                    val pOrig = doc.getDouble("precioOriginal") ?: 0.0
                    val pFin = doc.getDouble("precioFinal") ?: pOrig
                    val estadoActual = doc.getString("estado") ?: "Pendiente"
                    val aprobadoGuardado = doc.getBoolean("aprobadoPorFarmacia")
                        ?: (estadoActual != "Pendiente")

                    PedidoFarmacia(
                        id = doc.id,
                        medicamento = doc.getString("medicamento") ?: "Medicamento",
                        cantidad = cant,
                        precioOriginal = pOrig,
                        precioFinal = pFin,
                        fecha = doc.getLong("fecha") ?: 0L,
                        estado = estadoActual,
                        modalidad = doc.getString("modalidad") ?: "MediCerca IA • Delivery",
                        aprobadoPorFarmacia = aprobadoGuardado,
                        confirmadoPorCliente = doc.getBoolean("confirmadoPorCliente") ?: false,
                        avisoRecepcionFarmacia = doc.getString("avisoRecepcionFarmacia").orEmpty()
                    )
                }.sortedByDescending { it.fecha }
            }
    }

    fun agregarProducto(
        medicamento: String,
        nombreComun: String,
        nombreComercial: String,
        presentacion: String,
        paraQueSirve: String,
        precioTexto: String,
        stockTexto: String,
        onExito: () -> Unit
    ) {
        val medLimpio = medicamento.trim().lowercase()
        val precio = precioTexto.replace(",", ".").toDoubleOrNull()
        val stock = stockTexto.toIntOrNull() ?: 20

        if (medLimpio.isBlank() || precio == null || precio <= 0.0) {
            mensajeEstado = "Ingresa un medicamento y un precio válido"
            return
        }

        val comunFinal = nombreComun.trim().ifBlank { CatalogoFarmaceutico.sugerirNombreComun(medLimpio) }
        val comercialFinal = nombreComercial.trim().ifBlank { CatalogoFarmaceutico.sugerirNombreComercial(medLimpio) }
        val presFinal = presentacion.trim().ifBlank { "Caja x 20 unidades" }
        val usoFinal = paraQueSirve.trim().ifBlank { CatalogoFarmaceutico.describirUso(medLimpio) }

        cargando = true
        val data = hashMapOf(
            "nombre" to nombreFarmacia,
            "medicamento" to medLimpio,
            "nombreComun" to comunFinal,
            "nombreComercial" to comercialFinal,
            "presentacion" to presFinal,
            "paraQueSirve" to usoFinal,
            "precio" to precio,
            "stock" to stock,
            "disponible" to (stock > 0)
        )

        db.collection("farmacias")
            .add(data)
            .addOnSuccessListener {
                cargando = false
                mensajeEstado = ""
                onExito()
            }
            .addOnFailureListener { e ->
                cargando = false
                mensajeEstado = "Error al guardar: ${e.message}"
            }
    }

    fun alternarDisponibilidad(producto: ProductoFarmacia) {
        db.collection("farmacias").document(producto.id)
            .update("disponible", !producto.disponible)
    }

    fun actualizarStock(producto: ProductoFarmacia, nuevoStock: Int) {
        val stockSeguro = nuevoStock.coerceAtLeast(0)
        db.collection("farmacias").document(producto.id)
            .update(
                mapOf(
                    "stock" to stockSeguro,
                    "disponible" to (stockSeguro > 0)
                )
            )
    }

    fun aprobarCompraPedido(pedidoId: String) {
        db.collection("pedidos").document(pedidoId)
            .update(
                mapOf(
                    "aprobadoPorFarmacia" to true,
                    "estado" to "Pendiente"
                )
            )
    }

    fun actualizarEstadoPedido(pedidoId: String, nuevoEstado: String) {
        val updates = mutableMapOf<String, Any>("estado" to nuevoEstado)
        if (nuevoEstado == "En camino" || nuevoEstado == "Completado" || nuevoEstado == "Entregado") {
            updates["aprobadoPorFarmacia"] = true
        }
        db.collection("pedidos").document(pedidoId).update(updates)
    }

    fun registrarVentaDirecta(
        medicamento: String,
        cantidadTexto: String,
        precioUnitarioTexto: String,
        onExito: () -> Unit
    ) {
        val cant = cantidadTexto.toIntOrNull() ?: 1
        val precioUnit = precioUnitarioTexto.replace(",", ".").toDoubleOrNull()
        if (medicamento.isBlank() || precioUnit == null || precioUnit <= 0.0 || cant <= 0) {
            mensajeEstado = "Completa medicamento, cantidad y precio válido"
            return
        }
        val total = cant * precioUnit
        val pedidoVenta = hashMapOf(
            "farmacia" to nombreFarmacia,
            "medicamento" to medicamento.trim(),
            "cantidad" to cant,
            "precioOriginal" to total,
            "precioFinal" to total,
            "fecha" to System.currentTimeMillis(),
            "estado" to "Completado",
            "aprobadoPorFarmacia" to true,
            "confirmadoPorCliente" to true,
            "modalidad" to "Mostrador • Venta directa"
        )
        db.collection("pedidos")
            .add(pedidoVenta)
            .addOnSuccessListener {
                mensajeEstado = ""
                onExito()
            }
    }

    fun agregarCliente(
        nombre: String,
        telefono: String,
        distrito: String,
        medicacion: String,
        tipo: String,
        onExito: () -> Unit
    ) {
        if (nombre.isBlank() || telefono.isBlank()) {
            mensajeEstado = "Nombre y teléfono son obligatorios"
            return
        }
        val nuevo = ClienteFarmacia(
            id = System.currentTimeMillis().toString(),
            nombre = nombre.trim(),
            telefono = telefono.trim(),
            distrito = distrito.trim().ifBlank { "Lima" },
            medicacionFrecuente = medicacion.trim().ifBlank { "Sin especificar" },
            tipo = tipo,
            historialCompras = emptyList()
        )
        clientes = listOf(nuevo) + clientes
        mensajeEstado = ""
        onExito()
    }

    fun limpiarMensaje() {
        mensajeEstado = ""
    }
}