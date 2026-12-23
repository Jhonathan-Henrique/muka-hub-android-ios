package com.muka.hub.state

import com.muka.hub.model.Creator
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Platform
import com.muka.hub.util.convertTo

data class DashboardMetrics(
    val total: Int,
    val accepted: Int,
    val negotiating: Int,
    val budgetUsd: Money,
    val budgetBrl: Money,
)

/** O orçamento soma os creators Accepted + Negotiating; quem recusou ou não respondeu não conta. */
fun List<Creator>.metrics(usdToBrl: Double): DashboardMetrics {
    val offers = filter { it.status == CreatorStatus.ACCEPTED || it.status == CreatorStatus.NEGOTIATING }
        .mapNotNull { it.currentOffer }

    fun totalIn(currency: Currency) = Money(offers.sumOf { it.convertTo(currency, usdToBrl).cents }, currency)

    return DashboardMetrics(
        total = size,
        accepted = count { it.status == CreatorStatus.ACCEPTED },
        negotiating = count { it.status == CreatorStatus.NEGOTIATING },
        budgetUsd = totalIn(Currency.USD),
        budgetBrl = totalIn(Currency.BRL),
    )
}

/** Filtros nulos significam "All". */
fun List<Creator>.filterBy(query: String, platform: Platform?, status: CreatorStatus?): List<Creator> {
    val term = query.trim().removePrefix("@")
    return filter { creator ->
        (platform == null || creator.platform == platform) &&
            (status == null || creator.status == status) &&
            (creator.handle.contains(term, ignoreCase = true) || creator.niche.contains(term, ignoreCase = true))
    }
}
