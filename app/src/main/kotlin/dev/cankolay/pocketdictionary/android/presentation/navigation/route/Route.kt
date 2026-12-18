package dev.cankolay.pocketdictionary.android.presentation.navigation.route

import androidx.navigation3.runtime.NavKey
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    @Serializable
    data class Search(
        val query: String,
        val direction: Direction,
    ) : Route

    @Serializable
    data class Result(
        val query: String,
        val direction: Direction,
    ) : Route

    @Serializable
    data object About : Route
}
