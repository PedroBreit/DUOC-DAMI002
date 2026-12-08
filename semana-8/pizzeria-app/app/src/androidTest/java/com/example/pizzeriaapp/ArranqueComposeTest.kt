package com.example.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArranqueComposeTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun iniciaMuestraDatosYCambiaElTemaTrasRecrearActivity() {
        compose.onNodeWithText("PizzaApp").assertIsDisplayed()
        compose.onNodeWithText("Resumen de operaciones").performScrollTo().assertIsDisplayed()
        val botonInicial = if (
            (compose.activity.application as PizzeriaApplication).preferencias.oscuro.value
        ) "Activar tema claro" else "Activar tema oscuro"
        val botonAlternativo = if (botonInicial == "Activar tema claro") "Activar tema oscuro" else "Activar tema claro"
        compose.onNodeWithContentDescription(botonInicial).performClick()
        try {
            compose.activityRule.scenario.recreate()
            compose.onNodeWithContentDescription(botonAlternativo).assertIsDisplayed()
        } finally {
            compose.onNodeWithContentDescription(botonAlternativo).performClick()
        }
    }

    @Test
    fun abreFormularioYConservaNavegacion() {
        compose.onNodeWithText("Nuevo pedido").performClick()
        compose.onNodeWithText("1 de 3 · Selecciona las pizzas").assertIsDisplayed()
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Tu pizzería, al día").assertIsDisplayed()
    }
}
