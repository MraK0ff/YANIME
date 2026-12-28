package su.afk.yummy.tv.feature.settings.handler

import kotlinx.collections.immutable.toImmutableList
import su.afk.yummy.tv.core.common.coroutines.runSuspendCatching
import su.afk.yummy.tv.domain.update.usecase.GetAppReleaseHistoryUseCase
import su.afk.yummy.tv.feature.settings.mapper.toReleaseNoteItem
import su.afk.yummy.tv.feature.settings.mapper.yanime.buildReleaseNoteItems
import su.afk.yummy.tv.feature.settings.model.ReleaseNoteItem
import su.afk.yummy.tv.feature.settings.model.ReleaseNotesStatus

internal class ReleaseHistoryHandler(private val getAppReleaseHistory: GetAppReleaseHistoryUseCase) {
    suspend fun load(
        versionName: String,
        loaded: ReleaseNotesStatus.Loaded?,
        page: Int,
        beta: suspend () -> Boolean,
    ): ReleaseNotesStatus {
        if (page == 1) return loadCurated(versionName, beta)
        // page == 1 отдано курируемой истории, поэтому «загрузить ещё» нумерует upstream-страницы со смещения.
        val upstreamPage = page - 1
        return runSuspendCatching {
            getAppReleaseHistory(versionName, beta(), upstreamPage)
        }.fold(
            onSuccess = { history ->
                val existing = loaded?.items.orEmpty()
                    .map { it.version to it.isPrerelease }.toSet()
                val items = loaded?.items.orEmpty() + history.items
                    .filter { (it.version.substringBefore('-') to it.isPrerelease) !in existing }
                    .map { it.toReleaseNoteItem(versionName) }
                ReleaseNotesStatus.Loaded(
                    items = items.toImmutableList(),
                    nextPage = if (history.hasNext) page + 1 else null,
                )
            },
            onFailure = {
                loaded?.copy(loadingMore = false, loadMoreFailed = true) ?: ReleaseNotesStatus.Error
            },
        )
    }

    // Первая страница — курируемые карточки YANIME и оригинального YummyTV; «показать ещё»
    // догружает полную историю GitHub-релизов форка.
    private suspend fun loadCurated(versionName: String, beta: suspend () -> Boolean): ReleaseNotesStatus {
        val includePrerelease = beta()
        val yanimeHistory = runSuspendCatching {
            getAppReleaseHistory.yanimeHistory(versionName, includePrerelease)
        }.getOrDefault(emptyList())
        val originalHistory = runSuspendCatching {
            getAppReleaseHistory.originalHistory(versionName, includePrerelease)
        }.getOrDefault(emptyList())
        val items: List<ReleaseNoteItem> = buildReleaseNoteItems(
            currentVersion = versionName,
            yanimeHistory = yanimeHistory,
            originalHistory = originalHistory,
            latestYanimeRelease = yanimeHistory.firstOrNull(),
        )
        return if (items.isEmpty()) ReleaseNotesStatus.Error
        else ReleaseNotesStatus.Loaded(items = items.toImmutableList(), nextPage = 2)
    }
}
