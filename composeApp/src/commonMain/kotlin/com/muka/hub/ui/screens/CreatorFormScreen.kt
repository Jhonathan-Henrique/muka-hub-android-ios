package com.muka.hub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.model.Country
import com.muka.hub.model.Creator
import com.muka.hub.model.CreatorStatus
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Platform
import com.muka.hub.state.HubStore
import com.muka.hub.ui.components.ChipRow
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubCard
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.HubTextField
import com.muka.hub.ui.components.PrimaryButton
import com.muka.hub.ui.components.SectionTitle
import com.muka.hub.ui.components.SegmentedToggle
import com.muka.hub.ui.enumSaver
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.color
import com.muka.hub.util.SimpleDate
import com.muka.hub.util.convertTo
import com.muka.hub.util.format
import com.muka.hub.util.isAsciiDigit
import com.muka.hub.util.isValidHandle
import com.muka.hub.util.normalizeHandle
import com.muka.hub.util.nowMillis
import com.muka.hub.util.parseCents
import com.muka.hub.util.toDate
import com.muka.hub.util.toInputText
import kotlinx.coroutines.launch

private val VIEW_RANGES = listOf("<100k", "100k-500k", "500k-1m", "1m+")

/** Cadastro e edição usam o mesmo formulário; creatorId vazio cria um novo. */
@Composable
fun CreatorFormScreen(store: HubStore, creatorId: String, onBack: () -> Unit, onSaved: (String) -> Unit) {
    val creators by store.creators.collectAsState()
    val usdToBrl by store.usdToBrl.collectAsState()
    val original = remember { creators.firstOrNull { it.id == creatorId } }

    var date by rememberSaveable {
        mutableStateOf((original?.collectedOn ?: nowMillis().toDate(Country.BRAZIL)).toInputText())
    }
    var handleText by rememberSaveable { mutableStateOf(original?.handle.orEmpty()) }
    var platform by rememberSaveable(stateSaver = enumSaver<Platform>()) {
        mutableStateOf(original?.platform ?: Platform.INSTAGRAM)
    }
    var niche by rememberSaveable { mutableStateOf(original?.niche.orEmpty()) }
    var followers by rememberSaveable { mutableStateOf(original?.followers.orEmpty()) }
    var views by rememberSaveable { mutableStateOf(original?.views ?: VIEW_RANGES[1]) }
    var askingCurrency by rememberSaveable(stateSaver = enumSaver<Currency>()) {
        mutableStateOf(original?.askingPrice?.currency ?: Currency.USD)
    }
    var askingText by rememberSaveable { mutableStateOf(original?.askingPrice?.toInputText().orEmpty()) }
    var counterCurrency by rememberSaveable(stateSaver = enumSaver<Currency>()) {
        mutableStateOf(original?.counterOffer?.currency ?: Currency.USD)
    }
    var counterText by rememberSaveable { mutableStateOf(original?.counterOffer?.toInputText().orEmpty()) }
    var whatsapp by rememberSaveable { mutableStateOf(original?.whatsapp.orEmpty()) }
    var status by rememberSaveable(stateSaver = enumSaver<CreatorStatus>()) {
        mutableStateOf(original?.status ?: CreatorStatus.NEGOTIATING)
    }
    var note by rememberSaveable { mutableStateOf(original?.note.orEmpty()) }
    // Os erros só aparecem depois da primeira tentativa de salvar.
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val handle = normalizeHandle(handleText)
    val handleError = when {
        handle.isEmpty() -> "Enter the creator's @handle"
        !isValidHandle(handle) -> "Use only letters, numbers, dots and underscores"
        creators.any { it.id != creatorId && it.handle == handle && it.platform == platform } ->
            "@$handle is already in the tracker on ${platform.label}"
        else -> null
    }
    val collectedOn = SimpleDate.parse(date)
    val dateError = if (collectedOn == null) "Use the format dd/mm/yyyy" else null
    val askingError = priceError(askingText)
    val counterError = priceError(counterText)
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun save() {
        if (collectedOn == null || listOfNotNull(handleError, askingError, counterError).isNotEmpty()) {
            showErrors = true
            if (handleError != null || collectedOn == null) scope.launch { scroll.animateScrollTo(0) }
            return
        }
        store.saveCreator(
            Creator(
                id = original?.id.orEmpty(),
                collectedOn = collectedOn,
                handle = handle,
                platform = platform,
                niche = niche.trim(),
                followers = followers.trim(),
                views = views,
                askingPrice = parseCents(askingText)?.let { Money(it, askingCurrency) },
                counterOffer = parseCents(counterText)?.let { Money(it, counterCurrency) },
                status = status,
                note = note.trim(),
                whatsapp = whatsapp.filter { it.isAsciiDigit() },
            ),
        )
        onSaved(if (original == null) "@$handle added" else "@$handle updated")
    }

    HubScreen(
        header = {
            HeaderTitle(
                title = if (original == null) "Add Creator" else "Edit Creator",
                subtitle = original?.let { "@${it.handle}" } ?: "New row in the tracker",
                onBack = onBack,
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(scroll).navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HubCard {
                SectionTitle("Profile")
                SegmentedToggle(Platform.entries, platform, { it.label }, { platform = it })
                HubTextField(
                    value = handleText,
                    onValueChange = { handleText = it },
                    label = "@handle or profile link",
                    error = handleError.takeIf { showErrors },
                    keyboardType = KeyboardType.Uri,
                )
                HubTextField(niche, { niche = it }, "Niche", placeholder = "Daily Vlog / Lifestyle")
                HubTextField(followers, { followers = it }, "Followers", placeholder = "IG: 801K / TTK: 2M")
                FieldLabel("Views")
                ChipRow(VIEW_RANGES, views, { it }, { views = it })
            }
            HubCard {
                SectionTitle("Negotiation")
                PriceField("Asking price", askingText, { askingText = it }, askingCurrency, { askingCurrency = it }, usdToBrl, askingError)
                PriceField("Counter-offer", counterText, { counterText = it }, counterCurrency, { counterCurrency = it }, usdToBrl, counterError)
                FieldLabel("Status")
                ChipRow(CreatorStatus.entries, status, { it.label }, { status = it }, dotColor = { it.color })
            }
            HubCard {
                SectionTitle("Contact and notes")
                HubTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = "WhatsApp (optional)",
                    supportingText = "Include the country code, for example 55 11 99999 9999",
                    keyboardType = KeyboardType.Phone,
                )
                HubTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = "Collected on",
                    error = dateError.takeIf { showErrors },
                    keyboardType = KeyboardType.Text,
                )
                HubTextField(note, { note = it }, "Note", singleLine = false)
            }
            PrimaryButton(if (original == null) "Save Creator" else "Save Changes", Icons.Rounded.Check, ::save)
        }
    }
}

/** Valor vazio é permitido: a planilha tem creators sem preço. */
private fun priceError(text: String): String? =
    if (text.isNotBlank() && parseCents(text) == null) "Enter a valid amount" else null

@Composable
private fun FieldLabel(text: String) = Text(text, color = HubColors.InkMuted, fontSize = 13.sp)

@Composable
private fun PriceField(
    label: String,
    text: String,
    onTextChange: (String) -> Unit,
    currency: Currency,
    onCurrencyChange: (Currency) -> Unit,
    usdToBrl: Double,
    error: String?,
) {
    val other = if (currency == Currency.USD) Currency.BRL else Currency.USD
    val converted = parseCents(text)?.let { Money(it, currency).convertTo(other, usdToBrl).format() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(label)
        SegmentedToggle(Currency.entries, currency, { "${it.code} (${it.symbol})" }, onCurrencyChange)
        HubTextField(
            value = text,
            onValueChange = onTextChange,
            label = "$label in ${currency.code}",
            prefix = currency.symbol,
            supportingText = converted?.let { "≈ $it" } ?: "Leave empty if there is no price yet",
            error = error,
            keyboardType = KeyboardType.Decimal,
        )
    }
}
