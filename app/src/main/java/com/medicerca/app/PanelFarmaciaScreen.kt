package com.medicerca.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulPrincipal = Color(0xFF2B73B4)
private val AzulClaro = Color(0xFF42A5F5)
private val AzulOscuro = Color(0xFF1A4A7A)
private val Celeste = Color(0xFFEAF3FC)
private val FondoPantalla = Color(0xFFF4F9FE)
private val BordeSuave = Color(0xFFD6E4F0)
private val AlertaAmbar = Color(0xFFD9821B)

@Composable
fun PanelFarmaciaScreen(
    nombreFarmacia: String = "Mi Farmacia",
    ventasHoy: String = "S/ 1,250.00",
    pedidosRecibidos: Int = 12,
    pedidosPendientesCount: Int = 5,
    pedidosPorAtender: Int = 5,
    productosStockBajo: Int = 3,
    notificacionesSinLeer: Int = 2,
    onAbrirNotificaciones: () -> Unit = {},
    onAbrirPerfil: () -> Unit = {},
    onAbrirVentas: () -> Unit = {},
    onAbrirProductos: () -> Unit = {},
    onAbrirPedidos: () -> Unit = {},
    onAbrirClientes: () -> Unit = {},
    onAbrirPendientesPedidos: () -> Unit = {},
    onAbrirStockBajo: () -> Unit = {}
) {
    var pestanaInferior by remember { mutableIntStateOf(0) }
    val tituloFarmacia = nombreFarmacia.trim().ifBlank { "Mi Farmacia" }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        containerColor = FondoPantalla,
        bottomBar = {
            BarraInferiorFarmacia(
                seleccionada = pestanaInferior,
                notificacionesSinLeer = notificacionesSinLeer,
                onSeleccionar = { indice ->
                    pestanaInferior = 0
                    when (indice) {
                        1 -> onAbrirNotificaciones()
                        2 -> onAbrirPerfil()
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    EncabezadoPanelFarmacia(
                        notificacionesSinLeer = notificacionesSinLeer,
                        onNotificaciones = {
                            onAbrirNotificaciones()
                        }
                    )
                }

                item {
                    EncabezadoNombreFarmacia(nombreFarmacia = tituloFarmacia)
                }

                item {
                    TarjetaResumenHoy(
                        ventasHoy = ventasHoy,
                        pedidosRecibidos = pedidosRecibidos
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "¿Qué deseas gestionar?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulOscuro
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TarjetaGestionFarmacia(
                                modifier = Modifier.weight(1f),
                                titulo = "Ventas",
                                subtitulo = "Consulta tus ingresos",
                                icono = Icons.Outlined.BarChart,
                                badgeCount = 0,
                                onClick = onAbrirVentas
                            )
                            TarjetaGestionFarmacia(
                                modifier = Modifier.weight(1f),
                                titulo = "Productos",
                                subtitulo = "Administra tu inventario",
                                icono = Icons.Outlined.Inventory2,
                                badgeCount = 0,
                                onClick = onAbrirProductos
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TarjetaGestionFarmacia(
                                modifier = Modifier.weight(1f),
                                titulo = "Pedidos",
                                subtitulo = "Gestiona las solicitudes",
                                icono = Icons.Outlined.LocalMall,
                                badgeCount = pedidosPendientesCount,
                                onClick = onAbrirPedidos
                            )
                            TarjetaGestionFarmacia(
                                modifier = Modifier.weight(1f),
                                titulo = "Clientes",
                                subtitulo = "Consulta tus clientes",
                                icono = Icons.Outlined.Groups,
                                badgeCount = 0,
                                onClick = onAbrirClientes
                            )
                        }
                    }
                }

                item {
                    SeccionPendientesFarmacia(
                        pedidosPorAtender = pedidosPorAtender,
                        productosStockBajo = productosStockBajo,
                        onClickPedidos = onAbrirPendientesPedidos,
                        onClickStock = onAbrirStockBajo
                    )
                }
            }
        }
    }
}

@Composable
private fun EncabezadoPanelFarmacia(
    notificacionesSinLeer: Int,
    onNotificaciones: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = AzulPrincipal,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AzulOscuro)) { append("Medi") }
                    withStyle(SpanStyle(color = AzulPrincipal)) { append("Cerca") }
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = onNotificaciones) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notificaciones",
                    tint = AzulOscuro,
                    modifier = Modifier.size(28.dp)
                )
            }
            if (notificacionesSinLeer > 0) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, end = 8.dp)
                        .size(10.dp)
                        .background(AzulPrincipal, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun EncabezadoNombreFarmacia(nombreFarmacia: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = nombreFarmacia,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = AzulPrincipal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Gestiona tu farmacia en un solo lugar",
            style = MaterialTheme.typography.bodyMedium,
            color = AzulOscuro.copy(alpha = 0.78f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Celeste,
            modifier = Modifier.border(1.dp, BordeSuave, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storefront,
                    contentDescription = null,
                    tint = AzulPrincipal,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Panel de farmacia",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulPrincipal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TarjetaResumenHoy(
    ventasHoy: String,
    pedidosRecibidos: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(AzulPrincipal, AzulClaro)
                )
            )
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Resumen de hoy",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.92f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.25f)) {
                    Text(
                        text = ventasHoy,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ventas del día",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(48.dp)
                        .background(Color.White.copy(alpha = 0.35f))
                )

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalMall,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text(
                            text = pedidosRecibidos.toString(),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "pedidos recibidos",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaGestionFarmacia(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Celeste, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = AzulPrincipal,
                        modifier = Modifier.size(26.dp)
                    )
                }
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(AzulPrincipal, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulOscuro
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = AzulOscuro.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SeccionPendientesFarmacia(
    pedidosPorAtender: Int,
    productosStockBajo: Int,
    onClickPedidos: () -> Unit,
    onClickStock: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pendientes",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = AzulOscuro
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = Color.White
        ) {
            Column {
                FilaPendienteFarmacia(
                    icono = Icons.Outlined.Schedule,
                    colorIcono = AzulPrincipal,
                    texto = "$pedidosPorAtender pedidos por atender",
                    onClick = onClickPedidos
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = BordeSuave
                )
                FilaPendienteFarmacia(
                    icono = Icons.Outlined.Inventory2,
                    colorIcono = AlertaAmbar,
                    texto = "$productosStockBajo productos con stock bajo",
                    onClick = onClickStock
                )
            }
        }
    }
}

@Composable
private fun FilaPendienteFarmacia(
    icono: ImageVector,
    colorIcono: Color,
    texto: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = colorIcono,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = AzulOscuro
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = AzulOscuro.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun BarraInferiorFarmacia(
    seleccionada: Int,
    notificacionesSinLeer: Int,
    onSeleccionar: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemBarraInferior(
                etiqueta = "Inicio",
                activa = seleccionada == 0,
                iconoActivo = Icons.Filled.Home,
                iconoInactivo = Icons.Outlined.Home,
                badgeCount = 0,
                onClick = { onSeleccionar(0) }
            )
            ItemBarraInferior(
                etiqueta = "Notificaciones",
                activa = seleccionada == 1,
                iconoActivo = Icons.Filled.Notifications,
                iconoInactivo = Icons.Outlined.Notifications,
                badgeCount = notificacionesSinLeer,
                onClick = { onSeleccionar(1) }
            )
            ItemBarraInferior(
                etiqueta = "Perfil",
                activa = seleccionada == 2,
                iconoActivo = Icons.Filled.Person,
                iconoInactivo = Icons.Outlined.Person,
                badgeCount = 0,
                onClick = { onSeleccionar(2) }
            )
        }
    }
}

@Composable
private fun ItemBarraInferior(
    etiqueta: String,
    activa: Boolean,
    iconoActivo: ImageVector,
    iconoInactivo: ImageVector,
    badgeCount: Int,
    onClick: () -> Unit
) {
    val color = if (activa) AzulPrincipal else AzulOscuro.copy(alpha = 0.65f)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (activa) iconoActivo else iconoInactivo,
                contentDescription = etiqueta,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(AzulPrincipal, CircleShape)
                )
            }
        }
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (activa) FontWeight.Bold else FontWeight.Medium,
            color = color
        )
    }
}

