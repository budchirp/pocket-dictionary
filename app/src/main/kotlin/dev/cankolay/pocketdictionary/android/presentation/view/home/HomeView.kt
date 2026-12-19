package dev.cankolay.pocketdictionary.android.presentation.view.home

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.touchTargetAwareSize
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composable.DirectionText
import dev.cankolay.pocketdictionary.android.presentation.composable.SearchField
import dev.cankolay.pocketdictionary.android.presentation.composable.withExtraBottomPadding
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeUiState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeViewModel

@Composable
fun HomeView(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.preparation.succeeded) {
        HomeContent(
            state = state,
            onQueryChange = viewModel::setQuery,
            onClear = viewModel::clearQuery,
            onToggleDirection = viewModel::toggleDirection,
        )
    } else {
        PreparationContent(
            state = state,
            onRetry = viewModel::prepare,
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onToggleDirection: () -> Unit,
) {
    val backStack = LocalNavBackStack.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val searchInteraction = remember { MutableInteractionSource() }
    val clearInteraction = remember { MutableInteractionSource() }
    val aboutInteraction = remember { MutableInteractionSource() }
    val iconButtonShapes = IconButtonDefaults.animatedShapes()

    val submit: (String) -> Unit = { submittedText ->
        val query = submittedText.trim()
        if (query.isNotEmpty()) {
            keyboardController?.hide()
            focusManager.clearFocus()
            backStack.add(
                element = Route.Search(
                    query = query,
                    direction = state.direction,
                )
            )
        }
    }

    ScreenScaffold(
        contentPadding = ScreenScaffoldDefaults.contentPadding.withExtraBottomPadding(),
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = contentPadding),
            verticalArrangement = Arrangement.spacedBy(
                space = 12.dp,
                alignment = Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompactButton(
                onClick = onToggleDirection,
                colors = ButtonDefaults.filledVariantButtonColors(),
            ) {
                DirectionText(direction = state.direction)
            }

            Column(verticalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                SearchField(
                    query = state.query,
                    hint = stringResource(
                        id = when (state.direction) {
                            Direction.EN_TO_TR -> R.string.search_hint_en_to_tr
                            Direction.TR_TO_EN -> R.string.search_hint_tr_to_en
                        }
                    ),
                    onQueryChange = onQueryChange,
                    onSearch = submit,
                    modifier = Modifier.fillMaxWidth(),
                )

                ButtonGroup(
                    modifier = Modifier.fillMaxWidth(),
                    spacing = 8.dp
                ) {
                    FilledIconButton(
                        onClick = { submit(state.query) },
                        modifier = Modifier
                            .weight(weight = 1f)
                            .animateWidth(interactionSource = searchInteraction)
                            .touchTargetAwareSize(size = IconButtonDefaults.SmallButtonSize),
                        enabled = state.query.isNotBlank(),
                        shapes = iconButtonShapes,
                        interactionSource = searchInteraction,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(id = R.string.action_search),
                            modifier = Modifier.size(size = IconButtonDefaults.SmallIconSize),
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onClear,
                        modifier = Modifier
                            .weight(weight = 1f)
                            .animateWidth(interactionSource = clearInteraction)
                            .touchTargetAwareSize(size = IconButtonDefaults.SmallButtonSize),
                        enabled = state.query.isNotEmpty(),
                        shapes = iconButtonShapes,
                        interactionSource = clearInteraction,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(id = R.string.action_clear),
                            modifier = Modifier.size(size = IconButtonDefaults.SmallIconSize),
                        )
                    }

                    FilledTonalIconButton(
                        onClick = { backStack.add(element = Route.About) },
                        modifier = Modifier
                            .weight(weight = 1f)
                            .animateWidth(interactionSource = aboutInteraction)
                            .touchTargetAwareSize(size = IconButtonDefaults.SmallButtonSize),
                        shapes = iconButtonShapes,
                        interactionSource = aboutInteraction,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = stringResource(id = R.string.action_about_data),
                            modifier = Modifier.size(size = IconButtonDefaults.SmallIconSize),
                        )
                    }
                }
            }
        }
    }
}
