package su.afk.yummy.tv.android.yanime.episodepush

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import su.afk.yummy.tv.android.episodepush.NewEpisodePushNotificationService
import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.core.preferences.settings.EpisodePushSettingsStore
import su.afk.yummy.tv.domain.account.usecase.GetVideoSubscriptionsUseCase
import su.afk.yummy.tv.domain.anime.usecase.GetAnimeVideosUseCase
import su.afk.yummy.tv.domain.home.usecase.SelectLibraryEpisodePushesUseCase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * YANIME: локальная проверка подписок на озвучки для [su.afk.yummy.tv.android.episodepush.NewEpisodePushWorker].
 * Вынесено из воркера, чтобы upstream-файл содержал только patch point (docs/upstream/overlay-strategy.md).
 */
@Singleton
class SubscribedEpisodePushSync @Inject constructor(
    @param:ApplicationContext private val applicationContext: Context,
    private val episodePushSettingsStore: EpisodePushSettingsStore,
    private val getVideoSubscriptions: GetVideoSubscriptionsUseCase,
    private val getAnimeVideos: GetAnimeVideosUseCase,
    private val notificationService: NewEpisodePushNotificationService,
) {

    /**
     * Проверяет все тайтлы из списка подписок. /lists/subs используется только для получения
     * anime_id, а конкретные подписанные озвучки определяются исключительно по subscribed=true
     * в /anime/{id}/videos. История хранит максимум серии на тайтл, поэтому альтернативная
     * озвучка той же серии не создаёт второе уведомление.
     */
    internal suspend fun syncSubscribedEpisodes(userId: Int, pushEnabled: Boolean) {
        val subscriptions = getVideoSubscriptions(userId)
        val animeById = subscriptions.distinctBy { it.animeId }.associateBy { it.animeId }
        if (animeById.isEmpty()) {
            episodePushSettingsStore.setKnownSubscribedEpisodeNumbers(emptyMap())
            return
        }

        val previous = episodePushSettingsStore.knownSubscribedEpisodeNumbers.first()
        val nowSeconds = System.currentTimeMillis() / 1_000
        val recentPushes = episodePushSettingsStore.recentPushes.first()
        val notificationsAllowed = pushEnabled &&
            NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
        val semaphore = Semaphore(3)

        val results = coroutineScope {
            animeById.keys.map { animeId ->
                async {
                    semaphore.withPermit {
                        try {
                            val videos = getAnimeVideos(animeId)
                            val latestEpisode = videos.asSequence()
                                .filter { it.isSubscribed }
                                .mapNotNull { video ->
                                    val number = video.episode.episodeNumberOrNull() ?: return@mapNotNull null
                                    if (number <= 0.0 || number % 1.0 != 0.0) null else number.toInt()
                                }
                                .maxOrNull()
                            SubscriptionPollResult(animeId, latestEpisode, failed = false)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            SubscriptionPollResult(animeId, null, failed = true)
                        }
                    }
                }
            }.awaitAll()
        }

        val updated = previous.filterKeys { it in animeById }.toMutableMap()
        results.filterNot { it.failed }.forEach { result ->
            val latestEpisode = result.latestEpisode ?: return@forEach
            val oldEpisode = previous[result.animeId]
            updated[result.animeId] = maxOf(oldEpisode ?: latestEpisode, latestEpisode)

            if (oldEpisode != null && latestEpisode > oldEpisode && notificationsAllowed) {
                val lastPush = recentPushes[result.animeId] ?: Long.MIN_VALUE
                val dedupWindow = SelectLibraryEpisodePushesUseCase.DEDUP_WINDOW_SECONDS
                if (lastPush < nowSeconds - dedupWindow) {
                    val title = animeById[result.animeId]?.title.orEmpty()
                    notificationService.showSubscribedEpisode(
                        animeId = result.animeId,
                        title = title,
                        episodeNumber = latestEpisode,
                    )
                    episodePushSettingsStore.recordPush(result.animeId, nowSeconds)
                }
            }
        }
        // Успешно проверенные тайтлы обновляются; при сетевой ошибке сохраняем прежнее значение,
        // чтобы следующий запуск повторил проверку, а не потерял новую серию.
        episodePushSettingsStore.setKnownSubscribedEpisodeNumbers(updated)
        if (results.any { it.failed }) throw IllegalStateException("Some subscription feeds could not be refreshed")
    }

    private data class SubscriptionPollResult(
        val animeId: Int,
        val latestEpisode: Int?,
        val failed: Boolean,
    )
}
