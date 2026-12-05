package com.medicerca.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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

@Composable
fun PagoYapeSection(
    nombreFarmacia: String,
    distritoFarmacia: String,
    montoTotal: Double,
    deliveryAceptado: Boolean,
    costoDelivery: Double,
    onCancelar: () -> Unit,
    onPagoCompletado: (codigoOperacion: String) -> Unit,
    modifier: Modifier = Modifier,
    numeroYapeDestino: String = "999888777"
) {
    var celularCliente by remember { mutableStateOf("") }
    var codigoAprobacion by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }
    var pagoConfirmado by remember { mutableStateOf(false) }

    val codigoOperacion = remember {
        "YP-${(100000..999999).random()}"
    }
    val montoFormateado = String.format(Locale.US, "%.2f", montoTotal)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pagar con Yape",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (distritoFarmacia.isNotBlank()) {
                    "$nombreFarmacia ($distritoFarmacia)"
                } else {
                    nombreFarmacia
                },
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Comercio destino: $numeroYapeDestino",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider()

            if (deliveryAceptado) {
                val envTxt = if (costoDelivery <= 0.0) {
                    "Gratis"
                } else {
                    "S/ ${String.format(Locale.US, "%.2f", costoDelivery)}"
                }
                Text(
                    text = "Incluye delivery: $envTxt",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "Total a pagar: S/ $montoFormateado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Ingresa tu número de Yape y el código de aprobación de 6 dígitos para confirmar la compra.",
                style = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = celularCliente,
                onValueChange = { nuevo ->
                    celularCliente = nuevo.filter { it.isDigit() }.take(9)
                    errorValidacion = null
                },
                label = { Text("Número de celular Yape (9 dígitos)") },
                singleLine = true,
                enabled = !pagoConfirmado,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = codigoAprobacion,
                onValueChange = { nuevo ->
                    codigoAprobacion = nuevo.filter { it.isDigit() }.take(6)
                    errorValidacion = null
                },
                label = { Text("Código de aprobación (6 dígitos)") },
                singleLine = true,
                enabled = !pagoConfirmado,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            errorValidacion?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (pagoConfirmado) {
                Text(
                    text = "Compra aprobada en Yape • Operación $codigoOperacion",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onCancelar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (pagoConfirmado) "Listo" else "Volver")
                }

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
                                errorValidacion = null
                                pagoConfirmado = true
                                onPagoCompletado(codigoOperacion)
                            }
                        }
                    },
                    enabled = !pagoConfirmado,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF742284)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (pagoConfirmado) "Aprobado" else "Aprobar compra")
                }
            }
        }
    }
}