package su.afk.yummy.tv.feature.details.utils

import su.afk.yummy.tv.feature.details.model.TitleScript

private val japaneseRomanizationMarkers = setOf(
    "arigatou", "arayuru", "boku", "buki", "daijoubu", "dakara", "dake",
    "dekiru", "desu", "fuyo", "hitotachi", "itsudemo", "kaijo", "kedo",
    "kimama", "kouka", "kyouka", "majutsushi", "nakama", "nani", "neko",
    "nokotta", "ore", "ouka", "reijou", "sareta", "shoujo", "shounen",
    "suru", "tsuihou", "watashi", "wa", "wo",
)

private fun String.titleScript(): TitleScript {
    val scripts = codePoints().toArray().map { Character.UnicodeScript.of(it) }
    if (scripts.any {
            it == Character.UnicodeScript.HIRAGANA ||
                it == Character.UnicodeScript.KATAKANA ||
                it == Character.UnicodeScript.HAN
        }
    ) return TitleScript.Japanese

    if (scripts.any { it == Character.UnicodeScript.CYRILLIC }) {
        val lower = lowercase()
        return if (lower.any { it in "іїєґ" }) TitleScript.Ukrainian else TitleScript.Russian
    }

    val latinWords = lowercase()
        .split(Regex("[^\\p{L}]+"))
        .filter(String::isNotBlank)
    if (latinWords.isNotEmpty() && scripts.any { it == Character.UnicodeScript.LATIN }) {
        val romanizedMatches = latinWords.count { it in japaneseRomanizationMarkers }
        if (romanizedMatches >= 2 || latinWords.any { it in setOf("tsuihou", "majutsushi", "isekai", "reijou") }) {
            return TitleScript.Romaji
        }
        val hasLatinOnly = scripts.all {
            it == Character.UnicodeScript.LATIN ||
                it == Character.UnicodeScript.COMMON ||
                it == Character.UnicodeScript.INHERITED
        }
        return if (hasLatinOnly) TitleScript.English else TitleScript.Latin
    }
    return TitleScript.Alternative
}

/** Названия, сгруппированные по языку/письменности; пустые значения и повторы исключены. */
fun List<String>.groupTitlesByScript(): List<Pair<TitleScript, List<String>>> {
    val grouped = map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .groupBy { it.titleScript() }
    return TitleScript.entries.mapNotNull { script -> grouped[script]?.let { script to it } }
}
