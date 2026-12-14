package su.afk.yummy.tv.android.episodepush

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import su.afk.yummy.tv.android.yanime.episodepush.SubscribedEpisodePushSync
import su.afk.yummy.tv.core.common.coroutines.runSuspendCatching
import su.afk.yummy.tv.core.common.widget.HomeScreenWidgetRefresher
import su.afk.yummy.tv.core.preferences.api.AccountSessionLock
import su.afk.yummy.tv.core.preferences.api.YaniAccountSettingsStore
import su.afk.yummy.tv.core.preferences.settings.EpisodePushSettingsStore
import su.afk.yummy.tv.domain.account.model.ProfileNotification
import su.afk.yummy.tv.domain.account.model.unreadBadgeCount
import su.afk.yummy.tv.domain.account.usecase.GetProfileNotificationsUseCase
import su.afk.yummy.tv.domain.account.usecase.ResolveNotificationAnimeIdUseCase
import su.afk.yummy.tv.domain.home.usecase.SelectLibraryEpisodePushesUseCase

/**
 * Раз в 3 часа ([NewEpisodePushScheduler], только пока пользователь вошёл в аккаунт) выполняет
 * две проверки подписок в фоне: забирает серверные уведомления профиля и сверяет подписанные
 * озвучки по `subscribed=true` из `/anime/{id}/videos`. Поэтому уведомления работают и при
 * закрытом приложении. История локальной проверки хранит последний номер серии на тайтл:
 * альтернативные озвучки, повторы и старые серии не создают повторных уведомлений.
 * Опрос идёт независимо от разрешения уведомлений, но системный пуш показывается только при
 * включённом переключателе и выданном разрешении. Проверка нескольких тайтлов ограничена
 * тремя параллельными сетевыми запросами, чтобы не перегружать сеть и сервер.
 */
@HiltWorker
class NewEpisodePushWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val accountSettingsStore: YaniAccountSettingsStore,
    private val episodePushSettingsStore: EpisodePushSettingsStore,
    private val getProfileNotifications: GetProfileNotificationsUseCase,
    private val resolveNotificationAnimeId: ResolveNotificationAnimeIdUseCase,
    private val subscribedEpisodePushSync: SubscribedEpisodePushSync,
    private val notificationService: NewEpisodePushNotificationService,
    private val widgetRefresher: HomeScreenWidgetRefresher,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = AccountSessionLock.mutex.withLock {
        val userId = accountSettingsStore.yaniUserId.first()
        if (userId <= 0) return@withLock Result.success()

        runSuspendCatching {
            val notifications = getProfileNotifications(limit = NOTIFICATIONS_PAGE_SIZE)
            // Тот же запрос обслуживает бейдж непрочитанных на главной — отдельного опроса
            // счётчиков ради него больше нет.
            accountSettingsStore.setYaniUnreadNotificationsCount(notifications.unreadBadgeCount())
            val newEpisodeNotifications = notifications.filter { it.isNewEpisode }
            val knownIds = episodePushSettingsStore.knownNotificationIds.first()

            val newOnes = if (BASELINE_NOTIFICATION_ID !in knownIds) {
                // Первый прогон: только базовая линия, без уведомлений о старых релизах.
                episodePushSettingsStore.addKnownNotificationIds(
                    newEpisodeNotifications.map(ProfileNotification::id).toSet() + BASELINE_NOTIFICATION_ID,
                )
                emptyList()
            } else {
                newEpisodeNotifications.filterNot { it.id in knownIds }
            }
            // Ленту опрашиваем всегда, но без разрешения пуш система всё равно выкинет — не тратим
            // сеть на resolveNotificationAnimeId. Id при этом помечаем известными, иначе после
            // выдачи разрешения прилетит бэклог.
            val pushEnabled = episodePushSettingsStore.enabled.first() &&
                NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
            if (pushEnabled) {
                newOnes.forEach { notification -> pushNotification(notification) }
            }
            episodePushSettingsStore.addKnownNotificationIds(
                newOnes.map(ProfileNotification::id).toSet(),
            )
            // Локальная проверка подписок использует /anime/{id}/videos и поле subscribed,
            // а не неоднозначный список /lists/subs для определения конкретной озвучки.
            subscribedEpisodePushSync.syncSubscribedEpisodes(userId, pushEnabled)
            // Вышла серия — подписи карточек виджета («Серия N») могли устареть.
            if (newOnes.isNotEmpty()) widgetRefresher.refresh()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() },
        )
    }

    private suspend fun pushNotification(notification: ProfileNotification) {
        val animeId = notification.animeSlug?.let { slug -> resolveNotificationAnimeId(slug) }
        val nowSeconds = System.currentTimeMillis() / 1_000
        if (animeId != null) {
            // Локальный воркер мог уже сообщить об этой серии — один пуш на тайтл за сутки.
            val lastPush = episodePushSettingsStore.recentPushes.first()[animeId]
            if (lastPush != null && lastPush >= nowSeconds - SelectLibraryEpisodePushesUseCase.DEDUP_WINDOW_SECONDS) {
                return
            }
        }
        notificationService.showNewEpisode(notification, animeId)
        if (animeId != null) episodePushSettingsStore.recordPush(animeId, nowSeconds)
    }

    private companion object {
        const val NOTIFICATIONS_PAGE_SIZE = 50
        // Separate marker: an empty first response must still count as an initialized baseline.
        const val BASELINE_NOTIFICATION_ID = Int.MIN_VALUE
    }
}
