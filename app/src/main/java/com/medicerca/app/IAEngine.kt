package com.medicerca.app

object IAEngine {

    fun negociar(precio: Double): Double {
        return when {
            precio > 18 -> precio * 0.80
            precio > 16 -> precio * 0.85
            else -> precio * 0.90
        }
    }
}