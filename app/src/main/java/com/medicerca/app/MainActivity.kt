package com.medicerca.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.medicerca.app.ui.theme.MediCercaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediCercaTheme {
                val navController = rememberNavController()
                val mediCercaViewModel: MediCercaViewModel = viewModel()
                val farmaciaViewModel: FarmaciaViewModel = viewModel()
                var nombreFarmaciaActual by remember { mutableStateOf("Panel de farmacia") }

                NavHost(navController = navController, startDestination = "login") {

                    composable(route = "login") {
                        PantallaLogin { rutaDestino, nombreFarmacia ->
                            if (nombreFarmacia.isNotBlank()) {
                                nombreFarmaciaActual = nombreFarmacia
                            }
                            val rutaFinal = if (rutaDestino == "farmacia") {
                                val codificado = Uri.encode(nombreFarmacia.ifBlank { nombreFarmaciaActual })
                                "farmacia/$codificado/inicio"
                            } else {
                                rutaDestino
                            }
                            navController.navigate(route = rutaFinal) {
                                popUpTo(route = "login") { inclusive = true }
                            }
                        }
                    }

                    composable(route = "inicio") {
                        PantallaPaciente(
                            viewModel = mediCercaViewModel,
                            onCerrarSesion = {
                                FirebaseAuth.getInstance().signOut()
                                navController.navigate(route = "login") {
                                    popUpTo(id = 0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(route = "confirmacion") {
                        PantallaConfirmacion(
                            onVolverInicio = {
                                navController.navigate(route = "inicio") {
                                    popUpTo(route = "inicio") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(
                        route = "farmacia/{nombreFarmacia}/{modulo}",
                        arguments = listOf(
                            navArgument("nombreFarmacia") {
                                type = NavType.StringType
                                defaultValue = "Panel de farmacia"
                            },
                            navArgument("modulo") {
                                type = NavType.StringType
                                defaultValue = "inicio"
                            }
                        )
                    ) { backStackEntry ->
                        val nombreRecibido = backStackEntry.arguments?.getString("nombreFarmacia")
                            ?.takeIf { it.isNotBlank() }
                            ?: nombreFarmaciaActual
                        val modulo = backStackEntry.arguments?.getString("modulo") ?: "inicio"

                        LaunchedEffect(nombreRecibido) {
                            farmaciaViewModel.inicializarSesionActual(nombreRecibido)
                        }

                        fun irAModulo(nombreModulo: String) {
                            val codificado = Uri.encode(nombreRecibido)
                            navController.navigate("farmacia/$codificado/$nombreModulo")
                        }

                        if (modulo == "inicio") {
                            PanelFarmaciaScreen(
                                nombreFarmacia = nombreRecibido,
                                ventasHoy = farmaciaViewModel.ventasHoyTexto,
                                pedidosRecibidos = farmaciaViewModel.pedidos.size.coerceAtLeast(12),
                                pedidosPendientesCount = farmaciaViewModel.pedidosPendientesCount,
                                pedidosPorAtender = farmaciaViewModel.pedidosPendientesCount,
                                productosStockBajo = farmaciaViewModel.productosStockBajoCount,
                                notificacionesSinLeer = farmaciaViewModel.pedidosPendientesCount,
                                onAbrirNotificaciones = { irAModulo("pedidos") },
                                onAbrirPerfil = {
                                    FirebaseAuth.getInstance().signOut()
                                    navController.navigate(route = "login") {
                                        popUpTo(id = 0) { inclusive = true }
                                    }
                                },
                                onAbrirVentas = { irAModulo("ventas") },
                                onAbrirProductos = { irAModulo("productos") },
                                onAbrirPedidos = { irAModulo("pedidos") },
                                onAbrirClientes = { irAModulo("clientes") },
                                onAbrirPendientesPedidos = { irAModulo("pedidos") },
                                onAbrirStockBajo = { irAModulo("productos") }
                            )
                        } else {
                            PantallaFarmacia(
                                moduloInicial = when (modulo) {
                                    "ventas" -> ModuloFarmacia.VENTAS
                                    "productos" -> ModuloFarmacia.PRODUCTOS
                                    "clientes" -> ModuloFarmacia.CLIENTES
                                    "pedidos" -> ModuloFarmacia.PEDIDOS
                                    else -> ModuloFarmacia.INICIO
                                },
                                onVolverPanelPrincipal = { irAModulo("inicio") },
                                onCerrarSesion = {
                                    FirebaseAuth.getInstance().signOut()
                                    navController.navigate(route = "login") {
                                        popUpTo(id = 0) { inclusive = true }
                                    }
                                },
                                farmaciaViewModel = farmaciaViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}