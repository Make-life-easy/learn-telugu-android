package com.learntelugu.features.auth

/** What the Login screen shows: a spinner-like "Signing in…" state, or an error message. */
data class LoginUiState(val loading: Boolean = false, val error: String? = null)
