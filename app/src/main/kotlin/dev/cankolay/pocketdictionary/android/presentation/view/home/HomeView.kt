package dev.cankolay.pocketdictionary.android.presentation.view.home

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.presentation.composable.DirectionText
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.IconActionButton
import dev.cankolay.pocketdictionary.android.presentation.composable.Input
import dev.cankolay.pocketdictionary.android.presentation.composable.withExtraBottomPadding
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeViewModel

@Composable
fun Home(
    model: HomeViewModel = hiltViewModel(),
) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val stack = LocalNavBackStack.current

    if (!state.preparation.succeeded) {
        ScreenScaffold(
            contentPadding = ScreenScaffoldDefaults.contentPadding.withExtraBottomPadding(),
        ) { contentPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = contentPadding),
                contentAlignment = Alignment.Center,
            ) {
                when (val preparation = state.preparation) {
                    is OperationState.Failure -> ErrorCard(
                        error = preparation.error,
                        onRetry = model::prepare,
                    )

                    else -> {
                        val progress = state.progress

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
                        ) {
                            if (progress is PreparationProgress.Downloading) {
                                val total = progress.totalBytes.coerceAtLeast(minimumValue = 1L)
                                val percent = (progress.downloadedBytes.toFloat() / total)
                                    .coerceIn(minimumValue = 0f, maximumValue = 1f)
                                    .times(100f)
                                    .toInt()
                                Text(
                                    text = stringResource(
                                        id = R.string.dictionary_downloading_progress,
                                        percent,
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                            } else {
                                Text(
                                    text = stringResource(
                                        id = when (progress) {
                                            PreparationProgress.Verifying -> R.string.dictionary_verifying_title
                                            else -> R.string.dictionary_preparing_title
                                        },
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }

        return
    }

    val clearSource = remember { MutableInteractionSource() }
    val searchSource = remember { MutableInteractionSource() }
    val infoSource = remember { MutableInteractionSource() }
    val shapes = IconButtonDefaults.animatedShapes()

    ScreenScaffold(
        contentPadding = ScreenScaffoldDefaults.contentPadding.withExtraBottomPadding(),
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = contentPadding),
            verticalArrangement = Arrangement.spacedBy(
                space = 12.dp,
                alignment = Alignment.CenterVertically,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompactButton(
                onClick = model::toggleDirection,
                colors = ButtonDefaults.filledVariantButtonColors(),
            ) {
                DirectionText(direction = state.direction)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(space = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Input(
                    query = state.query,
                    hint = stringResource(
                        id = when (state.direction) {
                            Direction.EN_TO_TR -> R.string.search_hint_en_to_tr
                            Direction.TR_TO_EN -> R.string.search_hint_tr_to_en
                        },
                    ),
                    direction = state.direction,
                    change = model::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                )

                ButtonGroup(
                    modifier = Modifier.fillMaxWidth(),
                    spacing = 8.dp,
                ) {
                    IconActionButton(
                        icon = Icons.Default.Delete,
                        contentDescription = stringResource(id = R.string.action_clear),
                        onClick = model::clearQuery,
                        interactionSource = clearSource,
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
                        interactionSource = searchSource,
                        shapes = shapes,
                        enabled = state.query.isNotBlank(),
                        filled = true,
                    )

                    IconActionButton(
                        icon = Icons.Default.Info,
                        contentDescription = stringResource(id = R.string.action_about_data),
                        onClick = { stack.add(Route.About) },
                        interactionSource = infoSource,
                        shapes = shapes,
                    )
                }
            }
        }
    }
}