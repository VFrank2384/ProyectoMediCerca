package com.medicerca.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(onLoginExitoso: (String) -> Unit) {
    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    var mostrarSeleccionRegistro by remember { mutableStateOf(false) }
    var tipoRegistroSeleccionado by remember { mutableStateOf<TipoUsuarioRegistro?>(null) }

    val azulOscuro = Color(0xFF1E88E5)
    val azulClaro = Color(0xFF42A5F5)
    val grisTexto = Color(0xFF555555)

    if (mostrarSeleccionRegistro) {
        when (tipoRegistroSeleccionado) {
            null -> SeleccionTipoUsuarioScreen(
                onVolver = { mostrarSeleccionRegistro = false },
                onSeleccionarTipo = { tipo -> tipoRegistroSeleccionado = tipo }
            )

            TipoUsuarioRegistro.PACIENTE -> RegistroPacienteScreen(
                onIniciarSesion = {
                    tipoRegistroSeleccionado = null
                    mostrarSeleccionRegistro = false
                },
                onVolver = { tipoRegistroSeleccionado = null },
                onRegistroExitoso = {
                    tipoRegistroSeleccionado = null
                    mostrarSeleccionRegistro = false
                    onLoginExitoso("inicio")
                }
            )

            TipoUsuarioRegistro.FARMACIA -> {
                RegistroFarmaciaScreen(
                    onVolver = { tipoRegistroSeleccionado = null },
                    onIniciarSesion = {
                        tipoRegistroSeleccionado = null
                        mostrarSeleccionRegistro = false
                    }
                )
            }
        }
        return
    }

    fun ejecutarAccion(esRegistro: Boolean) {
        if (email.isNotBlank() && password.isNotBlank()) {
            cargando = true
            errorMensaje = ""

            val task = if (esRegistro) {
                auth.createUserWithEmailAndPassword(email, password)
            } else {
                auth.signInWithEmailAndPassword(email, password)
            }

            task.addOnCompleteListener { result ->
                cargando = false
                if (result.isSuccessful) {
                    if (email.contains("farmacia")) {
                        onLoginExitoso("farmacia")
                    } else {
                        onLoginExitoso("inicio")
                    }
                } else {
                    errorMensaje = result.exception?.message ?: "Error de autenticación"
                }
            }
        } else {
            errorMensaje = "Llena todos los campos"
        }
    }

    // Caja principal que ocupa toda la pantalla
    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Imagen de fondo
        Image(
            painter = painterResource(id = R.drawable.fondo_login),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Contenido encima del fondo
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .wrapContentHeight()
                    .shadow(elevation = 12.dp, shape = RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icono superior
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(azulOscuro.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Logo",
                            tint = azulOscuro,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Título
                    Text(
                        text = AnnotatedString.Builder().apply {
                            pushStyle(SpanStyle(color = azulOscuro, fontWeight = FontWeight.Bold))
                            append("Medi")
                            pushStyle(SpanStyle(color = azulClaro, fontWeight = FontWeight.Bold))
                            append("Cerca")
                        }.toAnnotatedString(),
                        fontSize = 34.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Encuentra farmacias y medicamentos cerca de ti.",
                        fontSize = 14.sp,
                        color = grisTexto,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Campos de texto
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo electrónico") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    var passwordVisible by remember { mutableStateOf(false) }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMensaje.isNotEmpty()) {
                        Text(errorMensaje, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botón INGRESAR
                    Button(
                        onClick = { ejecutarAccion(esRegistro = false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        enabled = !cargando
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(colors = listOf(azulOscuro, azulClaro)),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("INGRESAR", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botón REGISTRARSE
                    OutlinedButton(
                        onClick = {
                            tipoRegistroSeleccionado = null
                            mostrarSeleccionRegistro = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, azulOscuro),
                        enabled = !cargando
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = azulOscuro, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("REGISTRARSE", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = azulOscuro)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = azulOscuro)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        fontSize = 14.sp,
                        color = azulOscuro,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { /* Lógica recuperación */ }
                    )
                }
            }
        }
    }
}