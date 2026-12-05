package com.medicerca.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusquedaMultipleYRecetaSection(
    viewModel: PacienteViewModel,
    modifier: Modifier = Modifier,
    onConfirmarCompra: () -> Unit = {},
) {
    val state = viewModel.busquedaState
    val resumen = viewModel.resumenFarmaciaActual
    val resultados = viewModel.resultadosBusqueda

    val hayAlgoQueMostrar = state.buscandoEnIa ||
            state.medicamentosSeleccionados.isNotEmpty() ||
            state.candidatosReceta.isNotEmpty() ||
            state.pendientesReceta.isNotEmpty() ||
            state.mensajeLimite != null ||
            state.errorMensaje != null ||
            resumen != null ||
            resultados.isNotEmpty()

    if (!hayAlgoQueMostrar) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.buscandoEnIa) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (state.medicamentosSeleccionados.isNotEmpty()) {
            Text(
                text = "Medicamentos seleccionados (${state.medicamentosSeleccionados.size}/${state.tamanoLote})",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.medicamentosSeleccionados.forEach { med ->
                    InputChip(
                        selected = true,
                        onClick = { viewModel.quitarMedicamento(med) },
                        label = { Text(med) },
                        trailingIcon = { Text("✕") }
                    )
                }
            }
        }

        state.mensajeLimite?.let { aviso ->
            Text(
                text = aviso,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        state.errorMensaje?.let { err ->
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (state.candidatosReceta.isNotEmpty()) {
            Text(
                text = "Detectados en receta (máx. ${state.tamanoLote} por lote):",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.candidatosReceta.forEach { candidato ->
                    val yaAgregado = state.medicamentosSeleccionados.any {
                        it.equals(candidato, ignoreCase = true)
                    }
                    FilterChip(
                        selected = yaAgregado,
                        onClick = { viewModel.alternarCandidatoReceta(candidato) },
                        label = { Text(candidato) }
                    )
                }
            }
        }

        if (state.pendientesReceta.isNotEmpty()) {
            OutlinedButton(
                onClick = { viewModel.cargarSiguienteLotePendientes() },
                enabled = !state.buscandoEnIa,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar siguientes ${state.pendientesReceta.size} de la receta")
            }
        }

        if (resumen != null) {
            val costoEnvioDisponible = if (resumen.costoDeliveryDisponible > 0.0) {
                resumen.costoDeliveryDisponible
            } else {
                resumen.costoDelivery
            }

            var aceptarDelivery by remember(resumen) {
                mutableStateOf(resumen.tieneDelivery && resumen.incluyeDeliveryEnTotal)
            }

            var mostrarPagoYape by remember(resumen) {
                mutableStateOf(false)
            }

            val deliveryActivo = resumen.tieneDelivery && aceptarDelivery
            val montoFinalConDelivery = if (deliveryActivo) {
                resumen.totalProductosFinal + costoEnvioDisponible
            } else {
                resumen.totalProductosFinal
            }

            if (mostrarPagoYape) {
                PagoYapeSection(
                    nombreFarmacia = resumen.farmacia,
                    distritoFarmacia = resumen.distrito,
                    montoTotal = montoFinalConDelivery,
                    deliveryAceptado = deliveryActivo,
                    costoDelivery = costoEnvioDisponible,
                    onCancelar = { mostrarPagoYape = false },
                    onPagoCompletado = { _ ->
                        onConfirmarCompra()
                    }
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Farmacia seleccionada: ${resumen.farmacia}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (resumen.distrito.isNotBlank()) {
                            val ubicacionTexto = if (resumen.direccion.isNotBlank()) {
                                "Distrito: ${resumen.distrito} • ${resumen.direccion}"
                            } else {
                                "Distrito: ${resumen.distrito}"
                            }
                            Text(
                                text = ubicacionTexto,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "Medicamentos cubiertos: ${resumen.items.size}/${state.medicamentosSeleccionados.size.coerceAtLeast(resumen.items.size)}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        HorizontalDivider()

                        resumen.items.forEach { item ->
                            Text(
                                text = "• ${item.medicamento}: S/ ${String.format(Locale.US, "%.2f", item.precioOriginal)} → IA S/ ${String.format(Locale.US, "%.2f", item.precioFinal)} (Ahorro S/ ${String.format(Locale.US, "%.2f", item.ahorro)})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (resumen.noEncontrados.isNotEmpty()) {
                            Text(
                                text = "No disponibles aquí: ${resumen.noEncontrados.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = "Total base: S/ ${String.format(Locale.US, "%.2f", resumen.totalOriginal)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Subtotal productos con IA: S/ ${String.format(Locale.US, "%.2f", resumen.totalProductosFinal)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Ahorro total en la compra: S/ ${String.format(Locale.US, "%.2f", resumen.ahorroTotal)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (resumen.tieneDelivery) {
                            val etiquetaCosto = if (costoEnvioDisponible <= 0.0) {
                                "Gratis"
                            } else {
                                "S/ ${String.format(Locale.US, "%.2f", costoEnvioDisponible)}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "¿Aceptar delivery? ($etiquetaCosto)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = aceptarDelivery,
                                    onCheckedChange = { aceptado ->
                                        aceptarDelivery = aceptado
                                        viewModel.actualizarAceptacionDelivery(aceptado)
                                    }
                                )
                            }

                            if (aceptarDelivery) {
                                Text(
                                    text = "Delivery aplicado: $etiquetaCosto",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Text(
                            text = "Total final: S/ ${String.format(Locale.US, "%.2f", montoFinalConDelivery)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.buscarOtrasOfertas() },
                                enabled = !state.buscandoEnIa,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Buscar otras ofertas")
                            }
                            Button(
                                onClick = { onConfirmarCompra() },
                                enabled = !state.buscandoEnIa && resumen.items.isNotEmpty(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Pagar compra")
                            }
                        }
                    }
                }
            }
        } else if (resultados.isNotEmpty()) {
            resultados.forEach { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = item.medicamento, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = item.error ?: "Medicamento no encontrado en el catálogo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(
                            onClick = { viewModel.buscarOtrasOfertas() },
                            enabled = !state.buscandoEnIa,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Buscar otras ofertas")
                        }
                    }
                }
            }
        }
    }
}