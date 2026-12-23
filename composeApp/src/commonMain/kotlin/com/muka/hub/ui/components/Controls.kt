package com.muka.hub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes

/** Botão principal: pílula laranja com o ícone em um círculo branco. */
@Composable
fun PrimaryButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = HubShapes.Pill,
        color = HubColors.Orange,
        contentColor = Color.White,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 24.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            CircleIcon(icon, background = Color.White, tint = HubColors.Orange, size = 38)
        }
    }
}

@Composable
fun CircleIcon(icon: ImageVector, background: Color, tint: Color, size: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size.dp).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size((size * 0.55f).dp))
    }
}

/** Card escuro de ação, com a seta em círculo branco no canto. */
@Composable
fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(onClick = onClick, modifier = modifier, shape = HubShapes.Card, shadowElevation = 2.dp) {
        Column(
            modifier = Modifier.background(HubColors.TileGradient).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = HubColors.Orange, modifier = Modifier.size(28.dp))
                CircleIcon(
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    background = Color.White,
                    tint = HubColors.DeepTeal,
                    size = 26,
                )
            }
            Column {
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = HubColors.OnDarkMuted, fontSize = 13.sp)
            }
        }
    }
}

/** Linha rolável de opções. */
@Composable
fun <T> ChipRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    dotColor: (T) -> Color? = { null },
    contentPadding: PaddingValues = PaddingValues(),
) {
    Row(
        modifier = modifier.selectableGroup().horizontalScroll(rememberScrollState()).padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                shape = HubShapes.Pill,
                color = if (isSelected) HubColors.Petrol else HubColors.Card,
                contentColor = if (isSelected) Color.White else HubColors.Ink,
                border = if (isSelected) null else BorderStroke(1.dp, HubColors.Line),
                modifier = Modifier.clip(HubShapes.Pill)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(option) },
            ) {
                Row(
                    modifier = Modifier.heightIn(min = 40.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    dotColor(option)?.let { Box(Modifier.size(8.dp).background(it, CircleShape)) }
                    Text(label(option), fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

/** Alternador de largura igual para 2 ou 3 opções (moeda, idioma, plataforma). */
@Composable
fun <T> SegmentedToggle(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().background(HubColors.PetrolTint, HubShapes.Pill).padding(4.dp).selectableGroup()) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier.weight(1f).heightIn(min = 40.dp).clip(HubShapes.Pill)
                    .background(if (isSelected) HubColors.Petrol else Color.Transparent)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    color = if (isSelected) Color.White else HubColors.Petrol,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun HubTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    prefix: String? = null,
    supportingText: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    val message = error ?: supportingText
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = HubColors.InkMuted) } },
        prefix = prefix?.let { { Text("$it ", color = HubColors.InkMuted) } },
        supportingText = message?.let { { Text(it) } },
        isError = error != null,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = HubShapes.Field,
        colors = hubFieldColors(),
    )
}

@Composable
fun hubFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = HubColors.Card,
    unfocusedContainerColor = HubColors.Card,
    errorContainerColor = HubColors.Card,
    focusedBorderColor = HubColors.Petrol,
    unfocusedBorderColor = HubColors.Line,
    focusedLabelColor = HubColors.Petrol,
    unfocusedLabelColor = HubColors.InkMuted,
    cursorColor = HubColors.Orange,
)
