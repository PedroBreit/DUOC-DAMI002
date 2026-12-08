package com.example.pizzeriaapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Oscuro = darkColorScheme(
    primary = Color(0xFFFFB17E), onPrimary = Color(0xFF4C2104),
    primaryContainer = Color(0xFF63301A), onPrimaryContainer = Color(0xFFFFDCC9),
    secondary = Color(0xFFF1CA7C), onSecondary = Color(0xFF3A2906),
    secondaryContainer = Color(0xFF514018), onSecondaryContainer = Color(0xFFFFE3AD),
    tertiaryContainer = Color(0xFF243E2D), onTertiaryContainer = Color(0xFFBDE9C5),
    background = Color(0xFF171310), onBackground = Color(0xFFF6EDE7),
    surface = Color(0xFF171310), onSurface = Color(0xFFF6EDE7),
    surfaceVariant = Color(0xFF302822), onSurfaceVariant = Color(0xFFD8C7BC),
    surfaceContainer = Color(0xFF231D19), surfaceContainerHigh = Color(0xFF2D2620),
    outline = Color(0xFFAFA097), outlineVariant = Color(0xFF594940),
    error = Color(0xFFFFB4AC), errorContainer = Color(0xFF6D2420), onErrorContainer = Color(0xFFFFDAD5)
)

private val Claro = lightColorScheme(
    primary = Color(0xFF8B3916), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAC5), onPrimaryContainer = Color(0xFF45200D),
    secondary = Color(0xFF74531A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDE5B4), onSecondaryContainer = Color(0xFF442F07),
    tertiaryContainer = Color(0xFFD4ECDD), onTertiaryContainer = Color(0xFF183A24),
    background = Color(0xFFFFF9F3), onBackground = Color(0xFF231915),
    surface = Color(0xFFFFF9F3), onSurface = Color(0xFF231915),
    surfaceVariant = Color(0xFFF4E7DD), onSurfaceVariant = Color(0xFF51433B),
    surfaceContainer = Color(0xFFF8EDE3), surfaceContainerHigh = Color(0xFFF1E4DA),
    outline = Color(0xFF7F6D62), outlineVariant = Color(0xFFD7C4B8),
    error = Color(0xFFA12620), errorContainer = Color(0xFFFEDBD6), onErrorContainer = Color(0xFF52110F)
)

@Composable
fun PizzeriaAppTheme(oscuro: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (oscuro) Oscuro else Claro,
        typography = Tipografia,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(26.dp)
        ),
        content = content
    )
}
