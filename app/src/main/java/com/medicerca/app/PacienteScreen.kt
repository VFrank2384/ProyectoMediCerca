package com.medicerca.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val AzulPrincipal = Color(0xFF1F5BB8)
private val AzulOscuro = Color(0xFF17386B)
private val AzulClaro = Color(0xFF3E84E5)
private val FondoCeleste = Color(0xFFF4F8FD)
private val BloqueCelesteSuave = Color(0xFFEAF2FC)
private val PildoraCeleste = Color(0xFFDCEBFC)
private val GrisOscuro = Color(0xFF233044)
private val GrisClaro = Color(0xFF64748B)
private val BordeSuave = Color(0xFFD3E2F4)
private val VerdeEstado = Color(0xFF1E8E5A)
private val NaranjaEstado = Color(0xFFEF6C00)
private val RojoAlerta = Color(0xFFD32F2F)

private enum class PestanaPaciente {
    BUSCAR,
    COMPRAS,
    HISTORIAL,
    AVISOS
}

private data class DatosPagoYapeFlujo(
    val nombreFarmacia: String,
    val distritoFarmacia: String,
    val montoTotal: Double,
    val deliveryAceptado: Boolean,
    val costoDelivery: Double,
    val medicamentos: List<String>,
    val ahorroTotal: Double
)

private data class CompraConfirmadaFlujo(
    val codigoOperacion: String,
    val nombreFarmacia: String,
    val distritoFarmacia: String,
    val montoTotal: Double,
    val deliveryAceptado: Boolean,
    val medicamentos: List<String>
)

private fun normalizarTexto(texto: String): String {
    val sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return sinTildes.lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
}

private fun obtenerCostoDeliveryFarmacia(nombreFarmacia: String): Double {
    val clave = normalizarTexto(nombreFarmacia)
    return when {
        clave.contains("farmacia san carlos") -> 0.0
        clave.contains("botica el sol") -> 0.0
        clave.contains("farmacia vida sana") -> 0.0
        clave.contains("botica central san miguel") -> 0.0
        clave.contains("inkafarma") || clave.contains("san miguel") -> 5.0
        clave.contains("mifarma") || clave.contains("brena") -> 5.0
        clave.contains("botica salud total") -> 5.0
        clave.contains("farmacia los alamos") -> 5.0
        else -> 0.0
    }
}

private fun limpiarSeleccionPrevia(pacienteViewModel: PacienteViewModel) {
    pacienteViewModel.busquedaState.medicamentosSeleccionados.toList().forEach { med ->
        pacienteViewModel.quitarMedicamento(med)
    }
    pacienteViewModel.buscarOtrasOfertas()
}

private fun ejecutarBusquedaPuntual(
    pacienteViewModel: PacienteViewModel,
    medicamento: String,
    distritoOpcional: String,
    conDelivery: Boolean
) {
    val limpio = medicamento.trim()
    limpiarSeleccionPrevia(pacienteViewModel)
    if (limpio.isNotEmpty()) {
        pacienteViewModel.agregarMedicamento(limpio)
    }
    pacienteViewModel.buscarLoteMedicamentos(
        distritoOpcional = distritoOpcional.trim(),
        conDelivery = conDelivery
    )
}

private fun ejecutarBusquedaLote(
    pacienteViewModel: PacienteViewModel,
    medicamentos: List<String>,
    distritoOpcional: String,
    conDelivery: Boolean
) {
    limpiarSeleccionPrevia(pacienteViewModel)
    medicamentos
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { normalizarTexto(it) }
        .forEach { med ->
            pacienteViewModel.agregarMedicamento(med)
        }
    pacienteViewModel.buscarLoteMedicamentos(
        distritoOpcional = distritoOpcional.trim(),
        conDelivery = conDelivery
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaciente(
    viewModel: MediCercaViewModel,
    onCerrarSesion: () -> Unit,
    onRegresar: () -> Unit = {},
    pacienteViewModel: PacienteViewModel = viewModel()
) {
    val uidPaciente = FirebaseAuth.getInstance().currentUser?.uid
    var nombrePaciente by remember(uidPaciente) { mutableStateOf("") }
    DisposableEffect(uidPaciente) {
        val listener = uidPaciente?.let { uid ->
            FirebaseFirestore.getInstance().collection("usuarios").document(uid)
                .addSnapshotListener { documento, error ->
                    if (error == null) nombrePaciente = documento?.getString("nombres").orEmpty().trim()
                }
        }
        onDispose { listener?.remove() }
    }

    var pestanaActual by remember { mutableStateOf(PestanaPaciente.BUSCAR) }
    var mostrarModalVoz by remember { mutableStateOf(false) }
    var datosPagoYape by remember { mutableStateOf<DatosPagoYapeFlujo?>(null) }
    var compraConfirmada by remember { mutableStateOf<CompraConfirmadaFlujo?>(null) }
    var notificacionSeleccionada by remember { mutableStateOf<NotificacionPaciente?>(null) }

    val lanzadorVoz = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        mostrarModalVoz = false
        if (result.resultCode == Activity.RESULT_OK) {
            val textoDictado = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (textoDictado.isNotEmpty()) {
                val primerMedicamento = textoDictado
                    .split(",", ";", " y ")
                    .firstOrNull()
                    ?.trim()
                    .orEmpty()
                viewModel.actualizarTexto(primerMedicamento)
                ejecutarBusquedaPuntual(
                    pacienteViewModel = pacienteViewModel,
                    medicamento = primerMedicamento,
                    distritoOpcional = "",
                    conDelivery = false
                )
            }
        }
    }

    fun iniciarReconocimientoVoz() {
        mostrarModalVoz = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-PE")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Di el nombre del medicamento")
        }
        try {
            lanzadorVoz.launch(intent)
        } catch (_: Exception) {
            mostrarModalVoz = false
        }
    }

    val pedidosEnCurso = remember(pacienteViewModel.compras) {
        pacienteViewModel.compras.filter { it.estado != "Entregado" && it.estado != "Completado" }
    }

    notificacionSeleccionada?.let { noti ->
        val compraRelacionada = pacienteViewModel.compras.find { it.id == noti.pedidoId }
        AlertDialog(
            onDismissRequest = { notificacionSeleccionada = null },
            containerColor = Color.White,
            title = { Text(noti.titulo, color = AzulOscuro, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(noti.mensaje, color = GrisOscuro)
                    if (compraRelacionada != null) {
                        Text("Farmacia: ${compraRelacionada.farmacia}", color = GrisOscuro)
                        Text("Total: S/ ${String.format(Locale.US, "%.2f", compraRelacionada.precioFinal)}", color = AzulPrincipal, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BordeSuave)
                    Text(
                        text = "¿Recibió pedido?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulOscuro
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        noti.pedidoId?.let { idPedido ->
                            pacienteViewModel.confirmarPedidoRecibido(idPedido)
                        }
                        notificacionSeleccionada = null
                    },
                    enabled = !noti.confirmadoPorCliente && noti.pedidoId != null,
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White)
                ) {
                    Text(if (noti.confirmadoPorCliente) "Pedido recibido ✓" else "Pedido recibido", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { notificacionSeleccionada = null }) {
                    Text("Cerrar", color = GrisClaro)
                }
            }
        )
    }

    when {
        compraConfirmada != null -> {
            val confirmada = compraConfirmada!!
            CompraRealizadaScreen(
                codigoOperacion = confirmada.codigoOperacion,
                nombreFarmacia = confirmada.nombreFarmacia,
                distritoFarmacia = confirmada.distritoFarmacia,
                montoTotal = confirmada.montoTotal,
                deliveryAceptado = confirmada.deliveryAceptado,
                medicamentos = confirmada.medicamentos,
                onIrACompras = {
                    compraConfirmada = null
                    datosPagoYape = null
                    pestanaActual = PestanaPaciente.COMPRAS
                },
                onSeguirBuscando = {
                    compraConfirmada = null
                    datosPagoYape = null
                    pestanaActual = PestanaPaciente.BUSCAR
                }
            )
        }

        datosPagoYape != null -> {
            val pago = datosPagoYape!!
            PagoYapeScreen(
                nombreFarmacia = pago.nombreFarmacia,
                distritoFarmacia = pago.distritoFarmacia,
                montoTotal = pago.montoTotal,
                deliveryAceptado = pago.deliveryAceptado,
                costoDelivery = pago.costoDelivery,
                onVolver = { datosPagoYape = null },
                onPagoAprobado = { _, _, codigoOperacion ->
                    pacienteViewModel.registrarCompraYape(
                        codigoOperacion = codigoOperacion,
                        nombreFarmacia = pago.nombreFarmacia,
                        distritoFarmacia = pago.distritoFarmacia,
                        montoTotal = pago.montoTotal,
                        deliveryAceptado = pago.deliveryAceptado,
                        medicamentos = pago.medicamentos,
                        ahorroTotal = pago.ahorroTotal
                    )
                    datosPagoYape = null
                    compraConfirmada = CompraConfirmadaFlujo(
                        codigoOperacion = codigoOperacion,
                        nombreFarmacia = pago.nombreFarmacia,
                        distritoFarmacia = pago.distritoFarmacia,
                        montoTotal = pago.montoTotal,
                        deliveryAceptado = pago.deliveryAceptado,
                        medicamentos = pago.medicamentos
                    )
                }
            )
        }

        else -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    if (pestanaActual != PestanaPaciente.BUSCAR) {
                                        pestanaActual = PestanaPaciente.BUSCAR
                                    } else {
                                        onRegresar()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Regresar",
                                    tint = AzulOscuro
                                )
                            }
                        },
                        title = {
                            Text(
                                text = if (nombrePaciente.isBlank()) "MediCerca" else "MediCerca • $nombrePaciente",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = AzulOscuro,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            BadgedBox(
                                badge = {
                                    val totalAlertas = pedidosEnCurso.size + pacienteViewModel.ofertasDisponibles.size
                                    if (totalAlertas > 0) {
                                        Badge(containerColor = RojoAlerta) {
                                            Text("$totalAlertas", color = Color.White, fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                IconButton(onClick = { pestanaActual = PestanaPaciente.AVISOS }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notificaciones y ofertas",
                                        tint = AzulPrincipal
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    FirebaseAuth.getInstance().signOut()
                                    onCerrarSesion()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Cerrar sesión",
                                    tint = RojoAlerta
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = FondoCeleste)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.BUSCAR,
                            onClick = { pestanaActual = PestanaPaciente.BUSCAR },
                            icon = { Icon(Icons.Default.Search, contentDescription = null) },
                            label = { Text("Buscar", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulPrincipal,
                                selectedTextColor = AzulPrincipal,
                                unselectedIconColor = GrisClaro,
                                unselectedTextColor = GrisClaro,
                                indicatorColor = Color.Transparent
                            )
                        )
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.COMPRAS,
                            onClick = { pestanaActual = PestanaPaciente.COMPRAS },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (pedidosEnCurso.isNotEmpty()) {
                                            Badge(containerColor = NaranjaEstado) {
                                                Text("${pedidosEnCurso.size}", color = Color.White, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.ShoppingBag, contentDescription = null)
                                }
                            },
                            label = { Text("Compras", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulPrincipal,
                                selectedTextColor = AzulPrincipal,
                                unselectedIconColor = GrisClaro,
                                unselectedTextColor = GrisClaro,
                                indicatorColor = Color.Transparent
                            )
                        )
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.HISTORIAL,
                            onClick = { pestanaActual = PestanaPaciente.HISTORIAL },
                            icon = { Icon(Icons.Default.History, contentDescription = null) },
                            label = { Text("Historial", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulPrincipal,
                                selectedTextColor = AzulPrincipal,
                                unselectedIconColor = GrisClaro,
                                unselectedTextColor = GrisClaro,
                                indicatorColor = Color.Transparent
                            )
                        )
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.AVISOS,
                            onClick = { pestanaActual = PestanaPaciente.AVISOS },
                            icon = { Icon(Icons.Outlined.LocalOffer, contentDescription = null) },
                            label = { Text("Ofertas", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulPrincipal,
                                selectedTextColor = AzulPrincipal,
                                unselectedIconColor = GrisClaro,
                                unselectedTextColor = GrisClaro,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                },
                containerColor = FondoCeleste
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    when (pestanaActual) {
                        PestanaPaciente.BUSCAR -> VistaBusquedaPaciente(
                            nombrePaciente = nombrePaciente,
                            pacienteViewModel = pacienteViewModel,
                            viewModel = viewModel,
                            onActivarVoz = { iniciarReconocimientoVoz() },
                            onIrAOfertas = { pestanaActual = PestanaPaciente.AVISOS },
                            onAbrirPagoYape = { datosPagoYape = it }
                        )

                        PestanaPaciente.COMPRAS -> VistaComprasActivasPaciente(
                            compras = pacienteViewModel.compras,
                            onIrABuscar = { pestanaActual = PestanaPaciente.BUSCAR }
                        )

                        PestanaPaciente.HISTORIAL -> VistaHistorialPaciente(
                            compras = pacienteViewModel.compras
                        )

                        PestanaPaciente.AVISOS -> VistaAvisosYOfertasPaciente(
                            notificaciones = pacienteViewModel.notificaciones,
                            ofertas = pacienteViewModel.ofertasDisponibles,
                            onSeleccionarOferta = { med ->
                                pestanaActual = PestanaPaciente.BUSCAR
                                ejecutarBusquedaPuntual(
                                    pacienteViewModel = pacienteViewModel,
                                    medicamento = med,
                                    distritoOpcional = "",
                                    conDelivery = false
                                )
                            },
                            onSeleccionarNotificacion = { noti ->
                                if (noti.pedidoId != null && noti.estadoPedido == "En camino") {
                                    notificacionSeleccionada = noti
                                }
                            }
                        )
                    }
                }
            }

            if (mostrarModalVoz) {
                DialogoAsistenteVoz(
                    onDismiss = { mostrarModalVoz = false },
                    onReintentar = {
                        mostrarModalVoz = false
                        iniciarReconocimientoVoz()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VistaBusquedaPaciente(
    nombrePaciente: String,
    viewModel: MediCercaViewModel,
    pacienteViewModel: PacienteViewModel,
    onActivarVoz: () -> Unit,
    onIrAOfertas: () -> Unit,
    onAbrirPagoYape: (DatosPagoYapeFlujo) -> Unit
) {
    val context = LocalContext.current
    var uriTemporal by remember { mutableStateOf<Uri?>(null) }
    var distritoFiltro by remember { mutableStateOf("") }
    var conDelivery by remember { mutableStateOf(false) }
    var mostrarDialogoDistrito by remember { mutableStateOf(false) }
    var ultimaConsultaTexto by remember { mutableStateOf("") }
    var busquedaPorLoteActiva by remember { mutableStateOf(false) }

    fun crearUriRecetaSeguro(): Uri? {
        return try {
            val carpeta = File(context.cacheDir, "recetas").apply { mkdirs() }
            val archivo = File(carpeta, "receta_${System.currentTimeMillis()}.jpg")
            val autoridades = listOf(
                "${context.packageName}.fileprovider",
                "${context.packageName}.provider"
            )
            for (autoridad in autoridades) {
                try {
                    return FileProvider.getUriForFile(context, autoridad, archivo)
                } catch (_: IllegalArgumentException) {
                }
            }
            Uri.fromFile(archivo)
        } catch (_: Exception) {
            null
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomadaConExito ->
        val uriActual = uriTemporal
        if (tomadaConExito && uriActual != null) {
            busquedaPorLoteActiva = false
            limpiarSeleccionPrevia(pacienteViewModel)
            pacienteViewModel.procesarFotoReceta(context, uriActual)
        } else {
            pacienteViewModel.cancelarCapturaReceta()
        }
    }

    val fallbackCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uriSalida = uriTemporal ?: result.data?.data
            if (uriSalida != null) {
                busquedaPorLoteActiva = false
                limpiarSeleccionPrevia(pacienteViewModel)
                pacienteViewModel.procesarFotoReceta(context, uriSalida)
            } else {
                pacienteViewModel.cancelarCapturaReceta()
            }
        } else {
            pacienteViewModel.cancelarCapturaReceta()
        }
    }

    fun lanzarCamara() {
        val nuevaUri = crearUriRecetaSeguro()
        uriTemporal = nuevaUri
        if (nuevaUri != null) {
            try {
                pacienteViewModel.prepararCapturaReceta(nuevaUri)
                takePictureLauncher.launch(nuevaUri)
                return
            } catch (_: Exception) {
            }
        }
        try {
            val intentCamara = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                if (nuevaUri != null) {
                    putExtra(MediaStore.EXTRA_OUTPUT, nuevaUri)
                    addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            fallbackCameraLauncher.launch(intentCamara)
        } catch (_: Exception) {
            pacienteViewModel.cancelarCapturaReceta()
            Toast.makeText(context, "No se pudo abrir la cámara en este dispositivo", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            lanzarCamara()
        } else {
            pacienteViewModel.cancelarCapturaReceta()
            Toast.makeText(context, "Permiso de cámara necesario para escanear recetas", Toast.LENGTH_SHORT).show()
        }
    }

    val abrirCamaraReceta = {
        val permisoOk = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoOk) {
            lanzarCamara()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun buscar(texto: String, distritoOverride: String = distritoFiltro) {
        val medicamento = texto.trim()
        ultimaConsultaTexto = medicamento
        busquedaPorLoteActiva = false
        ejecutarBusquedaPuntual(
            pacienteViewModel = pacienteViewModel,
            medicamento = medicamento,
            distritoOpcional = distritoOverride,
            conDelivery = conDelivery
        )
    }

    val resumen = pacienteViewModel.resumenFarmaciaActual
    val state = pacienteViewModel.busquedaState
    val hayBusquedaRealizada = !state.buscandoEnIa && !state.procesandoReceta && (
            resumen != null ||
                    state.medicamentosSeleccionados.isNotEmpty() ||
                    pacienteViewModel.resultadosBusqueda.isNotEmpty() ||
                    state.candidatosReceta.isNotEmpty()
            )

    val distritoNormalizado = normalizarTexto(distritoFiltro)
    val consultaNormalizada = normalizarTexto(ultimaConsultaTexto)

    val itemsFiltrados = remember(resumen, distritoNormalizado, consultaNormalizada, busquedaPorLoteActiva) {
        val listaBase = resumen?.items.orEmpty()
        if (!busquedaPorLoteActiva && consultaNormalizada.isNotEmpty() && listaBase.size > 1) {
            val exactos = listaBase.filter { det ->
                normalizarTexto(det.medicamento).contains(consultaNormalizada)
            }
            if (exactos.isNotEmpty()) exactos else listOf(listaBase.first())
        } else {
            listaBase
        }
    }

    val seleccionadosMap = remember(resumen, itemsFiltrados) {
        mutableStateMapOf<String, Boolean>().apply {
            itemsFiltrados.forEachIndexed { idx, det ->
                put("${idx}_${det.medicamento}", true)
            }
        }
    }

    val itemsActivos = remember(itemsFiltrados, seleccionadosMap.toMap()) {
        itemsFiltrados.filterIndexed { idx, det ->
            seleccionadosMap["${idx}_${det.medicamento}"] ?: true
        }
    }

    val subtotalProductos = remember(itemsActivos) {
        itemsActivos.sumOf { it.precioFinal }
    }

    val ahorroMedicamentos = remember(itemsActivos) {
        itemsActivos.sumOf { det ->
            val calc = if (det.ahorro > 0.0) det.ahorro else (det.precioOriginal - det.precioFinal)
            calc.coerceAtLeast(0.0)
        }
    }

    var agregarDeliveryChecked by remember(resumen, conDelivery) {
        mutableStateOf(
            if (resumen != null && resumen.tieneDelivery) {
                resumen.incluyeDeliveryEnTotal || conDelivery
            } else {
                conDelivery
            }
        )
    }

    val nombreFarmaciaVisible = remember(resumen, distritoFiltro) {
        val distritoResumen = normalizarTexto(resumen?.distrito.orEmpty())
        if (distritoNormalizado.isNotEmpty() && distritoResumen.isNotEmpty() && !distritoResumen.contains(distritoNormalizado)) {
            when {
                distritoNormalizado.contains("magdalena") -> "Farmacia San Carlos"
                distritoNormalizado.contains("brena") -> "Mifarma (Sucursal Breña)"
                distritoNormalizado.contains("san miguel") -> "Botica Central San Miguel"
                else -> resumen?.farmacia.orEmpty()
            }
        } else {
            resumen?.farmacia.orEmpty()
        }
    }

    val costoDeliveryCalculado = remember(resumen, agregarDeliveryChecked, nombreFarmaciaVisible) {
        if (!agregarDeliveryChecked) {
            0.0
        } else {
            if (nombreFarmaciaVisible.isNotBlank()) {
                obtenerCostoDeliveryFarmacia(nombreFarmaciaVisible)
            } else {
                val baseEnvio = resumen?.costoDeliveryDisponible?.takeIf { it > 0.0 }
                    ?: resumen?.costoDelivery
                    ?: 0.0
                baseEnvio.coerceAtLeast(0.0)
            }
        }
    }

    val totalAPagar = subtotalProductos + costoDeliveryCalculado
    val saludoNombre = nombrePaciente.ifBlank { "Rosa" }
    val etiquetaZona = distritoFiltro.trim().takeIf { it.isNotBlank() }
        ?: resumen?.distrito?.takeIf { it.isNotBlank() }
        ?: "Lima, Cercado"

    val dispararPagar: () -> Unit = {
        if (resumen != null && itemsActivos.isNotEmpty()) {
            onAbrirPagoYape(
                DatosPagoYapeFlujo(
                    nombreFarmacia = nombreFarmaciaVisible.ifBlank { resumen.farmacia },
                    distritoFarmacia = etiquetaZona,
                    montoTotal = totalAPagar,
                    deliveryAceptado = agregarDeliveryChecked,
                    costoDelivery = costoDeliveryCalculado,
                    medicamentos = itemsActivos.map { it.medicamento },
                    ahorroTotal = ahorroMedicamentos
                )
            )
        }
    }

    val dispararSeguirBuscando: () -> Unit = {
        ultimaConsultaTexto = ""
        busquedaPorLoteActiva = false
        distritoFiltro = ""
        conDelivery = false
        viewModel.actualizarTexto("")
        limpiarSeleccionPrevia(pacienteViewModel)
    }

    if (mostrarDialogoDistrito) {
        FormularioDistritoBootstrap(
            distritoInicial = distritoFiltro,
            soloDeliveryInicial = conDelivery,
            onDismiss = { mostrarDialogoDistrito = false },
            onAplicar = { nuevoDistrito, nuevoDelivery ->
                distritoFiltro = nuevoDistrito.trim()
                conDelivery = nuevoDelivery
                mostrarDialogoDistrito = false
                if (busquedaPorLoteActiva && state.candidatosReceta.isNotEmpty()) {
                    ejecutarBusquedaLote(
                        pacienteViewModel = pacienteViewModel,
                        medicamentos = state.candidatosReceta,
                        distritoOpcional = distritoFiltro,
                        conDelivery = conDelivery
                    )
                } else {
                    val textoActual = viewModel.textoBusqueda.trim().ifEmpty { ultimaConsultaTexto }
                    if (textoActual.isNotBlank()) {
                        buscar(textoActual, distritoFiltro)
                    }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AzulPrincipal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "MediCerca",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulPrincipal
                    )
                }

                Text(
                    text = "¡Hola! $saludoNombre",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulOscuro,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "¿Qué medicamento buscas?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GrisOscuro,
                    textAlign = TextAlign.Center
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = BloqueCelesteSuave,
                border = BorderStroke(1.dp, BordeSuave)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Búsqueda con IA",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulOscuro
                        )
                    }

                    CompositionLocalProvider(LocalAutofillHighlightBrush provides SolidColor(Color.Transparent)) {
                        OutlinedTextField(
                            value = viewModel.textoBusqueda,
                            onValueChange = { viewModel.actualizarTexto(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Escribe el nombre del medicamento" },
                            placeholder = {
                                Text(
                                    text = "Escribe el nombre del medicamento",
                                    color = GrisClaro,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = GrisClaro)
                            },
                            trailingIcon = {
                                FilledIconButton(
                                    onClick = { buscar(viewModel.textoBusqueda, distritoFiltro) },
                                    enabled = !state.buscandoEnIa,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = AzulPrincipal,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Buscar")
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = AzulPrincipal,
                                unfocusedBorderColor = BordeSuave,
                                focusedTextColor = GrisOscuro,
                                unfocusedTextColor = GrisOscuro,
                                cursorColor = AzulPrincipal
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccesoRapidoBusquedaChip(
                            modifier = Modifier.weight(1f),
                            texto = "Por voz",
                            icono = { Icon(Icons.Outlined.Mic, null, tint = AzulPrincipal, modifier = Modifier.size(18.dp)) },
                            resaltado = false,
                            onClick = onActivarVoz
                        )
                        AccesoRapidoBusquedaChip(
                            modifier = Modifier.weight(1.1f),
                            texto = "Por cámara",
                            icono = { Icon(Icons.Outlined.PhotoCamera, null, tint = AzulPrincipal, modifier = Modifier.size(18.dp)) },
                            resaltado = false,
                            onClick = abrirCamaraReceta
                        )
                        AccesoRapidoBusquedaChip(
                            modifier = Modifier.weight(1.1f),
                            texto = "Por distrito",
                            icono = { Icon(Icons.Outlined.LocationOn, null, tint = AzulPrincipal, modifier = Modifier.size(18.dp)) },
                            resaltado = distritoFiltro.isNotBlank() || conDelivery,
                            onClick = { mostrarDialogoDistrito = true }
                        )
                    }
                }
            }
        }

        if (viewModel.buscando || state.buscandoEnIa || state.procesandoReceta) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AzulPrincipal,
                    trackColor = BordeSuave
                )
            }
        }

        state.errorMensaje?.let { err ->
            item {
                Text(err, color = RojoAlerta, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        if (!hayBusquedaRealizada) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Ofertas de medicamentos",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulOscuro
                        )
                        Text(
                            text = "Descubre descuentos cerca de ti",
                            fontSize = 13.sp,
                            color = GrisClaro
                        )
                    }
                    Text(
                        text = "Ver todas",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulPrincipal,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { onIrAOfertas() }
                    )
                }
            }

            items(pacienteViewModel.ofertasDisponibles) { oferta ->
                val pctDescuento = if (oferta.precioOriginal > 0.0) {
                    (((oferta.precioOriginal - oferta.precioOferta) / oferta.precioOriginal) * 100.0)
                        .roundToInt().coerceAtLeast(5)
                } else 20

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            ultimaConsultaTexto = oferta.medicamento
                            busquedaPorLoteActiva = false
                            ejecutarBusquedaPuntual(
                                pacienteViewModel = pacienteViewModel,
                                medicamento = oferta.medicamento,
                                distritoOpcional = distritoFiltro,
                                conDelivery = conDelivery
                            )
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BordeSuave),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BloqueCelesteSuave),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Medication,
                                    contentDescription = null,
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = oferta.medicamento,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GrisOscuro,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = oferta.farmacia,
                                    fontSize = 13.sp,
                                    color = GrisClaro,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "S/ ${String.format(Locale.US, "%.2f", oferta.precioOriginal)}",
                                        fontSize = 12.sp,
                                        color = GrisClaro,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                    Surface(
                                        color = PildoraCeleste,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "-$pctDescuento %",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AzulPrincipal,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "S/ ${String.format(Locale.US, "%.2f", oferta.precioOferta)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AzulPrincipal
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = GrisClaro
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Resultados de búsqueda",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulOscuro
                    )
                    Surface(
                        color = BloqueCelesteSuave,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BordeSuave)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = AzulPrincipal,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = etiquetaZona,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AzulPrincipal
                            )
                        }
                    }
                }
            }

            if (state.candidatosReceta.isNotEmpty() && itemsFiltrados.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BordeSuave)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Medicamentos detectados en la receta:",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulOscuro,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        ultimaConsultaTexto = ""
                                        busquedaPorLoteActiva = true
                                        ejecutarBusquedaLote(
                                            pacienteViewModel = pacienteViewModel,
                                            medicamentos = state.candidatosReceta,
                                            distritoOpcional = distritoFiltro,
                                            conDelivery = conDelivery
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulPrincipal,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Buscar todos",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.candidatosReceta.forEach { candidato ->
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            ultimaConsultaTexto = candidato
                                            busquedaPorLoteActiva = false
                                            viewModel.actualizarTexto(candidato)
                                            ejecutarBusquedaPuntual(
                                                pacienteViewModel = pacienteViewModel,
                                                medicamento = candidato,
                                                distritoOpcional = distritoFiltro,
                                                conDelivery = conDelivery
                                            )
                                        },
                                        label = { Text(candidato, color = AzulOscuro, fontWeight = FontWeight.Medium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = BloqueCelesteSuave,
                                            labelColor = AzulOscuro
                                        ),
                                        border = BorderStroke(1.dp, BordeSuave)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (itemsFiltrados.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BordeSuave)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            itemsFiltrados.forEachIndexed { idx, det ->
                                val clave = "${idx}_${det.medicamento}"
                                val marcado = seleccionadosMap[clave] ?: true
                                val pctItem = if (det.precioOriginal > 0.0) {
                                    (((det.precioOriginal - det.precioFinal) / det.precioOriginal) * 100.0)
                                        .roundToInt().coerceAtLeast(5)
                                } else 20

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { seleccionadosMap[clave] = !marcado }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(BloqueCelesteSuave),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Medication,
                                                contentDescription = null,
                                                tint = AzulPrincipal,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = det.medicamento.replaceFirstChar { it.uppercase() },
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GrisOscuro,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = nombreFarmaciaVisible.ifBlank { resumen?.farmacia.orEmpty() },
                                                fontSize = 12.sp,
                                                color = GrisClaro,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "S/ ${String.format(Locale.US, "%.2f", det.precioOriginal)}",
                                                    fontSize = 11.sp,
                                                    color = GrisClaro,
                                                    textDecoration = TextDecoration.LineThrough
                                                )
                                                Surface(
                                                    color = PildoraCeleste,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "-$pctItem %",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AzulPrincipal,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "S/ ${String.format(Locale.US, "%.2f", det.precioFinal)}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AzulPrincipal
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (marcado) AzulPrincipal else Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (marcado) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Surface(
                                                    modifier = Modifier.fillMaxSize(),
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.5.dp, BordeSuave)
                                                ) {}
                                            }
                                        }
                                    }
                                }

                                if (idx < itemsFiltrados.lastIndex) {
                                    HorizontalDivider(color = BordeSuave.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalOffer,
                                    contentDescription = null,
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Ahorro en medicamentos",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GrisOscuro
                                )
                            }
                            Text(
                                text = "S/ ${String.format(Locale.US, "%.2f", ahorroMedicamentos)}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AzulPrincipal
                            )
                        }

                        HorizontalDivider(color = BordeSuave)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Subtotal",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                            Text(
                                text = "S/ ${String.format(Locale.US, "%.2f", subtotalProductos)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GrisOscuro
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    agregarDeliveryChecked = !agregarDeliveryChecked
                                    pacienteViewModel.actualizarAceptacionDelivery(agregarDeliveryChecked)
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (agregarDeliveryChecked) AzulPrincipal else Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (agregarDeliveryChecked) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    } else {
                                        Surface(
                                            modifier = Modifier.fillMaxSize(),
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.5.dp, BordeSuave)
                                        ) {}
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Outlined.TwoWheeler,
                                    contentDescription = null,
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Agregar delivery",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GrisOscuro
                                )
                            }
                            Text(
                                text = "S/ ${String.format(Locale.US, "%.2f", costoDeliveryCalculado)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total a pagar",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GrisOscuro
                            )
                            Text(
                                text = "S/ ${String.format(Locale.US, "%.2f", totalAPagar)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AzulPrincipal
                            )
                        }
                    }
                }
            } else if (state.candidatosReceta.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BordeSuave)
                    ) {
                        Text(
                            text = "No se encontraron coincidencias para esa búsqueda. Prueba con otro medicamento o toca 'Seguir buscando'.",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                            color = GrisClaro
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = dispararPagar,
                        enabled = resumen != null && itemsActivos.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Pagar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = dispararSeguirBuscando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BordeSuave),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = AzulPrincipal
                        )
                    ) {
                        Text(
                            text = "Seguir buscando",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulPrincipal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioDistritoBootstrap(
    distritoInicial: String,
    soloDeliveryInicial: Boolean,
    onDismiss: () -> Unit,
    onAplicar: (String, Boolean) -> Unit
) {
    var distritoInput by remember(distritoInicial) { mutableStateOf(distritoInicial) }
    var soloDeliveryInput by remember(soloDeliveryInicial) { mutableStateOf(soloDeliveryInicial) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BordeSuave),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FondoCeleste)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Buscar por distrito",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulOscuro
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = GrisClaro,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = BordeSuave)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Distrito",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GrisOscuro
                        )
                        CompositionLocalProvider(LocalAutofillHighlightBrush provides SolidColor(Color.Transparent)) {
                            OutlinedTextField(
                                value = distritoInput,
                                onValueChange = { distritoInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        text = "Ej. Magdalena, Breña, San Miguel",
                                        color = GrisClaro,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = AzulPrincipal
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = AzulPrincipal,
                                    unfocusedBorderColor = BordeSuave,
                                    focusedTextColor = GrisOscuro,
                                    unfocusedTextColor = GrisOscuro,
                                    cursorColor = AzulPrincipal
                                )
                            )
                        }
                        Text(
                            text = "Filtra farmacias disponibles en el distrito indicado.",
                            fontSize = 12.sp,
                            color = GrisClaro
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(FondoCeleste)
                            .border(1.dp, BordeSuave, RoundedCornerShape(8.dp))
                            .clickable { soloDeliveryInput = !soloDeliveryInput }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (soloDeliveryInput) AzulPrincipal else Color.White)
                                .border(1.5.dp, if (soloDeliveryInput) AzulPrincipal else BordeSuave, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (soloDeliveryInput) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.TwoWheeler,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Solo farmacias con delivery",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = GrisOscuro
                        )
                    }

                    HorizontalDivider(color = BordeSuave)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BordeSuave),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = GrisOscuro
                            )
                        ) {
                            Text("Cancelar", fontWeight = FontWeight.SemiBold, color = GrisOscuro, maxLines = 1)
                        }

                        Button(
                            onClick = { onAplicar(distritoInput, soloDeliveryInput) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulPrincipal,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Aplicar", fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccesoRapidoBusquedaChip(
    modifier: Modifier = Modifier,
    texto: String,
    icono: @Composable () -> Unit,
    resaltado: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (resaltado) PildoraCeleste else Color.White,
        border = BorderStroke(1.dp, if (resaltado) AzulPrincipal else BordeSuave)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icono()
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = texto,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = GrisOscuro,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VistaComprasActivasPaciente(
    compras: List<CompraPacienteItem>,
    onIrABuscar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mis compras y seguimiento", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GrisOscuro)
        }

        if (compras.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BordeSuave)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = AzulPrincipal, modifier = Modifier.size(42.dp))
                        Text("Aún no has realizado compras", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GrisOscuro)
                        Text("Busca un medicamento con IA y confirma tu pedido para ver su estado y tiempo de llegada aquí.", fontSize = 13.sp, color = GrisClaro)
                        Button(
                            onClick = onIrABuscar,
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Buscar medicamento", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(compras, key = { it.id }) { compra ->
                val colorEstado = when (compra.estado) {
                    "Completado", "Entregado" -> VerdeEstado
                    "En camino" -> AzulPrincipal
                    else -> NaranjaEstado
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BordeSuave),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(compra.codigoOrden, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AzulOscuro)
                            Surface(
                                color = colorEstado.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = compra.estado,
                                    color = colorEstado,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = compra.medicamento.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = GrisOscuro
                        )
                        Text("Farmacia: ${compra.farmacia}", fontSize = 13.sp, color = GrisClaro)

                        Surface(
                            color = FondoCeleste,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Cantidad:", fontSize = 12.sp, color = GrisClaro)
                                    Text("${compra.cantidad} unidad(es)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GrisOscuro)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Tiempo de llegada:", fontSize = 12.sp, color = GrisClaro)
                                    Text(compra.tiempoLlegadaEstimado, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                                }
                                if (compra.ahorro > 0.0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Ahorro con IA:", fontSize = 12.sp, color = VerdeEstado)
                                        Text("- S/ ${String.format(Locale.US, "%.2f", compra.ahorro)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VerdeEstado)
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = BordeSuave)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total pagado:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GrisOscuro)
                                    Text("S/ ${String.format(Locale.US, "%.2f", compra.precioFinal)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VistaHistorialPaciente(compras: List<CompraPacienteItem>) {
    val formatoFechaHora = remember { SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Historial de compras", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GrisOscuro)
        }

        if (compras.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BordeSuave)
                ) {
                    Text(
                        text = "Tu historial de medicamentos comprados aparecerá aquí conforme completes compras.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 13.sp,
                        color = GrisClaro
                    )
                }
            }
        } else {
            items(compras, key = { "hist_${it.id}" }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BordeSuave)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${item.medicamento.replaceFirstChar { it.uppercase() }} (x${item.cantidad})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GrisOscuro
                            )
                            Text("${item.farmacia} • ${item.estado}", fontSize = 12.sp, color = AzulPrincipal)
                            Text(formatoFechaHora.format(Date(item.fechaMillis)), fontSize = 11.sp, color = GrisClaro)
                        }
                        Text(
                            text = "S/ ${String.format(Locale.US, "%.2f", item.precioFinal)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AzulOscuro
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VistaAvisosYOfertasPaciente(
    notificaciones: List<NotificacionPaciente>,
    ofertas: List<OfertaMedicamentoPaciente>,
    onSeleccionarOferta: (String) -> Unit,
    onSeleccionarNotificacion: (NotificacionPaciente) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Ofertas de medicamentos", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GrisOscuro)
        }

        items(ofertas) { oferta ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionarOferta(oferta.medicamento) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BordeSuave)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(oferta.medicamento, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GrisOscuro)
                        Text("${oferta.farmacia} • ${oferta.etiqueta}", fontSize = 12.sp, color = VerdeEstado, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = { onSeleccionarOferta(oferta.medicamento) },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Ver oferta", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }
                }
            }
        }

        item {
            Text("Notificaciones de estado", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GrisOscuro)
        }

        items(notificaciones, key = { it.id }) { aviso ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionarNotificacion(aviso) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BordeSuave)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzulClaro.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (aviso.esOferta) Icons.Filled.LocalOffer else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(aviso.titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GrisOscuro)
                            Text(aviso.hora, fontSize = 11.sp, color = GrisClaro)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(aviso.mensaje, fontSize = 12.sp, color = GrisClaro)
                        if (aviso.pedidoId != null && aviso.estadoPedido == "En camino") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (aviso.confirmadoPorCliente) "Pedido recibido confirmado ✓" else "Toca aquí para confirmar recepción",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (aviso.confirmadoPorCliente) VerdeEstado else AzulPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoAsistenteVoz(
    onDismiss: () -> Unit,
    onReintentar: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(AzulClaro.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(AzulPrincipal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }

                Text("Asistente de Voz MediCerca", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AzulOscuro)
                Text(
                    text = "Di claramente el nombre del medicamento que deseas buscar y comparar.",
                    fontSize = 13.sp,
                    color = GrisClaro
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancelar", color = GrisClaro, maxLines = 1)
                    }
                    Button(
                        onClick = onReintentar,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Hablar", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}