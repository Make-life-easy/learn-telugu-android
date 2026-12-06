package com.learntelugu.features.splash

import androidx.compose.animation.EnterTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.lazyModule

@Serializable
data object SplashRoute

val splashModule = lazyModule { viewModelOf(::SplashViewModel) }

fun NavGraphBuilder.splashScreen(onFinish: (SplashDestination) -> Unit) {
    // No fade-in: the system splash and App()'s loading state already show this screen's blue.
    composable<SplashRoute>(enterTransition = { EnterTransition.None }) {
        val viewModel = koinViewModel<SplashViewModel>()
        val destination by viewModel.destination.collectAsStateWithLifecycle()
        LaunchedEffect(destination) { destination?.let(onFinish) }
        SplashScreen()
    }
}
