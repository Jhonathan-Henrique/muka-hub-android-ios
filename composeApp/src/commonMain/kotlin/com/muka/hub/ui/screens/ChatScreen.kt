package com.muka.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.model.ChatMessage
import com.muka.hub.model.Country
import com.muka.hub.model.TeamMember
import com.muka.hub.state.HubStore
import com.muka.hub.ui.components.ChipRow
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.hubFieldColors
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes
import com.muka.hub.util.nowMillis
import com.muka.hub.util.toDate
import com.muka.hub.util.toTime

private val mention = Regex("@[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)*")

@Composable
fun ChatScreen(store: HubStore) {
    val messages by store.messages.collectAsState()
    val team = store.team
    // Sem login no MVP, a pessoa escolhe por quem escreve; com Firebase Auth isto vira o usuário logado.
    var senderId by rememberSaveable { mutableStateOf(team.first().id) }
    val listState = rememberLazyListState()
    val newestFirst = remember(messages) { messages.asReversed() }

    LaunchedEffect(messages.size) { listState.animateScrollToItem(0) }

    HubScreen(header = { HeaderTitle("Team Chat", "Brazil 🇧🇷 × China 🇨🇳") }) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                reverseLayout = true,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
            ) {
                itemsIndexed(newestFirst, key = { _, message -> message.id }) { index, message ->
                    val date = message.sentAtMillis.toDate(Country.BRAZIL)
                    val previousDate = newestFirst.getOrNull(index + 1)?.sentAtMillis?.toDate(Country.BRAZIL)
                    Column {
                        if (date != previousDate) {
                            val isToday = date == nowMillis().toDate(Country.BRAZIL)
                            DateSeparator(if (isToday) "Today" else date.display())
                        }
                        MessageBubble(
                            message = message,
                            sender = team.firstOrNull { it.id == message.senderId },
                            isMine = message.senderId == senderId,
                        )
                    }
                }
            }
            Composer(
                team = team,
                senderId = senderId,
                onSender = { senderId = it },
                onSend = { store.sendMessage(senderId, it) },
            )
        }
    }
}

@Composable
private fun DateSeparator(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        color = HubColors.InkMuted,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun MessageBubble(message: ChatMessage, sender: TeamMember?, isMine: Boolean) {
    val shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isMine) 16.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 16.dp,
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
        Column(
            modifier = Modifier.widthIn(max = 300.dp)
                .background(if (isMine) HubColors.Petrol else HubColors.Card, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = sender?.let { "${it.country.flag} ${it.name}" } ?: "Former member",
                color = if (isMine) HubColors.OnDarkMuted else HubColors.Petrol,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = highlightMentions(message.text, if (isMine) Color.White else HubColors.Petrol),
                color = if (isMine) Color.White else HubColors.Ink,
                fontSize = 15.sp,
                lineHeight = 21.sp,
            )
            Text(
                text = Country.entries.joinToString("  ") { "${it.shortName} ${message.sentAtMillis.toTime(it)}" },
                color = if (isMine) HubColors.OnDarkMuted else HubColors.InkMuted,
                fontSize = 11.sp,
            )
        }
    }
}

private fun highlightMentions(text: String, color: Color): AnnotatedString = buildAnnotatedString {
    append(text)
    mention.findAll(text).forEach { match ->
        addStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
    }
}

@Composable
private fun Composer(
    team: List<TeamMember>,
    senderId: String,
    onSender: (String) -> Unit,
    onSend: (String) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }

    fun send() {
        if (draft.isBlank()) return
        onSend(draft)
        draft = ""
    }

    Column(
        modifier = Modifier.fillMaxWidth().background(HubColors.Card).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Send as", Modifier.padding(end = 10.dp), color = HubColors.InkMuted, fontSize = 13.sp)
            ChipRow(
                options = team,
                selected = team.first { it.id == senderId },
                label = { "${it.country.flag} ${it.name}" },
                onSelect = { onSender(it.id) },
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message the team", color = HubColors.InkMuted) },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(onSend = { send() }),
                shape = HubShapes.Card,
                colors = hubFieldColors(),
            )
            FilledIconButton(
                onClick = ::send,
                enabled = draft.isNotBlank(),
                modifier = Modifier.size(50.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = HubColors.Orange,
                    contentColor = Color.White,
                    disabledContainerColor = HubColors.Line,
                    disabledContentColor = HubColors.InkMuted,
                ),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message")
            }
        }
    }
}
