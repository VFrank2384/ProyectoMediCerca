package com.medicerca.app

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.text.Normalizer
import java.util.Locale

object ExtractorReceta {

    private val palabrasIgnoradas = setOf(
        "receta", "medica", "médica", "paciente", "fecha", "edad",
        "diagnostico", "diagnóstico", "indicaciones", "firma", "sello",
        "cmp", "dni", "mg", "ml", "tabletas", "capsulas", "cápsulas",
        "jarabe", "cada", "horas", "dias", "días"
    )

    suspend fun extraerCandidatos(
        context: Context,
        imageUri: Uri,
        medicamentosExtra: List<String> = emptyList()
    ): List<String> {
        val image = InputImage.fromFilePath(context, imageUri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = recognizer.process(image).await()

        val catalogo = medicamentosExtra
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { normalizar(it) }

        val candidatosCrudos = result.text
            .lines()
            .flatMap { it.split(",", ";", "\n") }
            .map { fragmento ->
                fragmento
                    .replace(Regex("""\b\d+(\.\d+)?\s*(mg|ml|g|mcg|%)\b""", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("""\b\d+\b"""), "")
                    .replace(Regex("""[^A-Za-zÁÉÍÓÚáéíóúñÑ\s-]"""), " ")
                    .replace(Regex("""\s+"""), " ")
                    .trim()
            }
            .filter { candidato ->
                val lower = normalizar(candidato)
                val sinEspacios = lower.replace(Regex("[^a-z]"), "")
                val tieneVocales = sinEspacios.count { it in "aeiou" } >= 2
                candidato.length >= 4 &&
                        tieneVocales &&
                        lower !in palabrasIgnoradas &&
                        !palabrasIgnoradas.any { lower.startsWith("$it ") }
            }

        val vistos = mutableSetOf<String>()
        val resultadoFinal = mutableListOf<String>()

        for (candidato in candidatosCrudos) {
            val resuelto = if (catalogo.isEmpty()) {
                candidato
            } else {
                corregirPorSimilitud(candidato, catalogo) ?: candidato
            }
            val clave = normalizar(resuelto)
            if (clave.isNotEmpty() && vistos.add(clave)) {
                resultadoFinal.add(resuelto)
                if (resultadoFinal.size == 10) break
            }
        }

        return resultadoFinal
    }

    private fun corregirPorSimilitud(texto: String, catalogo: List<String>): String? {
        val claveTexto = normalizarVariantes(normalizar(texto).replace(Regex("[^a-z]"), ""))
        if (claveTexto.length < 4) return null

        var mejorCandidato: String? = null
        var mejorPuntaje = 0.0

        for (item in catalogo) {
            val claveItem = normalizarVariantes(normalizar(item).replace(Regex("[^a-z]"), ""))
            if (claveItem.length < 4) continue

            if (claveItem.contains(claveTexto) || claveTexto.contains(claveItem)) {
                return item
            }

            val dist = distanciaLevenshtein(claveTexto, claveItem)
            val maxLen = maxOf(claveTexto.length, claveItem.length)
            val similitud = (maxLen - dist).toDouble() / maxLen.toDouble()
            val mismoInicio = claveTexto.firstOrNull() == claveItem.firstOrNull()

            val limitePermitido = when {
                claveItem.length <= 6 -> 2
                claveItem.length <= 9 -> 4
                else -> 5
            }

            if (dist <= limitePermitido && similitud >= 0.45 && (mismoInicio || similitud >= 0.60)) {
                if (similitud > mejorPuntaje) {
                    mejorPuntaje = similitud
                    mejorCandidato = item
                }
            }
        }

        return mejorCandidato
    }

    private fun normalizarVariantes(texto: String): String {
        return texto
            .replace("z", "s")
            .replace("v", "b")
    }

    private fun distanciaLevenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val costo = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + costo
                )
            }
        }
        return dp[a.length][b.length]
    }

    private fun normalizar(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinTildes.lowercase(Locale.getDefault()).replace(Regex("\\s+"), " ")
    }
}