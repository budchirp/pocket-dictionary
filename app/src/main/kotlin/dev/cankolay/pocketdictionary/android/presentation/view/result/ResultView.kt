package dev.cankolay.pocketdictionary.android.presentation.view.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryEntry
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryScreen
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.LoadingIndicator
import dev.cankolay.pocketdictionary.android.presentation.composable.NoResultsCard
import dev.cankolay.pocketdictionary.android.presentation.composable.PartOfSpeechText
import dev.cankolay.pocketdictionary.android.presentation.composable.QueryHeader
import dev.cankolay.pocketdictionary.android.presentation.composable.itemModifier
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.result.ResultUiState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.result.ResultViewModel

@Composable
fun ResultView(
    query: String,
    direction: Direction,
    viewModel: ResultViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = query, key2 = direction) {
        viewModel.initialize(query = query, direction = direction)
    }

    ResultContent(
        state = state,
        onRetry = viewModel::load,
    )
}

@Composable
internal fun ResultContent(
    state: ResultUiState,
    onRetry: () -> Unit,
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
        val result = state.result
        val load = state.load

        when {
            load is OperationState.Failure -> item {
                ErrorCard(
                    error = load.error,
                    onRetry = onRetry,
                    modifier = itemModifier(transformationSpec = spec),
                    transformation = SurfaceTransformation(spec = spec),
                )
            }

            result == null -> item {
                LoadingIndicator(
                    modifier = itemModifier(transformationSpec = spec),
                )
            }

            result.isEmpty -> item {
                NoResultsCard(
                    query = result.query,
                    modifier = itemModifier(transformationSpec = spec),
                    transformation = SurfaceTransformation(spec = spec),
                )
            }

            else -> items(items = result.entries) { entry ->
                EntryCard(
                    entry = entry,
                    modifier = itemModifier(transformationSpec = spec),
                    transformation = SurfaceTransformation(spec = spec),
                )
            }
        }
    }
}

@Composable
private fun EntryCard(
    entry: DictionaryEntry,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation,
) {
    DictionaryCard(
        modifier = modifier,
        transformation = transformation,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(space = 4.dp)) {
            PartOfSpeechText(
                partOfSpeech = entry.partOfSpeech,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = entry.text,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
