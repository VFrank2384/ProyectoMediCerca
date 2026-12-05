package com.medicerca.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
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

enum class ModuloFarmacia(val titulo: String) {
    INICIO("Farmacia San Carlos"),
    VENTAS("Registro de Ventas"),
    PRODUCTOS("Inventario y Productos"),
    CLIENTES("Clientes Frecuentes"),
    PEDIDOS("Pedidos MediCerca")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFarmacia(
    onAgregarMedicamento: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    farmaciaViewModel: FarmaciaViewModel = viewModel()
) {
    var moduloActual by remember { mutableStateOf(ModuloFarmacia.INICIO) }
    var mostrarDialogoProducto by remember { mutableStateOf(false) }
    var mostrarDialogoVenta by remember { mutableStateOf(false) }
    var mostrarDialogoCliente by remember { mutableStateOf(false) }

    var clienteSeleccionado by remember { mutableStateOf<ClienteFarmacia?>(null) }
    var productoSeleccionado by remember { mutableStateOf<ProductoFarmacia?>(null) }

    val ventasPedidos = farmaciaViewModel.pedidos.sumOf { it.precioFinal }
    val ventasTotalesMostradas = 8750.00 + ventasPedidos

    val confirmacionesPorCompletar = remember(farmaciaViewModel.pedidos) {
        farmaciaViewModel.pedidos.count {
            it.estado != "Entregado" && it.confirmadoPorCliente
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (moduloActual != ModuloFarmacia.INICIO) {
                        IconButton(onClick = { moduloActual = ModuloFarmacia.INICIO }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = AzulOscuro
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = moduloActual.titulo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = AzulOscuro,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (moduloActual != ModuloFarmacia.INICIO) {
                            Text(
                                text = farmaciaViewModel.nombreFarmacia,
                                fontSize = 12.sp,
                                color = GrisClaro,
                                maxLines = 1
                            )
                        }
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            val pendientes = farmaciaViewModel.pedidos.count { it.estado == "Pendiente" }
                            val totalBadge = pendientes + confirmacionesPorCompletar
                            if (totalBadge > 0) {
                                Badge(
                                    containerColor = if (confirmacionesPorCompletar > 0) VerdeEstado else Color(0xFFE53935)
                                ) {
                                    Text("$totalBadge", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { moduloActual = ModuloFarmacia.PEDIDOS }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notificaciones de pedidos",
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
                            tint = Color(0xFFD32F2F)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            when (moduloActual) {
                ModuloFarmacia.INICIO, ModuloFarmacia.PRODUCTOS -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            farmaciaViewModel.limpiarMensaje()
                            mostrarDialogoProducto = true
                            onAgregarMedicamento()
                        },
                        containerColor = AzulPrincipal,
                        contentColor = Color.White,
                        icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                        text = { Text("Medicamento", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1) }
                    )
                }
                ModuloFarmacia.VENTAS -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            farmaciaViewModel.limpiarMensaje()
                            mostrarDialogoVenta = true
                        },
                        containerColor = AzulPrincipal,
                        contentColor = Color.White,
                        icon = { Icon(Icons.Default.PointOfSale, contentDescription = null, tint = Color.White) },
                        text = { Text("Nueva venta", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1) }
                    )
                }
                ModuloFarmacia.CLIENTES -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            farmaciaViewModel.limpiarMensaje()
                            mostrarDialogoCliente = true
                        },
                        containerColor = AzulPrincipal,
                        contentColor = Color.White,
                        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.White) },
                        text = { Text("Nuevo cliente", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1) }
                    )
                }
                ModuloFarmacia.PEDIDOS -> Unit
            }
        },
        containerColor = FondoCeleste
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (moduloActual) {
                ModuloFarmacia.INICIO -> VistaDashboardFarmacia(
                    ventasTotales = ventasTotalesMostradas,
                    cantidadPedidosPendientes = farmaciaViewModel.pedidos.count { it.estado == "Pendiente" } + confirmacionesPorCompletar,
                    cantidadProductos = farmaciaViewModel.productos.size,
                    onSeleccionarModulo = { moduloActual = it }
                )
                ModuloFarmacia.VENTAS -> VistaVentasFarmacia(
                    ventasTotales = ventasTotalesMostradas,
                    pedidos = farmaciaViewModel.pedidos,
                    onAbrirNuevaVenta = { mostrarDialogoVenta = true }
                )
                ModuloFarmacia.PRODUCTOS -> VistaProductosFarmacia(
                    productos = farmaciaViewModel.productos,
                    onVerDetalles = { productoSeleccionado = it },
                    onToggleDisponibilidad = { farmaciaViewModel.alternarDisponibilidad(it) },
                    onCambiarStock = { prod, delta ->
                        farmaciaViewModel.actualizarStock(prod, prod.stock + delta)
                    }
                )
                ModuloFarmacia.CLIENTES -> VistaClientesFarmacia(
                    clientes = farmaciaViewModel.clientes,
                    onVerDetalles = { clienteSeleccionado = it }
                )
                ModuloFarmacia.PEDIDOS -> VistaPedidosFarmacia(
                    pedidos = farmaciaViewModel.pedidos,
                    onCambiarEstado = { id, estado ->
                        farmaciaViewModel.actualizarEstadoPedido(id, estado)
                    }
                )
            }
        }
    }

    if (mostrarDialogoProducto) {
        DialogoAgregarMedicamento(
            nombreFarmacia = farmaciaViewModel.nombreFarmacia,
            cargando = farmaciaViewModel.cargando,
            error = farmaciaViewModel.mensajeEstado,
            onDismiss = { mostrarDialogoProducto = false },
            onGuardar = { med, comun, comercial, pres, uso, precio, stock ->
                farmaciaViewModel.agregarProducto(
                    medicamento = med,
                    nombreComun = comun,
                    nombreComercial = comercial,
                    presentacion = pres,
                    paraQueSirve = uso,
                    precioTexto = precio,
                    stockTexto = stock
                ) {
                    mostrarDialogoProducto = false
                }
            }
        )
    }

    if (mostrarDialogoVenta) {
        DialogoNuevaVenta(
            error = farmaciaViewModel.mensajeEstado,
            onDismiss = { mostrarDialogoVenta = false },
            onGuardar = { med, cant, precio ->
                farmaciaViewModel.registrarVentaDirecta(med, cant, precio) {
                    mostrarDialogoVenta = false
                }
            }
        )
    }

    if (mostrarDialogoCliente) {
        DialogoNuevoCliente(
            error = farmaciaViewModel.mensajeEstado,
            onDismiss = { mostrarDialogoCliente = false },
            onGuardar = { nombre, tel, distrito, med, tipo ->
                farmaciaViewModel.agregarCliente(nombre, tel, distrito, med, tipo) {
                    mostrarDialogoCliente = false
                }
            }
        )
    }

    clienteSeleccionado?.let { cliente ->
        DialogoDetalleCliente(
            cliente = cliente,
            onDismiss = { clienteSeleccionado = null }
        )
    }

    productoSeleccionado?.let { prod ->
        DialogoDetalleProducto(
            producto = prod,
            onDismiss = { productoSeleccionado = null }
        )
    }
}

@Composable
private fun VistaDashboardFarmacia(
    ventasTotales: Double,
    cantidadPedidosPendientes: Int,
    cantidadProductos: Int,
    onSeleccionarModulo: (ModuloFarmacia) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionarModulo(ModuloFarmacia.VENTAS) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(listOf(AzulOscuro, AzulPrincipal))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ventas del día", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Ver detalle →",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "S/ ${String.format(Locale.US, "%,.2f", ventasTotales)}",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "↑ +12.5% vs ayer  •  $cantidadProductos en nube",
                            color = Color(0xFFA8FFB2),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Text("Acciones rápidas", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GrisOscuro)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccionRapidaCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Ventas",
                    icono = Icons.Default.PointOfSale,
                    colorAcento = AzulPrincipal,
                    onClick = { onSeleccionarModulo(ModuloFarmacia.VENTAS) }
                )
                AccionRapidaCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Productos",
                    icono = Icons.Default.Medication,
                    colorAcento = Color(0xFF00897B),
                    onClick = { onSeleccionarModulo(ModuloFarmacia.PRODUCTOS) }
                )
                AccionRapidaCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Clientes",
                    icono = Icons.Default.Groups,
                    colorAcento = Color(0xFF5E35B1),
                    onClick = { onSeleccionarModulo(ModuloFarmacia.CLIENTES) }
                )
                AccionRapidaCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Pedidos",
                    icono = Icons.AutoMirrored.Filled.ReceiptLong,
                    colorAcento = NaranjaEstado,
                    badge = if (cantidadPedidosPendientes > 0) cantidadPedidosPendientes else null,
                    onClick = { onSeleccionarModulo(ModuloFarmacia.PEDIDOS) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Productos más vendidos", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GrisOscuro)
                TextButton(onClick = { onSeleccionarModulo(ModuloFarmacia.PRODUCTOS) }) {
                    Text("Ver stock", color = AzulPrincipal, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item { ProductoVendidoCard("Paracetamol 500 mg", "325 unidades vendidas", "S/ 1,625.00") }
        item { ProductoVendidoCard("Ibuprofeno 400 mg", "280 unidades vendidas", "S/ 1,400.00") }
        item { ProductoVendidoCard("Losartán 50 mg", "195 unidades vendidas", "S/ 2,925.00") }
    }
}

@Composable
private fun AccionRapidaCard(
    modifier: Modifier = Modifier,
    titulo: String,
    icono: ImageVector,
    colorAcento: Color,
    badge: Int? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colorAcento.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = titulo,
                        tint = colorAcento,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = titulo,
                    fontSize = 11.sp,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (badge != null) {
                Surface(
                    color = Color(0xFFE53935),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$badge", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, lineHeight = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoVendidoCard(nombre: String, cantidad: String, precio: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AzulPrincipal.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Medication, contentDescription = null, tint = AzulPrincipal)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GrisOscuro)
                    Text(cantidad, fontSize = 12.sp, color = GrisClaro)
                }
            }
            Text(precio, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
        }
    }
}

// =========================================================================
// MÓDULO 1: VENTAS
// =========================================================================
@Composable
private fun VistaVentasFarmacia(
    ventasTotales: Double,
    pedidos: List<PedidoFarmacia>,
    onAbrirNuevaVenta: () -> Unit
) {
    val formatoHora = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AzulPrincipal),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ingreso acumulado hoy", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        Text(
                            "S/ ${String.format(Locale.US, "%,.2f", ventasTotales)}",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FilledTonalButton(
                        onClick = onAbrirNuevaVenta,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color.White,
                            contentColor = AzulOscuro
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Registrar", fontWeight = FontWeight.Bold, color = AzulOscuro, maxLines = 1)
                    }
                }
            }
        }

        item {
            Text("Movimientos recientes", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GrisOscuro)
        }

        if (pedidos.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Aún no hay ventas nuevas registradas en la nube hoy. Usa '+ Nueva venta' para registrar una operación.",
                        modifier = Modifier.padding(16.dp),
                        color = GrisClaro,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(pedidos) { venta ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${venta.medicamento.replaceFirstChar { it.uppercase() }} (x${venta.cantidad})",
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatoHora.format(Date(venta.fecha))} • ${venta.estado}",
                                fontSize = 12.sp,
                                color = GrisClaro
                            )
                        }
                        Text(
                            text = "+ S/ ${String.format(Locale.US, "%.2f", venta.precioFinal)}",
                            fontWeight = FontWeight.Bold,
                            color = VerdeEstado,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// MÓDULO 2: PRODUCTOS
// =========================================================================
@Composable
private fun VistaProductosFarmacia(
    productos: List<ProductoFarmacia>,
    onVerDetalles: (ProductoFarmacia) -> Unit,
    onToggleDisponibilidad: (ProductoFarmacia) -> Unit,
    onCambiarStock: (ProductoFarmacia, Int) -> Unit
) {
    var filtro by remember { mutableStateOf("") }
    val filtrados = remember(productos, filtro) {
        if (filtro.isBlank()) productos
        else productos.filter {
            it.medicamento.contains(filtro.trim(), ignoreCase = true) ||
                    it.nombreComercial.contains(filtro.trim(), ignoreCase = true) ||
                    it.nombreComun.contains(filtro.trim(), ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = filtro,
                onValueChange = { filtro = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar medicamento...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AzulPrincipal) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = AzulPrincipal,
                    unfocusedBorderColor = BordeSuave,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
        }

        if (filtrados.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Medication,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No hay medicamentos registrados", fontWeight = FontWeight.Bold, color = GrisOscuro)
                        Text(
                            "Toca '+ Medicamento' para agregar uno.",
                            fontSize = 12.sp,
                            color = GrisClaro
                        )
                    }
                }
            }
        } else {
            items(filtrados, key = { it.id }) { prod ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.medicamento.replaceFirstChar { it.uppercase() },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = GrisOscuro,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "S/ ${String.format(Locale.US, "%.2f", prod.precio)}",
                                    fontSize = 13.sp,
                                    color = AzulPrincipal,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { onVerDetalles(prod) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulPrincipal,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("DETALLES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = prod.disponible,
                                    onCheckedChange = { onToggleDisponibilidad(prod) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = AzulPrincipal)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = FondoCeleste)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (prod.disponible) "Stock: ${prod.stock} unid." else "Agotado",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (prod.disponible) VerdeEstado else Color(0xFFD32F2F)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCambiarStock(prod, -1) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Restar", tint = AzulOscuro)
                                }
                                Text(
                                    text = "${prod.stock}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    color = GrisOscuro
                                )
                                IconButton(
                                    onClick = { onCambiarStock(prod, +1) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Sumar", tint = AzulPrincipal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// MÓDULO 3: CLIENTES
// =========================================================================
@Composable
private fun VistaClientesFarmacia(
    clientes: List<ClienteFarmacia>,
    onVerDetalles: (ClienteFarmacia) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(clientes, key = { it.id }) { cliente ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(14.dp)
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
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AzulPrincipal.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = AzulPrincipal, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = cliente.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GrisOscuro,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cliente.telefono,
                                fontSize = 12.sp,
                                color = GrisClaro,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onVerDetalles(cliente) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("DETALLES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }
                }
            }
        }
    }
}

// =========================================================================
// MÓDULO 4: PEDIDOS
// =========================================================================
@Composable
private fun VistaPedidosFarmacia(
    pedidos: List<PedidoFarmacia>,
    onCambiarEstado: (String, String) -> Unit
) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formatoHora = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val pedidosConfirmados = remember(pedidos) {
        pedidos.filter { it.estado != "Entregado" && it.confirmadoPorCliente }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pedidosConfirmados.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = VerdeEstado.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = VerdeEstado
                        )
                        Text(
                            text = "Alerta: Doña Rosa confirmó recepción en ${pedidosConfirmados.size} pedido(s). Ya puedes pulsar Completar.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeEstado
                        )
                    }
                }
            }
        }

        if (pedidos.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Sin pedidos registrados aún", fontWeight = FontWeight.Bold, color = GrisOscuro)
                        Text(
                            "Los pedidos confirmados por pacientes aparecerán aquí.",
                            fontSize = 12.sp,
                            color = GrisClaro
                        )
                    }
                }
            }
        } else {
            items(pedidos, key = { it.id }) { pedido ->
                val colorEstado = when (pedido.estado) {
                    "Entregado" -> VerdeEstado
                    "Aprobado", "En camino" -> AzulPrincipal
                    else -> NaranjaEstado
                }
                val ahorroPedido = (pedido.precioOriginal - pedido.precioFinal).coerceAtLeast(0.0)
                val fechaStr = if (pedido.fecha > 0L) formatoFecha.format(Date(pedido.fecha)) else "Hoy"
                val horaStr = if (pedido.fecha > 0L) formatoHora.format(Date(pedido.fecha)) else "--:--"
                val esDelivery = pedido.modalidad.contains("Delivery", ignoreCase = true)
                val puedeCompletar = !esDelivery || pedido.confirmadoPorCliente

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#ORD-${pedido.id.takeLast(6).uppercase()}",
                                fontWeight = FontWeight.Bold,
                                color = AzulOscuro,
                                fontSize = 13.sp
                            )
                            Surface(
                                color = colorEstado.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = pedido.estado,
                                    color = colorEstado,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pedido.medicamento.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GrisOscuro
                        )
                        Text(
                            text = "Cliente Doña Rosa",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = AzulOscuro
                        )
                        Text(
                            text = "Cantidad: ${pedido.cantidad} unid.  •  ${pedido.modalidad}",
                            fontSize = 12.sp,
                            color = GrisClaro
                        )
                        Text(
                            text = "Fecha: $fechaStr  •  Hora: $horaStr",
                            fontSize = 12.sp,
                            color = GrisClaro
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = FondoCeleste,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Original: S/ ${String.format(Locale.US, "%.2f", pedido.precioOriginal)}",
                                        fontSize = 11.sp,
                                        color = GrisClaro
                                    )
                                    if (ahorroPedido > 0.0) {
                                        Text(
                                            text = "Descuento IA: -S/ ${String.format(Locale.US, "%.2f", ahorroPedido)}",
                                            fontSize = 11.sp,
                                            color = VerdeEstado,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Text(
                                    text = "Total: S/ ${String.format(Locale.US, "%.2f", pedido.precioFinal)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AzulOscuro
                                )
                            }
                        }

                        if (pedido.estado != "Entregado") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (pedido.estado == "Pendiente") {
                                    Button(
                                        onClick = { onCambiarEstado(pedido.id, "Aprobado") },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VerdeEstado,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Aprobar compra", fontSize = 12.sp, color = Color.White, maxLines = 1)
                                    }
                                }
                                if (pedido.estado == "Aprobado") {
                                    OutlinedButton(
                                        onClick = { onCambiarEstado(pedido.id, "En camino") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp), tint = AzulOscuro)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Despachar", fontSize = 12.sp, color = AzulOscuro, maxLines = 1)
                                    }
                                }
                                Button(
                                    onClick = { onCambiarEstado(pedido.id, "Entregado") },
                                    enabled = puedeCompletar,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulPrincipal,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Completar", fontSize = 12.sp, color = Color.White, maxLines = 1)
                                }
                            }

                            if (esDelivery && !pedido.confirmadoPorCliente) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Esperando que Doña Rosa pulse \"Pedido recibido\" en sus notificaciones.",
                                    fontSize = 11.sp,
                                    color = NaranjaEstado
                                )
                            } else if (esDelivery) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pedido.avisoRecepcionFarmacia.ifBlank { "Doña Rosa confirmó que recibió su pedido" },
                                    fontSize = 11.sp,
                                    color = VerdeEstado,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// DIÁLOGOS DE DETALLE
// =========================================================================
@Composable
private fun DialogoDetalleCliente(
    cliente: ClienteFarmacia,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Detalles del Cliente", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                    Surface(
                        color = AzulClaro.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = cliente.tipo,
                            color = AzulOscuro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = FondoCeleste),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(cliente.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GrisOscuro)
                        Text("Teléfono: ${cliente.telefono}", fontSize = 14.sp, color = GrisOscuro)
                        Text("Distrito: ${cliente.distrito}", fontSize = 14.sp, color = GrisOscuro)
                        Text(
                            text = "Medicación habitual: ${cliente.medicacionFrecuente}",
                            fontSize = 14.sp,
                            color = AzulOscuro,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "Historial de medicamentos comprados",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GrisOscuro
                )

                if (cliente.historialCompras.isEmpty()) {
                    Text(
                        text = "Aún no se registran compras para este cliente.",
                        fontSize = 13.sp,
                        color = GrisClaro
                    )
                } else {
                    cliente.historialCompras.forEach { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BordeSuave),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.medicamento, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GrisOscuro)
                                    Text("Cant: ${item.cantidad}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AzulPrincipal)
                                }
                                Text("Fecha: ${item.fecha}  •  Hora: ${item.hora}", fontSize = 12.sp, color = GrisClaro)
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrincipal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DialogoDetalleProducto(
    producto: ProductoFarmacia,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Detalles del Producto", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)

                Card(
                    colors = CardDefaults.cardColors(containerColor = FondoCeleste),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilaDetalle("Medicamento:", producto.medicamento.replaceFirstChar { it.uppercase() })
                        FilaDetalle("Nombre común:", producto.nombreComun)
                        FilaDetalle("Nombre comercial:", producto.nombreComercial)
                        FilaDetalle("Presentación:", producto.presentacion)
                        FilaDetalle("Cantidad disponible:", "${producto.stock} unidades")
                        FilaDetalle("Precio:", "S/ ${String.format(Locale.US, "%.2f", producto.precio)}")
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrincipal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FilaDetalle(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = etiqueta,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = GrisClaro,
            modifier = Modifier.weight(0.46f)
        )
        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = GrisOscuro,
            modifier = Modifier.weight(0.54f)
        )
    }
}

// =========================================================================
// FORMULARIOS MODALES REDISEÑADOS
// =========================================================================
@Composable
private fun formularioFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = FondoCeleste.copy(alpha = 0.45f),
    unfocusedContainerColor = FondoCeleste.copy(alpha = 0.25f),
    disabledContainerColor = FondoCeleste.copy(alpha = 0.5f),
    focusedBorderColor = AzulPrincipal,
    unfocusedBorderColor = BordeSuave,
    focusedLabelColor = AzulOscuro,
    unfocusedLabelColor = GrisClaro,
    focusedTextColor = GrisOscuro,
    unfocusedTextColor = GrisOscuro,
    disabledTextColor = GrisClaro
)

@Composable
private fun DialogoAgregarMedicamento(
    nombreFarmacia: String,
    cargando: Boolean,
    error: String,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String, String, String, String) -> Unit
) {
    var medicamento by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("25") }
    var mostrarOpcionales by remember { mutableStateOf(false) }
    var nombreComun by remember { mutableStateOf("") }
    var nombreComercial by remember { mutableStateOf("") }
    var presentacion by remember { mutableStateOf("Caja x 20 tabletas") }
    var paraQueSirve by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzulPrincipal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Medication, contentDescription = null, tint = AzulPrincipal, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Agregar Medicamento", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                        Text("Publica stock en tiempo real", fontSize = 12.sp, color = GrisClaro)
                    }
                }

                OutlinedTextField(
                    value = nombreFarmacia,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Farmacia", maxLines = 1) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = formularioFieldColors()
                )

                OutlinedTextField(
                    value = medicamento,
                    onValueChange = { medicamento = it },
                    label = { Text("Medicamento (ej. paracetamol)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = formularioFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio S/", maxLines = 1) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Stock", maxLines = 1) },
                        modifier = Modifier.weight(0.8f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarOpcionales = !mostrarOpcionales }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (mostrarOpcionales) "Ocultar datos de ficha" else "+ Agregar ficha (común, marca, presentación)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AzulPrincipal
                    )
                    Icon(
                        imageVector = if (mostrarOpcionales) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = AzulPrincipal
                    )
                }

                AnimatedVisibility(visible = mostrarOpcionales) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nombreComun,
                            onValueChange = { nombreComun = it },
                            label = { Text("Nombre común", maxLines = 1) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = formularioFieldColors()
                        )
                        OutlinedTextField(
                            value = nombreComercial,
                            onValueChange = { nombreComercial = it },
                            label = { Text("Nombre comercial", maxLines = 1) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = formularioFieldColors()
                        )
                        OutlinedTextField(
                            value = presentacion,
                            onValueChange = { presentacion = it },
                            label = { Text("Presentación", maxLines = 1) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = formularioFieldColors()
                        )
                    }
                }

                if (error.isNotEmpty()) {
                    Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Cancelar", color = GrisClaro, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onGuardar(medicamento, nombreComun, nombreComercial, presentacion, paraQueSirve, precio, stock)
                        },
                        enabled = !cargando,
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (cargando) "Guardando..." else "Guardar en Nube",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoNuevaVenta(
    error: String,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String) -> Unit
) {
    var medicamento by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var precio by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzulPrincipal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PointOfSale, contentDescription = null, tint = AzulPrincipal, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Registrar Venta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                        Text("Suma directa al balance del día", fontSize = 12.sp, color = GrisClaro)
                    }
                }

                OutlinedTextField(
                    value = medicamento,
                    onValueChange = { medicamento = it },
                    label = { Text("Medicamento vendido", maxLines = 1) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = formularioFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cant.", maxLines = 1) },
                        modifier = Modifier.weight(0.75f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio S/", maxLines = 1) },
                        modifier = Modifier.weight(1.25f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                }

                if (error.isNotEmpty()) {
                    Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(44.dp)) {
                        Text("Cancelar", color = GrisClaro, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = { onGuardar(medicamento, cantidad, precio) },
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Registrar Venta", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoNuevoCliente(
    error: String,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var distrito by remember { mutableStateOf("Lima") }
    var medicacion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Crónico") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzulPrincipal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = AzulPrincipal, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Nuevo Cliente", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                        Text("Registra paciente o cuidador frecuente", fontSize = 12.sp, color = GrisClaro)
                    }
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo", maxLines = 1) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = formularioFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono", maxLines = 1) },
                        modifier = Modifier.weight(1.1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                    OutlinedTextField(
                        value = distrito,
                        onValueChange = { distrito = it },
                        label = { Text("Distrito", maxLines = 1) },
                        modifier = Modifier.weight(0.9f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = formularioFieldColors()
                    )
                }

                OutlinedTextField(
                    value = medicacion,
                    onValueChange = { medicacion = it },
                    label = { Text("Medicación habitual (opcional)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = formularioFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Crónico", "Cuidadora", "Frecuente").forEach { opcion ->
                        FilterChip(
                            selected = tipo == opcion,
                            onClick = { tipo = opcion },
                            label = { Text(opcion, fontSize = 12.sp, maxLines = 1) }
                        )
                    }
                }

                if (error.isNotEmpty()) {
                    Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(44.dp)) {
                        Text("Cancelar", color = GrisClaro, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = { onGuardar(nombre, telefono, distrito, medicacion, tipo) },
                        modifier = Modifier.height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar Cliente", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}