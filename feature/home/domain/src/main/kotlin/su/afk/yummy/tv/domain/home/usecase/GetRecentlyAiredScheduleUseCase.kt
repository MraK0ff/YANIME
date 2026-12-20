package su.afk.yummy.tv.domain.home.usecase

import su.afk.yummy.tv.domain.home.model.HomeFeedItem
import su.afk.yummy.tv.domain.home.model.HomeFeedItemAction
import su.afk.yummy.tv.domain.schedule.usecase.GetAnimeScheduleUseCase
import javax.inject.Inject

/**
 * Возвращает карточки свежих видео серий за последние 14 дней: отдельная карточка на каждую
 * серию в каждой озвучке и на каждом балансере, для которых в ленте YummyAnime появилось видео.
 * Время публикации видео используется только для свежести карточки. Отметки «просмотрено»
 * не отсекают карточки — их сверяет экран по [HomeFeedItem.dubbing].
 */
class GetRecentlyAiredScheduleUseCase @Inject constructor(
    private val getSchedule: GetAnimeScheduleUseCase,
) {
    suspend operator fun invoke(nowSeconds: Long): List<HomeFeedItem> {
        val threshold = nowSeconds - RECENT_WINDOW_SECONDS
        return getSchedule()
            .flatMap { it.items }
            .flatMap { item ->
                item.videoReleases
                    .asSequence()
                    .filter { it.firstVideoAtSeconds in 1..nowSeconds }
                    .sortedBy { it.firstVideoAtSeconds }
                    .distinctBy { release ->
                        Triple(release.episodeNumber, release.dubbing, release.playerName)
                    }
                    .map { release ->
                        release.firstVideoAtSeconds to HomeFeedItem(
                            id = item.animeId,
                            title = item.title.ifBlank { release.title },
                            description = "",
                            poster = item.poster,
                            rating = null,
                            year = null,
                            action = HomeFeedItemAction.OpenSeries(item.animeId),
                            episodeNumber = release.episodeNumber,
                            airedAtSeconds = release.firstVideoAtSeconds,
                            dubbing = release.dubbing.takeIf { it.isNotBlank() },
                            playerName = release.playerName.takeIf { it.isNotBlank() },
                        )
                    }
            }
            .filter { (publishedAt, _) -> publishedAt in threshold..nowSeconds }
            .sortedByDescending { (publishedAt, _) -> publishedAt }
            .map { it.second }
    }

    private companion object {
        const val RECENT_WINDOW_SECONDS = 14L * 24 * 60 * 60
    }
}
