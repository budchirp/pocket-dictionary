package dev.cankolay.pocketdictionary.android.presentation.composable

import android.app.RemoteInput
import android.view.inputmethod.EditorInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.input.RemoteInputIntentHelper
import androidx.wear.input.wearableExtender
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.presentation.composition.LocalNavBackStack
import dev.cankolay.pocketdictionary.android.presentation.navigation.route.Route

private const val KEY = "dictionary_query"

@Composable
fun Input(
    query: String,
    hint: String,
    direction: Direction,
    change: (String) -> Unit,
    modifier: Modifier = Modifier,
    transform: SurfaceTransformation? = null,
) {
    val stack = LocalNavBackStack.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        val results = RemoteInput.getResultsFromIntent(data)
        results.getCharSequence(KEY)?.let { input ->
            val value = input.toString()
            change(value)

            val query = value.trim()
            if (query.isNotEmpty()) {
                stack.add(Route.Search(query, direction))
            }
        }
    }

    FilledTonalButton(
        onClick = {
            val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
            val input = RemoteInput.Builder(KEY)
                .setLabel(hint)
                .setAllowFreeFormInput(true)
                .wearableExtender {
                    setEmojisAllowed(false)
                    setInputActionType(EditorInfo.IME_ACTION_DONE)
                }
                .build()

            RemoteInputIntentHelper.putRemoteInputsExtra(intent, listOf(input))
            launcher.launch(intent)
        },
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.filledTonalButtonColors(),
        transformation = transform,
        label = {
            Text(
                text = query.ifEmpty { hint },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
