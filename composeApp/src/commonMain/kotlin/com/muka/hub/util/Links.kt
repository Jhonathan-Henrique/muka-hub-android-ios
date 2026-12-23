package com.muka.hub.util

import com.muka.hub.model.Creator
import com.muka.hub.model.Platform

fun Creator.profileUrl(): String = when (platform) {
    Platform.INSTAGRAM -> "https://www.instagram.com/$handle/"
    Platform.TIKTOK -> "https://www.tiktok.com/@$handle"
}

/** Sem número salvo, o wa.me abre o WhatsApp para a pessoa escolher o contato. */
fun whatsappUrl(phone: String, message: String): String =
    "https://wa.me/${phone.filter { it.isAsciiDigit() }}?text=${message.encodeUrl()}"

/** Percent-encoding UTF-8 em Kotlin puro (java.net.URLEncoder não existe no iOS). */
fun String.encodeUrl(): String = buildString {
    for (byte in this@encodeUrl.encodeToByteArray()) {
        val code = byte.toInt() and 0xFF
        val char = code.toChar()
        if (char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char in "-_.~") {
            append(char)
        } else {
            append('%').append(code.toString(16).uppercase().padStart(2, '0'))
        }
    }
}

/** Aceita "@nome", "nome" ou o link do perfil e devolve só o handle. */
fun normalizeHandle(input: String): String = input.trim()
    .substringBefore('?')
    .trimEnd('/')
    .substringAfterLast('/')
    .removePrefix("@")
    .lowercase()

/** Letras, números, ponto e underscore: o que Instagram e TikTok permitem. */
fun isValidHandle(handle: String): Boolean =
    handle.isNotEmpty() && handle.all { it in 'a'..'z' || it.isAsciiDigit() || it == '.' || it == '_' }
