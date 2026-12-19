package dev.cankolay.pocketdictionary.android.presentation.composable

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Text
import dev.cankolay.pocketdictionary.android.R
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech

@Composable
fun DirectionText(
    direction: Direction,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    Text(
        text = when (direction) {
            Direction.EN_TO_TR -> stringResource(id = R.string.direction_en_to_tr)
            Direction.TR_TO_EN -> stringResource(id = R.string.direction_tr_to_en)
        },
        modifier = modifier,
        style = style,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        softWrap = false,
    )
}

@Composable
fun PartOfSpeechText(
    partOfSpeech: PartOfSpeech,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    Text(
        text = stringResource(
            id = when (partOfSpeech) {
                PartOfSpeech.NOUN -> R.string.part_of_speech_noun
                PartOfSpeech.ADJECTIVE -> R.string.part_of_speech_adjective
                PartOfSpeech.VERB -> R.string.part_of_speech_verb
                PartOfSpeech.ADVERB -> R.string.part_of_speech_adverb
                PartOfSpeech.PHRASE -> R.string.part_of_speech_phrase
                PartOfSpeech.INTERJECTION -> R.string.part_of_speech_interjection
                PartOfSpeech.PREPOSITION -> R.string.part_of_speech_preposition
                PartOfSpeech.PREPOSITIONAL_PHRASE -> R.string.part_of_speech_prepositional_phrase
                PartOfSpeech.SUFFIX -> R.string.part_of_speech_suffix
                PartOfSpeech.NUMERAL -> R.string.part_of_speech_numeral
                PartOfSpeech.PROVERB -> R.string.part_of_speech_proverb
                PartOfSpeech.CONJUNCTION -> R.string.part_of_speech_conjunction
                PartOfSpeech.PRONOUN -> R.string.part_of_speech_pronoun
                PartOfSpeech.DETERMINER -> R.string.part_of_speech_determiner
                PartOfSpeech.PREFIX -> R.string.part_of_speech_prefix
                PartOfSpeech.PARTICLE -> R.string.part_of_speech_particle
                PartOfSpeech.CONTRACTION -> R.string.part_of_speech_contraction
                PartOfSpeech.POSTPOSITION -> R.string.part_of_speech_postposition
                PartOfSpeech.ARTICLE -> R.string.part_of_speech_article
                PartOfSpeech.SYMBOL -> R.string.part_of_speech_symbol
                PartOfSpeech.ABBREVIATION -> R.string.part_of_speech_abbreviation
                PartOfSpeech.NAME -> R.string.part_of_speech_name
                PartOfSpeech.CHARACTER -> R.string.part_of_speech_character
                PartOfSpeech.OTHER -> R.string.part_of_speech_other
            }
        ),
        modifier = modifier,
        style = style,
        color = color,
    )
}
