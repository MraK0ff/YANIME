package su.afk.yummy.tv.source.anistar.data.source

import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.model.anime.AnimeVideo
import su.afk.yummy.tv.domain.anime.repository.ExtraVideoRepository
import su.afk.yummy.tv.source.anistar.data.repository.AnistarCatalogRepository
import su.afk.yummy.tv.source.anistar.data.utils.toSourceUrl
import su.afk.yummy.tv.source.anistar.domain.model.AnistarTarget
import su.afk.yummy.tv.source.anistar.domain.usecase.GetAnistarEpisodesUseCase
import javax.inject.Inject

/**
 * Добавляет озвучку AniStar к существующей карточке YANIME.
 * Наличие и список серий проверяются напрямую на сайте при обновлении видео, а не через
 * отдельную availability-базу, которая может отставать от публикаций источника.
 */
internal class AnistarExtraVideoRepository @Inject constructor(
    private val catalog: AnistarCatalogRepository,
    private val getEpisodes: GetAnistarEpisodesUseCase,
) : ExtraVideoRepository {

    override val sourceId: String = SOURCE_ID

    override suspend fun videos(details: AnimeDetails): List<AnimeVideo> {
        val title = catalog.findTitle(details) ?: return emptyList()

        return getEpisodes(title).map { episode ->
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
    }

    private companion object {
        const val SOURCE_ID = "anistar"
        const val PLAYER_NAME = "AniStar"
        const val DUBBING_NAME = "AniStar"
    }
}
