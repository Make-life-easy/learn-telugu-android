package com.learntelugu.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.learntelugu.core.designsystem.component.AppBottomBar
import com.learntelugu.core.designsystem.component.BottomBarItem
import com.learntelugu.core.designsystem.component.EmptyView
import com.learntelugu.core.designsystem.icon.AppIcons
import com.learntelugu.features.profile.ProfileRoute
import com.learntelugu.features.progress.ProgressRoute
import com.learntelugu.features.progress.progressScreen
import com.learntelugu.features.profile.profileScreen
import com.learntelugu.home.HomePlaceholderScreen
import kotlin.reflect.KClass

private class Tab(val route: Any, val routeClass: KClass<*>, val item: BottomBarItem)

private val Tabs = listOf(
    Tab(HomeTab, HomeTab::class, BottomBarItem("Home") { AppIcons.Home }),
    Tab(ProgressRoute, ProgressRoute::class, BottomBarItem("Progress") { AppIcons.Progress }),
    Tab(TutorTab, TutorTab::class, BottomBarItem("Tutor") { AppIcons.Tutor }),
    Tab(ProfileRoute, ProfileRoute::class, BottomBarItem("Profile") { AppIcons.Person }),
)

/**
 * The signed-in app: four tabs with their own back stack. Back on another tab returns to Home;
 * Back on Home leaves the app.
 */
@Composable
fun MainScreen(
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    tabsNavController: NavHostController = rememberNavController(),
) {
    val backStackEntry by tabsNavController.currentBackStackEntryAsState()
    val selected = Tabs.indexOfFirst { tab -> backStackEntry?.destination?.hasRoute(tab.routeClass) == true }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AppBottomBar(
                items = Tabs.map { it.item },
                selectedIndex = selected.coerceAtLeast(0),
                onSelect = { index -> tabsNavController.openTab(Tabs[index].route) },
            )
        },
    ) { padding ->
        NavHost(
            navController = tabsNavController,
            startDestination = HomeTab,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable<HomeTab> { HomePlaceholderScreen() }
            progressScreen()
            composable<TutorTab> { EmptyView(title = "AI tutor", subtitle = "Coming soon") }
            profileScreen(onSignedOut = onSignedOut)
        }
    }
}

/** Standard tab switching: keeps each tab's state and never stacks the same tab twice. */
private fun NavHostController.openTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
