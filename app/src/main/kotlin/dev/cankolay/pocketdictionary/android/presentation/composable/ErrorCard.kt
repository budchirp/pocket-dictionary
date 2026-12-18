package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError

@Composable
fun ErrorCard(
    error: DictionaryError,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    transformation: SurfaceTransformation? = null,
) {
    val message = when (error) {
        DictionaryError.NETWORK -> stringResource(id = R.string.error_network)
        DictionaryError.INTEGRITY -> stringResource(id = R.string.error_integrity)
        DictionaryError.STORAGE -> stringResource(id = R.string.error_storage)
        DictionaryError.DATABASE -> stringResource(id = R.string.error_database)
        DictionaryError.UNKNOWN -> stringResource(id = R.string.error_unknown)
    }

    DictionaryCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        transformation = transformation,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(space = 8.dp)) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )

            if (onRetry != null) {
                CompactButton(
                    onClick = onRetry,
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) {
                    Text(text = stringResource(id = R.string.action_retry))
                }
            }
        }
    }
}
