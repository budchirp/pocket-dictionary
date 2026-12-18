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
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Definition
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech
import dev.cankolay.pocketdictionary.android.domain.model.TranslationGroup
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.PartOfSpeechText
import dev.cankolay.pocketdictionary.android.presentation.composable.QueryHeader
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

    ScreenScaffold(scrollState = listState) { contentPadding ->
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
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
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
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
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
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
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

                else -> {
                    if (result.translations.isNotEmpty()) {
                        items(result.translations) { group ->
                            TranslationCard(
                                group = group,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec),
                            )
                        }
                    }

                    if (result.definitions.isNotEmpty()) {
                        item {
                            ListSubHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec),
                                label = {
                                    Text(text = stringResource(id = R.string.definitions_header))
                                },
                            )
                        }

                        items(result.definitions) { definition ->
                            DefinitionCard(
                                definition = definition,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationCard(
    group: TranslationGroup,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation,
) {
    EntryCard(
        partOfSpeech = group.partOfSpeech,
        text = group.words.joinToString(separator = ", "),
        modifier = modifier,
        transformation = transformation,
    )
}

@Composable
private fun DefinitionCard(
    definition: Definition,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation,
) {
    EntryCard(
        partOfSpeech = definition.partOfSpeech,
        text = definition.text,
        modifier = modifier,
        transformation = transformation,
    )
}

@Composable
private fun EntryCard(
    partOfSpeech: PartOfSpeech,
    text: String,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation,
) {
    DictionaryCard(
        modifier = modifier,
        transformation = transformation,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(space = 2.dp)) {
            PartOfSpeechText(
                partOfSpeech = partOfSpeech,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
