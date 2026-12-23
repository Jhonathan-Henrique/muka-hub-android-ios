package com.muka.hub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes

/** Header petróleo com o conteúdo em uma folha clara arredondada por cima. */
@Composable
fun HubScreen(
    header: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(modifier.fillMaxSize().background(HubColors.HeaderGradient)) {
        Column(
            modifier = Modifier.fillMaxWidth().statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
            content = header,
        )
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().clip(HubShapes.Sheet).background(HubColors.Background),
            content = content,
        )
    }
}

@Composable
fun HeaderTitle(title: String, subtitle: String, onBack: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = subtitle,
                color = HubColors.OnDarkMuted,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(18.dp).background(HubColors.Orange, HubShapes.Pill))
        Text(
            text = text,
            color = HubColors.Ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 10.dp).semantics { heading() },
        )
    }
}

@Composable
fun HubCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(contentPadding), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = HubShapes.Card,
            color = HubColors.Card,
            shadowElevation = 2.dp,
            content = body,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = HubShapes.Card,
            color = HubColors.Card,
            shadowElevation = 2.dp,
            content = body,
        )
    }
}

/** Marca do Muka Hub: um "M" com o ponto laranja, igual ao ícone do app. */
@Composable
fun MukaMark(modifier: Modifier = Modifier) {
    Canvas(modifier.size(44.dp)) {
        val unit = size.minDimension / 44f
        drawCircle(Color.White.copy(alpha = 0.12f))
        drawCircle(Color.White.copy(alpha = 0.7f), style = Stroke(1.2f * unit), radius = size.minDimension / 2 - unit)
        val letter = Path().apply {
            moveTo(13f * unit, 31f * unit)
            lineTo(13f * unit, 18f * unit)
            lineTo(22f * unit, 26.5f * unit)
            lineTo(31f * unit, 18f * unit)
            lineTo(31f * unit, 31f * unit)
        }
        drawPath(letter, Color.White, style = Stroke(4f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(HubColors.Orange, radius = 2.8f * unit, center = Offset(22f * unit, 13.5f * unit))
    }
}
