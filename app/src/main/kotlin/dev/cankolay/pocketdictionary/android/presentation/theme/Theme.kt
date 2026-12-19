package dev.cankolay.pocketdictionary.android.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

@Composable
fun AppTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = dynamicColorScheme(context = context) ?: ColorScheme(),
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}