package com.muka.hub.data

import com.muka.hub.model.ChatMessage
import com.muka.hub.model.Creator
import com.muka.hub.model.TeamMember
import com.muka.hub.util.nowMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryCreatorRepository(initial: List<Creator> = MockData.creators) : CreatorRepository {
    private val state = MutableStateFlow(initial)
    override val creators: StateFlow<List<Creator>> = state.asStateFlow()

    override suspend fun save(creator: Creator) = state.update { current ->
        if (creator.id.isEmpty()) {
            // Nada é apagado neste MVP, então o tamanho da lista basta para um id único.
            listOf(creator.copy(id = "creator-${current.size + 1}")) + current
        } else {
            current.map { if (it.id == creator.id) creator else it }
        }
    }
}

class InMemoryTeamRepository(
    override val members: List<TeamMember> = MockData.team,
    initialMessages: List<ChatMessage> = MockData.messages(nowMillis()),
) : TeamRepository {
    private val state = MutableStateFlow(initialMessages)
    override val messages: StateFlow<List<ChatMessage>> = state.asStateFlow()

    override suspend fun send(senderId: String, text: String) = state.update { current ->
        current + ChatMessage("message-${current.size + 1}", senderId, text, nowMillis())
    }
}
