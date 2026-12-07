package com.muslimlokal.tilawah.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable data object StartupRoute

@Serializable data object HomeRoute

@Serializable data object SurahListRoute

@Serializable data class ReaderRoute(
    val surah: Int,
)

@Serializable data object SearchRoute

@Serializable data object BookmarksRoute

@Serializable data object SettingsRoute

@Serializable data object AboutRoute

@Serializable data object QuranDebugRoute
