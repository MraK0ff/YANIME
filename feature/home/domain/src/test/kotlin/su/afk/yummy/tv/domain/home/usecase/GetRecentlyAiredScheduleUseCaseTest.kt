package su.afk.yummy.tv.domain.home.usecase

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import su.afk.yummy.tv.core.testing.BaseUnitTest
import su.afk.yummy.tv.domain.home.model.HomeFeedItemAction
import su.afk.yummy.tv.domain.schedule.model.AnimeEpisodeRelease
import su.afk.yummy.tv.domain.schedule.model.AnimeScheduleDay
import su.afk.yummy.tv.domain.schedule.model.AnimeScheduleItem
import su.afk.yummy.tv.domain.schedule.repository.AnimeScheduleRepository
import su.afk.yummy.tv.domain.schedule.usecase.GetAnimeScheduleUseCase

class GetRecentlyAiredScheduleUseCaseTest : BaseUnitTest() {

    private val repository: AnimeScheduleRepository = mockk()
    private val schedule = mutableListOf<AnimeScheduleItem>()

    @Before
    fun setUp() {
        coEvery { repository.getSchedule() } answers {
            listOf(AnimeScheduleDay(title = "Monday", items = schedule.toList()))
        }
    }

    @Test
    fun `releases inside the video publication window are returned freshest first`() = runTest {
        schedule += scheduleItem(animeId = 1, releases = listOf(release(1, NOW - 10 * DAY)))
        schedule += scheduleItem(animeId = 2, releases = listOf(release(2, NOW - DAY)))

        assertEquals(listOf(2, 1), createUseCase()(NOW).map { it.id })
    }

    @Test
    fun `releases older than the video publication window are dropped`() = runTest {
        schedule += scheduleItem(animeId = 1, releases = listOf(release(1, NOW - 15 * DAY)))

        assertEquals(emptyList<Int>(), createUseCase()(NOW).map { it.id })
    }

    @Test
    fun `the video publication window boundary is inclusive`() = runTest {
        schedule += scheduleItem(animeId = 1, releases = listOf(release(1, NOW - 14 * DAY)))

        assertEquals(listOf(1), createUseCase()(NOW).map { it.id })
    }

    @Test
    fun `every release of the same episode becomes its own card`() = runTest {
        schedule += scheduleItem(
            animeId = 1,
            releases = listOf(
                release(1, NOW - DAY, episode = 8, dubbing = "AniDub", player = "AniLibria"),
                release(1, NOW - 2 * DAY, episode = 8, dubbing = "Fanvox", player = "Ashdi"),
            ),
        )

        val result = createUseCase()(NOW)

        assertEquals(2, result.size)
        assertEquals(listOf("AniDub", "Fanvox"), result.map { it.dubbing })
        assertEquals(listOf("AniLibria", "Ashdi"), result.map { it.playerName })
    }

    @Test
    fun `different episodes of the same title are separate cards`() = runTest {
        schedule += scheduleItem(
            animeId = 1,
            releases = listOf(
                release(1, NOW - DAY, episode = 8),
                release(1, NOW - 2 * DAY, episode = 7),
            ),
        )

        val result = createUseCase()(NOW)

        assertEquals(listOf(8, 7), result.map { it.episodeNumber })
    }

    @Test
    fun `same episode dubbing and player collapse to the earliest publication`() = runTest {
        schedule += scheduleItem(
            animeId = 1,
            releases = listOf(
                release(1, NOW - DAY, episode = 8, videoId = 101),
                release(1, NOW - 2 * DAY, episode = 8, videoId = 100),
            ),
        )

        val result = createUseCase()(NOW)

        assertEquals(1, result.size)
        assertEquals(NOW - 2 * DAY, result.single().airedAtSeconds)
    }

    @Test
    fun `late dub of an older episode is kept as its own card`() = runTest {
        schedule += scheduleItem(
            animeId = 1,
            airedEpisodes = 8,
            releases = listOf(
                release(1, NOW - DAY, episode = 8),
                release(1, NOW - DAY, episode = 6, dubbing = "LateDub"),
            ),
        )

        val result = createUseCase()(NOW)

        assertEquals(listOf(8, 6), result.map { it.episodeNumber })
        assertEquals("LateDub", result.last().dubbing)
    }

    @Test
    fun `unknown aired count does not hide releases`() = runTest {
        schedule += scheduleItem(animeId = 1, airedEpisodes = null, releases = listOf(release(1, NOW - DAY)))

        assertEquals(listOf(1), createUseCase()(NOW).map { it.id })
    }

    @Test
    fun `future-dated or invalid release observations are not treated as released`() = runTest {
        schedule += scheduleItem(
            animeId = 1,
            releases = listOf(
                release(1, NOW + DAY),
                release(1, 0L, episode = 2),
            ),
        )

        assertEquals(emptyList<Int>(), createUseCase()(NOW).map { it.id })
    }

    @Test
    fun `episode number and first video publication time are carried over`() = runTest {
        schedule += scheduleItem(animeId = 7, releases = listOf(release(7, NOW - DAY, episode = 3)))

        val item = createUseCase()(NOW).single()

        assertEquals(3, item.episodeNumber)
        assertEquals(NOW - DAY, item.airedAtSeconds)
        assertEquals(HomeFeedItemAction.OpenSeries(7), item.action)
    }

    private fun createUseCase() = GetRecentlyAiredScheduleUseCase(GetAnimeScheduleUseCase(repository))

    private fun scheduleItem(
        animeId: Int,
        airedEpisodes: Int? = 1,
        availableEpisodeCount: Int? = null,
        releases: List<AnimeEpisodeRelease>,
    ) = AnimeScheduleItem(
        animeId = animeId,
        title = "Title $animeId",
        poster = null,
        nextDateEpochSeconds = null,
        airedEpisodes = airedEpisodes,
        totalEpisodes = 12,
        availableEpisodeCount = availableEpisodeCount,
        videoReleases = releases,
    )

    private fun release(
        animeId: Int,
        publishedAt: Long,
        episode: Int = 2,
        dubbing: String = "",
        player: String = "",
        videoId: Int = -1,
    ) = AnimeEpisodeRelease(
        animeId = animeId,
        episodeNumber = episode,
        firstVideoAtSeconds = publishedAt,
        firstVideoId = if (videoId >= 0) videoId else animeId * 1000 + episode,
        title = "Title $animeId",
        dubbing = dubbing,
        playerName = player,
    )

    private companion object {
        const val DAY = 24L * 60 * 60
        const val NOW = 1_791_000_000L
    }
}
