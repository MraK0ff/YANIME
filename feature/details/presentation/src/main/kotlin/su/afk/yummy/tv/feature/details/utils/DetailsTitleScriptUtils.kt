package su.afk.yummy.tv.feature.details.utils

import su.afk.yummy.tv.feature.details.model.TitleScript

private fun String.titleScript(): TitleScript {
    var latin = false
    var cyrillic = false
    for (char in this) {
        when (Character.UnicodeScript.of(char.code)) {
            Character.UnicodeScript.HIRAGANA,
            Character.UnicodeScript.KATAKANA,
            Character.UnicodeScript.HAN -> return TitleScript.Japanese
            Character.UnicodeScript.LATIN -> latin = true
            Character.UnicodeScript.CYRILLIC -> cyrillic = true
            else -> Unit
        }
    }
    return when {
        cyrillic && !latin -> TitleScript.Russian
        latin && !cyrillic -> TitleScript.English
        else -> TitleScript.Alternative
    }
}

/** Названия, сгруппированные в стабильном порядке [TitleScript]; пустые и повторы убраны. */
fun List<String>.groupTitlesByScript(): List<Pair<TitleScript, List<String>>> {
    val grouped = map { it.trim() }.filter { it.isNotEmpty() }.distinct().groupBy { it.titleScript() }
    return TitleScript.entries.mapNotNull { script -> grouped[script]?.let { script to it } }
}
