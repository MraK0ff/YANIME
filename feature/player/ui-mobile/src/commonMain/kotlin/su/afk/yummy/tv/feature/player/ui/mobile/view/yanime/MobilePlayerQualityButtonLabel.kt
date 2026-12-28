package su.afk.yummy.tv.feature.player.ui.mobile.view.yanime

/** Compact quality label used by the always-visible player toolbar. */
internal fun playerQualityButtonLabel(
    activeQuality: String?,
    adaptiveQuality: Boolean,
    adaptiveLimitQuality: String?,
    adaptiveLimitBest: Boolean,
): String {
    val raw = (if (adaptiveQuality && !adaptiveLimitBest) adaptiveLimitQuality else activeQuality).orEmpty()
    val compact = raw.replace(" ", "").removeSuffix("p").removeSuffix("P")
    return if (compact.isBlank() || compact.equals("auto", ignoreCase = true)) "AUTO" else "${compact}p"
}
