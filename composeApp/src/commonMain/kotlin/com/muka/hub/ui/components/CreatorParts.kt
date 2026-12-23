package com.muka.hub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Platform
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes
import com.muka.hub.ui.theme.color
import com.muka.hub.util.convertTo
import com.muka.hub.util.format

private val instagramGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFEC053), Color(0xFFF2435F), Color(0xFFC22CA2), Color(0xFF6A4BD8)),
    start = Offset(0f, Float.POSITIVE_INFINITY),
    end = Offset(Float.POSITIVE_INFINITY, 0f),
)

/** Selo da rede social desenhado em código: o pacote de ícones do Material não inclui marcas. */
@Composable
fun PlatformIcon(platform: Platform, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    val base = modifier.size(44.dp).semantics { contentDescription = platform.label }
    when (platform) {
        Platform.INSTAGRAM -> Canvas(base.background(instagramGradient, shape)) {
            val unit = size.minDimension / 44f
            val stroke = Stroke(2.6f * unit)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(11f * unit, 11f * unit),
                size = Size(22f * unit, 22f * unit),
                cornerRadius = CornerRadius(7f * unit),
                style = stroke,
            )
            drawCircle(Color.White, radius = 5.2f * unit, style = stroke)
            drawCircle(Color.White, radius = 1.5f * unit, center = Offset(28.3f * unit, 15.7f * unit))
        }

        Platform.TIKTOK -> Box(base.background(Color(0xFF0B0F12), shape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.MusicNote, null, Modifier.size(26.dp).padding(end = 2.dp), tint = Color(0xFF25F4EE))
            Icon(Icons.Rounded.MusicNote, null, Modifier.size(26.dp).padding(start = 2.dp), tint = Color(0xFFFE2C55))
            Icon(Icons.Rounded.MusicNote, null, Modifier.size(26.dp).padding(horizontal = 1.dp), tint = Color.White)
        }
    }
}

@Composable
fun StatusBadge(status: CreatorStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.background(status.color.copy(alpha = 0.14f), HubShapes.Pill)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(8.dp).background(status.color, CircleShape))
        Text(status.label, color = HubColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** O mesmo valor em USD e BRL; "≈" marca a moeda calculada pela taxa. */
@Composable
fun PriceRow(label: String, price: Money?, usdToBrl: Double, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().background(HubColors.Background, HubShapes.Field)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, color = HubColors.InkMuted, fontSize = 12.sp)
        if (price == null) {
            Text("No price yet", color = HubColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        } else {
            Row(Modifier.fillMaxWidth()) {
                Currency.entries.forEach { currency ->
                    val isOriginal = currency == price.currency
                    Text(
                        text = (if (isOriginal) "" else "≈ ") + price.convertTo(currency, usdToBrl).format(),
                        modifier = Modifier.weight(1f),
                        color = if (isOriginal) HubColors.Petrol else HubColors.InkMuted,
                        fontSize = 16.sp,
                        fontWeight = if (isOriginal) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun LabeledValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, color = HubColors.InkMuted, fontSize = 12.sp)
        Text(value.ifBlank { "Not informed" }, color = HubColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
