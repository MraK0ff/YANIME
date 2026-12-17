package su.afk.yummy.tv.data.home.mapper

import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.domain.schedule.model.AnimeEpisodeRelease
import su.afk.yummy.tv.core.utils.network.toHttpsUrl
import su.afk.yummy.tv.data.home.dto.YaniVideoDto
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Locale

/**
 * /feed/new_videos содержит дату публикации конкретного видео. Серия извлекается из ep_title;
 * строки без однозначного целого номера не превращаются в обычные эпизоды.
 */
private fun parseIsoPublicationDate(value: String): Long? =
    runCatching { Instant.parse(value).epochSecond }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(value).toInstant().epochSecond }.getOrNull()
        ?: runCatching { LocalDateTime.parse(value.replace(' ', 'T')).toEpochSecond(ZoneOffset.UTC) }.getOrNull()
        ?: runCatching { LocalDate.parse(value).atStartOfDay().toEpochSecond(ZoneOffset.UTC) }.getOrNull()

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
            voiceoverId = dub.lowercase(Locale.ROOT),
            voiceoverName = dub,
            videoSourceId = player.lowercase(Locale.ROOT),
            videoSourceName = player,
            sourceItemId = videoId,
            publishedAtEpochMs = publishedAtMs,
            observedAtEpochMs = observedAtEpochMs,
        )
    }
