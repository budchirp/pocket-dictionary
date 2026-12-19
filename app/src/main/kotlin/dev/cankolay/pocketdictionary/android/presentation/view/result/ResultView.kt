package dev.cankolay.pocketdictionary.android.presentation.view.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryEntry
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.PartOfSpeechText
import dev.cankolay.pocketdictionary.android.presentation.composable.QueryHeader
import dev.cankolay.pocketdictionary.android.presentation.composable.withExtraBottomPadding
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
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = ScreenScaffoldDefaults.contentPadding.withExtraBottomPadding(),
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                QueryHeader(
                    query = state.query,
                    direction = state.direction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            padding = ListHeaderDefaults.minimumTopListContentPadding,
                        )
                        .transformedHeight(
                            scope = this,
                            transformationSpec = transformationSpec,
                        ),
                    transformation = SurfaceTransformation(spec = transformationSpec),
                )
            }

            val result = state.result
            val load = state.load

            when {
                load is OperationState.Failure -> item {
                    ErrorCard(
                        error = load.error,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumVerticalContentPadding(
                                padding = CardDefaults.minimumVerticalListContentPadding,
                            )
                            .transformedHeight(
                                scope = this,
                                transformationSpec = transformationSpec,
                            ),
                        transformation = SurfaceTransformation(spec = transformationSpec),
                    )
                }

                result == null -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                result.isEmpty -> item {
                    DictionaryCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumVerticalContentPadding(
                                padding = CardDefaults.minimumVerticalListContentPadding,
                            )
                            .transformedHeight(
                                scope = this,
                                transformationSpec = transformationSpec,
                            ),
                        transformation = SurfaceTransformation(spec = transformationSpec),
                    ) {
                        Text(
                            text = stringResource(
                                id = R.string.search_no_results,
                                result.query,
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }

                else -> items(items = result.entries) { entry ->
                    EntryCard(
                        entry = entry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumVerticalContentPadding(
                                padding = CardDefaults.minimumVerticalListContentPadding,
                            )
                            .transformedHeight(
                                scope = this,
                                transformationSpec = transformationSpec,
                            ),
                        transformation = SurfaceTransformation(spec = transformationSpec),
                    )
                }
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
