package dev.cankolay.pocketdictionary.android.presentation.view.home

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.LinearProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.presentation.composable.ErrorCard
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.viewmodel.home.HomeUiState

@Composable
internal fun PreparationContent(
    state: HomeUiState,
    onRetry: () -> Unit,
) {
    ScreenScaffold { contentPadding ->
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

                else -> SetupProgress(progress = state.progress)
            }
        }
    }
}

@Composable
private fun SetupProgress(progress: PreparationProgress?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        when (progress) {
            is PreparationProgress.Downloading -> DownloadProgress(progress = progress)
            PreparationProgress.Verifying -> {
                Text(
                    text = stringResource(id = R.string.dictionary_verifying_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                CircularProgressIndicator()
            }

            null -> {
                Text(
                    text = stringResource(id = R.string.dictionary_preparing_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun DownloadProgress(progress: PreparationProgress.Downloading) {
    val context = LocalContext.current
    val totalBytes = progress.totalBytes.coerceAtLeast(minimumValue = 1L)
    val fraction = (progress.downloadedBytes.toFloat() / totalBytes)
        .coerceIn(minimumValue = 0f, maximumValue = 1f)
    val percent = (fraction * 100f).toInt()
    val downloadedText = Formatter.formatShortFileSize(context, progress.downloadedBytes)
    val totalText = Formatter.formatShortFileSize(context, progress.totalBytes)

    Text(
        text = stringResource(id = R.string.dictionary_preparing_title),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
    )
    LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        text = stringResource(id = R.string.dictionary_downloading_progress, percent),
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(
        text = stringResource(id = R.string.dictionary_downloading_size, downloadedText, totalText),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
