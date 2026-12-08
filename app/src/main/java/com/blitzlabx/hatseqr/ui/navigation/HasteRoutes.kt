package com.blitzlabx.hatseqr.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object OnboardingRoute

@Serializable
data object ScanRoute

@Serializable
data class ResultRoute(
    val rawValue: String,
    val fromHistory: Boolean = false,
    val recordId: Long = 0L
)

@Serializable
data object HistoryRoute

@Serializable
data object SettingsRoute
