package su.afk.yummy.tv.android.yanime.image

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import su.afk.yummy.tv.core.preferences.settings.CacheSettingsStore

/**
 * Coil создаёт дисковый кэш лениво и не на main, поэтому здесь можно дождаться DataStore.
 * Снапшот [CacheSettingsStore.currentPreviewCacheSize] на холодном старте ещё не заполнен
 * и отдал бы значение по умолчанию вместо выбранного пользователем.
 */
internal fun CacheSettingsStore.readPreviewCacheSizeMb(): Int =
    runBlocking {
        withTimeoutOrNull(CACHE_SIZE_READ_TIMEOUT_MS) { previewCacheSize.first() }
    } ?: currentPreviewCacheSize

private const val CACHE_SIZE_READ_TIMEOUT_MS = 1_000L
