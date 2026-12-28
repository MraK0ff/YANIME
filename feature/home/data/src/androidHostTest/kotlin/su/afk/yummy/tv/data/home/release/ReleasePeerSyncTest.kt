package su.afk.yummy.tv.data.home.release

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleasePeerSyncTest {

    @Test
    fun `packet round trip is deterministic and deduplicates events`() {
        val first = event(1, "main")
        val mirror = event(1, "mirror")
        val events = listOf(first, mirror, first)

        val encoded = ReleaseSyncCodec.encode(events, 10_000L)!!
        val decoded = ReleaseSyncCodec.decode(encoded)

        assertTrue(decoded is ReleasePacketDecodeResult.Valid)
        val packet = (decoded as ReleasePacketDecodeResult.Valid).packet
        assertEquals(2, packet.events.size)
        assertEquals(packet.events.map { it.eventId }.sorted(), packet.events.map { it.eventId })
        assertEquals(encoded.toList(), ReleaseSyncCodec.encode(events.reversed(), 10_000L)!!.toList())
    }

    @Test
    fun `malformed and oversized payloads are rejected`() {
        assertTrue(
            ReleaseSyncCodec.decode(byteArrayOf(0x7b, 0x7d)) is
                ReleasePacketDecodeResult.Invalid,
        )
        assertEquals(
            ReleasePacketDecodeResult.Reason.TOO_LARGE,
            (ReleaseSyncCodec.decode(ByteArray(ReleaseSyncCodec.MAX_PACKET_BYTES + 1))
                as ReleasePacketDecodeResult.Invalid).reason,
        )
    }

    @Test
    fun `packet rejects event with forged identity`() {
        val forged = event(1, "main").copy(eventId = "not-a-valid-event-id")
        assertFalse(ReleaseSyncCodec.encode(listOf(forged), 10_000L) != null)
    }

    @Test
    fun `tampered publication time invalidates packet fingerprint`() {
        val encoded = ReleaseSyncCodec.encode(listOf(event(1, "main")), 100_000_000L)!!
        val json = encoded.decodeToString()
        val tampered = json.replace(
            "\"publishedAtEpochMs\":86400000",
            "\"publishedAtEpochMs\":86400001",
        )
        assertTrue(tampered != json)
        assertEquals(
            ReleasePacketDecodeResult.Reason.INVALID_PACKET_ID,
            (ReleaseSyncCodec.decode(tampered.encodeToByteArray())
                as ReleasePacketDecodeResult.Invalid).reason,
        )
    }

    @Test
    fun `predictor counts an episode once across alternate mirrors`() {
        val day = 24L * 60L * 60L * 1000L
        val events = listOf(
            event(1, "main", day),
            event(1, "mirror", day + 10_000L),
            event(2, "main", day * 2),
            event(3, "main", day * 3),
        )

        val prediction = ReleasePredictor.predict(events, day * 3)

        assertEquals(3, prediction.samples)
        assertEquals(day, prediction.medianIntervalMs)
        assertEquals(PredictionConfidence.LOW, prediction.confidence)
    }

    private fun event(
        episode: Int,
        source: String,
        publishedAt: Long = episode * 86_400_000L,
    ): ReleaseEvent = ReleaseEvent.create(
        animeId = "anime-42",
        seasonId = "season-1",
        episodeNumber = episode.toString(),
        voiceoverId = "dub-a",
        voiceoverName = "Dub A",
        videoSourceId = source,
        videoSourceName = source,
        sourceItemId = "item-$episode-$source",
        publishedAtEpochMs = publishedAt,
        observedAtEpochMs = publishedAt + 1_000L,
    )!!
}
