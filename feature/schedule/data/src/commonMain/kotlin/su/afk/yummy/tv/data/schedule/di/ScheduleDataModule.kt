package su.afk.yummy.tv.data.schedule.di

import su.afk.yummy.tv.core.network.yani.YaniClientProvider
import su.afk.yummy.tv.core.network.yani.YaniMirrorFallback
import su.afk.yummy.tv.core.preferences.api.YaniAccountSettingsStore
import su.afk.yummy.tv.core.storage.anime.AnimeStorage
import su.afk.yummy.tv.core.storage.document.DocumentCacheStorage
import su.afk.yummy.tv.core.storage.schedule.AnimeScheduleStorage
import su.afk.yummy.tv.data.home.network.YaniHomeApi
import su.afk.yummy.tv.data.schedule.network.YaniScheduleApi
import su.afk.yummy.tv.data.schedule.repository.CachedScheduleRepository
import su.afk.yummy.tv.data.schedule.utils.scheduleDayTitle
import su.afk.yummy.tv.domain.schedule.repository.AnimeScheduleRepository

object ScheduleDataModule {

    fun provideYaniScheduleApi(clientProvider: YaniClientProvider, fallback: YaniMirrorFallback): YaniScheduleApi =
        YaniScheduleApi(clientProvider::get, fallback)

    fun provideScheduleRepository(
        api: YaniScheduleApi,
        scheduleStore: AnimeScheduleStorage,
        settingsStore: YaniAccountSettingsStore,
        documentCache: DocumentCacheStorage,
        homeApi: YaniHomeApi,
        animeStorage: AnimeStorage,
    ): AnimeScheduleRepository =
        CachedScheduleRepository(api, scheduleStore, settingsStore, ::scheduleDayTitle, documentCache, homeApi, animeStorage)
}
