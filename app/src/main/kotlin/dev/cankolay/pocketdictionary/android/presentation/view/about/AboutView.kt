package dev.cankolay.pocketdictionary.android.presentation.view.about

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryScreen
import dev.cankolay.pocketdictionary.android.presentation.composable.itemModifier

@Composable
fun AboutView() {
    DictionaryScreen(
        header = { modifier, transformation ->
            ListHeader(
                modifier = modifier,
                transformation = transformation,
            ) {
                Text(text = stringResource(id = R.string.attribution_title))
            }
        },
    ) { spec ->
        item {
            DictionaryCard(
                modifier = itemModifier(transformationSpec = spec),
                transformation = SurfaceTransformation(spec = spec),
            ) {
                Text(
                    text = stringResource(id = R.string.attribution_text),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item {
            DictionaryCard(
                modifier = itemModifier(transformationSpec = spec),
                transformation = SurfaceTransformation(spec = spec),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.attribution_license_label),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
