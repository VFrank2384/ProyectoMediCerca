package com.medicerca.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(
    onLoginExitoso: (rutaDestino: String, nombreFarmacia: String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    var mostrarSeleccionRegistro by remember { mutableStateOf(false) }
    var tipoRegistroSeleccionado by remember { mutableStateOf<TipoUsuarioRegistro?>(null) }

    val azulOscuro = Color(0xFF1E88E5)
    val azulClaro = Color(0xFF42A5F5)
    val grisTexto = Color(0xFF555555)

    var mostrarRecuperacion by remember { mutableStateOf(false) }
    if (mostrarRecuperacion) {
        RecuperarContrasenaScreen(auth, correoInicial = email) { mostrarRecuperacion = false }
        return
    }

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
                    onLoginExitoso("inicio", "")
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

    suspend fun obtenerDocumentoUsuario(uid: String, correoLimpio: String): DocumentSnapshot? {
        val porUid = db.collection("usuarios").document(uid).get().await()
        if (porUid.exists()) return porUid

        if (correoLimpio.isNotBlank()) {
            val consultaCorreo = db.collection("usuarios")
                .whereEqualTo("correo", correoLimpio)
                .limit(1)
                .get()
                .await()
            if (!consultaCorreo.isEmpty) return consultaCorreo.documents.first()
        }
        return null
    }

    suspend fun obtenerNombreFarmacia(uid: String, correoLimpio: String): String? {
        val porUid = db.collection("farmacias").document(uid).get().await()
        if (porUid.exists()) {
            return porUid.getString("nombreComercial")
                ?: porUid.getString("nombre")
                ?: porUid.getString("razonSocial")
                ?: "Panel de farmacia"
        }

        val registroPorUid = db.collection("farmacias_registro").document(uid).get().await()
        if (registroPorUid.exists()) {
            return registroPorUid.getString("nombreComercial")
                ?: registroPorUid.getString("nombre")
                ?: registroPorUid.getString("razonSocial")
                ?: "Panel de farmacia"
        }

        if (correoLimpio.isNotBlank()) {
            val consultaCorreo = db.collection("farmacias")
                .whereEqualTo("correo", correoLimpio)
                .limit(1)
                .get()
                .await()
            if (!consultaCorreo.isEmpty) {
                val doc = consultaCorreo.documents.first()
                return doc.getString("nombreComercial")
                    ?: doc.getString("nombre")
                    ?: doc.getString("razonSocial")
                    ?: "Panel de farmacia"
            }
        }
        return null
    }

    fun ejecutarAccion(esRegistro: Boolean) {
        val correoLimpio = email.trim().lowercase()
        val claveLimpia = password

        if (correoLimpio.isNotBlank() && claveLimpia.isNotBlank()) {
            cargando = true
            errorMensaje = ""

            scope.launch {
                try {
                    val result = if (esRegistro) {
                        auth.createUserWithEmailAndPassword(correoLimpio, claveLimpia).await()
                    } else {
                        auth.signInWithEmailAndPassword(correoLimpio, claveLimpia).await()
                    }

                    val uid = result.user?.uid
                        ?: throw IllegalStateException("No se pudo iniciar sesión.")

                    val docUsuario = obtenerDocumentoUsuario(uid, correoLimpio)
                    val perfilRaw = docUsuario?.getString("perfil")?.trim()?.lowercase().orEmpty()
                    val nombreFarmacia = obtenerNombreFarmacia(uid, correoLimpio)

                    cargando = false
                    when {
                        perfilRaw == "farmacia" || nombreFarmacia != null -> {
                            onLoginExitoso("farmacia", nombreFarmacia ?: "Panel de farmacia")
                        }
                        perfilRaw == "paciente" || docUsuario != null -> {
                            onLoginExitoso("inicio", "")
                        }
                        else -> {
                            auth.signOut()
                            errorMensaje = "La cuenta no tiene un perfil de paciente o farmacia registrado."
                        }
                    }
                } catch (e: Exception) {
                    cargando = false
                    errorMensaje = e.message ?: "No se pudo iniciar sesión."
                }
            }
        } else {
            errorMensaje = "Llena todos los campos"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_login),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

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
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
                    )

                    if (errorMensaje.isNotEmpty()) {
                        Text(errorMensaje, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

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

                    OutlinedButton(
                        onClick = {
                            tipoRegistroSeleccionado = null
                            mostrarSeleccionRegistro = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, azulOscuro),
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
                        modifier = Modifier.clickable { mostrarRecuperacion = true }
                    )
                }
            }
        }
    }
}