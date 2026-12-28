package su.afk.yummy.tv.feature.details.model

import org.jetbrains.compose.resources.StringResource
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_alternative
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_english
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_japanese
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_latin
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_romaji
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_russian
import su.afk.yummy.tv.feature.details.resources.details_mobile_titles_ukrainian

/** Language/script groups for alternate anime titles whose source API omits language metadata. */
enum class AnimeTitleCategory(val labelRes: StringResource) {
    Russian(Res.string.details_mobile_titles_russian),
    Ukrainian(Res.string.details_mobile_titles_ukrainian),
    English(Res.string.details_mobile_titles_english),
    Romaji(Res.string.details_mobile_titles_romaji),
    Japanese(Res.string.details_mobile_titles_japanese),
    Latin(Res.string.details_mobile_titles_latin),
    Other(Res.string.details_mobile_titles_alternative),
}

private val englishLanguageMarkers = setOf(
    "a", "an", "and", "are", "as", "at", "be", "but", "by", "can", "for",
    "from", "have", "he", "i", "in", "is", "it", "my", "not", "of", "on",
    "or", "she", "that", "the", "their", "this", "to", "we", "with", "you",
)

private val japaneseRomanizationMarkers = setOf(
    "arigatou", "arayuru", "boku", "buki", "daijoubu", "dakara", "dake",
    "dekiru", "desu", "fuyo", "hitotachi", "itsudemo", "kaijo", "kedo",
    "kimama", "kouka", "kyouka", "majutsushi", "nani", "nokotta", "ore",
    "ouka", "reijou", "sareta", "shoujo", "shounen", "suru", "tsuihou",
    "watashi", "wa", "wo",
)

fun String.animeTitleCategory(): AnimeTitleCategory {
    val scripts = codePoints().toArray().map { Character.UnicodeScript.of(it) }
    if (scripts.any {
            it == Character.UnicodeScript.HIRAGANA ||
                it == Character.UnicodeScript.KATAKANA ||
                it == Character.UnicodeScript.HAN
        }
    ) return AnimeTitleCategory.Japanese

    if (scripts.any { it == Character.UnicodeScript.CYRILLIC }) {
        return if (lowercase().any { it in "іїєґ" }) {
            AnimeTitleCategory.Ukrainian
        } else {
            AnimeTitleCategory.Russian
        }
    }

    val words = lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotBlank)
    if (scripts.any { it == Character.UnicodeScript.LATIN } && words.isNotEmpty()) {
        val romanizedCount = words.count { it in japaneseRomanizationMarkers }
        if (romanizedCount >= 2 || words.any { it in setOf("tsuihou", "majutsushi", "isekai", "reijou") }) {
            return AnimeTitleCategory.Romaji
        }
        val englishMatches = words.count { it in englishLanguageMarkers }
        return if (englishMatches >= 2) AnimeTitleCategory.English else AnimeTitleCategory.Latin
    }
    return AnimeTitleCategory.Other
}

/** Groups unique non-empty titles by detected language/script in a stable display order. */
fun List<String>.groupAnimeTitles(): List<Pair<AnimeTitleCategory, List<String>>> {
    val grouped = map { it.trim() }.filter { it.isNotBlank() }.distinct().groupBy { it.animeTitleCategory() }
    return AnimeTitleCategory.entries.mapNotNull { category ->
        grouped[category]?.let { category to it }
    }
}
