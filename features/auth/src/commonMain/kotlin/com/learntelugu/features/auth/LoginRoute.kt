package com.learntelugu.features.auth

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.learntelugu.core.ui.effect.ObserveAsEvents
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.lazyModule

@Serializable
data object LoginRoute

val authModule = lazyModule {
    factory<SessionApi> { KtorSessionApi(get()) }
    viewModelOf(::LoginViewModel)
}

fun NavGraphBuilder.loginScreen(onSignedIn: (LoginDestination) -> Unit) {
    composable<LoginRoute> {
        val viewModel = koinViewModel<LoginViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        ObserveAsEvents(viewModel.events, onEvent = onSignedIn)
        LoginScreen(state = state, onContinueWithGoogle = viewModel::onContinueWithGoogle)
    }
}
