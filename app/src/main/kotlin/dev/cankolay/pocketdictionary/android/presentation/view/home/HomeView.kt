package dev.cankolay.pocketdictionary.android.presentation.view.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.CompactButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composable.DirectionText
import dev.cankolay.pocketdictionary.android.presentation.composable.SearchField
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

    ScreenScaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = contentPadding),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompactButton(
                    onClick = onToggleDirection,
                    modifier = Modifier.weight(weight = 1f),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) {
                    DirectionText(
                        direction = state.direction,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }

                CompactButton(
                    onClick = { backStack.add(element = Route.About) },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info_24),
                            contentDescription = stringResource(id = R.string.action_about_data),
                            modifier = Modifier.size(size = CompactButtonDefaults.SmallIconSize),
                        )
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(),
                )
            }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompactButton(
                    onClick = { submit(state.query) },
                    modifier = Modifier.weight(weight = 1f),
                    enabled = state.query.isNotBlank(),
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search_24),
                            contentDescription = stringResource(id = R.string.action_search),
                            modifier = Modifier.size(size = CompactButtonDefaults.SmallIconSize),
                        )
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(),
                )

                if (state.query.isNotEmpty()) {
                    CompactButton(
                        onClick = onClear,
                        modifier = Modifier.weight(weight = 1f),
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_delete_24),
                                contentDescription = stringResource(id = R.string.action_clear),
                                modifier = Modifier.size(size = CompactButtonDefaults.SmallIconSize),
                            )
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    )
                }
            }
        }
    }
}
