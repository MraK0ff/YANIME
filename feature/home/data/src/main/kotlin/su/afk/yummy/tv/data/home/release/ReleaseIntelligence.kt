package su.afk.yummy.tv.data.home.release

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import su.afk.yummy.tv.core.storage.document.DocumentCacheStorage
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Durable, device-local release ledger. Publication identity is separate from the time this
 * device observed it, so imports and peer transfers never rewrite publication time.
 * Personal lists, account identifiers and watch activity are deliberately absent.
 */
@Serializable
data class ReleaseEvent(
    val eventId: String,
    val animeId: String,
    val seasonId: String,
    val episodeNumber: String,
    val voiceoverId: String,
    val voiceoverName: String,
    val videoSourceId: String,
    val videoSourceName: String,
    val sourceItemId: String,
    val publishedAtEpochMs: Long? = null,
    val firstObservedAtEpochMs: Long,
    val lastObservedAtEpochMs: Long = firstObservedAtEpochMs,
    val quality: String? = null,
    val videoAvailable: Boolean? = null,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1

        /**
         * A changed playback URL does not change identity. A genuinely independent source item
         * does, as does a different voiceover or season.
         */
        fun create(
            animeId: String,
            seasonId: String = "",
            episodeNumber: String,
            voiceoverId: String,
            voiceoverName: String,
            videoSourceId: String,
            videoSourceName: String,
            sourceItemId: String,
            publishedAtEpochMs: Long? = null,
            observedAtEpochMs: Long,
            quality: String? = null,
            videoAvailable: Boolean? = null,
        ): ReleaseEvent? {
            val anime = animeId.trim()
            val episode = episodeNumber.trim()
            val dub = voiceoverId.trim()
            val source = videoSourceId.trim()
            val item = sourceItemId.trim()
            val season = seasonId.trim()
            if (anime.isEmpty() || episode.isEmpty() || dub.isEmpty() ||
                source.isEmpty() || item.isEmpty() || observedAtEpochMs <= 0L
            ) return null

            return ReleaseEvent(
                eventId = stableId(anime, season, episode, dub, source, item),
                animeId = anime,
                seasonId = season,
                episodeNumber = episode,
                voiceoverId = dub,
                voiceoverName = voiceoverName.trim().ifEmpty { dub },
                videoSourceId = source,
                videoSourceName = videoSourceName.trim().ifEmpty { source },
                sourceItemId = item,
                publishedAtEpochMs = publishedAtEpochMs?.takeIf { it > 0L },
                firstObservedAtEpochMs = observedAtEpochMs,
                quality = quality?.trim()?.takeIf(String::isNotEmpty),
                videoAvailable = videoAvailable,
            )
        }

        internal fun stableId(
            anime: String,
            season: String,
            episode: String,
            voiceover: String,
            source: String,
            item: String,
        ): String {
            val canonical = listOf(anime, season, episode, voiceover, source, item)
                .joinToString(separator = "\u001f") { it.trim().lowercase(Locale.ROOT) }
            return MessageDigest.getInstance("SHA-256")
                .digest(canonical.toByteArray(StandardCharsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }
    }
}

@Serializable
data class ReleaseLedger(
    val schemaVersion: Int = ReleaseEvent.CURRENT_SCHEMA_VERSION,
    val events: List<ReleaseEvent> = emptyList(),
)

/**
 * Idempotent local merge API. It is ready to be called by feed scanners and a peer transport;
 * receiving an event repeatedly never creates another history row.
 */
@Singleton
class ReleaseHistoryStore @Inject constructor(
    private val cache: DocumentCacheStorage,
) {
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun all(): List<ReleaseEvent> = mutex.withLock { readLedger().events }

    suspend fun forAnime(animeId: String): List<ReleaseEvent> =
        all().asSequence()
            .filter { it.animeId == animeId }
            .sortedWith(
                compareByDescending<ReleaseEvent> {
                    it.publishedAtEpochMs ?: it.firstObservedAtEpochMs
                }.thenByDescending { it.firstObservedAtEpochMs }
            )
            .toList()

    /**
     * Returns independent forecasts for every known voiceover of one anime. Mirrors of the same
     * episode remain in the event list for history display, while ReleasePredictor counts them once.
     */
    suspend fun insightsForAnime(animeId: String, nowEpochMs: Long): List<ReleaseStreamInsight> =
        forAnime(animeId)
            .groupBy { it.seasonId to it.voiceoverId }
            .map { (_, stream) ->
                val latest = stream.maxByOrNull {
                    it.publishedAtEpochMs ?: it.firstObservedAtEpochMs
                }!!
                ReleaseStreamInsight(
                    voiceoverId = latest.voiceoverId,
                    voiceoverName = latest.voiceoverName,
                    eventCount = stream.size,
                    prediction = ReleasePredictor.predict(stream, nowEpochMs),
                )
            }
            .sortedWith(
                compareBy<ReleaseStreamInsight> {
                    it.prediction.expectedAtEpochMs ?: Long.MAX_VALUE
                }.thenBy { it.voiceoverName.lowercase(Locale.ROOT) }
            )

    /** Returns the number of genuinely new release events inserted. */
    suspend fun merge(incoming: Collection<ReleaseEvent>): Int = mutex.withLock {
        if (incoming.isEmpty()) return@withLock 0
        val existing = readLedger().events.associateByTo(linkedMapOf()) { it.eventId }
        var inserted = 0
        var changed = false

        incoming.asSequence().filter(::isValidForImport).forEach { candidate ->
            val current = existing[candidate.eventId]
            if (current == null) {
                existing[candidate.eventId] = candidate
                inserted++
                changed = true
            } else {
                val merged = current.copy(
                    publishedAtEpochMs = current.publishedAtEpochMs ?: candidate.publishedAtEpochMs,
                    lastObservedAtEpochMs = maxOf(
                        current.lastObservedAtEpochMs,
                        candidate.lastObservedAtEpochMs,
                    ),
                    quality = current.quality ?: candidate.quality,
                    videoAvailable = current.videoAvailable ?: candidate.videoAvailable,
                )
                if (merged != current) {
                    existing[candidate.eventId] = merged
                    changed = true
                }
            }
        }
        if (changed) writeLedger(existing.values.toList())
        inserted
    }

    private fun isValidForImport(event: ReleaseEvent): Boolean {
        if (event.schemaVersion != ReleaseEvent.CURRENT_SCHEMA_VERSION ||
            event.animeId.isBlank() || event.episodeNumber.isBlank() ||
            event.voiceoverId.isBlank() || event.videoSourceId.isBlank() ||
            event.sourceItemId.isBlank() || event.firstObservedAtEpochMs <= 0L ||
            event.lastObservedAtEpochMs < event.firstObservedAtEpochMs ||
            (event.publishedAtEpochMs != null && event.publishedAtEpochMs <= 0L)
        ) return false

        val expectedId = ReleaseEvent.stableId(
            event.animeId,
            event.seasonId,
            event.episodeNumber,
            event.voiceoverId,
            event.videoSourceId,
            event.sourceItemId,
        )
        return MessageDigest.isEqual(
            expectedId.toByteArray(StandardCharsets.US_ASCII),
            event.eventId.toByteArray(StandardCharsets.US_ASCII),
        )
    }

    private suspend fun readLedger(): ReleaseLedger {
        val raw = cache.read(CACHE_KEY) ?: return ReleaseLedger()
        return runCatching { json.decodeFromString<ReleaseLedger>(raw) }
            .getOrElse { ReleaseLedger() }
    }

    private suspend fun writeLedger(events: List<ReleaseEvent>) {
        val ledger = ReleaseLedger(events = events.sortedBy { it.eventId })
        cache.delete(CACHE_KEY)
        cache.getOrFetch(
            cacheKey = CACHE_KEY,
            ttlMs = Long.MAX_VALUE,
            decode = { json.decodeFromString<ReleaseLedger>(it) },
            encode = { json.encodeToString(ReleaseLedger.serializer(), it) },
            fetch = { ledger },
        )
    }

    private companion object {
        const val CACHE_KEY = "yanime:release-ledger:v1"
    }
}

data class ReleaseStreamInsight(
    val voiceoverId: String,
    val voiceoverName: String,
    val eventCount: Int,
    val prediction: ReleasePrediction,
)

enum class PredictionConfidence { HIGH, MEDIUM, LOW, INSUFFICIENT }

data class ReleasePrediction(
    val expectedAtEpochMs: Long?,
    val earliestAtEpochMs: Long?,
    val latestAtEpochMs: Long?,
    val confidence: PredictionConfidence,
    val samples: Int,
    val medianIntervalMs: Long?,
)

/**
 * Robust per-anime/season/voiceover predictor. Feed callers must pass one independent stream
 * (same anime, season and voiceover). Publication time is preferred; observation time is a
 * lower-quality fallback. Recent intervals have greater weight and outlier gaps are bounded.
 */
object ReleasePredictor {
    private const val MIN_INTERVAL_MS = 60L * 60L * 1000L
    private const val MAX_INTERVAL_MS = 120L * 24L * 60L * 60L * 1000L

    fun predict(events: List<ReleaseEvent>, nowEpochMs: Long): ReleasePrediction {
        val stream = events.firstOrNull()
            ?: return ReleasePrediction(
                null, null, null, PredictionConfidence.INSUFFICIENT, 0, null,
            )
        // Never mix another anime, season or voiceover into this stream.
        val episodeReleases = events.asSequence()
            .filter {
                it.animeId == stream.animeId &&
                    it.seasonId == stream.seasonId &&
                    it.voiceoverId == stream.voiceoverId
            }
            // One episode may have several mirrors/players. Count its earliest known
            // publication once, rather than allowing duplicate uploads to shrink intervals.
            .groupBy { it.episodeNumber.trim() }
            .mapNotNull { (episode, mirrors) ->
                val number = episode.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
                val publishedAt = mirrors.mapNotNull {
                    it.publishedAtEpochMs ?: it.firstObservedAtEpochMs
                }.filter { it > 0L }.minOrNull() ?: return@mapNotNull null
                number to publishedAt
            }
            .sortedBy { it.first }
            .toList()
        val timestamps = episodeReleases.map { it.second }
        val intervals = timestamps.zipWithNext { first, second -> second - first }
            .filter { it in MIN_INTERVAL_MS..MAX_INTERVAL_MS }
        if (intervals.size < 2) {
            return ReleasePrediction(
                null, null, null, PredictionConfidence.INSUFFICIENT, intervals.size + 1, null,
            )
        }

        val sorted = intervals.sorted()
        val median = median(sorted)
        val lower = (median * 0.5).toLong().coerceAtLeast(MIN_INTERVAL_MS)
        val upper = (median * 2.0).toLong().coerceAtMost(MAX_INTERVAL_MS)
        val bounded = intervals.map { it.coerceIn(lower, upper) }
        val recent = bounded.takeLast(5)
        val weightedMean = recent.mapIndexed { index, value ->
            value.toDouble() * (index + 1)
        }.sum() / (1..recent.size).sum()
        val estimate = (0.6 * median + 0.4 * weightedMean).toLong()
        val last = timestamps.last()
        val expected = (last + estimate).coerceAtLeast(nowEpochMs)
        val dispersion = sqrt(
            bounded.map { interval ->
                val delta = (interval - median).toDouble()
                delta * delta
            }.average()
        ) / median.coerceAtLeast(1L)
        val freshness = (nowEpochMs - last).coerceAtLeast(0L).toDouble() /
            median.coerceAtLeast(1L)

        val confidence = when {
            intervals.size >= 6 && dispersion < 0.25 && freshness < 2.0 ->
                PredictionConfidence.HIGH
            intervals.size >= 3 && dispersion < 0.65 && freshness < 3.5 ->
                PredictionConfidence.MEDIUM
            else -> PredictionConfidence.LOW
        }
        val spread = (median * (0.15 + dispersion.coerceAtMost(1.5))).toLong()
        return ReleasePrediction(
            expectedAtEpochMs = expected,
            earliestAtEpochMs = (expected - spread).coerceAtLeast(last),
            latestAtEpochMs = expected + spread,
            confidence = confidence,
            samples = intervals.size + 1,
            medianIntervalMs = median,
        )
    }

    private fun median(values: List<Long>): Long =
        if (values.size % 2 == 1) values[values.size / 2]
        else (
            (values[values.size / 2 - 1].toDouble() + values[values.size / 2]) / 2.0
        ).toLong()
}
