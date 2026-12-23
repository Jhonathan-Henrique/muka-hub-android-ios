package com.muka.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.model.Currency
import com.muka.hub.model.Money
import com.muka.hub.model.Presence
import com.muka.hub.model.TeamMember
import com.muka.hub.state.DashboardMetrics
import com.muka.hub.state.HubStore
import com.muka.hub.state.metrics
import com.muka.hub.ui.components.HeaderTitle
import com.muka.hub.ui.components.HubCard
import com.muka.hub.ui.components.HubScreen
import com.muka.hub.ui.components.HubTextField
import com.muka.hub.ui.components.MukaMark
import com.muka.hub.ui.components.PrimaryButton
import com.muka.hub.ui.components.SectionTitle
import com.muka.hub.ui.enumSaver
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubShapes
import com.muka.hub.util.convertTo
import com.muka.hub.util.format
import com.muka.hub.util.formatRate
import com.muka.hub.util.nowMillis
import com.muka.hub.util.parseCents
import com.muka.hub.util.parseRate
import com.muka.hub.util.toInputText
import com.muka.hub.util.toTime
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(store: HubStore, onAddCreator: () -> Unit) {
    val creators by store.creators.collectAsState()
    val usdToBrl by store.usdToBrl.collectAsState()
    val metrics = remember(creators, usdToBrl) { creators.metrics(usdToBrl) }

    HubScreen(
        header = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MukaMark()
                HeaderTitle("Muka Hub", "Brazil 🇧🇷 × China 🇨🇳 Influencer Hub")
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val side = Modifier.padding(horizontal = 16.dp)
            PrimaryButton("Add Creator", Icons.Rounded.Add, onAddCreator, side)

            SectionTitle("Active Team", side)
            TeamRow(store.team)

            SectionTitle("Overview", side)
            MetricsGrid(metrics, side)

            SectionTitle("USD ↔ BRL Converter", side)
            ConverterCard(usdToBrl, store::setUsdToBrl, side)
        }
    }
}

@Composable
private fun TeamRow(team: List<TeamMember>) {
    var now by remember { mutableLongStateOf(nowMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000 - now % 60_000)
            now = nowMillis()
        }
    }
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        team.forEach { member ->
            Surface(shape = HubShapes.Card, color = HubColors.Card, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(member.country.flag, fontSize = 26.sp)
                    Column {
                        Text(member.name, color = HubColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            val dot = if (member.presence == Presence.ONLINE) HubColors.Green else HubColors.Amber
                            Box(Modifier.size(8.dp).background(dot, CircleShape))
                            Text(
                                text = "${member.presence.label}, ${now.toTime(member.country)}",
                                color = HubColors.InkMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricsGrid(metrics: DashboardMetrics, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricsRow {
            MetricCard(
                label = "Total Creators",
                value = "${metrics.total}",
                caption = "${metrics.negotiating} negotiating",
                icon = Icons.Rounded.Groups,
                modifier = it,
            )
            MetricCard(
                label = "Accepted",
                value = "${metrics.accepted}",
                caption = "of ${metrics.total} creators",
                icon = Icons.Rounded.CheckCircle,
                modifier = it,
            )
        }
        MetricsRow {
            MetricCard(
                label = "Total Budget (USD)",
                value = metrics.budgetUsd.format(showCents = false),
                caption = "Accepted + negotiating",
                icon = Icons.Rounded.Payments,
                modifier = it,
            )
            MetricCard(
                label = "Total Budget (BRL)",
                value = metrics.budgetBrl.format(showCents = false),
                caption = "Accepted + negotiating",
                icon = Icons.Rounded.CurrencyExchange,
                modifier = it,
            )
        }
    }
}

@Composable
private fun MetricsRow(content: @Composable (Modifier) -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content(Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    caption: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(modifier, shape = HubShapes.Card, color = HubColors.Petrol, shadowElevation = 3.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    color = HubColors.OnDarkMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Icon(icon, contentDescription = null, tint = HubColors.Orange, modifier = Modifier.size(22.dp))
            }
            Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(caption, color = HubColors.OnDarkMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ConverterCard(usdToBrl: Double, onRateChange: (Double) -> Unit, modifier: Modifier = Modifier) {
    // O último campo digitado manda; o outro é sempre calculado.
    var source by rememberSaveable(stateSaver = enumSaver<Currency>()) { mutableStateOf(Currency.USD) }
    var amount by rememberSaveable { mutableStateOf("1000") }
    var rateText by rememberSaveable { mutableStateOf(formatRate(usdToBrl)) }
    val cents = parseCents(amount)

    HubCard(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Currency.entries.forEach { currency ->
                HubTextField(
                    value = when {
                        currency == source -> amount
                        cents == null -> ""
                        else -> Money(cents, source).convertTo(currency, usdToBrl).toInputText()
                    },
                    onValueChange = {
                        source = currency
                        amount = it
                    },
                    label = currency.code,
                    prefix = currency.symbol,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HubTextField(
            value = rateText,
            onValueChange = { text ->
                rateText = text
                parseRate(text)?.let(onRateChange)
            },
            label = "Exchange rate: 1 USD in R$",
            prefix = "R$",
            supportingText = "Used for every price in the app",
            error = if (parseRate(rateText) == null) "Enter a valid rate, for example 5.80" else null,
            keyboardType = KeyboardType.Decimal,
        )
    }
}
