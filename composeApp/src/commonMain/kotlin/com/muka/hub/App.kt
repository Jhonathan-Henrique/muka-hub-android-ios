package com.muka.hub

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muka.hub.state.AppGraph
import com.muka.hub.state.HubStore
import com.muka.hub.ui.HubActions
import com.muka.hub.ui.enumSaver
import com.muka.hub.ui.rememberHubActions
import com.muka.hub.ui.screens.BriefingsScreen
import com.muka.hub.ui.screens.ChatScreen
import com.muka.hub.ui.screens.CreatorDetailScreen
import com.muka.hub.ui.screens.CreatorFormScreen
import com.muka.hub.ui.screens.CreatorsScreen
import com.muka.hub.ui.screens.DashboardScreen
import com.muka.hub.ui.theme.HubColors
import com.muka.hub.ui.theme.HubTheme

private enum class Tab(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Rounded.Home),
    CREATORS("Creators", Icons.Rounded.Groups),
    BRIEFINGS("Briefings", Icons.Rounded.Description),
    CHAT("Team Chat", Icons.Rounded.Forum),
}

/** Telas que abrem por cima das abas. */
private sealed interface Route {
    data class Detail(val creatorId: String) : Route

    /** creatorId vazio = novo creator. */
    data class Form(val creatorId: String) : Route
}

private val routesSaver = listSaver<List<Route>, String>(
    save = { routes ->
        routes.map { route ->
            when (route) {
                is Route.Detail -> "detail:${route.creatorId}"
                is Route.Form -> "form:${route.creatorId}"
            }
        }
    },
    restore = { saved ->
        saved.map { text ->
            val id = text.substringAfter(':')
            if (text.startsWith("detail:")) Route.Detail(id) else Route.Form(id)
        }
    },
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(store: HubStore = AppGraph.store) {
    HubTheme {
        val snackbar = remember { SnackbarHostState() }
        val actions = rememberHubActions(snackbar)
        var tab by rememberSaveable(stateSaver = enumSaver<Tab>()) { mutableStateOf(Tab.DASHBOARD) }
        var routes by rememberSaveable(stateSaver = routesSaver) { mutableStateOf(emptyList<Route>()) }
        val screenStates = rememberSaveableStateHolder()

        fun open(route: Route) {
            // Ignora o segundo toque enquanto a tela já está abrindo.
            if (routes.lastOrNull() != route) routes = routes + route
        }

        fun back() {
            routes = routes.dropLast(1)
        }

        BackHandler(enabled = routes.isNotEmpty() || tab != Tab.DASHBOARD) {
            if (routes.isNotEmpty()) back() else tab = Tab.DASHBOARD
        }

        Box(Modifier.fillMaxSize().background(HubColors.Background)) {
            AnimatedContent(
                targetState = routes,
                contentKey = { it.lastOrNull() },
                transitionSpec = {
                    val direction = if (targetState.size > initialState.size) 1 else -1
                    (slideInHorizontally { it / 4 * direction } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 * direction } + fadeOut())
                },
            ) { current ->
                when (val route = current.lastOrNull()) {
                    null -> screenStates.SaveableStateProvider("tabs") {
                        TabsScreen(
                            store = store,
                            actions = actions,
                            tab = tab,
                            onTab = { tab = it },
                            onOpenCreator = { open(Route.Detail(it)) },
                            onAddCreator = { open(Route.Form("")) },
                        )
                    }

                    is Route.Detail -> CreatorDetailScreen(
                        store = store,
                        actions = actions,
                        creatorId = route.creatorId,
                        onBack = ::back,
                        onEdit = { open(Route.Form(route.creatorId)) },
                    )

                    is Route.Form -> CreatorFormScreen(
                        store = store,
                        creatorId = route.creatorId,
                        onBack = ::back,
                        onSaved = { message ->
                            back()
                            if (route.creatorId.isEmpty()) tab = Tab.CREATORS
                            actions.notify(message)
                        },
                    )
                }
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding()
                    .padding(bottom = if (routes.isEmpty()) 80.dp else 0.dp),
            )
        }
    }
}

@Composable
private fun TabsScreen(
    store: HubStore,
    actions: HubActions,
    tab: Tab,
    onTab: (Tab) -> Unit,
    onOpenCreator: (String) -> Unit,
    onAddCreator: () -> Unit,
) {
    val tabStates = rememberSaveableStateHolder()
    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Column(Modifier.fillMaxSize().imePadding()) {
        Box(Modifier.weight(1f)) {
            tabStates.SaveableStateProvider(tab.name) {
                when (tab) {
                    Tab.DASHBOARD -> DashboardScreen(store, onAddCreator)
                    Tab.CREATORS -> CreatorsScreen(store, onOpenCreator, onAddCreator)
                    Tab.BRIEFINGS -> BriefingsScreen(actions)
                    Tab.CHAT -> ChatScreen(store)
                }
            }
        }
        // Com o teclado aberto, a barra sai para dar espaço ao campo de texto.
        if (!isKeyboardOpen) HubNavigationBar(tab, onTab)
    }
}

@Composable
private fun HubNavigationBar(selected: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(containerColor = HubColors.Card) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = HubColors.Orange,
                    selectedTextColor = HubColors.Petrol,
                    indicatorColor = HubColors.Orange.copy(alpha = 0.14f),
                    unselectedIconColor = HubColors.InkMuted,
                    unselectedTextColor = HubColors.InkMuted,
                ),
            )
        }
    }
}
