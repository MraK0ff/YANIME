package su.afk.yanime.desktop.catalog

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val YANI_BASE_URL = "https://api.yani.tv"

@Serializable
internal data class SearchResponse(val response: List<AnimeDto> = emptyList())

@Serializable
internal data class AnimeDto(
    @SerialName("anime_id") val id: Int? = null,
    val title: String = "",
    val description: String = "",
    val poster: PosterDto? = null,
    val rating: RatingDto? = null,
    val year: Int? = null,
)

@Serializable
internal data class PosterDto(
    val small: String? = null,
    val medium: String? = null,
    val big: String? = null,
    val fullsize: String? = null,
    val mega: String? = null,
)

@Serializable
internal data class RatingDto(val average: Double? = null)

@Serializable
internal data class AnimeDetailsResponse(val response: AnimeDetailsDto = AnimeDetailsDto())

@Serializable
internal data class AnimeDetailsDto(
    @SerialName("anime_id") val id: Int? = null,
    @SerialName("anime_url") val url: String = "",
    val title: String = "",
    val description: String = "",
    val poster: PosterDto? = null,
    val rating: RatingDto? = null,
    val genres: List<AnimeNamedDto> = emptyList(),
    val year: Int? = null,
    @SerialName("min_age") val minAge: AnimeAgeDto? = null,
    @SerialName("anime_status") val status: AnimeStatusDto? = null,
    val type: AnimeTypeDto? = null,
    val episodes: AnimeEpisodesInfoDto? = null,
)

@Serializable
internal data class AnimeNamedDto(val title: String = "")

@Serializable
internal data class AnimeAgeDto(val value: Int? = null, val title: String? = null)

@Serializable
internal data class AnimeStatusDto(val title: String? = null)

@Serializable
internal data class AnimeTypeDto(val name: String? = null)

@Serializable
internal data class AnimeEpisodesInfoDto(val count: Int? = null, val aired: Int? = null)

@Serializable
internal data class AnimeVideosResponse(val response: List<AnimeVideoDto> = emptyList())

@Serializable
internal data class AnimeVideoDto(
    @SerialName("video_id") val id: Int = 0,
    val number: String = "",
    @SerialName("iframe_url") val iframeUrl: String = "",
    val duration: Int? = null,
    val data: AnimeVideoDataDto = AnimeVideoDataDto(),
)

@Serializable
internal data class AnimeVideoDataDto(val player: String = "", val dubbing: String = "")

internal data class DesktopAnimeDetails(
    val description: String,
    val genres: List<String>,
    val status: String?,
    val type: String?,
    val ageRating: String?,
    val episodeCount: Int?,
)

internal data class DesktopVideo(
    val id: Int,
    val number: String,
    val player: String,
    val dubbing: String,
    val iframeUrl: String,
)

internal data class DesktopAnime(
    val id: Int,
    val title: String,
    val description: String,
    val posterUrl: String?,
    val rating: Double?,
    val year: Int?,
)

internal data class DesktopSearchPage(
    val items: List<DesktopAnime>,
    val nextOffset: Int,
    val canLoadMore: Boolean,
)

internal class DesktopCatalogApi : AutoCloseable {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 20_000
        }
        expectSuccess = true
    }

    suspend fun search(query: String, offset: Int = 0, limit: Int = 30): DesktopSearchPage {
        val response = client.get("$YANI_BASE_URL/anime") {
            query.trim().takeIf(String::isNotEmpty)?.let { parameter("q", it) }
            parameter("sort", "top")
            parameter("sort_forward", true)
            parameter("limit", limit.coerceIn(1, 50))
            parameter("offset", offset.coerceAtLeast(0))
        }.body<SearchResponse>()

        val items = response.response.mapNotNull { dto ->
            val id = dto.id ?: return@mapNotNull null
            val poster = dto.poster?.mega ?: dto.poster?.big ?: dto.poster?.medium ?: dto.poster?.small
            DesktopAnime(
                id = id,
                title = dto.title.ifBlank { "Аниме #$id" },
                description = dto.description,
                posterUrl = poster?.takeIf(String::isNotBlank)?.let(::normalizePosterUrl),
                rating = dto.rating?.average?.takeIf { it > 0.0 },
                year = dto.year,
            )
        }
        return DesktopSearchPage(
            items = items,
            nextOffset = offset + response.response.size,
            canLoadMore = response.response.size >= limit,
        )
    }

    suspend fun getDetails(id: Int): DesktopAnimeDetails {
        val dto = client.get("$YANI_BASE_URL/anime/$id").body<AnimeDetailsResponse>().response
        return DesktopAnimeDetails(
            description = dto.description,
            genres = dto.genres.map { it.title }.filter(String::isNotBlank),
            status = dto.status?.title,
            type = dto.type?.name,
            ageRating = dto.minAge?.title,
            episodeCount = dto.episodes?.count,
        )
    }

    suspend fun getVideos(id: Int): List<DesktopVideo> =
        client.get("$YANI_BASE_URL/anime/$id/videos").body<AnimeVideosResponse>().response.map {
            DesktopVideo(it.id, it.number, it.data.player, it.data.dubbing, it.iframeUrl)
        }

    suspend fun randomAnime(): DesktopAnime? = searchRandom()

    private suspend fun searchRandom(): DesktopAnime? {
        val dto = client.get("$YANI_BASE_URL/anime") {
            parameter("sort", "random")
            parameter("limit", 1)
            parameter("offset", 0)
        }.body<SearchResponse>().response.firstOrNull() ?: return null
        val id = dto.id ?: return null
        return DesktopAnime(
            id = id,
            title = dto.title.ifBlank { "Аниме #$id" },
            description = dto.description,
            posterUrl = (dto.poster?.mega ?: dto.poster?.big ?: dto.poster?.medium ?: dto.poster?.small)
                ?.takeIf(String::isNotBlank)?.let(::normalizePosterUrl),
            rating = dto.rating?.average?.takeIf { it > 0.0 },
            year = dto.year,
        )
    }

    override fun close() = client.close()

    private fun normalizePosterUrl(raw: String): String? {
        val value = raw.trim()
        return when {
            value.startsWith("//") -> "https:$value"
            value.startsWith("https://", ignoreCase = true) -> value
            value.startsWith("http://", ignoreCase = true) -> "https://" + value.substringAfter("://")
            else -> null
        }
    }
}
