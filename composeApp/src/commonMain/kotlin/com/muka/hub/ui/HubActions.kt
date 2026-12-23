package com.muka.hub.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Ações nativas (links e área de transferência) via Compose, iguais em Android e iOS. */
class HubActions(
    private val uriHandler: UriHandler,
    private val clipboard: ClipboardManager,
    private val snackbar: SnackbarHostState,
    private val scope: CoroutineScope,
) {
    fun open(url: String) {
        // Sem app ou navegador capaz de abrir o link, o UriHandler lança exceção.
        runCatching { uriHandler.openUri(url) }.onFailure { notify("Couldn't open the link on this device") }
    }

    fun copy(text: String, confirmation: String) {
        clipboard.setText(AnnotatedString(text))
        notify(confirmation)
    }

    fun notify(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }
}

@Composable
fun rememberHubActions(snackbar: SnackbarHostState): HubActions {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    return remember(uriHandler, clipboard, snackbar, scope) { HubActions(uriHandler, clipboard, snackbar, scope) }
}

/** Salva enums pelo nome, para rememberSaveable funcionar igual nas duas plataformas. */
inline fun <reified T : Enum<T>> enumSaver(): Saver<T, String> =
    Saver(save = { it.name }, restore = { name -> enumValues<T>().firstOrNull { it.name == name } })

/** Igual ao [enumSaver], com null representando "All" nos filtros. */
inline fun <reified T : Enum<T>> nullableEnumSaver(): Saver<T?, String> =
    Saver(save = { it?.name.orEmpty() }, restore = { name -> enumValues<T>().firstOrNull { it.name == name } })
