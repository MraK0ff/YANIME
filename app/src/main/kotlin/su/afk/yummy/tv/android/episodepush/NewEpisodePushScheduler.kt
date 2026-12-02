package su.afk.yummy.tv.android.episodepush

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import su.afk.yummy.tv.domain.account.usecase.ObserveAccountSessionUseCase
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Планирует фоновые проверки пушей о новых сериях.
 *
 * WorkManager не является транспортом мгновенных push-уведомлений: периодические задачи имеют
 * минимальный интервал 15 минут и могут запускаться позже из-за Doze, ограничений производителя
 * и отсутствия сети. Поэтому при запуске приложения ставится отдельная одноразовая проверка,
 * а периодическая задача остаётся резервным механизмом, когда приложение закрыто.
 *
 * Локальное ([LibraryEpisodePushWorker]) ставится всегда. Профильное ([NewEpisodePushWorker])
 * нужно только авторизованному пользователю и синхронизируется с состоянием сессии.
 */
@Singleton
class NewEpisodePushScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val observeAccountSession: ObserveAccountSessionUseCase,
) {
    /**
     * Просит WorkManager выполнить проверки при возвращении приложения на передний план.
     * KEEP не создаёт параллельные копии, если предыдущая проверка ещё выполняется.
     */
    fun refreshOnForeground() {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniqueWork(
            LIBRARY_EPISODE_PUSH_INITIAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            createLibraryPushOneTimeRequest(),
        )
        // Профильная задача может быть поставлена только при действующей авторизации.
        workManager.enqueueUniqueWork(
            EPISODE_PUSH_INITIAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            createPushOneTimeRequest(),
        )
    }

    fun scheduleLibraryPush() {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            LIBRARY_EPISODE_PUSH_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            createLibraryPushRequest(),
        )
        // Не ждём первого периодического окна после установки или обновления приложения.
        workManager.enqueueUniqueWork(
            LIBRARY_EPISODE_PUSH_INITIAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            createLibraryPushOneTimeRequest(),
        )
    }

    /**
     * Держит профильное задание в соответствии со входом: ставит при авторизации и снимает при
     * выходе. Одноразовая проверка выполняется сразу после обнаружения активной сессии.
     */
    suspend fun syncProfilePushWithSession() {
        observeAccountSession()
            .map { session -> session.isAuthorized }
            .distinctUntilChanged()
            .collect { authorized ->
                val workManager = WorkManager.getInstance(context)
                if (authorized) {
                    workManager.enqueueUniquePeriodicWork(
                        EPISODE_PUSH_WORK_NAME,
                        ExistingPeriodicWorkPolicy.UPDATE,
                        createPushRequest(),
                    )
                    workManager.enqueueUniqueWork(
                        EPISODE_PUSH_INITIAL_WORK_NAME,
                        ExistingWorkPolicy.KEEP,
                        createPushOneTimeRequest(),
                    )
                } else {
                    workManager.cancelUniqueWork(EPISODE_PUSH_WORK_NAME)
                    workManager.cancelUniqueWork(EPISODE_PUSH_INITIAL_WORK_NAME)
                }
            }
    }

    private fun createPushRequest() =
        PeriodicWorkRequestBuilder<NewEpisodePushWorker>(
            repeatInterval = EPISODE_PUSH_INTERVAL_MINUTES,
            repeatIntervalTimeUnit = TimeUnit.MINUTES,
        )
            .setConstraints(networkConstraints())
            .setBackoffCriteria(
                backoffPolicy = BackoffPolicy.EXPONENTIAL,
                backoffDelay = EPISODE_PUSH_BACKOFF_MINUTES,
                timeUnit = TimeUnit.MINUTES,
            )
            .build()

    private fun createLibraryPushRequest() =
        PeriodicWorkRequestBuilder<LibraryEpisodePushWorker>(
            repeatInterval = LIBRARY_EPISODE_PUSH_INTERVAL_MINUTES,
            repeatIntervalTimeUnit = TimeUnit.MINUTES,
        )
            .setConstraints(networkConstraints())
            .setBackoffCriteria(
                backoffPolicy = BackoffPolicy.EXPONENTIAL,
                backoffDelay = EPISODE_PUSH_BACKOFF_MINUTES,
                timeUnit = TimeUnit.MINUTES,
            )
            .build()

    private fun createPushOneTimeRequest() =
        OneTimeWorkRequestBuilder<NewEpisodePushWorker>()
            .setConstraints(networkConstraints())
            .setBackoffCriteria(
                backoffPolicy = BackoffPolicy.EXPONENTIAL,
                backoffDelay = EPISODE_PUSH_BACKOFF_MINUTES,
                timeUnit = TimeUnit.MINUTES,
            )
            .build()

    private fun createLibraryPushOneTimeRequest() =
        OneTimeWorkRequestBuilder<LibraryEpisodePushWorker>()
            .setConstraints(networkConstraints())
            .setBackoffCriteria(
                backoffPolicy = BackoffPolicy.EXPONENTIAL,
                backoffDelay = EPISODE_PUSH_BACKOFF_MINUTES,
                timeUnit = TimeUnit.MINUTES,
            )
            .build()

    private fun networkConstraints() =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    private companion object {
        const val EPISODE_PUSH_WORK_NAME = "new_episode_push"
        const val LIBRARY_EPISODE_PUSH_WORK_NAME = "library_episode_push"
        const val EPISODE_PUSH_INITIAL_WORK_NAME = "new_episode_push_initial"
        const val LIBRARY_EPISODE_PUSH_INITIAL_WORK_NAME = "library_episode_push_initial"
        // WorkManager's minimum supported periodic interval.
        const val EPISODE_PUSH_INTERVAL_MINUTES = 15L
        const val LIBRARY_EPISODE_PUSH_INTERVAL_MINUTES = 15L
        const val EPISODE_PUSH_BACKOFF_MINUTES = 5L
    }
}
