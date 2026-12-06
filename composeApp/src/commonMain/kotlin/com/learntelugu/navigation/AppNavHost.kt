package com.learntelugu.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.learntelugu.features.auth.LoginDestination
import com.learntelugu.features.auth.LoginRoute
import com.learntelugu.features.auth.loginScreen
import com.learntelugu.features.onboarding.SetupRoute
import com.learntelugu.features.onboarding.WelcomeRoute
import com.learntelugu.features.onboarding.setupScreen
import com.learntelugu.features.onboarding.welcomeScreen
import com.learntelugu.features.splash.SplashDestination
import com.learntelugu.features.splash.SplashRoute
import com.learntelugu.features.splash.splashScreen
import com.learntelugu.home.HomePlaceholderScreen

/**
 * First run: Splash → Welcome → Login → Setup → Home. Later launches: Splash → Home.
 * Screens only report what happened; this graph decides where to go next.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = SplashRoute, modifier = modifier) {
        splashScreen(
            onFinish = { destination ->
                val route: Any = when (destination) {
                    SplashDestination.Welcome -> WelcomeRoute
                    SplashDestination.Login -> LoginRoute
                    SplashDestination.Setup -> SetupRoute
                    SplashDestination.Home -> HomeRoute
                }
                navController.navigateClearingBackStack(route)
            },
        )
        welcomeScreen(onGetStarted = { navController.navigate(LoginRoute) })
        loginScreen(
            onSignedIn = { destination ->
                val route: Any = when (destination) {
                    LoginDestination.Setup -> SetupRoute
                    LoginDestination.Home -> HomeRoute
                }
                navController.navigateClearingBackStack(route)
            },
        )
        setupScreen(onDone = { navController.navigateClearingBackStack(HomeRoute) })
        composable<HomeRoute> { HomePlaceholderScreen() }
    }
}

/** Opens [route] as the only screen, so Back leaves the app instead of returning to the previous step. */
private fun NavHostController.navigateClearingBackStack(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
