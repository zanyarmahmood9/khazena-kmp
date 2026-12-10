package com.khazena.khazena.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaTabBar
import com.khazena.khazena.core.designsystem.component.TabBarItem
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal class ShellTab(
    val route: Any,
    val label: StringResource,
    val icon: DrawableResource,
    val selectedIcon: DrawableResource = icon,
)

private const val SELECTED_TAB = "selectedTab"
private const val REQUESTED_TAB = "requestedTab"
private const val ICONS_ENTERED = "iconsEntered"

/** Asks the shell behind a pushed page to show [index] when the user comes back to it. */
internal fun SavedStateHandle.requestTab(index: Int) {
    this[REQUESTED_TAB] = index
}

@Composable
internal fun TabShell(
    tabs: List<ShellTab>,
    savedStateHandle: SavedStateHandle,
    actionIcon: DrawableResource,
    actionLabel: String,
    onAction: () -> Unit,
    actionEnabled: Boolean = true,
    switchedIn: Boolean = false,
    graph: NavGraphBuilder.(selectTab: (Int) -> Unit) -> Unit,
) {
    val tabNavController = rememberNavController()
    val selectTab: (Int) -> Unit = { index ->
        tabNavController.navigate(tabs[index].route) {
            popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    // The language switch rebuilds the tree; return to the tab the user was on. Coming back from a pushed page the tab
    // nav state is already restored, and re-selecting would rebuild the tab mid-transition.
    val restoredTab = remember { savedStateHandle.get<Int>(SELECTED_TAB) ?: 0 }
    LaunchedEffect(Unit) {
        val showing = tabNavController.currentDestination?.hasRoute(tabs[restoredTab].route::class) == true
        if (restoredTab != 0 && !showing) selectTab(restoredTab)
    }
    // Only the first show after a side switch animates the icons, not every return from a pushed page.
    val iconsEnter = remember { switchedIn && savedStateHandle.get<Boolean>(ICONS_ENTERED) != true }
    LaunchedEffect(Unit) { if (switchedIn) savedStateHandle[ICONS_ENTERED] = true }
    val entry by tabNavController.currentBackStackEntryAsState()
    val selected = tabs.indexOfFirst { tab -> entry?.destination?.hasRoute(tab.route::class) == true }.coerceAtLeast(0)
    LaunchedEffect(selected) { savedStateHandle[SELECTED_TAB] = selected }
    // selectTab is single-top, and `selected` reads 0 before the tab nav restores, so don't compare against it.
    LaunchedEffect(Unit) { savedStateHandle.remove<Int>(REQUESTED_TAB)?.let(selectTab) }

    Box(Modifier.fillMaxSize().background(KhazenaTheme.colors.surfaceBackground)) {
        NavHost(
            navController = tabNavController,
            startDestination = tabs.first().route,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            predictivePopEnterTransition = { EnterTransition.None },
            predictivePopExitTransition = { ExitTransition.None },
            builder = { graph(selectTab) },
        )
        KhazenaTabBar(
            items = tabs.map { TabBarItem(stringResource(it.label), it.icon, it.selectedIcon) },
            selectedIndex = selected,
            onSelect = selectTab,
            actionIcon = actionIcon,
            actionLabel = actionLabel,
            onAction = onAction,
            actionEnabled = actionEnabled,
            iconsEnter = iconsEnter,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
