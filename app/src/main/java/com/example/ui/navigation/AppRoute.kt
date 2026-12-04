package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object CheckIn : AppRoute
    @Serializable data object Meals : AppRoute
    @Serializable data object Dashboard : AppRoute
    @Serializable data object Students : AppRoute
    @Serializable data object Classes : AppRoute
    @Serializable data object History : AppRoute
    @Serializable data object Statistics : AppRoute
    @Serializable data object Settings : AppRoute
    @Serializable data object TvDisplay : AppRoute
}
