package su.afk.yummy.tv.data.home.mapper

import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.domain.schedule.model.AnimeEpisodeRelease
import su.afk.yummy.tv.core.utils.network.toHttpsUrl
import su.afk.yummy.tv.data.home.dto.YaniVideoDto
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private val ISO_INSTANT_REGEX =
    Regex("""^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2}):(\d{2})(?:\.\d+)?(Z|[+-]\d{2}:?\d{2})$""")
private val ISO_LOCAL_DATE_TIME_REGEX =
    Regex("""^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2}):(\d{2})(?:\.\d+)?$""")
private val ISO_LOCAL_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")

/**
 * /feed/new_videos содержит дату публикации конкретного видео. Серия извлекается из ep_title;
 * строки без однозначного целого номера не превращаются в обычные эпизоды.
 */
private fun parseIsoPublicationDate(value: String): Long? {
    val trimmed = value.trim()
    ISO_INSTANT_REGEX.matchEntire(trimmed)?.let { match ->
        val groups = match.groupValues
        val localEpoch = epochSeconds(
            groups[1].toInt(), groups[2].toInt(), groups[3].toInt(),
            groups[4].toInt(), groups[5].toInt(), groups[6].toInt(),
        ) ?: return@let
        val zone = groups[7]
        if (zone == "Z") return localEpoch
        val sign = if (zone[0] == '-') -1L else 1L
        val digits = zone.substring(1).replace(":", "")
        val offsetSeconds = sign * (digits.substring(0, 2).toInt() * 3600L + digits.substring(2).toInt() * 60L)
        return localEpoch - offsetSeconds
    }
    ISO_LOCAL_DATE_TIME_REGEX.matchEntire(trimmed)?.let { match ->
        val groups = match.groupValues
        return epochSeconds(
            groups[1].toInt(), groups[2].toInt(), groups[3].toInt(),
            groups[4].toInt(), groups[5].toInt(), groups[6].toInt(),
        )
    }
    ISO_LOCAL_DATE_REGEX.matchEntire(trimmed)?.let { match ->
        val groups = match.groupValues
        return epochDay(groups[1].toInt(), groups[2].toInt(), groups[3].toInt())?.times(86_400L)
    }
    return null
}

private fun epochSeconds(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int): Long? {
    if (hour > 23 || minute > 59 || second > 60) return null
    val epochDay = epochDay(year, month, day) ?: return null
    return epochDay * 86_400L + hour * 3_600L + minute * 60L + second
}

/** Days since 1970-01-01 for a proleptic Gregorian date; null for out-of-range parts. */
private fun epochDay(year: Int, month: Int, day: Int): Long? {
    if (month !in 1..12 || day !in 1..31) return null
    val y = if (month <= 2) year - 1 else year
    val era = Math.floorDiv(y, 400)
    val yoe = y - era * 400
    val mp = (month + 9) % 12
    val doy = (153 * mp + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146_097L + doe - 719_468L
}

fun List<YaniVideoDto>.toAnimeEpisodeReleases(): List<AnimeEpisodeRelease> =
    mapNotNull { video ->
        val animeId = video.animeId?.takeIf { it > 0 } ?: return@mapNotNull null
        val videoId = video.videoId?.takeIf { it > 0 } ?: return@mapNotNull null
        val episodeNumber = video.episodeTitle
            ?.episodeNumberOrNull()
            ?.takeIf { it > 0.0 && it % 1.0 == 0.0 }
            ?.toInt()
            ?: return@mapNotNull null
        val rawDate = (video.date as? JsonPrimitive)?.contentOrNull
            ?: return@mapNotNull null
        val publishedAt = rawDate.toLongOrNull()
            ?.let { if (it > 10_000_000_000L) it / 1_000L else it }
            ?: parseIsoPublicationDate(rawDate)
            ?: return@mapNotNull null
        if (publishedAt <= 0) return@mapNotNull null
        AnimeEpisodeRelease(
            animeId = animeId,
            episodeNumber = episodeNumber,
            firstVideoAtSeconds = publishedAt,
            firstVideoId = videoId,
            title = video.title,
            posterUrl = (
                video.poster?.mega ?: video.poster?.fullsize ?: video.poster?.big
                    ?: video.poster?.medium ?: video.poster?.small
                )?.toHttpsUrl(),
            dubbing = video.dubTitle.orEmpty(),
            playerName = video.playerTitle.orEmpty(),
        )
    }


/**
 * Maps individual YummyAnime feed uploads into the cross-device release ledger.
 * The dub and player are kept as separate dimensions: one episode can legitimately have
 * several independent voiceovers and video sources.
 */
fun List<YaniVideoDto>.toReleaseHistoryEvents(observedAtEpochMs: Long): List<su.afk.yummy.tv.data.home.release.ReleaseEvent> =
    mapNotNull { video ->
        val animeId = video.animeId?.takeIf { it > 0 }?.toString()
            ?: return@mapNotNull null
        val videoId = video.videoId?.takeIf { it > 0 }?.toString()
            ?: return@mapNotNull null
        val episode = video.episodeTitle
            ?.episodeNumberOrNull()
            ?.takeIf { it > 0.0 && it % 1.0 == 0.0 }
            ?.toInt()
            ?.toString()
            ?: return@mapNotNull null
        val rawDate = (video.date as? JsonPrimitive)?.contentOrNull
        val publishedAtMs = rawDate?.let { value ->
            value.toLongOrNull()?.let { timestamp ->
                when {
                    timestamp > 10_000_000_000L -> timestamp
                    timestamp > 0L -> timestamp * 1_000L
                    else -> null
                }
            } ?: parseIsoPublicationDate(value)?.let { it * 1_000L }
        }
        val player = video.playerTitle?.trim()?.takeIf(String::isNotEmpty) ?: "yummyanime"
        val dub = video.dubTitle?.trim()?.takeIf(String::isNotEmpty) ?: "unknown"
        su.afk.yummy.tv.data.home.release.ReleaseEvent.create(
            animeId = animeId,
            episodeNumber = episode,
            voiceoverId = dub.lowercase(),
            voiceoverName = dub,
            videoSourceId = player.lowercase(),
            videoSourceName = player,
            sourceItemId = videoId,
            publishedAtEpochMs = publishedAtMs,
            observedAtEpochMs = observedAtEpochMs,
        )
    }
