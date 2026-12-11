package com.medicerca.app

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val AzulPrincipal = Color(0xFF2B73B4)
private val AzulOscuro = Color(0xFF1A4A7A)
private val AzulClaro = Color(0xFF42A5F5)
private val FondoCeleste = Color(0xFFF4F9FE)
private val Celeste = Color(0xFFEAF3FC)
private val GrisClaro = Color(0xFF54677C)

@Composable
fun RegistroPacienteScreen(
    onVolver: () -> Unit,
    onIniciarSesion: () -> Unit,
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

    Surface(modifier = Modifier.fillMaxSize(), color = FondoCeleste) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    IconButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = AzulOscuro)
                    }
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = Celeste, modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.LocationOn, null, tint = AzulPrincipal)
                            }
                        }
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = AzulPrincipal)) { append("Medi") }
                                withStyle(SpanStyle(color = AzulClaro)) { append("Cerca") }
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Surface(shape = CircleShape, color = Celeste) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Person, null, Modifier.size(18.dp), tint = AzulPrincipal)
                        Text("Perfil paciente", color = AzulOscuro, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Crea tu cuenta",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulOscuro,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Encuentra medicamentos y compara\nprecios cerca de ti.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrisClaro,
                        textAlign = TextAlign.Center
                    )
                }

                CampoPaciente("Nombres", "Ingresa tus nombres", nombres, { nombres = it }, Icons.Outlined.Person)
                CampoPaciente("Apellidos", "Ingresa tus apellidos", apellidos, { apellidos = it }, Icons.Outlined.Person)
                CampoPaciente(
                    "Correo electrónico", "ejemplo@correo.com", correo, { correo = it },
                    Icons.Outlined.Email, teclado = KeyboardType.Email
                )
                CampoPaciente(
                    "Número de celular", "999 999 999", celular, { celular = it },
                    Icons.Outlined.Phone, teclado = KeyboardType.Phone, prefijo = "+51"
                )
                CampoPaciente(
                    "Contraseña", "Crea una contraseña", contrasena, { contrasena = it },
                    Icons.Outlined.Lock, teclado = KeyboardType.Password,
                    mostrarClave = mostrarContrasena, alternarClave = { mostrarContrasena = !mostrarContrasena },
                    ayuda = "Usa al menos 8 caracteres."
                )
                CampoPaciente(
                    "Confirmar contraseña", "Repite tu contraseña", confirmarContrasena, { confirmarContrasena = it },
                    Icons.Outlined.Lock, teclado = KeyboardType.Password,
                    mostrarClave = mostrarConfirmarContrasena,
                    alternarClave = { mostrarConfirmarContrasena = !mostrarConfirmarContrasena }
                )

                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .toggleable(aceptaTerminos, role = Role.Checkbox) { aceptaTerminos = it }
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(aceptaTerminos, onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = AzulPrincipal, checkmarkColor = Color.White))
                    Text(
                        buildAnnotatedString {
                            append("Acepto los ")
                            withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.SemiBold)) {
                                append("términos y condiciones")
                            }
                            append(" y la ")
                            withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.SemiBold)) {
                                append("política de privacidad")
                            }
                            append(".")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AzulOscuro
                    )
                }

                mensajeError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth())
                }
                Button(
                    onClick = { crearCuentaPaciente() },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White)
                ) {
                    if (cargando) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Creando cuenta…")
                    } else {
                        Text("Crear cuenta", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(20.dp))
                    }
                }
                TextButton(onClick = onIniciarSesion, enabled = !cargando) {
                    Text(
                        buildAnnotatedString {
                            append("¿Ya tienes una cuenta? ")
                            withStyle(SpanStyle(color = AzulPrincipal, fontWeight = FontWeight.Bold)) {
                                append("Inicia sesión")
                            }
                        },
                        color = AzulOscuro,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoPaciente(
    etiqueta: String,
    ejemplo: String,
    valor: String,
    cambiar: (String) -> Unit,
    icono: ImageVector,
    teclado: KeyboardType = KeyboardType.Text,
    prefijo: String? = null,
    mostrarClave: Boolean = false,
    alternarClave: (() -> Unit)? = null,
    ayuda: String? = null
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge, color = AzulOscuro, fontWeight = FontWeight.Bold)
        CompositionLocalProvider(LocalAutofillHighlightBrush provides SolidColor(Color.Transparent)) {
            OutlinedTextField(
                value = valor,
                onValueChange = cambiar,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = etiqueta },
                placeholder = { Text(ejemplo) },
                singleLine = true,
                shape = RoundedCornerShape(13.dp),
                keyboardOptions = KeyboardOptions(keyboardType = teclado),
                visualTransformation = if (alternarClave != null && !mostrarClave) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                leadingIcon = {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icono, null, modifier = Modifier.size(21.dp), tint = AzulOscuro)
                        Spacer(Modifier.width(9.dp))
                        VerticalDivider(Modifier.height(20.dp), color = Color(0xFFB9CDDF))
                    }
                },
                prefix = prefijo?.let { codigo -> { Text(codigo) } },
                trailingIcon = alternarClave?.let { alternar ->
                    {
                        IconButton(onClick = alternar) {
                            Icon(
                                if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                if (mostrarClave) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AzulOscuro,
                    unfocusedTextColor = AzulOscuro,
                    disabledTextColor = AzulOscuro,
                    disabledContainerColor = Color.White,
                    unfocusedLabelColor = AzulOscuro,
                    focusedTrailingIconColor = AzulOscuro,
                    unfocusedTrailingIconColor = AzulOscuro,
                    focusedPrefixColor = AzulOscuro,
                    unfocusedPrefixColor = AzulOscuro,
                    cursorColor = AzulPrincipal,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = AzulPrincipal,
                    unfocusedBorderColor = Color(0xFFB9CDDF),
                    unfocusedPlaceholderColor = GrisClaro,
                    focusedPlaceholderColor = GrisClaro
                )
            )
        }
        ayuda?.let { Text(it, color = GrisClaro, style = MaterialTheme.typography.bodySmall) }
    }
}
