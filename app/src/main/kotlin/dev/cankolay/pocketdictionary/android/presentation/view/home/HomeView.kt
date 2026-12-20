package dev.cankolay.pocketdictionary.android.presentation.view.home

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.ButtonGroupDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.SurfaceTransformation
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryScreen
import dev.cankolay.pocketdictionary.android.presentation.composable.DirectionText
import dev.cankolay.pocketdictionary.android.presentation.composable.IconActionButton
import dev.cankolay.pocketdictionary.android.presentation.composable.Input
import dev.cankolay.pocketdictionary.android.presentation.composable.itemModifier
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeUiState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeViewModel

@Composable
fun Home(
    model: HomeViewModel = hiltViewModel(),
) {
    val state by model.uiState.collectAsStateWithLifecycle()

    if (state.preparation.succeeded) {
        Content(
            state = state,
            change = model::setQuery,
            clear = model::clearQuery,
            toggle = model::toggleDirection,
        )
    } else {
        PreparationContent(
            state = state,
            onRetry = model::prepare,
        )
    }
}

@Composable
private fun Content(
    state: HomeUiState,
    change: (String) -> Unit,
    clear: () -> Unit,
    toggle: () -> Unit,
) {
    val stack = LocalNavBackStack.current
    val search = remember { MutableInteractionSource() }
    val remove = remember { MutableInteractionSource() }
    val info = remember { MutableInteractionSource() }
    val shapes = IconButtonDefaults.animatedShapes()

    DictionaryScreen(
        header = { modifier, transform ->
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                CompactButton(
                    onClick = toggle,
                    colors = ButtonDefaults.filledVariantButtonColors(),
                    transformation = transform,
                ) {
                    DirectionText(direction = state.direction)
                }
            }
        },
    ) { spec ->
        item {
            Input(
                query = state.query,
                hint = stringResource(
                    id = when (state.direction) {
                        Direction.EN_TO_TR -> R.string.search_hint_en_to_tr
                        Direction.TR_TO_EN -> R.string.search_hint_tr_to_en
                    },
                ),
                direction = state.direction,
                change = change,
                modifier = itemModifier(
                    transformationSpec = spec,
                    padding = ButtonDefaults.minimumVerticalListContentPadding,
                ),
                transform = SurfaceTransformation(spec),
            )
        }

        item {
            ButtonGroup(
                modifier = itemModifier(
                    transformationSpec = spec,
                    padding = ButtonGroupDefaults.minimumVerticalListContentPadding,
                ),
                transformation = SurfaceTransformation(spec),
            ) {
                IconActionButton(
                    icon = Icons.Default.Delete,
                    contentDescription = stringResource(id = R.string.action_clear),
                    onClick = clear,
                    interactionSource = remove,
                    shapes = shapes,
                    enabled = state.query.isNotEmpty(),
                )

                IconActionButton(
                    icon = Icons.Default.Search,
                    contentDescription = stringResource(id = R.string.action_search),
                    onClick = {
                        val query = state.query.trim()
                        if (query.isNotEmpty()) {
                            stack.add(Route.Search(query, state.direction))
                        }
                    },
                    interactionSource = search,
                    shapes = shapes,
                    enabled = state.query.isNotBlank(),
                    filled = true,
                )

                IconActionButton(
                    icon = Icons.Default.Info,
                    contentDescription = stringResource(id = R.string.action_about_data),
                    onClick = { stack.add(Route.About) },
                    interactionSource = info,
                    shapes = shapes,
                )
            }
        }
    }
}
