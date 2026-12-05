package com.medicerca.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.medicerca.app.ui.theme.MediCercaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediCercaTheme {
                val navController = rememberNavController()
                val mediCercaViewModel: MediCercaViewModel = viewModel()

                NavHost(navController = navController, startDestination = "login") {

                    // 1. Pantalla de Login
                    composable(route = "login") {
                        PantallaLogin { rutaDestino ->
                            navController.navigate(route = rutaDestino) {
                                popUpTo(route = "login") { inclusive = true }
                            }
                        }
                    }

                    // 2. Pantalla de Inicio (Paciente)
                    composable(route = "inicio") {
                        PantallaPaciente(
                            viewModel = mediCercaViewModel,
                            onCerrarSesion = {
                                navController.navigate(route = "login") {
                                    popUpTo(id = 0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. Pantalla de Confirmación
                    composable(route = "confirmacion") {
                        PantallaConfirmacion(
                            onVolverInicio = {
                                navController.navigate(route = "inicio") {
                                    popUpTo(route = "inicio") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 4. Pantalla de Farmacia (Don Carlos)
                    composable(route = "farmacia") {
                        PantallaFarmacia(
                            onAgregarMedicamento = { /* Lógica luego */ },
                            onCerrarSesion = {
                                navController.navigate(route = "login") {
                                    popUpTo(id = 0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}