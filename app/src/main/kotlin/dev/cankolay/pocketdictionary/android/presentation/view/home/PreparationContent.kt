package dev.cankolay.pocketdictionary.android.presentation.view.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CircularProgressIndicatorDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.composable.withExtraBottomPadding
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeUiState

@Composable
internal fun PreparationContent(
    state: HomeUiState,
    onRetry: () -> Unit,
) {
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
                    onRetry = onRetry,
                )

                else -> {
                    val progress = state.progress
                    if (progress is PreparationProgress.Downloading) {
                        val totalBytes = progress.totalBytes.coerceAtLeast(minimumValue = 1L)
                        val fraction = (progress.downloadedBytes.toFloat() / totalBytes)
                            .coerceIn(minimumValue = 0f, maximumValue = 1f)
                        val percent = (fraction * 100f).toInt()

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(all = CircularProgressIndicatorDefaults.FullScreenPadding),
                        ) {
                            CircularProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier.fillMaxSize(),
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.dictionary_downloading_progress,
                                    percent,
                                ),
                                modifier = Modifier.align(alignment = Alignment.Center),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    id = when (progress) {
                                        PreparationProgress.Verifying -> R.string.dictionary_verifying_title
                                        else -> R.string.dictionary_preparing_title
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
