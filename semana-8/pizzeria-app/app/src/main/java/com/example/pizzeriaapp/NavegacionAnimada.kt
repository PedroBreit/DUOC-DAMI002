package com.example.pizzeriaapp

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun NavegacionAnimada(
    destino: Int,
    volver: () -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable (Int) -> Unit
) {
    BackHandler(enabled = destino != 0, onBack = volver)
    AnimatedContent(
        targetState = destino,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
        label = "Cambiar sección"
    ) { pantalla ->
        contenido(pantalla)
    }
}
