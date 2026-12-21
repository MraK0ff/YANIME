package su.afk.yummy.tv.feature.player.mapper.yanime

/** Preference-based fallback order, not a claim about measured stream quality or uptime. */
internal fun balancerPreferenceRank(name: String): Int? {
    val normalized = name.lowercase().replace(" ", "").replace("-", "")
    return when {
        "anilibria" in normalized -> 0
        "cvh" in normalized -> 1
        "kodik" in normalized -> 2
        "aniboom" in normalized -> 3
        else -> null
    }
}
