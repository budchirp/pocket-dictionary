package dev.cankolay.pocketdictionary.android.presentation.view.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.presentation.composable.DictionaryCard
import dev.cankolay.pocketdictionary.android.presentation.composable.withExtraBottomPadding

@Composable
fun AboutView() {
    val linkHandler = LocalUriHandler.current
    val licenseUrl = stringResource(id = R.string.attribution_license_url)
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
        ) {
            item {
                ListHeader(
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
                ) {
                    Text(text = stringResource(id = R.string.attribution_title))
                }
            }

            item {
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
                        text = stringResource(id = R.string.attribution_text),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item {
                Button(
                    onClick = { linkHandler.openUri(uri = licenseUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            padding = ButtonDefaults.minimumVerticalListContentPadding,
                        )
                        .transformedHeight(
                            scope = this,
                            transformationSpec = transformationSpec,
                        ),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                    transformation = SurfaceTransformation(spec = transformationSpec),
                ) {
                    Text(text = stringResource(id = R.string.attribution_license_label))
                }
            }
        }
    }
}
