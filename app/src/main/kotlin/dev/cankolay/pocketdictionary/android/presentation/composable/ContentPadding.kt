package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun PaddingValues.withExtraBottomPadding(extra: Dp = 20.dp): PaddingValues {
    val base = this
    return object : PaddingValues by base {
        override fun calculateBottomPadding(): Dp = base.calculateBottomPadding() + extra
    }
}
