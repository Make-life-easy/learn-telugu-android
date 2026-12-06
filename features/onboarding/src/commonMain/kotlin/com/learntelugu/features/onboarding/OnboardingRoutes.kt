package com.learntelugu.features.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.learntelugu.core.ui.effect.ObserveAsEvents
import com.learntelugu.core.ui.permission.PermissionResult
import com.learntelugu.core.ui.permission.rememberPermissionsController
import com.learntelugu.core.ui.permission.request
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.notifications.REMOTE_NOTIFICATION
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.lazyModule

@Serializable
data object WelcomeRoute

@Serializable
data object SetupRoute

val onboardingModule = lazyModule {
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::SetupViewModel)
}

fun NavGraphBuilder.welcomeScreen(onGetStarted: () -> Unit) {
    composable<WelcomeRoute> {
        val viewModel = koinViewModel<WelcomeViewModel>()
        WelcomeScreen(
            onGetStartedClick = {
                viewModel.onGetStarted()
                onGetStarted()
            },
        )
    }
}

fun NavGraphBuilder.setupScreen(onDone: () -> Unit) {
    composable<SetupRoute> {
        val viewModel = koinViewModel<SetupViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val permissions = rememberPermissionsController()
        val scope = rememberCoroutineScope()
        ObserveAsEvents(viewModel.done) { onDone() }
        SetupScreen(
            settings = state.settings,
            saving = state.saving,
            error = state.error,
            onLanguageSelect = viewModel::onLanguageSelect,
            onLevelSelect = viewModel::onLevelSelect,
            onReminderChange = viewModel::onReminderChange,
            onStartLearning = {
                // The daily reminder needs notifications (Android 13+). Setup finishes whatever the answer.
                scope.launch {
                    val allowed = permissions.request(Permission.REMOTE_NOTIFICATION) == PermissionResult.Granted
                    viewModel.onStartLearning(notificationsAllowed = allowed)
                }
            },
        )
    }
}
