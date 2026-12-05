package com.medicerca.app

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val AzulPrincipal = Color(0xFF2B73B4)
private val AzulOscuro = Color(0xFF1A4A7A)
private val AzulClaro = Color(0xFF42A5F5)
private val FondoCeleste = Color(0xFFF3F8FE)
private val CelesteOndaSuave = Color(0xFFDCECFB)
private val CelesteOndaMedia = Color(0xFFC5E1FA)
private val GrisOscuro = Color(0xFF2C3440)
private val GrisClaro = Color(0xFF687385)
private val BordeSuave = Color(0xFFD6E4F0)
private val RojoError = Color(0xFFD32F2F)

@Composable
fun RegistroPacienteScreen(
    onVolver: () -> Unit,
    onRegistroExitoso: () -> Unit
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var mostrarConfirmarContrasena by remember { mutableStateOf(false) }
    var aceptaTerminos by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    fun crearCuentaPaciente() {
        val nom = nombres.trim()
        val ape = apellidos.trim()
        val mail = correo.trim()
        val cel = celular.trim()

        if (nom.isEmpty() || ape.isEmpty() || mail.isEmpty() || cel.isEmpty() || contrasena.isEmpty() || confirmarContrasena.isEmpty()) {
            mensajeError = "Completa todos los campos obligatorios."
            return
        }
        if (contrasena.length < 8) {
            mensajeError = "La contraseña debe tener al menos 8 caracteres."
            return
        }
        if (contrasena != confirmarContrasena) {
            mensajeError = "Las contraseñas no coinciden."
            return
        }
        if (!aceptaTerminos) {
            mensajeError = "Debes aceptar los términos y condiciones y la política de privacidad."
            return
        }

        cargando = true
        mensajeError = null

        auth.createUserWithEmailAndPassword(mail, contrasena)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid.orEmpty()
                val usuarioDoc = hashMapOf(
                    "uid" to uid,
                    "nombres" to nom,
                    "apellidos" to ape,
                    "correo" to mail,
                    "celular" to "+51 $cel",
                    "perfil" to "paciente",
                    "creadoEn" to System.currentTimeMillis()
                )
                if (uid.isNotEmpty()) {
                    db.collection("usuarios").document(uid).set(usuarioDoc)
                }
                cargando = false
                Toast.makeText(context, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show()
                onRegistroExitoso()
            }
            .addOnFailureListener { ex ->
                cargando = false
                mensajeError = ex.localizedMessage ?: "No se pudo crear la cuenta."
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        FondoCeleste,
                        Color.White,
                        FondoCeleste
                    )
                )
            )
    ) {
        FondoOndasAzulTenue()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.97f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = onVolver,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = AzulOscuro
                                )
                            }

                            Row(
                                modifier = Modifier.align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = FondoCeleste,
                                    shape = CircleShape,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = AzulPrincipal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.ExtraBold)) {
                                            append("Medi")
                                        }
                                        withStyle(SpanStyle(color = AzulClaro, fontWeight = FontWeight.ExtraBold)) {
                                            append("Cerca")
                                        }
                                    },
                                    fontSize = 22.sp
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = AzulPrincipal.copy(alpha = 0.11f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = AzulPrincipal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Perfil de Usuario",
                                        color = AzulOscuro,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Text(
                                text = "Crea tu cuenta",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GrisOscuro,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Encuentra medicamentos y compara precios cerca de ti.",
                                fontSize = 13.sp,
                                color = GrisClaro,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        EtiquetaCampo("Nombres")
                        OutlinedTextField(
                            value = nombres,
                            onValueChange = { nombres = it },
                            placeholder = { Text("Ingresa tus nombres", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AzulPrincipal) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )

                        EtiquetaCampo("Apellidos")
                        OutlinedTextField(
                            value = apellidos,
                            onValueChange = { apellidos = it },
                            placeholder = { Text("Ingresa tus apellidos", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AzulPrincipal) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )

                        EtiquetaCampo("Correo electrónico")
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it },
                            placeholder = { Text("ejemplo@correo.com", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = AzulPrincipal) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )

                        EtiquetaCampo("Número de celular")
                        OutlinedTextField(
                            value = celular,
                            onValueChange = { celular = it },
                            placeholder = { Text("999 999 999", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = null,
                                        tint = AzulPrincipal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+51",
                                        color = GrisOscuro,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    VerticalDivider(
                                        modifier = Modifier.height(22.dp),
                                        color = BordeSuave
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )

                        EtiquetaCampo("Contraseña")
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it },
                            placeholder = { Text("Crea una contraseña", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AzulPrincipal) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                                    Icon(
                                        imageVector = if (mostrarContrasena) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = GrisClaro
                                    )
                                }
                            },
                            visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )
                        Text(
                            text = "Usa al menos 8 caracteres.",
                            fontSize = 12.sp,
                            color = GrisClaro,
                            modifier = Modifier.padding(start = 2.dp)
                        )

                        EtiquetaCampo("Confirmar contraseña")
                        OutlinedTextField(
                            value = confirmarContrasena,
                            onValueChange = { confirmarContrasena = it },
                            placeholder = { Text("Repite tu contraseña", color = GrisClaro, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AzulPrincipal) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarConfirmarContrasena = !mostrarConfirmarContrasena }) {
                                    Icon(
                                        imageVector = if (mostrarConfirmarContrasena) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = GrisClaro
                                    )
                                }
                            },
                            visualTransformation = if (mostrarConfirmarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoRegistro()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                        ) {
                            Checkbox(
                                checked = aceptaTerminos,
                                onCheckedChange = { aceptaTerminos = it },
                                colors = CheckboxDefaults.colors(checkedColor = AzulPrincipal)
                            )
                            Text(
                                text = buildAnnotatedString {
                                    append("Acepto los ")
                                    withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)) {
                                        append("términos y condiciones")
                                    }
                                    append(" y la ")
                                    withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)) {
                                        append("política de privacidad.")
                                    }
                                },
                                fontSize = 12.sp,
                                color = GrisOscuro,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { aceptaTerminos = !aceptaTerminos }
                            )
                        }

                        if (mensajeError != null) {
                            Text(
                                text = mensajeError!!,
                                color = RojoError,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = { crearCuentaPaciente() },
                            enabled = !cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulPrincipal,
                                contentColor = Color.White
                            )
                        ) {
                            if (cargando) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = "Crear cuenta  →",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    append("¿Ya tienes una cuenta? ")
                                    withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.Bold)) {
                                        append("Inicia sesión")
                                    }
                                },
                                fontSize = 13.sp,
                                color = GrisOscuro,
                                modifier = Modifier.clickable { onVolver() }
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Protegemos tus datos personales",
                                    fontSize = 12.sp,
                                    color = GrisClaro
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FondoOndasAzulTenue() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val ondaSuperior = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.14f)
            cubicTo(w * 0.72f, h * 0.19f, w * 0.35f, h * 0.08f, 0f, h * 0.16f)
            close()
        }
        drawPath(path = ondaSuperior, color = CelesteOndaSuave.copy(alpha = 0.65f))

        val ondaInferior = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.32f, h * 0.80f, w * 0.68f, h * 0.92f, w, h * 0.84f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = ondaInferior, color = CelesteOndaMedia.copy(alpha = 0.55f))
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = GrisOscuro,
        modifier = Modifier.padding(bottom = 2.dp)
    )
}

@Composable
private fun coloresCampoRegistro() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = FondoCeleste.copy(alpha = 0.35f),
    focusedBorderColor = AzulPrincipal,
    unfocusedBorderColor = BordeSuave,
    focusedTextColor = GrisOscuro,
    unfocusedTextColor = GrisOscuro,
    cursorColor = AzulPrincipal
)