package su.afk.yummy.tv.android.episodepush

import androidx.lifecycle.LifecycleOwner
import su.afk.yummy.tv.core.utils.system.ProcessLifecycleCoordinator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Запускает проверку новых серий при каждом возвращении приложения на передний план.
 *
 * Без FCM невозможно узнать о новой серии, пока приложение не выполняет сетевой запрос.
 * Поэтому foreground refresh — самый быстрый доступный вариант без внешней push-инфраструктуры:
 * пользователь возвращается в приложение, и проверки ставятся сразу, не дожидаясь таймера.
 * В фоне остаётся периодическая WorkManager-проверка с системными ограничениями Android.
 */
@Singleton
class EpisodePushForegroundCoordinator @Inject constructor(
    private val scheduler: NewEpisodePushScheduler,
) : ProcessLifecycleCoordinator() {

    private var started = false

    override fun start() {
        if (started) return
        started = true
        super.start()
    }

    override fun onStart(owner: LifecycleOwner) {
        scheduler.refreshOnForeground()
    }
}
