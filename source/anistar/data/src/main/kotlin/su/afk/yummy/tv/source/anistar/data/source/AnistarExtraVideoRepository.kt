package su.afk.yummy.tv.source.anistar.data.source

import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.model.anime.AnimeVideo
import su.afk.yummy.tv.domain.anime.repository.ExtraVideoRepository
import su.afk.yummy.tv.source.anistar.data.repository.AnistarCatalogRepository
import su.afk.yummy.tv.source.anistar.data.utils.AnistarDiagnosticTrace
import su.afk.yummy.tv.source.anistar.data.utils.toSourceUrl
import su.afk.yummy.tv.source.anistar.domain.model.AnistarTarget
import su.afk.yummy.tv.source.anistar.domain.usecase.GetAnistarEpisodesUseCase
import javax.inject.Inject

/**
 * Добавляет озвучку AniStar к существующей карточке YANIME.
 * Вся цепочка поиска и формирования AnimeVideo использует единый диагностический trace ID.
 */
internal class AnistarExtraVideoRepository @Inject constructor(
    private val catalog: AnistarCatalogRepository,
    private val getEpisodes: GetAnistarEpisodesUseCase,
) : ExtraVideoRepository {

    override val sourceId: String = SOURCE_ID

    override suspend fun videos(details: AnimeDetails): List<AnimeVideo> {
        val trace = AnistarDiagnosticTrace.start(details)
        trace.info("integration", "ExtraVideoRepository.videos invoked")
        val title = catalog.findTitle(details, trace)
        if (title == null) {
            trace.warning("integration", "catalog returned null; AniStar will not be added to dubbing list")
            return emptyList()
        }

        val episodes = try {
            getEpisodes(title)
        } catch (error: Exception) {
            trace.warning("integration", "GetAnistarEpisodesUseCase failed", error)
            throw error
        }
        val videos = episodes.map { episode ->
            val url = AnistarTarget(title.newsId, episode.number).toSourceUrl()
            AnimeVideo(
                // Отрицательный id: серверу Yani такие видео неизвестны, прогресс остаётся локальным.
                id = -(url.hashCode() and Int.MAX_VALUE) - 1,
                episode = episode.number.toString(),
                dubbing = DUBBING_NAME,
                player = PLAYER_NAME,
                playerId = null,
                iframeUrl = url,
                durationSeconds = null,
            )
        }
        trace.info(
            "integration",
            "AnimeVideo mapping completed; sourceId=$SOURCE_ID; inputEpisodes=${episodes.size}; outputVideos=${videos.size}",
        )
        if (videos.isEmpty()) {
            trace.warning("integration", "no AnimeVideo objects produced; dubbing cannot be displayed")
        }
        return videos
    }

    private companion object {
        const val SOURCE_ID = "anistar"
        const val PLAYER_NAME = "AniStar"
        const val DUBBING_NAME = "AniStar"
    }
}
