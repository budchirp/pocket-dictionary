package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R

@Composable
fun NoResultsCard(
    query: String,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation? = null,
) {
    DictionaryCard(
        modifier = modifier,
        transformation = transformation,
    ) {
        Text(
            text = stringResource(id = R.string.search_no_results, query),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
