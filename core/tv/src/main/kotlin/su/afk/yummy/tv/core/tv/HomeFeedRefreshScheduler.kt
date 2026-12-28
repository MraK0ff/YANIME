package su.afk.yummy.tv.core.tv

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class HomeFeedRefreshScheduler(
    private val context: Context,
) {

    fun schedule() {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            HOME_FEED_REFRESH_WORK_NAME,
            // Upgrade existing installs from the previous six-hour interval.
            ExistingPeriodicWorkPolicy.UPDATE,
            createRefreshRequest(),
        )
    }

    private fun createRefreshRequest() =
        PeriodicWorkRequestBuilder<HomeFeedRefreshWorker>(
            repeatInterval = HOME_FEED_REFRESH_INTERVAL_HOURS,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        )
            .setConstraints(networkConstraints())
            .setBackoffCriteria(
                backoffPolicy = BackoffPolicy.EXPONENTIAL,
                backoffDelay = HOME_FEED_REFRESH_BACKOFF_MINUTES,
                timeUnit = TimeUnit.MINUTES,
            )
            .build()

    private fun networkConstraints() =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    private companion object {
        const val HOME_FEED_REFRESH_WORK_NAME = "home_feed_refresh"
        const val HOME_FEED_REFRESH_INTERVAL_HOURS = 1L
        const val HOME_FEED_REFRESH_BACKOFF_MINUTES = 30L
    }
}
