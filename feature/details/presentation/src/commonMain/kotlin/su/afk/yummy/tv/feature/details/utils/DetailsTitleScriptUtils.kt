package su.afk.yummy.tv.feature.details.utils

import su.afk.yummy.tv.feature.details.model.TitleScript

private val japaneseRomanizationMarkers = setOf(
    "arigatou", "arayuru", "boku", "buki", "daijoubu", "dakara", "dake",
    "dekiru", "desu", "fuyo", "hitotachi", "itsudemo", "kaijo", "kedo",
    "kimama", "kouka", "kyouka", "majutsushi", "nakama", "nani", "neko",
    "nokotta", "ore", "ouka", "reijou", "sareta", "shoujo", "shounen",
    "suru", "tsuihou", "watashi", "wa", "wo",
)

private fun isJapaneseCode(code: Int): Boolean =
    code in 0x3040..0x309F || // Hiragana
        code in 0x30A0..0x30FF || // Katakana
        code in 0x31F0..0x31FF || // Katakana Phonetic Extensions
        code in 0x4E00..0x9FFF || // CJK Unified Ideographs
        code in 0x3400..0x4DBF || // CJK Extension A
        code in 0xF900..0xFAFF || // CJK Compatibility Ideographs
        code in 0x20000..0x2A6DF || // CJK Extension B
        code in 0xFF66..0xFF9D // Halfwidth Katakana

private fun isLatinCode(code: Int): Boolean =
    code in 'A'.code..'Z'.code ||
        code in 'a'.code..'z'.code ||
        code in 0x00C0..0x024F || // Latin-1 Supplement letters + Latin Extended-A/B
        code in 0x1E00..0x1EFF // Latin Extended Additional

private fun isCyrillicCode(code: Int): Boolean =
    code in 0x0400..0x04FF || code in 0x0500..0x052F

/** Цифры, пунктуация и пробелы не относят название к письменности. */
private fun isNeutralCode(code: Int): Boolean =
    code in 0x0030..0x0039 || // ASCII digits
        code <= 0x007F || // ASCII printable (пробелы, пунктуация)
        code in 0x2000..0x206F || // общая пунктуация
        code in 0xFF01..0xFF5E // полноширинные ASCII

private fun String.titleScript(): TitleScript {
    var hasJapanese = false
    var hasCyrillic = false
    var hasLatin = false
    var hasOtherLetter = false
    for (char in this) {
        val code = char.code
        when {
            isJapaneseCode(code) -> hasJapanese = true
            isCyrillicCode(code) -> hasCyrillic = true
            isLatinCode(code) -> hasLatin = true
            !isNeutralCode(code) -> hasOtherLetter = true
        }
    }

    if (hasJapanese) return TitleScript.Japanese

    if (hasCyrillic) {
        return if (any { it in "іїєґІЇЄҐ" }) TitleScript.Ukrainian else TitleScript.Russian
    }

    val latinWords = lowercase()
        .split(Regex("[^\\p{L}]+"))
        .filter(String::isNotBlank)
    if (latinWords.isNotEmpty() && hasLatin) {
        val romanizedMatches = latinWords.count { it in japaneseRomanizationMarkers }
        if (romanizedMatches >= 2 || latinWords.any { it in setOf("tsuihou", "majutsushi", "isekai", "reijou") }) {
            return TitleScript.Romaji
        }
        val hasLatinOnly = !hasJapanese && !hasCyrillic && !hasOtherLetter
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
