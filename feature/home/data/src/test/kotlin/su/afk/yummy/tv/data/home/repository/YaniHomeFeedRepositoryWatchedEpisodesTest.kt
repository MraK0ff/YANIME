package su.afk.yummy.tv.data.home.repository

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import su.afk.yummy.tv.core.analytics.api.AnalyticsTracker
import su.afk.yummy.tv.core.error.api.StringProvider
import su.afk.yummy.tv.core.preferences.api.YaniAccountSettingsStore
import su.afk.yummy.tv.core.preferences.settings.PlayerSettingsStore
import su.afk.yummy.tv.core.storage.anime.AnimeStorage
import su.afk.yummy.tv.core.storage.home.HomeFeedStorage
import su.afk.yummy.tv.core.storage.watchprogress.WatchProgressEntry
import su.afk.yummy.tv.core.storage.watchprogress.WatchProgressStorage
import su.afk.yummy.tv.core.testing.BaseUnitTest
import su.afk.yummy.tv.data.home.network.YaniHomeApi
import su.afk.yummy.tv.domain.home.model.WatchedEpisode
import su.afk.yummy.tv.domain.schedule.repository.AnimeScheduleRepository

/** Только [YaniHomeFeedRepository.observeWatchedEpisodes]: остальные зависимости не участвуют. */
class YaniHomeFeedRepositoryWatchedEpisodesTest : BaseUnitTest() {

    private val api: YaniHomeApi = mockk()
    private val homeFeedStore: HomeFeedStorage = mockk()
    private val stringProvider: StringProvider = mockk()
    private val settingsStore: YaniAccountSettingsStore = mockk()
    private val playerSettingsStore: PlayerSettingsStore = mockk()
    private val watchProgressStore: WatchProgressStorage = mockk()
    private val animeStorage: AnimeStorage = mockk()
    private val analyticsTracker: AnalyticsTracker = mockk(relaxed = true)
    private val scheduleRepository: AnimeScheduleRepository = mockk(relaxed = true)
    private val watched = mutableListOf<WatchProgressEntry>()

    @Before
    fun setUp() {
        every { watchProgressStore.observeWatchedProgress() } answers { flowOf(watched.toList()) }
    }

    @Test
    fun `episodes are grouped by title`() = runTest {
        watched += progress(animeId = 1, episode = "1")
        watched += progress(animeId = 1, episode = "2")
        watched += progress(animeId = 2, episode = "5")

        assertEquals(
            mapOf(
                1 to setOf(WatchedEpisode(1), WatchedEpisode(2)),
                2 to setOf(WatchedEpisode(5)),
            ),
            createRepository().observeWatchedEpisodes().first(),
        )
    }

    @Test
    fun `dubbing and player are kept on the mark`() = runTest {
        watched += progress(animeId = 1, episode = "3", dubbing = "AniDub", playerName = "BalA")

        assertEquals(
            mapOf(1 to setOf(WatchedEpisode(3, dubbing = "AniDub", playerName = "BalA"))),
            createRepository().observeWatchedEpisodes().first(),
        )
    }

    @Test
    fun `leading zeros collapse onto the same episode`() = runTest {
        watched += progress(animeId = 1, episode = "01")
        watched += progress(animeId = 1, episode = "1")

        assertEquals(
            mapOf(1 to setOf(WatchedEpisode(1))),
            createRepository().observeWatchedEpisodes().first(),
        )
    }

    @Test
    fun `a special does not count as the neighbouring episode`() = runTest {
        // «7.5» — отдельный спецвыпуск, седьмую серию он просмотренной не делает.
        watched += progress(animeId = 1, episode = "7.5")

        assertEquals(
            mapOf(1 to emptySet<WatchedEpisode>()),
            createRepository().observeWatchedEpisodes().first(),
        )
    }

    @Test
    fun `non-numeric episodes are skipped`() = runTest {
        watched += progress(animeId = 1, episode = "OVA")
        watched += progress(animeId = 1, episode = "4")

        assertEquals(
            mapOf(1 to setOf(WatchedEpisode(4))),
            createRepository().observeWatchedEpisodes().first(),
        )
    }

    private fun createRepository() = YaniHomeFeedRepository(
        api = api,
        homeFeedStore = homeFeedStore,
        stringProvider = stringProvider,
        settingsStore = settingsStore,
        playerSettingsStore = playerSettingsStore,
        watchProgressStore = watchProgressStore,
        animeStorage = animeStorage,
        analyticsTracker = analyticsTracker,
        scheduleRepository = scheduleRepository,
    )

    private fun progress(
        animeId: Int,
        episode: String,
        dubbing: String = "",
        playerName: String = "",
    ) = WatchProgressEntry(
        animeId = animeId,
        episode = episode,
        episodeUrl = "",
        positionMs = 0L,
        durationMs = 0L,
        dubbing = dubbing,
        playerName = playerName,
    )
}
