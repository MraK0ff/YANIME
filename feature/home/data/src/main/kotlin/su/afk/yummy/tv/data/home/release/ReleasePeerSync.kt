package su.afk.yummy.tv.data.home.release

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Versioned, transport-neutral envelope for exchanging public release metadata between devices.
 *
 * The envelope intentionally contains no account id, device id, watch history, personal lists,
 * credentials, playback URL or other user-specific data. A nearby/Bluetooth/LAN/WebRTC transport
 * can carry the encoded bytes without changing the ledger format.
 */
@Serializable
data class ReleaseSyncPacket(
    val protocolVersion: Int = CURRENT_PROTOCOL_VERSION,
    val createdAtEpochMs: Long,
    val packetId: String,
    val events: List<ReleaseEvent>,
) {
    companion object {
        const val CURRENT_PROTOCOL_VERSION = 1
    }
}

sealed interface ReleasePacketDecodeResult {
    data class Valid(val packet: ReleaseSyncPacket) : ReleasePacketDecodeResult
    data class Invalid(val reason: Reason) : ReleasePacketDecodeResult

    enum class Reason {
        TOO_LARGE,
        MALFORMED,
        UNSUPPORTED_VERSION,
        TOO_MANY_EVENTS,
        INVALID_TIMESTAMP,
        INVALID_EVENT,
        INVALID_PACKET_ID,
    }
}

/** Strict packet codec. Invalid input is rejected as a whole; partial imports are never applied. */
object ReleaseSyncCodec {
    const val MAX_PACKET_BYTES = 2 * 1024 * 1024
    const val MAX_EVENTS_PER_PACKET = 5_000
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun encode(events: Collection<ReleaseEvent>, createdAtEpochMs: Long): ByteArray? {
        if (createdAtEpochMs <= 0L || events.size > MAX_EVENTS_PER_PACKET) return null
        val stableEvents = events.distinctBy { it.eventId }.sortedBy { it.eventId }
        if (stableEvents.any { !isValid(it) }) return null
        val canonical = json.encodeToString(
            ReleaseSyncPacket.serializer(),
            ReleaseSyncPacket(
                createdAtEpochMs = createdAtEpochMs,
                packetId = packetId(stableEvents),
                events = stableEvents,
            ),
        )
        val bytes = canonical.toByteArray(StandardCharsets.UTF_8)
        return bytes.takeIf { it.size <= MAX_PACKET_BYTES }
    }

    fun decode(bytes: ByteArray): ReleasePacketDecodeResult {
        if (bytes.size > MAX_PACKET_BYTES) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.TOO_LARGE)
        }
        val packet = try {
            json.decodeFromString<ReleaseSyncPacket>(bytes.toString(StandardCharsets.UTF_8))
        } catch (_: Exception) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.MALFORMED)
        }
        if (packet.protocolVersion != ReleaseSyncPacket.CURRENT_PROTOCOL_VERSION) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.UNSUPPORTED_VERSION)
        }
        if (packet.createdAtEpochMs <= 0L) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.INVALID_TIMESTAMP)
        }
        if (packet.events.size > MAX_EVENTS_PER_PACKET) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.TOO_MANY_EVENTS)
        }
        if (packet.events.any { !isValid(it) }) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.INVALID_EVENT)
        }
        if (packet.packetId != packetId(packet.events.distinctBy { it.eventId }.sortedBy { it.eventId })) {
            return ReleasePacketDecodeResult.Invalid(ReleasePacketDecodeResult.Reason.INVALID_PACKET_ID)
        }
        return ReleasePacketDecodeResult.Valid(packet.copy(
            events = packet.events.distinctBy { it.eventId }.sortedBy { it.eventId },
        ))
    }

    private fun isValid(event: ReleaseEvent): Boolean {
        if (event.schemaVersion != ReleaseEvent.CURRENT_SCHEMA_VERSION ||
            event.animeId.isBlank() || event.episodeNumber.isBlank() ||
            event.voiceoverId.isBlank() || event.videoSourceId.isBlank() ||
            event.sourceItemId.isBlank() || event.firstObservedAtEpochMs <= 0L ||
            event.lastObservedAtEpochMs < event.firstObservedAtEpochMs ||
            (event.publishedAtEpochMs != null && event.publishedAtEpochMs <= 0L) ||
            event.eventId.length > 128 || event.animeId.length > 256 ||
            event.seasonId.length > 256 || event.episodeNumber.length > 64 ||
            event.voiceoverId.length > 256 || event.voiceoverName.length > 256 ||
            event.videoSourceId.length > 256 || event.videoSourceName.length > 256 ||
            event.sourceItemId.length > 512 || (event.quality?.length ?: 0) > 64
        ) return false
        val expected = ReleaseEvent.stableId(
            event.animeId, event.seasonId, event.episodeNumber,
            event.voiceoverId, event.videoSourceId, event.sourceItemId,
        )
        return MessageDigest.isEqual(
            expected.toByteArray(StandardCharsets.US_ASCII),
            event.eventId.toByteArray(StandardCharsets.US_ASCII),
        )
    }

    private fun packetId(events: List<ReleaseEvent>): String {
        // Include publication timestamps and descriptive metadata, not only stable IDs:
        // a peer must not be able to alter a date while keeping the same packet fingerprint.
        val canonical = json.encodeToString(events)
        return MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}

/**
 * Application-facing import/export boundary. A transport must be explicitly supplied by the
 * platform integration; this class never opens sockets, starts discovery, or transmits in the
 * background on its own.
 */
@Singleton
class ReleasePeerSyncService @Inject constructor(
    private val historyStore: ReleaseHistoryStore,
) {
    suspend fun createPacket(nowEpochMs: Long): ByteArray? =
        ReleaseSyncCodec.encode(historyStore.all(), nowEpochMs)

    /**
     * Splits a large ledger into independently validated packets. If one record cannot fit
     * within the wire limits, the operation fails rather than silently dropping history.
     */
    suspend fun createPackets(nowEpochMs: Long): List<ByteArray>? {
        if (nowEpochMs <= 0L) return null
        val events = historyStore.all()
        if (events.isEmpty()) return emptyList()
        val result = mutableListOf<ByteArray>()
        suspend fun appendChunk(chunk: List<ReleaseEvent>): Boolean {
            val encoded = ReleaseSyncCodec.encode(chunk, nowEpochMs)
            if (encoded != null) {
                result += encoded
                return true
            }
            if (chunk.size <= 1) return false
            val middle = chunk.size / 2
            return appendChunk(chunk.subList(0, middle)) &&
                appendChunk(chunk.subList(middle, chunk.size))
        }
        for (chunk in events.chunked(ReleaseSyncCodec.MAX_EVENTS_PER_PACKET)) {
            if (!appendChunk(chunk)) return null
        }
        return result
    }

    suspend fun acceptPacket(payload: ByteArray): ReleasePacketDecodeResult {
        val decoded = ReleaseSyncCodec.decode(payload)
        if (decoded is ReleasePacketDecodeResult.Valid) {
            historyStore.merge(decoded.packet.events)
        }
        return decoded
    }
}
