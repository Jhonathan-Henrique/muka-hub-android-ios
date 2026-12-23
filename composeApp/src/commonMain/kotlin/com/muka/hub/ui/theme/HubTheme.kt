package com.muka.hub.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.muka.hub.model.CreatorStatus

object HubColors {
    val Petrol = Color(0xFF0B4F6C)
    val DeepTeal = Color(0xFF013243)
    val Orange = Color(0xFFFF6B00)
    val Background = Color(0xFFF4F7F9)
    val Card = Color(0xFFFFFFFF)

    val Green = Color(0xFF10B981)
    val Red = Color(0xFFEF4444)
    val Slate = Color(0xFF64748B)

    val Ink = Color(0xFF0F2733)
    val InkMuted = Color(0xFF536B78)
    val Line = Color(0xFFDDE5EA)
    val PetrolTint = Color(0xFFE3EEF3)
    val OnDarkMuted = Color(0xFFB9D3DE)
    val Amber = Color(0xFFFBBF24)

    val HeaderGradient = Brush.linearGradient(listOf(Petrol, DeepTeal))
    val TileGradient = Brush.linearGradient(listOf(DeepTeal, Petrol))
}

object HubShapes {
    val Card = RoundedCornerShape(16.dp)
    val Field = RoundedCornerShape(12.dp)
    val Pill = RoundedCornerShape(percent = 50)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

val CreatorStatus.color: Color
    get() = when (this) {
        CreatorStatus.ACCEPTED -> HubColors.Green
        CreatorStatus.NEGOTIATING -> HubColors.Orange
        CreatorStatus.NOT_INTERESTED -> HubColors.Red
        CreatorStatus.EMAIL_BOUNCED -> HubColors.Slate
    }

private val colorScheme = lightColorScheme(
    primary = HubColors.Petrol,
    onPrimary = Color.White,
    primaryContainer = HubColors.PetrolTint,
    onPrimaryContainer = HubColors.DeepTeal,
    secondary = HubColors.Orange,
    onSecondary = Color.White,
    background = HubColors.Background,
    onBackground = HubColors.Ink,
    surface = HubColors.Card,
    onSurface = HubColors.Ink,
    onSurfaceVariant = HubColors.InkMuted,
    outline = HubColors.Line,
    outlineVariant = HubColors.Line,
    error = HubColors.Red,
    inverseSurface = HubColors.DeepTeal,
    inverseOnSurface = Color.White,
)

/**
 * Altura de linha proporcional ao tamanho e sem espaço extra entre letras. Fica fora da Typography
 * porque o Material interpola aqueles estilos e não aceita misturar em com sp.
 */
private val baseText = TextStyle(letterSpacing = 0.sp, lineHeight = 1.35.em)

@Composable
fun HubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = Shapes(small = HubShapes.Field, medium = HubShapes.Card),
    ) {
        ProvideTextStyle(baseText, content)
    }
}
