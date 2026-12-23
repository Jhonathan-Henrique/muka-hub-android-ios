package com.muka.hub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.muka.hub.data.BriefingTemplates
import com.muka.hub.model.Creator
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Language
import com.muka.hub.state.HubStore
import com.muka.hub.ui.HubActions
import com.muka.hub.ui.components.ActionTile
import com.muka.hub.ui.components.ChipRow
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubCard
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.HubTextField
import com.muka.hub.ui.components.LabeledValue
import com.muka.hub.ui.components.PlatformIcon
import com.muka.hub.ui.components.PriceRow
import com.muka.hub.ui.components.PrimaryButton
import com.muka.hub.ui.components.SectionTitle
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.color
import com.muka.hub.util.profileUrl
import com.muka.hub.util.whatsappUrl

@Composable
fun CreatorDetailScreen(
    store: HubStore,
    actions: HubActions,
    creatorId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val creators by store.creators.collectAsState()
    val usdToBrl by store.usdToBrl.collectAsState()
    val creator = creators.firstOrNull { it.id == creatorId }

    HubScreen(
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f)) {
                    HeaderTitle(creator?.let { "@${it.handle}" } ?: "Creator", creator?.niche.orEmpty(), onBack)
                }
                if (creator != null) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit all fields", tint = Color.White)
                    }
                }
            }
        },
    ) {
        if (creator == null) {
            // Acontece se o Android encerrar o processo: os dados em memória do MVP voltam ao início.
            Text("This creator is no longer available.", Modifier.padding(24.dp), color = HubColors.Ink)
        } else {
            Column(
                modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
                    .navigationBarsPadding().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                QuickEditCard(creator, onSave = store::saveCreator, onNotify = actions::notify)
                SectionTitle("One-tap actions")
                CreatorActions(creator, actions)
                SectionTitle("Tracker data")
                TrackerDataCard(creator, usdToBrl)
            }
        }
    }
}

@Composable
private fun QuickEditCard(creator: Creator, onSave: (Creator) -> Unit, onNotify: (String) -> Unit) {
    var note by rememberSaveable(creator.note) { mutableStateOf(creator.note) }

    HubCard {
        SectionTitle("Status")
        ChipRow(
            options = CreatorStatus.entries,
            selected = creator.status,
            label = { it.label },
            onSelect = { onSave(creator.copy(status = it)) },
            dotColor = { it.color },
        )
        HubTextField(note, { note = it }, "Note", singleLine = false)
        if (note.trim() != creator.note) {
            Button(
                onClick = {
                    onSave(creator.copy(note = note.trim()))
                    onNotify("Note saved")
                },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = HubColors.Petrol),
            ) { Text("Save note") }
        }
    }
}

@Composable
private fun CreatorActions(creator: Creator, actions: HubActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile(
                title = "Open profile",
                subtitle = creator.platform.label,
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                onClick = { actions.open(creator.profileUrl()) },
                modifier = Modifier.weight(1f),
            )
            ActionTile(
                title = "Open WhatsApp",
                subtitle = if (creator.whatsapp.isEmpty()) "Choose contact" else "+${creator.whatsapp}",
                icon = Icons.AutoMirrored.Rounded.Chat,
                onClick = {
                    actions.open(whatsappUrl(creator.whatsapp, BriefingTemplates.whatsappGreeting(creator)))
                },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Language.entries.forEach { language ->
                ActionTile(
                    title = "Copy briefing",
                    subtitle = if (language == Language.PT) "PT-BR" else "English",
                    icon = Icons.Rounded.ContentCopy,
                    onClick = {
                        actions.copy(
                            text = BriefingTemplates.fill(BriefingTemplates.rules, creator, language),
                            confirmation = "Briefing copied",
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        PrimaryButton(
            text = "Copy group message",
            icon = Icons.Rounded.GroupAdd,
            onClick = { actions.copy(BriefingTemplates.campaignGroup(creator), "Group message copied") },
        )
    }
}

@Composable
private fun TrackerDataCard(creator: Creator, usdToBrl: Double) {
    HubCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PlatformIcon(creator.platform)
            LabeledValue("Platform", creator.platform.label, Modifier.weight(1f))
            LabeledValue("Collected", creator.collectedOn.display(), Modifier.weight(1f))
        }
        LabeledValue("Niche", creator.niche)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LabeledValue("Followers", creator.followers, Modifier.weight(1f))
            LabeledValue("Views", creator.views, Modifier.weight(1f))
        }
        PriceRow("Asking price", creator.askingPrice, usdToBrl)
        PriceRow("Counter-offer", creator.counterOffer, usdToBrl)
    }
}
