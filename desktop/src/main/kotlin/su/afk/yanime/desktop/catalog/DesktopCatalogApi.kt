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
internal data class GenreListResponse(val response: GenreListDto = GenreListDto())

@Serializable
internal data class GenreListDto(
    val genres: List<GenreDto> = emptyList(),
    val groups: List<GenreGroupDto> = emptyList(),
)

@Serializable
internal data class GenreDto(
    val title: String = "",
    val value: Int? = null,
    @SerialName("group_id") val groupId: Int? = null,
)

@Serializable
internal data class GenreGroupDto(val title: String = "", val id: Int? = null)

internal data class DesktopGenre(val id: String, val title: String, val groupId: Int)

internal data class DesktopGenreGroup(val id: Int, val title: String)

internal data class DesktopFilterOptions(
    val genres: List<DesktopGenre> = emptyList(),
    val groups: List<DesktopGenreGroup> = emptyList(),
)

internal data class DesktopSearchFilters(
    val genres: Set<String> = emptySet(),
    val excludedGenres: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val statuses: Set<String> = emptySet(),
    val seasons: Set<String> = emptySet(),
    val ageRatings: Set<Int> = emptySet(),
    val fromYear: Int? = null,
    val toYear: Int? = null,
    val sort: String = "top",
    val sortForward: Boolean = true,
)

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
internal data class AnimeScheduleResponse(val response: List<AnimeScheduleDto> = emptyList())

@Serializable
internal data class AnimeScheduleDto(
    @SerialName("anime_id") val id: Int? = null,
    val title: String = "",
    val poster: PosterDto? = null,
    val episodes: AnimeScheduleEpisodesDto? = null,
)

@Serializable
internal data class AnimeScheduleEpisodesDto(
    val count: Int? = null,
    val aired: Int? = null,
    @SerialName("next_date") val nextDate: Long? = null,
    @SerialName("prev_date") val prevDate: Long? = null,
)

internal data class DesktopScheduleItem(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val episodeCount: Int?,
    val airedCount: Int?,
    val nextDateEpochSeconds: Long?,
)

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

    suspend fun search(query: String, offset: Int = 0, limit: Int = 30, filters: DesktopSearchFilters = DesktopSearchFilters()): DesktopSearchPage {
        val response = client.get("$YANI_BASE_URL/anime") {
            query.trim().takeIf(String::isNotEmpty)?.let { parameter("q", it) }
            filters.genres.forEach { parameter("genres", it) }
            filters.excludedGenres.forEach { parameter("exclude_genres", it) }
            filters.types.forEach { parameter("types", it) }
            filters.statuses.forEach { parameter("status", it) }
            filters.seasons.forEach { parameter("season", it) }
            filters.ageRatings.forEach { parameter("min_age", it) }
            filters.fromYear?.let { parameter("from_year", it) }
            filters.toYear?.let { parameter("to_year", it) }
            parameter("sort", filters.sort)
            parameter("sort_forward", filters.sortForward)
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

    suspend fun getFilterOptions(): DesktopFilterOptions {
        val response = client.get("$YANI_BASE_URL/anime/genres").body<GenreListResponse>().response
        return DesktopFilterOptions(
            genres = response.genres.mapNotNull { genre ->
                val id = genre.value ?: return@mapNotNull null
                val group = genre.groupId ?: return@mapNotNull null
                genre.title.takeIf(String::isNotBlank)?.let { DesktopGenre(id.toString(), it, group) }
            },
            groups = response.groups.mapNotNull { group ->
                val id = group.id ?: return@mapNotNull null
                group.title.takeIf(String::isNotBlank)?.let { DesktopGenreGroup(id, it) }
            },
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

    suspend fun getSchedule(): List<DesktopScheduleItem> =
        client.get("$YANI_BASE_URL/anime/schedule").body<AnimeScheduleResponse>().response.mapNotNull { dto ->
            val id = dto.id ?: return@mapNotNull null
            DesktopScheduleItem(
                id = id,
                title = dto.title.ifBlank { "Аниме #$id" },
                posterUrl = (dto.poster?.mega ?: dto.poster?.big ?: dto.poster?.medium ?: dto.poster?.small)
                    ?.takeIf(String::isNotBlank)?.let(::normalizePosterUrl),
                episodeCount = dto.episodes?.count,
                airedCount = dto.episodes?.aired,
                nextDateEpochSeconds = dto.episodes?.nextDate?.takeIf { it > 0 },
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
