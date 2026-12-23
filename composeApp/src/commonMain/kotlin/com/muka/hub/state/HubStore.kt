package com.muka.hub.state

import com.muka.hub.data.CreatorRepository
import com.muka.hub.data.InMemoryCreatorRepository
import com.muka.hub.data.InMemoryTeamRepository
import com.muka.hub.data.TeamRepository
import com.muka.hub.model.ChatMessage
import com.muka.hub.model.Creator
import com.muka.hub.model.TeamMember
import com.muka.hub.util.DEFAULT_USD_TO_BRL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado único do app: as telas observam os StateFlow e chamam estas ações. */
class HubStore(
    private val creatorRepository: CreatorRepository,
    private val teamRepository: TeamRepository,
    private val scope: CoroutineScope,
) {
    val creators: StateFlow<List<Creator>> = creatorRepository.creators
    val messages: StateFlow<List<ChatMessage>> = teamRepository.messages
    val team: List<TeamMember> = teamRepository.members

    private val rate = MutableStateFlow(DEFAULT_USD_TO_BRL)
    val usdToBrl: StateFlow<Double> = rate.asStateFlow()

    fun setUsdToBrl(value: Double) {
        rate.value = value
    }

    fun saveCreator(creator: Creator) {
        scope.launch { creatorRepository.save(creator) }
    }

    fun sendMessage(senderId: String, text: String) {
        val message = text.trim()
        if (message.isNotEmpty()) scope.launch { teamRepository.send(senderId, message) }
    }
}

/** Ponto único de montagem: troque aqui os repositórios em memória por Firebase/Ktor. */
object AppGraph {
    val store: HubStore by lazy {
        HubStore(
            creatorRepository = InMemoryCreatorRepository(),
            teamRepository = InMemoryTeamRepository(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
        )
    }
}
