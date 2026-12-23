package com.muka.hub.model

import com.muka.hub.util.SimpleDate

enum class Currency(val code: String, val symbol: String) {
    USD("USD", "US$"),
    BRL("BRL", "R$"),
}

/** Valor em centavos na moeda em que foi negociado. A outra moeda é sempre calculada pela taxa atual. */
data class Money(val cents: Long, val currency: Currency)

enum class Platform(val label: String) {
    INSTAGRAM("Instagram"),
    TIKTOK("TikTok"),
}

enum class CreatorStatus(val label: String) {
    ACCEPTED("Accepted"),
    NEGOTIATING("Negotiating"),
    NOT_INTERESTED("Not Interested"),
    EMAIL_BOUNCED("Email Bounced"),
}

data class Creator(
    /** Vazio enquanto não foi salvo: o repositório gera o id. */
    val id: String = "",
    val collectedOn: SimpleDate,
    /** Sem o "@". */
    val handle: String,
    val platform: Platform,
    val niche: String,
    val followers: String,
    val views: String,
    val askingPrice: Money? = null,
    val counterOffer: Money? = null,
    val status: CreatorStatus = CreatorStatus.NEGOTIATING,
    val note: String = "",
    /** Só dígitos com DDI, ex.: 5511999999999. Vazio = WhatsApp abre o seletor de contatos. */
    val whatsapp: String = "",
) {
    /** Valor que vale na negociação: a contraproposta, se houver; senão, o pedido. */
    val currentOffer: Money? get() = counterOffer ?: askingPrice
}

enum class Presence(val label: String) { ONLINE("Online"), AWAY("Away") }

enum class Country(val flag: String, val shortName: String, val utcOffsetHours: Int) {
    // Brasília e China não têm horário de verão, então o offset fixo dispensa biblioteca de fuso.
    BRAZIL("🇧🇷", "BR", -3),
    CHINA("🇨🇳", "CN", 8),
}

data class TeamMember(
    val id: String,
    val name: String,
    val country: Country,
    val presence: Presence,
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val sentAtMillis: Long,
)

enum class Language(val label: String) { PT("Português"), EN("English") }

data class BriefingTemplate(
    val id: String,
    val title: String,
    val description: String,
    val pt: String,
    val en: String,
) {
    fun text(language: Language): String = if (language == Language.PT) pt else en
}
