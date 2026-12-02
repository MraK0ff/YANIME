package su.afk.yummy.tv.feature.details.model

import androidx.annotation.StringRes
import su.afk.yummy.tv.feature.details.presentation.R

/** API не возвращает язык названия: группа определяется по письменности. */
enum class TitleScript(@StringRes val labelRes: Int) {
    Russian(R.string.details_mobile_titles_russian),
    Ukrainian(R.string.details_mobile_titles_ukrainian),
    English(R.string.details_mobile_titles_english),
    Romaji(R.string.details_mobile_titles_romaji),
    Japanese(R.string.details_mobile_titles_japanese),
    Latin(R.string.details_mobile_titles_latin),
    Alternative(R.string.details_mobile_titles_alternative),
}
