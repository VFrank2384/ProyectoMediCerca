package com.medicerca.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val AzulPrincipal = Color(0xFF0665EC)
private val AzulOscuro = Color(0xFF09204A)
private val AzulTexto = Color(0xFF486480)
private val Celeste = Color(0xFFDCEEFF)

enum class TipoUsuarioRegistro {
    PACIENTE,
    FARMACIA
}

@Composable
fun SeleccionTipoUsuarioScreen(
    onVolver: () -> Unit,
    onSeleccionarTipo: (TipoUsuarioRegistro) -> Unit
) {
    var seleccion by rememberSaveable { mutableStateOf<TipoUsuarioRegistro?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFEAF5FC), Color(0xFFF5F8FD))))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Celeste, size.width * 0.29f, Offset(-size.width * 0.10f, size.height * 0.05f))
            drawCircle(Celeste, size.width * 0.34f, Offset(size.width, size.height * 0.98f))
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(onClick = onVolver, modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = AzulOscuro)
            }

            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconoCircular(Icons.Default.LocationOn)
                Text(
                    "MediCerca",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = AzulPrincipal
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                "¡Bienvenido!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = AzulOscuro,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "¿Qué tipo de usuario eres?",
                style = MaterialTheme.typography.titleMedium,
                color = AzulTexto,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.widthIn(max = 296.dp).fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaTipoUsuario(
                    titulo = "Paciente",
                    icono = Icons.Default.Person,
                    seleccionado = seleccion == TipoUsuarioRegistro.PACIENTE,
                    onClick = { seleccion = TipoUsuarioRegistro.PACIENTE },
                    modifier = Modifier.weight(1f)
                )
                TarjetaTipoUsuario(
                    titulo = "Farmacia",
                    icono = Icons.Default.Storefront,
                    seleccionado = seleccion == TipoUsuarioRegistro.FARMACIA,
                    onClick = { seleccion = TipoUsuarioRegistro.FARMACIA },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = { seleccion?.let(onSeleccionarTipo) },
                enabled = seleccion != null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulPrincipal,
                    contentColor = Color.White,
                    disabledContainerColor = Celeste,
                    disabledContentColor = AzulTexto
                )
            ) {
                Text("Continuar", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun TarjetaTipoUsuario(
    titulo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier,
        shape = forma,
        color = if (seleccionado) Color(0xFFE5F1FF) else Color.White,
        border = BorderStroke(
            if (seleccionado) 2.dp else 1.dp,
            if (seleccionado) AzulPrincipal else Color(0xFFE2EAF4)
        ),
        shadowElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .selectable(selected = seleccionado, role = Role.RadioButton, onClick = onClick)
                .heightIn(min = 108.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 6.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                IconoCircular(icono)
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulOscuro,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            if (seleccionado) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(18.dp)
                        .background(AzulPrincipal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, null, Modifier.size(12.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun IconoCircular(icono: ImageVector) {
    Box(
        modifier = Modifier.size(44.dp).background(Celeste, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, modifier = Modifier.size(25.dp), tint = AzulPrincipal)
    }
}
