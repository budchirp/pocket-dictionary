package dev.cankolay.pocketdictionary.android.domain.model

import java.util.Locale
import kotlinx.serialization.Serializable

enum class Language(val locale: Locale) {
    EN(locale = Locale.ENGLISH),
    TR(locale = Locale.forLanguageTag("tr")),
}

@Serializable
enum class Direction(val source: Language) {
    EN_TO_TR(source = Language.EN),
    TR_TO_EN(source = Language.TR);

    fun toggle(): Direction = when (this) {
        EN_TO_TR -> TR_TO_EN
        TR_TO_EN -> EN_TO_TR
    }
}
