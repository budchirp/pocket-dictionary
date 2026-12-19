package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.wear.compose.material3.ButtonGroupScope
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.IconButtonShapes
import androidx.wear.compose.material3.touchTargetAwareSize

@Composable
fun ButtonGroupScope.IconActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    shapes: IconButtonShapes,
    enabled: Boolean = true,
    filled: Boolean = false,
) {
    val modifier = Modifier
        .weight(weight = 1f)
        .animateWidth(interactionSource = interactionSource)
        .touchTargetAwareSize(size = IconButtonDefaults.SmallButtonSize)

    val content: @Composable BoxScope.() -> Unit = {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(size = IconButtonDefaults.SmallIconSize),
        )
    }

    if (filled) {
        FilledIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = shapes,
            interactionSource = interactionSource,
            content = content,
        )
    } else {
        FilledTonalIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = shapes,
            interactionSource = interactionSource,
            content = content,
        )
    }
}
