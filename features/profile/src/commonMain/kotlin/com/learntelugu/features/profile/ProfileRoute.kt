package com.learntelugu.features.profile

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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
data object ProfileRoute

val profileModule = lazyModule { viewModelOf(::ProfileViewModel) }

fun NavGraphBuilder.profileScreen(onSignedOut: () -> Unit) {
    composable<ProfileRoute> {
        val viewModel = koinViewModel<ProfileViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val permissions = rememberPermissionsController()
        val scope = rememberCoroutineScope()
        var notificationsAllowed by remember { mutableStateOf(true) }
        var offerSystemSettings by remember { mutableStateOf(false) }

        // Re-check on every return, e.g. after the user changes it in system settings.
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            viewModel.refreshBadges()
            scope.launch { notificationsAllowed = permissions.isPermissionGranted(Permission.REMOTE_NOTIFICATION) }
        }
        ObserveAsEvents(viewModel.signedOut) { onSignedOut() }

        ProfileScreen(
            state = state,
            // On only when reminders are enabled and Android lets the app notify.
            remindersOn = state.settings.remindersEnabled && notificationsAllowed,
            onLanguageSelect = viewModel::onLanguageSelect,
            onLevelSelect = viewModel::onLevelSelect,
            onReminderChange = viewModel::onReminderChange,
            onVoiceSpeedSelect = viewModel::onVoiceSpeedSelect,
            onRemindersToggle = { on ->
                if (!on) {
                    viewModel.onRemindersChange(false)
                } else {
                    scope.launch {
                        when (permissions.request(Permission.REMOTE_NOTIFICATION)) {
                            PermissionResult.Granted -> {
                                notificationsAllowed = true
                                viewModel.onRemindersChange(true)
                            }
                            PermissionResult.DeniedAlways -> offerSystemSettings = true
                            PermissionResult.Denied -> Unit
                        }
                    }
                }
            },
            onSignOut = viewModel::onSignOut,
            onMessageShow = viewModel::onMessageShown,
        )

        if (offerSystemSettings) {
            AlertDialog(
                onDismissRequest = { offerSystemSettings = false },
                title = { Text("Turn on notifications") },
                text = { Text("Notifications are off for this app. Turn them on in Settings to get your daily reminder.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            offerSystemSettings = false
                            permissions.openAppSettings()
                        },
                    ) { Text("Open settings") }
                },
                dismissButton = { TextButton(onClick = { offerSystemSettings = false }) { Text("Not now") } },
            )
        }
    }
}
