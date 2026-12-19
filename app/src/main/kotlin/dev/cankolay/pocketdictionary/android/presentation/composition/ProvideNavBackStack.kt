package dev.cankolay.pocketdictionary.android.presentation.composition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route

val LocalNavBackStack = staticCompositionLocalOf<NavBackStack<NavKey>> { error("Not provided") }

@Composable
fun ProvideNavBackStack(content: @Composable () -> Unit) {
    val navBackStack = rememberNavBackStack(elements = arrayOf<NavKey>(Route.Home))

    CompositionLocalProvider(value = LocalNavBackStack provides navBackStack) {
        content()
    }
}
