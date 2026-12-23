package com.muka.hub.data

import com.muka.hub.model.ChatMessage
import com.muka.hub.model.Creator
import com.muka.hub.model.TeamMember
import kotlinx.coroutines.flow.StateFlow

/*
 * Contratos da camada de dados. Para sair do mock, crie uma implementação com Firebase ou Ktor
 * (os StateFlow recebem os snapshots do servidor) e troque-a em AppGraph. As telas não mudam.
 */

interface CreatorRepository {
    val creators: StateFlow<List<Creator>>

    /** Cria quando o id está vazio; caso contrário, atualiza. */
    suspend fun save(creator: Creator)
}

interface TeamRepository {
    val members: List<TeamMember>
    val messages: StateFlow<List<ChatMessage>>

    suspend fun send(senderId: String, text: String)
}
