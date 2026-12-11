package com.medicerca.app

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val Azul = Color(0xFF2B73B4)
private val AzulClaro = Color(0xFF42A5F5)
private val AzulOscuro = Color(0xFF1A4A7A)
private val Celeste = Color(0xFFEAF3FC)

@Composable
fun RecuperarContrasenaScreen(
    auth: FirebaseAuth,
    correoInicial: String = "",
    onVolver: () -> Unit
) {
    var correo by rememberSaveable { mutableStateOf(correoInicial) }
    var enviado by rememberSaveable { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    fun enviarEnlace() {
        val correoLimpio = correo.trim().lowercase()
        correo = correoLimpio

        if (!Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()) {
            mensajeError = "Ingresa un correo electrónico válido."
            return
        }
        if (ocupado) return

        ocupado = true
        mensajeError = ""

        scope.launch {
            try {
                auth.sendPasswordResetEmail(correoLimpio).await()
                enviado = true
            } catch (_: FirebaseNetworkException) {
                mensajeError = "Comprueba tu conexión a internet e inténtalo de nuevo."
            } catch (_: FirebaseTooManyRequestsException) {
                mensajeError = "Has realizado demasiados intentos. Espera un momento."
            } catch (_: Exception) {
                mensajeError = "No se pudo enviar el enlace de recuperación. Inténtalo nuevamente."
            } finally {
                ocupado = false
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F9FE)) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .imePadding()
                    .verticalScroll(scroll)
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver, enabled = !ocupado) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = AzulOscuro
                        )
                    }
                    Text(
                        text = "Recuperar contraseña",
                        color = AzulOscuro,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(29.dp),
                        tint = Azul
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Azul)) { append("Medi") }
                            withStyle(SpanStyle(color = AzulClaro)) { append("Cerca") }
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .background(Celeste, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (enviado) Icons.Default.CheckCircle else Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                        tint = Azul
                    )
                }

                Text(
                    text = if (enviado) "¡Correo enviado!" else "¿Olvidaste tu contraseña?",
                    color = AzulOscuro,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = if (enviado) {
                        "Enviamos un enlace para restablecer tu contraseña a $correo. Abre el mensaje y sigue las instrucciones."
                    } else {
                        "Ingresa el correo asociado a tu cuenta y te enviaremos un enlace para restablecer tu contraseña."
                    },
                    color = AzulOscuro,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!enviado) {
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            if (mensajeError.isNotBlank()) mensajeError = ""
                        },
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(
                            color = AzulOscuro,
                            fontWeight = FontWeight.SemiBold
                        ),
                        label = { Text("Correo electrónico", color = AzulOscuro) },
                        singleLine = true,
                        shape = RoundedCornerShape(13.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            focusedTextColor = AzulOscuro,
                            unfocusedTextColor = AzulOscuro,
                            disabledTextColor = AzulOscuro,
                            cursorColor = Azul,
                            focusedLabelColor = AzulOscuro,
                            unfocusedLabelColor = AzulOscuro,
                            disabledLabelColor = AzulOscuro,
                            focusedBorderColor = Azul,
                            unfocusedBorderColor = Azul.copy(alpha = 0.5f)
                        )
                    )

                    Button(
                        onClick = ::enviarEnlace,
                        enabled = !ocupado,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Azul,
                            contentColor = Color.White
                        )
                    ) {
                        if (ocupado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Enviar enlace", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            enviado = false
                            mensajeError = ""
                        },
                        enabled = !ocupado,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Azul,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Reenviar o usar otro correo", fontWeight = FontWeight.Bold)
                    }
                }

                if (mensajeError.isNotBlank()) {
                    Text(
                        text = mensajeError,
                        color = Color(0xFF8B1E24),
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Revisa también tu carpeta de spam o correo no deseado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AzulOscuro,
                    textAlign = TextAlign.Center
                )

                TextButton(onClick = onVolver, enabled = !ocupado) {
                    Text("Volver al inicio de sesión", color = Azul)
                }
            }
        }
    }
}