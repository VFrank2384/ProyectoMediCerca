package com.medicerca.app.data

object DataProvider {

    fun obtenerPrecios(nombreMedicamento: String): List<Farmacia> {
        val nombreLower = nombreMedicamento.lowercase().trim()

        // Precios realistas por medicamento y farmacia
        val preciosPorFarmacia = when {
            nombreLower.contains("paracetamol") -> listOf(
                "Inkafarma" to 3.90,
                "Mifarma" to 3.50,
                "Boticas Perú" to 4.20,
                "Farmacia Universal" to 3.20,
                "Arcángel" to 3.80,
                "Fasa" to 3.70
            )
            nombreLower.contains("ibuprofeno") -> listOf(
                "Inkafarma" to 6.90,
                "Mifarma" to 6.20,
                "Boticas Perú" to 7.30,
                "Farmacia Universal" to 5.80,
                "Arcángel" to 6.50,
                "Fasa" to 6.40
            )
            nombreLower.contains("losartan") -> listOf(
                "Inkafarma" to 18.90,
                "Mifarma" to 17.50,
                "Boticas Perú" to 19.20,
                "Farmacia Universal" to 16.80,
                "Arcángel" to 18.10,
                "Fasa" to 17.90
            )
            nombreLower.contains("amoxicilina") -> listOf(
                "Inkafarma" to 24.90,
                "Mifarma" to 22.80,
                "Boticas Perú" to 25.50,
                "Farmacia Universal" to 21.90,
                "Arcángel" to 23.70,
                "Fasa" to 23.20
            )
            nombreLower.contains("omeprazol") -> listOf(
                "Inkafarma" to 12.90,
                "Mifarma" to 11.80,
                "Boticas Perú" to 13.50,
                "Farmacia Universal" to 10.90,
                "Arcángel" to 12.30,
                "Fasa" to 12.10
            )
            nombreLower.contains("metformina") -> listOf(
                "Inkafarma" to 16.50,
                "Mifarma" to 15.20,
                "Boticas Perú" to 17.30,
                "Farmacia Universal" to 14.80,
                "Arcángel" to 16.10,
                "Fasa" to 15.90
            )
            nombreLower.contains("aspirina") -> listOf(
                "Inkafarma" to 5.50,
                "Mifarma" to 4.90,
                "Boticas Perú" to 5.80,
                "Farmacia Universal" to 4.50,
                "Arcángel" to 5.30,
                "Fasa" to 5.20
            )
            nombreLower.contains("salbutamol") -> listOf(
                "Inkafarma" to 27.90,
                "Mifarma" to 25.80,
                "Boticas Perú" to 28.50,
                "Farmacia Universal" to 24.90,
                "Arcángel" to 26.70,
                "Fasa" to 26.20
            )
            nombreLower.contains("insulina") -> listOf(
                "Inkafarma" to 48.90,
                "Mifarma" to 45.50,
                "Boticas Perú" to 50.20,
                "Farmacia Universal" to 43.80,
                "Arcángel" to 47.30,
                "Fasa" to 46.50
            )
            nombreLower.contains("atorvastatina") -> listOf(
                "Inkafarma" to 22.50,
                "Mifarma" to 20.80,
                "Boticas Perú" to 23.90,
                "Farmacia Universal" to 19.50,
                "Arcángel" to 21.70,
                "Fasa" to 21.30
            )
            else -> listOf(
                "Inkafarma" to 15.90,
                "Mifarma" to 14.50,
                "Boticas Perú" to 16.20,
                "Farmacia Universal" to 13.80,
                "Arcángel" to 15.10,
                "Fasa" to 14.90
            )
        }

        return preciosPorFarmacia.map { (farmacia, precio) ->
            Farmacia(farmacia, nombreMedicamento, precio)
        }
    }
}