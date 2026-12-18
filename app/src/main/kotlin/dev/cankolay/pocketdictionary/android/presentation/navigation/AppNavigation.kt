package dev.cankolay.pocketdictionary.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.view.about.AboutView
import dev.cankolay.pocketdictionary.android.presentation.view.home.HomeView
import dev.cankolay.pocketdictionary.android.presentation.view.result.ResultView
import dev.cankolay.pocketdictionary.android.presentation.view.search.SearchView

@Composable
fun AppNavigation() {
    val backStack = LocalNavBackStack.current
    val strategy = rememberSwipeDismissableSceneStrategy<NavKey>()

    NavDisplay(
        backStack = backStack,
        sceneStrategies = listOf(strategy),
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Route.Home> {
                HomeView()
            }

            entry<Route.Search> { route ->
                SearchView(
                    query = route.query,
                    direction = route.direction,
                )
            }

            entry<Route.Result> { route ->
                ResultView(
                    query = route.query,
                    direction = route.direction,
                )
            }

            entry<Route.About> {
                AboutView()
            }
        },
    )
}
