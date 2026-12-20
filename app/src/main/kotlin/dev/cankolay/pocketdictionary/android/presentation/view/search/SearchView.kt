package dev.cankolay.pocketdictionary.android.presentation.view.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.WordMatch
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryScreen
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.LoadingIndicator
import dev.cankolay.pocketdictionary.android.presentation.composable.NoResultsCard
import dev.cankolay.pocketdictionary.android.presentation.composable.QueryHeader
import dev.cankolay.pocketdictionary.android.presentation.composable.itemModifier
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.search.SearchUiState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.search.SearchViewModel

@Composable
fun SearchView(
    query: String,
    direction: Direction,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = query, key2 = direction) {
        viewModel.initialize(query = query, direction = direction)
    }

    val backStack = LocalNavBackStack.current

    SearchContent(
        state = state,
        onRetry = viewModel::load,
        onMatchClick = { match ->
            backStack.add(
                Route.Result(
                    query = match.word,
                    direction = state.direction,
                ),
            )
        },
    )
}

@Composable
internal fun SearchContent(
    state: SearchUiState,
    onRetry: () -> Unit,
    onMatchClick: (WordMatch) -> Unit,
) {
    DictionaryScreen(
        header = { modifier, transformation ->
            QueryHeader(
                query = state.query,
                direction = state.direction,
                modifier = modifier,
                transformation = transformation,
            )
        },
    ) { spec ->
        when (val load = state.load) {
            is OperationState.Failure -> item {
                ErrorCard(
                    error = load.error,
                    onRetry = onRetry,
                    modifier = itemModifier(transformationSpec = spec),
                    transformation = SurfaceTransformation(spec = spec),
                )
            }

            OperationState.Success -> if (state.matches.isEmpty()) {
                item {
                    NoResultsCard(
                        query = state.query,
                        modifier = itemModifier(transformationSpec = spec),
                        transformation = SurfaceTransformation(spec = spec),
                    )
                }
            } else {
                items(items = state.matches) { match ->
                    MatchCard(
                        match = match,
                        modifier = itemModifier(transformationSpec = spec),
                        transformation = SurfaceTransformation(spec = spec),
                        onClick = { onMatchClick(match) },
                    )
                }
            }

            else -> item {
                LoadingIndicator(
                    modifier = itemModifier(transformationSpec = spec),
                )
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: WordMatch,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation,
    onClick: () -> Unit,
) {
    DictionaryCard(
        modifier = modifier,
        onClick = onClick,
        transformation = transformation,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(space = 4.dp)) {
            Text(
                text = match.word,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = match.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
