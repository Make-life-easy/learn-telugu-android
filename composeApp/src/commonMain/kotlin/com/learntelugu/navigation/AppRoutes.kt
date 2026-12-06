package com.learntelugu.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe routes for app-level screens. Feature modules declare their own `@Serializable` routes
 * plus a `NavGraphBuilder.xxxScreen()` extension that AppNavHost calls.
 */

/** The signed-in app: the bottom bar and its tabs ([MainScreen]). */
@Serializable
data object MainRoute

// Tabs inside MainScreen. Progress and Profile routes come from their feature modules.
@Serializable
data object HomeTab

@Serializable
data object TutorTab
