package su.afk.yummy.tv.data.schedule.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.coroutines.withContext
import su.afk.yummy.tv.core.preferences.api.YaniAccountSettingsStore
import su.afk.yummy.tv.core.preferences.settings.currentLanguageCode
import su.afk.yummy.tv.core.storage.document.DocumentCacheStorage
import su.afk.yummy.tv.core.storage.anime.AnimeStorage
import su.afk.yummy.tv.core.storage.offlinefirst.offlineFirstCache
import su.afk.yummy.tv.core.storage.schedule.AnimeScheduleStorage
import su.afk.yummy.tv.core.storage.schedule.isFresh
import su.afk.yummy.tv.data.schedule.network.YaniScheduleApi
import su.afk.yummy.tv.data.schedule.repository.yanime.EPISODE_RELEASE_HISTORY_KEY
import su.afk.yummy.tv.data.schedule.repository.yanime.EpisodeReleaseHistoryDocument
import su.afk.yummy.tv.data.schedule.repository.yanime.EpisodeReleaseHistoryEntry
import su.afk.yummy.tv.data.schedule.repository.yanime.FEED_POLL_INTERVAL_MS
import su.afk.yummy.tv.data.schedule.repository.yanime.RELEASE_HISTORY_TTL_MS
import su.afk.yummy.tv.data.schedule.repository.yanime.releaseHistoryJson
import su.afk.yummy.tv.data.schedule.repository.yanime.withAvailableEpisodeCounts
import su.afk.yummy.tv.data.schedule.repository.yanime.withVideoReleaseHistory
import su.afk.yummy.tv.data.home.network.YaniHomeApi
import su.afk.yummy.tv.data.home.mapper.toAnimeEpisodeReleases
import su.afk.yummy.tv.data.schedule.storage.mapper.toAnimeScheduleCache
import su.afk.yummy.tv.domain.schedule.model.AnimeEpisodeRelease
import su.afk.yummy.tv.domain.schedule.model.AnimeScheduleDay
import su.afk.yummy.tv.domain.schedule.repository.AnimeScheduleRepository
import su.afk.yummy.tv.data.schedule.storage.mapper.toScheduleDays as toStoredScheduleDays

private const val SCHEDULE_TTL_MS = 60 * 60 * 1000L

class YaniScheduleRepository(
    private val api: YaniScheduleApi,
    private val scheduleStore: AnimeScheduleStorage,
    private val settingsStore: YaniAccountSettingsStore,
    private val documentCache: DocumentCacheStorage,
    private val homeApi: YaniHomeApi,
    private val animeStorage: AnimeStorage,
) : AnimeScheduleRepository {

    private val releaseHistoryMutex = Mutex()
    private val feedRefreshMutex = Mutex()
    @Volatile private var lastFeedPollAtMs = 0L

    override suspend fun getSchedule(): List<AnimeScheduleDay> = withContext(Dispatchers.IO) {
        refreshEpisodeFeedIfNeeded()
        val languageCode = settingsStore.currentLanguageCode()
        val schedule = offlineFirstCache(
            read = { scheduleStore.getSchedule(languageCode) },
            isFresh = { it.isFresh(SCHEDULE_TTL_MS) },
            toDomain = { it.toStoredScheduleDays() },
            fetchAndSave = {
                val cache = api.getSchedule().response.toAnimeScheduleCache(
                    language = languageCode,
                    cachedAt = System.currentTimeMillis(),
                )
                scheduleStore.saveSchedule(cache)
                cache
            },
        )
        val releases = readEpisodeReleaseHistory()
        val availableEpisodeCounts = try {
            animeStorage.observeAvailableEpisodeCounts(languageCode).first()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyMap()
        }
        schedule
            .withVideoReleaseHistory(releases)
            .withAvailableEpisodeCounts(availableEpisodeCounts)
    }

    override suspend fun saveEpisodeReleases(releases: List<AnimeEpisodeRelease>) {
        releaseHistoryMutex.withLock {
            lastFeedPollAtMs = System.currentTimeMillis()
            if (releases.isEmpty()) return@withLock
            val previous = readEpisodeReleaseHistory()
            val merged = (previous + releases)
                .groupBy { it.animeId to it.episodeNumber }
                .values
                .map { episodeVersions ->
                    val first = episodeVersions.minWith(
                        compareBy<AnimeEpisodeRelease> { it.firstVideoAtSeconds }
                            .thenBy { it.firstVideoId },
                    )
                    val metadata = episodeVersions.lastOrNull { it.title.isNotBlank() }
                    first.copy(
                        title = metadata?.title?.takeIf(String::isNotBlank) ?: first.title,
                        posterUrl = metadata?.posterUrl ?: first.posterUrl,
                    )
                }
                .sortedWith(compareBy<AnimeEpisodeRelease> { it.firstVideoAtSeconds }.thenBy { it.animeId }.thenBy { it.episodeNumber })
            writeEpisodeReleaseHistory(merged)
        }
    }

    /**
     * Календарь тоже должен работать независимо от того, открывалась ли главная. Лента опрашивается
     * не чаще раза в минуту; ошибки ленты не мешают показать будущие даты расписания.
     */
    private suspend fun refreshEpisodeFeedIfNeeded() {
        feedRefreshMutex.withLock {
            val now = System.currentTimeMillis()
            if (now - lastFeedPollAtMs < FEED_POLL_INTERVAL_MS) return
            try {
                val feed = homeApi.getFeed()
                saveEpisodeReleases(feed.response.newVideos.toAnimeEpisodeReleases())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Не повторяем неудачный запрос на каждом пересчёте календаря.
                lastFeedPollAtMs = now
            }
        }
    }

    private suspend fun readEpisodeReleaseHistory(): List<AnimeEpisodeRelease> =
        documentCache.getOrFetch(
            cacheKey = EPISODE_RELEASE_HISTORY_KEY,
            ttlMs = RELEASE_HISTORY_TTL_MS,
            decode = { releaseHistoryJson.decodeFromString<EpisodeReleaseHistoryDocument>(it).releases.map(EpisodeReleaseHistoryEntry::toDomain) },
            encode = { releaseHistoryJson.encodeToString(EpisodeReleaseHistoryDocument(it.map { EpisodeReleaseHistoryEntry.fromDomain(it) })) },
            fetch = { emptyList() },
        )

    private suspend fun writeEpisodeReleaseHistory(releases: List<AnimeEpisodeRelease>) {
        documentCache.getOrFetch(
            cacheKey = EPISODE_RELEASE_HISTORY_KEY,
            ttlMs = RELEASE_HISTORY_TTL_MS,
            forceRefresh = true,
            decode = { releaseHistoryJson.decodeFromString<EpisodeReleaseHistoryDocument>(it).releases.map(EpisodeReleaseHistoryEntry::toDomain) },
            encode = { releaseHistoryJson.encodeToString(EpisodeReleaseHistoryDocument(it.map(EpisodeReleaseHistoryEntry::fromDomain))) },
            fetch = { releases },
        )
    }
}
