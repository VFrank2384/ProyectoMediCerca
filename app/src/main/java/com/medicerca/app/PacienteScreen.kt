package com.medicerca.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AzulPrincipal = Color(0xFF2B73B4)
private val AzulOscuro = Color(0xFF1A4A7A)
private val AzulClaro = Color(0xFF42A5F5)
private val FondoCeleste = Color(0xFFF5F9FF)
private val GrisOscuro = Color(0xFF2C3440)
private val GrisClaro = Color(0xFF687385)
private val BordeSuave = Color(0xFFD6E4F0)
private val VerdeEstado = Color(0xFF2E7D32)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaciente(
    viewModel: MediCercaViewModel,
    onCerrarSesion: () -> Unit,
    onRegresar: () -> Unit = {},
    pacienteViewModel: PacienteViewModel = viewModel()
) {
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
            val texto = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!texto.isNullOrBlank()) {
                pacienteViewModel.agregarMedicamento(texto)
                pacienteViewModel.buscarLoteMedicamentos()
            }
        }
    }

    fun iniciarReconocimientoVoz() {
        mostrarModalVoz = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-PE")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Di el medicamento que necesitas")
        }
        try {
            lanzadorVoz.launch(intent)
        } catch (_: Exception) {
            mostrarModalVoz = false
        }
    }

    val pedidosEnCurso = remember(pacienteViewModel.compras) {
        pacienteViewModel.compras.filter { it.estado != "Entregado" }
    }

    notificacionSeleccionada?.let { noti ->
        val compraRelacionada = pacienteViewModel.compras.find { it.id == noti.pedidoId }
        AlertDialog(
            onDismissRequest = { notificacionSeleccionada = null },
            title = { Text(noti.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(noti.mensaje)
                    if (compraRelacionada != null) {
                        Text("Farmacia: ${compraRelacionada.farmacia}")
                        Text("Total: S/ ${String.format(Locale.US, "%.2f", compraRelacionada.precioFinal)}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "¿Recibió pedido?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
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
                    enabled = !noti.confirmadoPorCliente && noti.pedidoId != null
                ) {
                    Text(if (noti.confirmadoPorCliente) "Pedido recibido ✓" else "Pedido recibido")
                }
            },
            dismissButton = {
                TextButton(onClick = { notificacionSeleccionada = null }) {
                    Text("Cerrar")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = AzulPrincipal
                                )
                                Column {
                                    Text(
                                        text = "MediCerca",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = AzulOscuro
                                    )
                                    Text(
                                        text = "Tú pides, la IA busca",
                                        fontSize = 11.sp,
                                        color = GrisClaro
                                    )
                                }
                            }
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
                                        imageVector = Icons.Default.Notifications,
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
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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
                                selectedIconColor = AzulOscuro,
                                selectedTextColor = AzulOscuro,
                                indicatorColor = AzulClaro.copy(alpha = 0.2f)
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
                                    Icon(Icons.Default.LocalShipping, contentDescription = null)
                                }
                            },
                            label = { Text("Compras", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulOscuro,
                                selectedTextColor = AzulOscuro,
                                indicatorColor = AzulClaro.copy(alpha = 0.2f)
                            )
                        )
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.HISTORIAL,
                            onClick = { pestanaActual = PestanaPaciente.HISTORIAL },
                            icon = { Icon(Icons.Default.History, contentDescription = null) },
                            label = { Text("Historial", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulOscuro,
                                selectedTextColor = AzulOscuro,
                                indicatorColor = AzulClaro.copy(alpha = 0.2f)
                            )
                        )
                        NavigationBarItem(
                            selected = pestanaActual == PestanaPaciente.AVISOS,
                            onClick = { pestanaActual = PestanaPaciente.AVISOS },
                            icon = { Icon(Icons.Default.LocalOffer, contentDescription = null) },
                            label = { Text("Ofertas", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulOscuro,
                                selectedTextColor = AzulOscuro,
                                indicatorColor = AzulClaro.copy(alpha = 0.2f)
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
                            pacienteViewModel = pacienteViewModel,
                            viewModel = viewModel,
                            onActivarVoz = { iniciarReconocimientoVoz() },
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
                                pacienteViewModel.agregarMedicamento(med.lowercase())
                                pacienteViewModel.buscarLoteMedicamentos()
                            },
                            onSeleccionarNotificacion = { noti ->
                                if (noti.pedidoId != null && noti.deliveryAceptado) {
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

@Composable
private fun VistaBusquedaPaciente(
    viewModel: MediCercaViewModel,
    pacienteViewModel: PacienteViewModel,
    onActivarVoz: () -> Unit,
    onAbrirPagoYape: (DatosPagoYapeFlujo) -> Unit
) {
    val context = LocalContext.current
    var uriTemporal by remember { mutableStateOf<Uri?>(null) }
    var distritoTexto by remember { mutableStateOf("") }
    var conDelivery by remember { mutableStateOf(false) }

    fun crearUriReceta(): Uri {
        val archivo = File(context.cacheDir, "receta_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomadaConExito ->
        val uriActual = uriTemporal
        if (tomadaConExito && uriActual != null) {
            pacienteViewModel.procesarFotoReceta(context, uriActual)
        } else {
            pacienteViewModel.cancelarCapturaReceta()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val nuevaUri = crearUriReceta()
            uriTemporal = nuevaUri
            pacienteViewModel.prepararCapturaReceta(nuevaUri)
            takePictureLauncher.launch(nuevaUri)
        } else {
            pacienteViewModel.cancelarCapturaReceta()
        }
    }

    val abrirCamaraReceta = {
        val permisoOk = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoOk) {
            val nuevaUri = crearUriReceta()
            uriTemporal = nuevaUri
            pacienteViewModel.prepararCapturaReceta(nuevaUri)
            takePictureLauncher.launch(nuevaUri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    AzulOscuro,
                                    AzulPrincipal,
                                    AzulClaro
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Búsqueda inteligente de medicamentos",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Compara precios en farmacias cercanas y negocia con IA",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = viewModel.textoBusqueda,
                            onValueChange = { viewModel.actualizarTexto(it) },
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    "Ej. Paracetamol, Ibuprofeno...",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Medication,
                                    contentDescription = null,
                                    tint = AzulPrincipal
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FondoCeleste.copy(alpha = 0.45f),
                                unfocusedContainerColor = FondoCeleste.copy(alpha = 0.25f),
                                focusedBorderColor = AzulPrincipal,
                                unfocusedBorderColor = BordeSuave,
                                focusedTextColor = GrisOscuro,
                                unfocusedTextColor = GrisOscuro
                            )
                        )

                        Surface(
                            onClick = onActivarVoz,
                            shape = CircleShape,
                            color = AzulPrincipal,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Buscar por voz",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = abrirCamaraReceta,
                            shape = CircleShape,
                            color = AzulOscuro,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Escanear receta con cámara",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = distritoTexto,
                            onValueChange = { distritoTexto = it },
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    "Distrito (opcional)",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = AzulPrincipal
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FondoCeleste.copy(alpha = 0.45f),
                                unfocusedContainerColor = FondoCeleste.copy(alpha = 0.25f),
                                focusedBorderColor = AzulPrincipal,
                                unfocusedBorderColor = BordeSuave,
                                focusedTextColor = GrisOscuro,
                                unfocusedTextColor = GrisOscuro
                            )
                        )

                        FilterChip(
                            selected = conDelivery,
                            onClick = { conDelivery = !conDelivery },
                            label = { Text("Delivery", maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AzulPrincipal.copy(alpha = 0.16f),
                                selectedLabelColor = AzulOscuro,
                                selectedLeadingIconColor = AzulOscuro
                            )
                        )
                    }

                    Button(
                        onClick = {
                            if (viewModel.textoBusqueda.isNotBlank()) {
                                pacienteViewModel.agregarMedicamento(viewModel.textoBusqueda)
                                viewModel.actualizarTexto("")
                            }
                            pacienteViewModel.buscarLoteMedicamentos(
                                distritoOpcional = distritoTexto,
                                conDelivery = conDelivery
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buscar con IA",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }

                    if (viewModel.buscando || pacienteViewModel.busquedaState.buscandoEnIa || pacienteViewModel.busquedaState.procesandoReceta) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = AzulPrincipal,
                            trackColor = BordeSuave
                        )
                    }

                    BusquedaMultipleYRecetaSection(
                        viewModel = pacienteViewModel,
                        onConfirmarCompra = {
                            val resumen = pacienteViewModel.resumenFarmaciaActual ?: return@BusquedaMultipleYRecetaSection
                            val costoEnvio = if (resumen.costoDeliveryDisponible > 0.0) {
                                resumen.costoDeliveryDisponible
                            } else {
                                resumen.costoDelivery
                            }
                            val aceptaEnvio = resumen.tieneDelivery && resumen.incluyeDeliveryEnTotal
                            val total = if (aceptaEnvio) {
                                resumen.totalProductosFinal + costoEnvio
                            } else {
                                resumen.totalProductosFinal
                            }
                            onAbrirPagoYape(
                                DatosPagoYapeFlujo(
                                    nombreFarmacia = resumen.farmacia,
                                    distritoFarmacia = resumen.distrito,
                                    montoTotal = total,
                                    deliveryAceptado = aceptaEnvio,
                                    costoDelivery = costoEnvio,
                                    medicamentos = resumen.items.map { it.medicamento },
                                    ahorroTotal = resumen.ahorroTotal
                                )
                            )
                        }
                    )
                }
            }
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
                    colors = CardDefaults.cardColors(containerColor = Color.White)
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
                    "Entregado" -> VerdeEstado
                    "En camino" -> AzulPrincipal
                    else -> NaranjaEstado
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    colors = CardDefaults.cardColors(containerColor = Color.White)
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
                    colors = CardDefaults.cardColors(containerColor = Color.White)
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
                colors = CardDefaults.cardColors(containerColor = Color.White)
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
                colors = CardDefaults.cardColors(containerColor = Color.White)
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
                            .background(AzulPrincipal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (aviso.esOferta) Icons.Default.LocalOffer else Icons.Default.NotificationsActive,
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
                        if (aviso.pedidoId != null && aviso.deliveryAceptado) {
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
                        .background(AzulPrincipal.copy(alpha = 0.14f)),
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