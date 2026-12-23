package com.muka.hub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.model.Creator
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Platform
import com.muka.hub.state.HubStore
import com.muka.hub.state.filterBy
import com.muka.hub.ui.components.ChipRow
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubCard
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.LabeledValue
import com.muka.hub.ui.components.PlatformIcon
import com.muka.hub.ui.components.PriceRow
import com.muka.hub.ui.components.StatusBadge
import com.muka.hub.ui.components.hubFieldColors
import com.muka.hub.ui.nullableEnumSaver
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes
import com.muka.hub.ui.theme.color

@Composable
fun CreatorsScreen(store: HubStore, onOpenCreator: (String) -> Unit, onAddCreator: () -> Unit) {
    val creators by store.creators.collectAsState()
    val usdToBrl by store.usdToBrl.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var platform by rememberSaveable(stateSaver = nullableEnumSaver<Platform>()) { mutableStateOf(null) }
    var status by rememberSaveable(stateSaver = nullableEnumSaver<CreatorStatus>()) { mutableStateOf(null) }
    val visible = remember(creators, query, platform, status) { creators.filterBy(query, platform, status) }

    HubScreen(header = { HeaderTitle("Creators", "${visible.size} of ${creators.size} in the tracker") }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SearchField(query, { query = it }, Modifier.padding(horizontal = 16.dp))
                    ChipRow(
                        options = listOf(null) + Platform.entries,
                        selected = platform,
                        label = { it?.label ?: "All platforms" },
                        onSelect = { platform = it },
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                    ChipRow(
                        options = listOf(null) + CreatorStatus.entries,
                        selected = status,
                        label = { it?.label ?: "All statuses" },
                        onSelect = { status = it },
                        dotColor = { it?.color },
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                }
            }
            items(visible, key = { it.id }) { creator ->
                CreatorCard(
                    creator = creator,
                    usdToBrl = usdToBrl,
                    onClick = { onOpenCreator(creator.id) },
                    modifier = Modifier.padding(horizontal = 16.dp).animateItem(),
                )
            }
            if (visible.isEmpty()) {
                item(key = "empty") {
                    EmptyResult(
                        onClear = {
                            query = ""
                            platform = null
                            status = null
                        },
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onAddCreator,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = HubColors.Orange,
            contentColor = Color.White,
            shape = HubShapes.Card,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add Creator")
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Search by @handle or niche", color = HubColors.InkMuted) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = HubColors.Petrol) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = HubColors.InkMuted)
                }
            }
        },
        singleLine = true,
        shape = HubShapes.Pill,
        colors = hubFieldColors(),
    )
}

@Composable
private fun CreatorCard(creator: Creator, usdToBrl: Double, onClick: () -> Unit, modifier: Modifier = Modifier) {
    HubCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PlatformIcon(creator.platform)
            Column(Modifier.weight(1f)) {
                Text(
                    text = "@${creator.handle}",
                    color = HubColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = creator.niche.ifBlank { creator.platform.label },
                    color = HubColors.InkMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LabeledValue("Followers", creator.followers, Modifier.weight(1.4f))
            LabeledValue("Views", creator.views, Modifier.weight(1f))
        }
        PriceRow("Asking price", creator.askingPrice, usdToBrl)
        if (creator.counterOffer != null) PriceRow("Counter-offer", creator.counterOffer, usdToBrl)
        if (creator.note.isNotBlank()) {
            Text(
                text = creator.note,
                color = HubColors.Ink,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Collected ${creator.collectedOn.display()}",
                modifier = Modifier.weight(1f),
                color = HubColors.InkMuted,
                fontSize = 12.sp,
            )
            StatusBadge(creator.status)
        }
    }
}

@Composable
private fun EmptyResult(onClear: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("No creators match these filters", color = HubColors.Ink, fontWeight = FontWeight.SemiBold)
        TextButton(onClick = onClear) { Text("Clear search and filters", color = HubColors.Petrol) }
    }
}
