package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScreenScaffoldDefaults
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

@Composable
fun DictionaryScreen(
    header: @Composable (Modifier, SurfaceTransformation) -> Unit,
    contentPadding: PaddingValues = ScreenScaffoldDefaults.contentPadding.withExtraBottomPadding(),
    content: TransformingLazyColumnScope.(TransformationSpec) -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = contentPadding,
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                header(
                    itemModifier(
                        transformationSpec = transformationSpec,
                        padding = ListHeaderDefaults.minimumTopListContentPadding,
                    ),
                    SurfaceTransformation(spec = transformationSpec),
                )
            }

            content(transformationSpec)
        }
    }
}

@Composable
fun TransformingLazyColumnItemScope.itemModifier(
    transformationSpec: TransformationSpec,
    padding: Dp = CardDefaults.minimumVerticalListContentPadding,
): Modifier =
    Modifier
        .fillMaxWidth()
        .animateItem()
        .minimumVerticalContentPadding(padding = padding)
        .transformedHeight(
            scope = this,
            transformationSpec = transformationSpec,
        )
