package su.afk.yummy.tv.core.model.anime.utils

// Границы слова и цифры заданы явными Unicode-классами: встроенный флаг `(?U)` Android ICU не принимает,
// а `\b` без него на JVM 19+ видит только ASCII.
private const val WORD_START = """(?<![\p{L}\p{N}_])"""
private const val WORD_END = """(?![\p{L}\p{N}_])"""
private const val PREFIX = """[\s:,\-–—]*"""
private const val NUMBER = """\p{Nd}+"""
private val SEASON_SUFFIXES = listOf(
    Regex("""$PREFIX$WORD_START(?:$NUMBER(?:st|nd|rd|th)|first|second|third|fourth|final)\s+season$WORD_END.*$""", RegexOption.IGNORE_CASE),
    Regex("""$PREFIX${WORD_START}season\s+$NUMBER$WORD_END.*$""", RegexOption.IGNORE_CASE),
    Regex("""$PREFIX$WORD_START(?:part|cour)\s+$NUMBER$WORD_END.*$""", RegexOption.IGNORE_CASE),
    Regex("""$PREFIX$WORD_START$NUMBER\s*(?:сезон|часть)$WORD_END.*$""", RegexOption.IGNORE_CASE),
    Regex("""$PREFIX$WORD_START(?:сезон|часть)\s+$NUMBER$WORD_END.*$""", RegexOption.IGNORE_CASE),
)

/** Ключ для сравнения названий: нижний регистр, «ё»→«е», только буквы и цифры. */
fun animeTitleKey(title: String): String = buildString(title.length) {
    for (ch in title.lowercase()) {
        val c = if (ch == 'ё') 'е' else ch
        if (c.isLetterOrDigit()) append(c)
    }
}

// Класс Script для BMP-кодпоинта: 0 — не вычислен, 1 — Latin, 2 — Cyrillic, 3 — прочее.
// Индекс — кодпоинт: исходные regex \p{IsLatin}/\p{IsCyrillic} сканировали UTF-16 юниты,
// поэтому supplementary-символы (cp > 0xFFFF) никогда не учитывались — здесь они пропускаются.
// Character.UnicodeScript.of делает binary search по таблице на каждый вызов; кэш убирает его
// для повторяющихся символов (а в названиях алфавит по сути конечный).
private val SCRIPT_CLASS = ByteArray(0x10000)

private fun scriptClass(cp: Int): Int {
    if (cp > 0xFFFF) return 3
    val cached = SCRIPT_CLASS[cp].toInt()
    if (cached != 0) return cached
    val cls = when (Character.UnicodeScript.of(cp)) {
        Character.UnicodeScript.LATIN -> 1
        Character.UnicodeScript.CYRILLIC -> 2
        else -> 3
    }
    SCRIPT_CLASS[cp] = cls.toByte()
    return cls
}

/**
 * Один проход по кодпоинтам вместо двух regex-сканов (`\p{IsLatin}`/`\p{IsCyrillic}`):
 * для каждого символа достаточно его Script-свойства. Кириллица обрывает обход сразу —
 * результат уже `false`.
 */
fun isLatinTitle(title: String): Boolean {
    var hasLatin = false
    var i = 0
    while (i < title.length) {
        val cp = title.codePointAt(i)
        i += if (cp > 0xFFFF) 2 else 1
        when (scriptClass(cp)) {
            1 -> hasLatin = true
            2 -> return false
        }
    }
    return hasLatin
}

/** Группа приоритета названия за один проход: 0 — латиница без кириллицы, 1 — есть кириллица, 2 — остальное. */
private fun titleGroup(title: String): Int {
    var hasLatin = false
    var i = 0
    while (i < title.length) {
        val cp = title.codePointAt(i)
        i += if (cp > 0xFFFF) 2 else 1
        when (scriptClass(cp)) {
            1 -> hasLatin = true
            2 -> return 1
        }
    }
    return if (hasLatin) 0 else 2
}

/**
 * Альтернативные названия в порядке полезности для поиска: сначала латиница (оригинал/ромадзи/английское),
 * затем кириллица, затем остальное (иероглифы). Порядок внутри группы сохраняется; повторы (в т.ч. совпадающие
 * с [title]) убираются, лимит применяется после сортировки.
 */
fun prioritizeAnimeTitles(title: String, otherTitles: List<String>, limit: Int): List<String> {
    val seen = hashSetOf(animeTitleKey(title))
    return otherTitles.asSequence()
        .map(String::trim)
        .filter { it.isNotEmpty() && seen.add(animeTitleKey(it)) }
        // Группа считается один раз на элемент: sortedBy(s selector) иначе вычислял бы
        // её на каждое сравнение — O(n·log n) проходов вместо O(n).
        .map { it to titleGroup(it) }
        .sortedBy { it.second }
        .take(limit)
        .map { it.first }
        .toList()
}

/** Первое латинское название — «оригинальное» для сервера; `null`, если латиницы нет. */
fun originalAnimeTitle(otherTitles: List<String>): String? =
    otherTitles.map(String::trim).firstOrNull { it.isNotEmpty() && isLatinTitle(it) }

/** Название без хвоста сезона/части («Foo 2nd Season» → «Foo»); исходное, если хвоста нет или остаток короче двух символов. */
fun stripSeasonSuffix(title: String): String {
    val trimmed = title.trim()
    for (regex in SEASON_SUFFIXES) {
        val stripped = title.replace(regex, "").trim()
        if (stripped.length >= 2 && stripped != trimmed) return stripped
    }
    return trimmed
}
