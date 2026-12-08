package com.example.pizzeriaapp

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferenciasVisuales(context: Context) {
    private val prefs = context.getSharedPreferences("apariencia", Context.MODE_PRIVATE)
    private val _oscuro = MutableStateFlow(prefs.getBoolean("oscuro", true))
    val oscuro = _oscuro.asStateFlow()

    fun alternar() {
        val valor = !_oscuro.value
        prefs.edit().putBoolean("oscuro", valor).apply()
        _oscuro.value = valor
    }
}
