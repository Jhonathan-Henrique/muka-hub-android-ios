package com.muka.hub.data

import com.muka.hub.model.ChatMessage
import com.muka.hub.model.Country
import com.muka.hub.model.Creator
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Platform
import com.muka.hub.model.Presence
import com.muka.hub.model.TeamMember
import com.muka.hub.util.SimpleDate

/** Dados fictícios para demonstração: nenhum creator, valor, mensagem ou pessoa daqui é real. */
object MockData {
    const val RAFA = "rafa"
    const val LIN = "lin"
    const val MEI = "mei"

    val team = listOf(
        TeamMember(RAFA, "Rafa", Country.BRAZIL, Presence.ONLINE),
        TeamMember(LIN, "Lin", Country.CHINA, Presence.ONLINE),
        TeamMember(MEI, "Mei", Country.CHINA, Presence.AWAY),
    )

    val creators = listOf(
        Creator(
            id = "creator-1",
            collectedOn = SimpleDate(2026, 12, 21),
            handle = "lara.demo",
            platform = Platform.INSTAGRAM,
            niche = "Daily Vlog / Lifestyle",
            followers = "IG: 780K / TTK: 1.9M",
            views = "1m+",
            askingPrice = Money(48_000_00, Currency.BRL),
            status = CreatorStatus.NEGOTIATING,
            note = "Asking price in BRL. Counter-offer pending.",
        ),
        Creator(
            id = "creator-2",
            collectedOn = SimpleDate(2026, 12, 21),
            handle = "desafios.demo",
            platform = Platform.TIKTOK,
            niche = "Challenge / Entertainment",
            followers = "TTK: 1.4M / IG: 690K",
            views = "1m+",
            askingPrice = Money(6_500_00, Currency.USD),
            status = CreatorStatus.NEGOTIATING,
            note = "Waiting for budget approval.",
        ),
        Creator(
            id = "creator-3",
            collectedOn = SimpleDate(2026, 12, 18),
            handle = "humor.roca.demo",
            platform = Platform.INSTAGRAM,
            niche = "Humor / Lifestyle / Country Comedy",
            followers = "IG: 1.1M",
            views = "100k-500k",
            askingPrice = Money(1_200_00, Currency.USD),
            status = CreatorStatus.ACCEPTED,
            note = "Accepted US$ 1,200 + Ad Code 180d.",
        ),
        Creator(
            id = "creator-4",
            collectedOn = SimpleDate(2026, 12, 18),
            handle = "pescaria.demo",
            platform = Platform.TIKTOK,
            niche = "Fishing / Rural Life",
            followers = "IG: 540K",
            views = "100k-500k",
            askingPrice = Money(1_800_00, Currency.USD),
            status = CreatorStatus.NEGOTIATING,
        ),
        Creator(
            id = "creator-5",
            collectedOn = SimpleDate(2026, 12, 17),
            handle = "churrasco.demo",
            platform = Platform.INSTAGRAM,
            niche = "Rural / Agriculture",
            followers = "IG: 950K",
            views = "100k-500k",
            status = CreatorStatus.NOT_INTERESTED,
        ),
        Creator(
            id = "creator-6",
            collectedOn = SimpleDate(2026, 12, 17),
            handle = "vida.interior.demo",
            platform = Platform.TIKTOK,
            niche = "Rural Lifestyle / Comedy",
            followers = "IG: 41K",
            views = "100k-500k",
            status = CreatorStatus.NOT_INTERESTED,
        ),
        Creator(
            id = "creator-7",
            collectedOn = SimpleDate(2026, 12, 16),
            handle = "ciencia.demo",
            platform = Platform.INSTAGRAM,
            niche = "Science / Curiosity / Education",
            followers = "IG: 5.8M / TTK: 1M",
            views = "1m+",
            status = CreatorStatus.EMAIL_BOUNCED,
            note = "Email bounced. Find another contact.",
        ),
        Creator(
            id = "creator-8",
            collectedOn = SimpleDate(2026, 12, 16),
            handle = "nordeste.demo",
            platform = Platform.INSTAGRAM,
            niche = "Northeastern Brazil Lifestyle",
            followers = "IG: 570K",
            views = "100k-500k",
            askingPrice = Money(2_100_00, Currency.USD),
            status = CreatorStatus.NEGOTIATING,
        ),
    )

    fun messages(now: Long): List<ChatMessage> = listOf(
        LIN to "Morning Rafa! Any update on @humor.roca.demo?",
        RAFA to "@humor.roca.demo aceitou US$ 1,200 + Ad Code 180d ✅",
        LIN to "Great, approved on our side. Please create the campaign group.",
        RAFA to "On it. @desafios.demo is asking US$ 6,500. Can we go that high?",
        MEI to "Let me check the budget and get back to you today.",
        RAFA to "Thanks Mei! @lara.demo asked for R$ 48,000 too.",
    ).let { script ->
        script.mapIndexed { index, (sender, text) ->
            val minutesAgo = (script.size - index) * 7L
            ChatMessage("message-${index + 1}", sender, text, now - minutesAgo * 60_000)
        }
    }
}
