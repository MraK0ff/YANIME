package su.afk.yummy.tv.source.anistar.data.source

import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.model.anime.AnimeVideo
import su.afk.yummy.tv.domain.anime.repository.ExtraVideoRepository
import su.afk.yummy.tv.source.anistar.data.mapper.AnistarMapper
import su.afk.yummy.tv.source.anistar.data.utils.toSourceUrl
import su.afk.yummy.tv.source.anistar.domain.model.AnistarTarget
import su.afk.yummy.tv.source.anistar.domain.usecase.GetAnistarEpisodesUseCase
import su.afk.yummy.tv.source.availability.domain.model.AvailabilityLookup
import su.afk.yummy.tv.source.availability.domain.usecase.FindSourceAvailabilityUseCase
import javax.inject.Inject

/**
 * Adds AniStar as an additional video source. Availability metadata is resolved by the shared YummyTV
 * availability service; short-lived stream URLs are resolved only when the episode is opened.
 *
 * Only titles with an explicit age rating of 0+, 6+ or 13+ are eligible. Unknown and higher ratings,
 * as well as adult-content genres, are rejected before making a source-availability request.
 */
internal class AnistarExtraVideoRepository @Inject constructor(
    private val findAvailability: FindSourceAvailabilityUseCase,
    private val getEpisodes: GetAnistarEpisodesUseCase,
) : ExtraVideoRepository {

    override val sourceId: String = SOURCE_ID

    override suspend fun videos(details: AnimeDetails): List<AnimeVideo> {
        if (!details.isAllowedForAnistar()) return emptyList()
        val malId = details.malId ?: return emptyList()
        val lookup = AvailabilityLookup(
            malId = malId,
            title = details.title,
            otherTitles = details.otherTitles,
            year = details.year,
            type = details.type,
            episodes = details.episodes?.count,
        )
        val title = findAvailability(SOURCE_ID, lookup)?.let(AnistarMapper::toTitle) ?: return emptyList()

        return getEpisodes(title).map { episode ->
            val url = AnistarTarget(title.newsId, episode.number).toSourceUrl()
            AnimeVideo(
                // Negative IDs are not known to the Yani server, so progress remains local.
                id = -(url.hashCode() and Int.MAX_VALUE) - 1,
                episode = episode.number.toString(),
                dubbing = DUBBING_NAME,
                player = PLAYER_NAME,
                playerId = null,
                iframeUrl = url,
                durationSeconds = null,
            )
        }
    }

    private companion object {
        const val SOURCE_ID = "anistar"
        const val PLAYER_NAME = "AniStar"
        const val DUBBING_NAME = "AniStar"
    }
}

private val SAFE_AGE_RATINGS = setOf("0+", "6+", "13+")
private val ADULT_GENRE_MARKERS = listOf("хентай", "hentai", "эротик", "erotic")

private fun AnimeDetails.isAllowedForAnistar(): Boolean {
    val rating = ageRating?.trim()?.uppercase() ?: return false
    if (rating !in SAFE_AGE_RATINGS) return false
    return genres.none { genre ->
        val normalized = genre.title.trim().lowercase()
        ADULT_GENRE_MARKERS.any(normalized::contains)
    }
}
