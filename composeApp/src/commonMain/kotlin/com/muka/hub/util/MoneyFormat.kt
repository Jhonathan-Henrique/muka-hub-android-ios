package com.muka.hub.util

import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import kotlin.math.abs
import kotlin.math.roundToLong

const val DEFAULT_USD_TO_BRL = 5.80

private const val MAX_WHOLE_DIGITS = 12

fun Money.convertTo(target: Currency, usdToBrl: Double): Money = when {
    currency == target -> this
    target == Currency.BRL -> Money((cents * usdToBrl).roundToLong(), Currency.BRL)
    else -> Money((cents / usdToBrl).roundToLong(), Currency.USD)
}

/** Ex.: "US$ 8,000", "R$ 11,206.90". Centavos só aparecem quando existem. */
fun Money.format(showCents: Boolean = true): String =
    "${currency.symbol} ${formatCents(cents, showCents)}"

private fun formatCents(cents: Long, showCents: Boolean): String {
    val absolute = abs(cents)
    val whole = if (showCents) absolute / 100 else (absolute + 50) / 100
    val fraction = absolute % 100
    return buildString {
        if (cents < 0) append('-')
        append(groupThousands(whole))
        if (showCents && fraction != 0L) append('.').append(fraction.toString().padStart(2, '0'))
    }
}

private fun groupThousands(value: Long): String =
    value.toString().reversed().chunked(3).joinToString(",").reversed()

/** Texto simples para preencher um campo editável: "8000" ou "11206.90". */
fun Money.toInputText(): String {
    val fraction = cents % 100
    return if (fraction == 0L) "${cents / 100}" else "${cents / 100}.${fraction.toString().padStart(2, '0')}"
}

/**
 * Lê o valor digitado em centavos, aceitando os formatos BR e US:
 * "65,000", "65.000", "1.234,56", "1,234.56", "R$ 500". O último separador só é decimal
 * quando seguido de 1 ou 2 dígitos. Retorna null se não houver um número válido.
 */
fun parseCents(input: String): Long? {
    val text = input.filter { it.isAsciiDigit() || it == '.' || it == ',' }
    if (text.none { it.isAsciiDigit() }) return null
    val separator = text.indexOfLast { it == '.' || it == ',' }
    val decimals = if (separator >= 0) text.substring(separator + 1) else ""
    val hasDecimals = decimals.length in 1..2
    val whole = (if (hasDecimals) text.substring(0, separator) else text).filter { it.isAsciiDigit() }
    if (whole.length > MAX_WHOLE_DIGITS) return null
    val fraction = if (hasDecimals) decimals.padEnd(2, '0').toLong() else 0L
    return (whole.toLongOrNull() ?: 0L) * 100 + fraction
}

/** Taxa de câmbio: "5.80" ou "5,80". */
fun parseRate(input: String): Double? =
    input.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.01..1000.0 }

/** Mostra a taxa com pelo menos duas casas: 5.8 -> "5.80", 5.4321 -> "5.4321". */
fun formatRate(rate: Double): String {
    val scaled = (rate * 10_000).roundToLong()
    val fraction = (scaled % 10_000).toString().padStart(4, '0').trimEnd('0').padEnd(2, '0')
    return "${scaled / 10_000}.$fraction"
}

internal fun Char.isAsciiDigit(): Boolean = this in '0'..'9'
