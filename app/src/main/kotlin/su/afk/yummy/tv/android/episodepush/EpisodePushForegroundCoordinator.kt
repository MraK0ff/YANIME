package su.afk.yummy.tv.android.episodepush

import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.utils.coroutines.di.DefaultApplicationScope
import su.afk.yummy.tv.core.utils.system.ProcessLifecycleCoordinator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Проверяет новые серии, пока приложение находится на переднем плане.
 *
 * Без FCM приложение не может узнать о событии без сетевого опроса. Поэтому при возвращении
 * пользователя выполняется немедленная проверка, а пока приложение открыто — повторная проверка
 * каждые пять минут. В фоне остаётся WorkManager с 15-минутным минимальным интервалом (фактически
 * Android может запускать его позже из-за Doze, энергосбережения и ограничений производителя).
 *
 * Одноразовые задания имеют уникальные имена и KEEP: foreground-цикл не создаёт параллельных
 * копий, если предыдущая проверка ещё выполняется или ожидает сеть.
 */
@Singleton
class EpisodePushForegroundCoordinator @Inject constructor(
    private val scheduler: NewEpisodePushScheduler,
    @DefaultApplicationScope private val scope: CoroutineScope,
) : ProcessLifecycleCoordinator() {

    private var started = false
    private var foregroundRefreshJob: Job? = null

    override fun start() {
        if (started) return
        started = true
        super.start()
    }

    override fun onStart(owner: LifecycleOwner) {
        foregroundRefreshJob?.cancel()
        foregroundRefreshJob = scope.launch {
            while (isActive) {
                scheduler.refreshOnForeground()
                delay(FOREGROUND_REFRESH_INTERVAL_MS)
            }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        foregroundRefreshJob?.cancel()
        foregroundRefreshJob = null
    }

    private companion object {
        const val FOREGROUND_REFRESH_INTERVAL_MS = 5 * 60 * 1000L
    }
}
