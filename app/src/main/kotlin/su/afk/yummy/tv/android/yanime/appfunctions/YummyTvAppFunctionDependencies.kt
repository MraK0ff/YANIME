package su.afk.yummy.tv.android.yanime.appfunctions

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import su.afk.yummy.tv.domain.anime.usecase.GetAnimeDetailsUseCase
import su.afk.yummy.tv.domain.catalog.usecase.SearchUseCase
import su.afk.yummy.tv.domain.home.usecase.ObserveContinueWatchingUseCase
import su.afk.yummy.tv.domain.schedule.usecase.GetAnimeScheduleUseCase

@EntryPoint
@InstallIn(SingletonComponent::class)
interface YummyTvAppFunctionDependencies {
    fun searchUseCase(): SearchUseCase
    fun getAnimeDetailsUseCase(): GetAnimeDetailsUseCase
    fun getAnimeScheduleUseCase(): GetAnimeScheduleUseCase
    fun observeContinueWatchingUseCase(): ObserveContinueWatchingUseCase
}
