package su.afk.yummy.tv.feature.settings.handler

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import su.afk.yummy.tv.domain.update.model.AppReleaseHistoryPage
import su.afk.yummy.tv.domain.update.model.AppReleaseNotes
import su.afk.yummy.tv.domain.update.repository.UpdateRepository
import su.afk.yummy.tv.domain.update.usecase.GetAppReleaseHistoryUseCase
import su.afk.yummy.tv.feature.settings.model.ReleaseNotesStatus

class ReleaseHistoryHandlerTest {
    @Test
    fun retryPreservesPageAndKeepsStableAndBetaDistinct() = runTest {
        val pages = mutableListOf<Int>()
        val repository = object : UpdateRepository {
            override suspend fun latestRelease(currentVersion: String, includePrerelease: Boolean) = null

            override suspend fun releaseHistory(currentVersion: String, includePrerelease: Boolean, page: Int): AppReleaseHistoryPage {
                pages += page
                check(includePrerelease)
                if (pages.size == 2) error("offline")
                val stable = AppReleaseNotes("1.2", "2026-09-20", "stable", false)
                val beta = stable.copy(version = "1.2-beta", isPrerelease = true)
                val older = AppReleaseNotes("1.1", "2026-09-01", "older", false)
                val (items, hasNext) = if (page == 1) listOf(stable, beta) to true else listOf(older) to false
                return AppReleaseHistoryPage(items, hasNext)
            }

            override suspend fun originalReleaseHistory(currentVersion: String, includePrerelease: Boolean) =
                listOf(AppReleaseNotes("1.1", "2026-09-01", "original", false))

            override suspend fun yanimeReleaseHistory(currentVersion: String, includePrerelease: Boolean) =
                listOf(AppReleaseNotes("1.3", "2026-09-21", "yanime", false))
        }
        val handler = ReleaseHistoryHandler(GetAppReleaseHistoryUseCase(repository))
        val first = handler.load("1.2", null, 1) { true } as ReleaseNotesStatus.Loaded
        assertEquals(listOf("YANIME · 1.3", "YummyTV · 1.1"), first.items.map { it.title })
        assertEquals(2, first.nextPage)
        val failed = handler.load("1.2", first, checkNotNull(first.nextPage)) { true } as ReleaseNotesStatus.Loaded
        assertTrue(failed.loadMoreFailed)
        assertEquals(first.items, failed.items)
        val result = handler.load("1.2", failed, checkNotNull(failed.nextPage)) { true } as ReleaseNotesStatus.Loaded
        assertEquals(listOf(1, 1), pages)
        // «1.2»/«1.2-beta» добавляются из upstream-страницы 1, а «1.1» уже покрыта карточкой
        // «YummyTV · 1.1» и отсекается по паре (version, isPrerelease).
        assertEquals(
            listOf("YANIME · 1.3", "YummyTV · 1.1", "1.2", "1.2"),
            result.items.map { it.title },
        )
        assertEquals(listOf(false, false, false, true), result.items.map { it.isPrerelease })
        assertEquals(null, result.nextPage)
    }
}
