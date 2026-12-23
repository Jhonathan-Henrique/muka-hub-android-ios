package com.muka.hub.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.data.BriefingTemplates
import com.muka.hub.model.BriefingTemplate
import com.muka.hub.model.Language
import com.muka.hub.ui.HubActions
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubCard
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.SegmentedToggle
import com.muka.hub.ui.enumSaver
import com.muka.hub.ui.theme.HubColors

@Composable
fun BriefingsScreen(actions: HubActions) {
    var language by rememberSaveable(stateSaver = enumSaver<Language>()) { mutableStateOf(Language.PT) }

    HubScreen(header = { HeaderTitle("Briefings", "Message templates, ready to copy") }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SegmentedToggle(Language.entries, language, { it.label }, { language = it }) }
            items(BriefingTemplates.all, key = { it.id }) { template ->
                val text = BriefingTemplates.preview(template, language)
                TemplateCard(template, text, onCopy = { actions.copy(text, "${template.title} copied") })
            }
        }
    }
}

@Composable
private fun TemplateCard(template: BriefingTemplate, text: String, onCopy: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    HubCard {
        Column {
            Text(template.title, color = HubColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(template.description, color = HubColors.InkMuted, fontSize = 13.sp)
        }
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            color = HubColors.Ink,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text(if (expanded) "Show less" else "Show full text", color = HubColors.Petrol)
            }
            Button(
                onClick = onCopy,
                colors = ButtonDefaults.buttonColors(containerColor = HubColors.Orange, contentColor = Color.White),
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Copy", Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
            }
        }
    }
}
