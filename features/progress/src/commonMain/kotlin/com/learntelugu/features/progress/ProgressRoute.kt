package com.learntelugu.features.progress

import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.lazyModule

@Serializable
data object ProgressRoute

val progressScreenModule = lazyModule { viewModelOf(::ProgressViewModel) }

fun NavGraphBuilder.progressScreen() {
    composable<ProgressRoute> {
        val viewModel = koinViewModel<ProgressViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        // Reload whenever the tab is shown, so numbers are fresh after a lesson.
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
        ProgressScreen(state = state, onRetry = viewModel::refresh)
    }
}
