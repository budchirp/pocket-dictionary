package dev.cankolay.pocketdictionary.android.presentation

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import dev.cankolay.pocketdictionary.android.presentation.composition.ProvideNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.AppNavigation
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.theme.AppTheme

@Composable
fun AppUI() {
    AppTheme {
        AppScaffold {
            ProvideNavBackStack(startRoute = Route.Home) {
                AppNavigation()
            }
        }
    }
}
