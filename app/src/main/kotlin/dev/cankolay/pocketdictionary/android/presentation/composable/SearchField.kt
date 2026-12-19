package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text

@Suppress("DEPRECATION")
@Composable
fun SearchField(
    query: String,
    hint: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = query,
        onValueChange = { inputText ->
            val containsLineBreak = inputText.any { character ->
                character == '\n' || character == '\r'
            }
            val cleanedQuery = inputText
                .filterNot { character ->
                    character == '\n' || character == '\r' || character.isISOControl()
                }
                .take(80)
            if (cleanedQuery != query) onQueryChange(cleanedQuery)
            if (containsLineBreak) {
                val submittedQuery = cleanedQuery.trim()
                if (submittedQuery.isNotEmpty()) onSearch(submittedQuery)
            }
        },
        modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface,
        ),
        cursorBrush = SolidColor(value = MaterialTheme.colorScheme.primary),
        singleLine = false,
        maxLines = 1,
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            imeAction = ImeAction.Default,
        ),
        keyboardActions = KeyboardActions(
            onAny = {
                val submittedQuery = query.trim()
                if (submittedQuery.isNotEmpty()) onSearch(submittedQuery)
            },
        ),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(shape = MaterialTheme.shapes.large)
                    .background(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                innerTextField()
            }
        },
    )
}
