package com.muka.hub

import com.muka.hub.data.MockData
import com.muka.hub.model.Country
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Platform
import com.muka.hub.state.filterBy
import com.muka.hub.state.metrics
import com.muka.hub.util.SimpleDate
import com.muka.hub.util.convertTo
import com.muka.hub.util.dateFromEpochDay
import com.muka.hub.util.encodeUrl
import com.muka.hub.util.format
import com.muka.hub.util.formatRate
import com.muka.hub.util.normalizeHandle
import com.muka.hub.util.parseCents
import com.muka.hub.util.parseRate
import com.muka.hub.util.toDate
import com.muka.hub.util.toTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HubLogicTest {
    @Test
    fun parsesBrazilianAndAmericanAmounts() {
        assertEquals(65_000_00, parseCents("65,000"))
        assertEquals(65_000_00, parseCents("65.000"))
        assertEquals(1_234_56, parseCents("1.234,56"))
        assertEquals(1_234_56, parseCents("1,234.56"))
        assertEquals(1_000_000_00, parseCents("1.000.000"))
        assertEquals(500_00, parseCents("R$ 500"))
        assertEquals(50, parseCents(".5"))
        assertEquals(12_00, parseCents("12."))
        assertNull(parseCents(""))
        assertNull(parseCents("abc"))
        assertNull(parseCents("9999999999999999999999"))
    }

    @Test
    fun formatsMoney() {
        assertEquals("US$ 8,000", Money(8_000_00, Currency.USD).format())
        assertEquals("R$ 1,234,567.05", Money(1_234_567_05, Currency.BRL).format())
        assertEquals("US$ 0", Money(0, Currency.USD).format())
        assertEquals("US$ 1,000", Money(999_50, Currency.USD).format(showCents = false))
    }

    @Test
    fun convertsAndReadsRate() {
        assertEquals(Money(5_800_00, Currency.BRL), Money(1_000_00, Currency.USD).convertTo(Currency.BRL, 5.8))
        assertEquals(Money(11_206_90, Currency.USD), Money(65_000_00, Currency.BRL).convertTo(Currency.USD, 5.8))
        assertEquals(5.8, parseRate("5,80"))
        assertNull(parseRate("0"))
        assertNull(parseRate("-3"))
        assertNull(parseRate("NaN"))
        assertEquals("5.80", formatRate(5.8))
        assertEquals("5.4321", formatRate(5.4321))
    }

    @Test
    fun handlesDatesAndTimeZones() {
        assertEquals(SimpleDate(1970, 1, 1), dateFromEpochDay(0))
        assertEquals(SimpleDate(2024, 2, 29), dateFromEpochDay(19_782))
        // 2026-12-31T20:30:00Z: ainda dia 31 no Brasil, já dia 1º na China.
        val instant = 1_798_749_000_000
        assertEquals(SimpleDate(2026, 12, 31), instant.toDate(Country.BRAZIL))
        assertEquals("17:30", instant.toTime(Country.BRAZIL))
        assertEquals(SimpleDate(2027, 1, 1), instant.toDate(Country.CHINA))
        assertEquals("04:30", instant.toTime(Country.CHINA))
        assertEquals(SimpleDate(2028, 2, 29), SimpleDate.parse("29/02/2028"))
        assertNull(SimpleDate.parse("29/02/2026"))
        assertNull(SimpleDate.parse("2026-12-01"))
    }

    @Test
    fun normalizesHandlesAndEncodesUrls() {
        assertEquals("desafios.demo", normalizeHandle(" @Desafios.Demo "))
        assertEquals("lara.demo", normalizeHandle("https://www.instagram.com/lara.demo/?hl=pt"))
        assertEquals("pescaria.demo", normalizeHandle("https://www.tiktok.com/@pescaria.demo"))
        assertEquals("Ol%C3%A1%20%26%20%F0%9F%8E%89", "Olá & 🎉".encodeUrl())
    }

    @Test
    fun computesDashboardFromMockData() {
        val metrics = MockData.creators.metrics(usdToBrl = 5.8)
        assertEquals(8, metrics.total)
        assertEquals(1, metrics.accepted)
        assertEquals(4, metrics.negotiating)
        assertEquals("US$ 19,875.86", metrics.budgetUsd.format())
        assertEquals("R$ 115,280", metrics.budgetBrl.format())
    }

    @Test
    fun filtersCreators() {
        val creators = MockData.creators
        assertEquals(8, creators.filterBy("", null, null).size)
        assertEquals(listOf("humor.roca.demo"), creators.filterBy("@humor", null, null).map { it.handle })
        assertEquals(3, creators.filterBy("rural", null, null).size)
        assertEquals(
            listOf("desafios.demo", "pescaria.demo"),
            creators.filterBy("", Platform.TIKTOK, CreatorStatus.NEGOTIATING).map { it.handle },
        )
    }
}
