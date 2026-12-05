package com.medicerca.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagoYapeScreen(
    nombreFarmacia: String,
    distritoFarmacia: String,
    montoTotal: Double,
    deliveryAceptado: Boolean,
    costoDelivery: Double,
    onVolver: () -> Unit,
    onPagoAprobado: (celular: String, codigoAprobacion: String, codigoOperacion: String) -> Unit,
    modifier: Modifier = Modifier,
    numeroYapeDestino: String = "999888777"
) {
    var celularCliente by remember { mutableStateOf("") }
    var codigoAprobacion by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val montoFormateado = String.format(Locale.US, "%.2f", montoTotal)
    val fondoSuave = Color(0xFFF4F7FA)
    val azulOscuro = Color(0xFF15324B)
    val verdeYape = Color(0xFF1E9E5A)
    val textoOscuro = Color(0xFF1A222C)

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = textoOscuro,
        unfocusedTextColor = textoOscuro,
        disabledTextColor = textoOscuro,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedPlaceholderColor = Color(0xFF9AA5B4),
        unfocusedPlaceholderColor = Color(0xFF9AA5B4),
        focusedLabelColor = verdeYape,
        unfocusedLabelColor = Color(0xFF64748B),
        focusedBorderColor = verdeYape,
        unfocusedBorderColor = Color(0xFF94A3B8),
        cursorColor = verdeYape
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = fondoSuave,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pago con Yape",
                        fontWeight = FontWeight.SemiBold,
                        color = azulOscuro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = azulOscuro
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE3E8EF))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Resumen del pedido",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = azulOscuro
                    )
                    Text(
                        text = if (distritoFarmacia.isNotBlank()) {
                            "$nombreFarmacia • $distritoFarmacia"
                        } else {
                            nombreFarmacia
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF475569)
                    )
                    Text(
                        text = "Comercio destino: $numeroYapeDestino",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (deliveryAceptado) "Entrega a domicilio" else "Recojo en farmacia",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                        val textoEntrega = if (!deliveryAceptado) {
                            "Gratis"
                        } else if (costoDelivery <= 0.0) {
                            "Gratis"
                        } else {
                            "S/ ${String.format(Locale.US, "%.2f", costoDelivery)}"
                        }
                        Text(
                            text = textoEntrega,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = verdeYape
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total a pagar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = azulOscuro
                        )
                        Text(
                            text = "S/ $montoFormateado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = verdeYape
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE3E8EF))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF3E8FF)
                    ) {
                        Text(
                            text = "YAPE • APROBACIÓN DE COMPRA",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF742284)
                        )
                    }

                    Text(
                        text = "Ingresa tu número de celular afiliado a Yape y el código de aprobación de 6 dígitos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
                    )

                    OutlinedTextField(
                        value = celularCliente,
                        onValueChange = { nuevo ->
                            celularCliente = nuevo.filter { it.isDigit() }.take(9)
                            errorValidacion = null
                        },
                        label = { Text("Número de celular Yape (9 dígitos)") },
                        placeholder = { Text("947627932") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = coloresCampo,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = codigoAprobacion,
                        onValueChange = { nuevo ->
                            codigoAprobacion = nuevo.filter { it.isDigit() }.take(6)
                            errorValidacion = null
                        },
                        label = { Text("Código de aprobación (6 dígitos)") },
                        placeholder = { Text("708922") },
                        supportingText = {
                            Text(
                                text = "Encuéntralo en el menú de tu app Yape.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = coloresCampo,
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorValidacion?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    when {
                        celularCliente.length != 9 -> {
                            errorValidacion = "Ingresa un número de celular válido de 9 dígitos."
                        }
                        codigoAprobacion.length != 6 -> {
                            errorValidacion = "Ingresa el código de aprobación de 6 dígitos."
                        }
                        else -> {
                            val codigoOperacion = "YP-${(100000..999999).random()}"
                            onPagoAprobado(celularCliente, codigoAprobacion, codigoOperacion)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = verdeYape),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = "Confirmar pago • S/ $montoFormateado",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}