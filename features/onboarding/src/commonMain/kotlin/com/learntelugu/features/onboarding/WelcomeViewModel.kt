package com.learntelugu.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.launch

internal class WelcomeViewModel(private val store: UserSettingsStore) : ViewModel() {
    fun onGetStarted() {
        viewModelScope.launch { store.setWelcomeSeen() }
    }
}
