package su.afk.yummy.tv.feature.schedule.mapper

import su.afk.yummy.tv.domain.schedule.model.AnimeScheduleDay
import su.afk.yummy.tv.feature.schedule.model.ScheduleDayUi
import su.afk.yummy.tv.feature.schedule.model.ScheduleReleaseUi
import su.afk.yummy.tv.feature.schedule.model.ScheduleTimelineUi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

internal fun List<AnimeScheduleDay>.toTimelineUi(
    zone: ZoneId = ZoneId.systemDefault(),
    now: ZonedDateTime = ZonedDateTime.now(zone),
    selectedEpochDay: Long? = null,
    prioritizedAnimeIds: Set<Int> = emptySet(),
    favoriteAnimeIds: Set<Int> = emptySet(),
    libraryOnly: Boolean = false,
    libraryAnimeIds: Set<Int> = emptySet(),
): ScheduleTimelineUi {
    val today = now.toLocalDate()
    val dayGroups = toUiDayGroups(
        zone = zone,
        today = today,
        prioritizedAnimeIds = prioritizedAnimeIds,
        favoriteAnimeIds = favoriteAnimeIds,
        libraryOnly = libraryOnly,
        libraryAnimeIds = libraryAnimeIds,
    )
    val availableEpochDays = dayGroups.map { it.date.toEpochDay() }
    val nextSelectedEpochDay = selectedEpochDay(
        availableEpochDays = availableEpochDays,
        todayEpochDay = today.toEpochDay(),
        selectedEpochDay = selectedEpochDay,
    )

    return ScheduleTimelineUi(
        zone = zone,
        now = now,
        dayGroups = dayGroups,
        selectedEpochDay = nextSelectedEpochDay,
    )
}

internal fun ScheduleTimelineUi.withSelectedDay(epochDay: Long): ScheduleTimelineUi =
    copy(selectedEpochDay = epochDay.takeIf { it in availableEpochDays } ?: selectedEpochDay)

private fun selectedEpochDay(
    availableEpochDays: List<Long>,
    todayEpochDay: Long,
    selectedEpochDay: Long?,
): Long? =
    selectedEpochDay?.takeIf { it in availableEpochDays }
        ?: availableEpochDays.firstOrNull { it == todayEpochDay }
        ?: availableEpochDays.firstOrNull { it > todayEpochDay }
        ?: availableEpochDays.lastOrNull()

private fun List<AnimeScheduleDay>.toUiDayGroups(
    zone: ZoneId,
    today: LocalDate,
    prioritizedAnimeIds: Set<Int>,
    favoriteAnimeIds: Set<Int>,
    libraryOnly: Boolean,
    libraryAnimeIds: Set<Int>,
): List<ScheduleDayUi> =
    flatMap { it.items }
        .flatMap { item ->
            val isFromSelectedList = item.animeId in prioritizedAnimeIds
            val isFavorite = item.animeId in favoriteAnimeIds
            buildList {
                // У анонсов prev_date — общая дата-заглушка, поэтому берём его только если серии выходили.
                item.previousDateEpochSeconds?.takeIf { (item.airedEpisodes ?: 0) > 0 }?.let { previousDate ->
                    add(
                        ScheduleReleaseUi(
                            item = item,
                            epochSeconds = previousDate,
                            episode = item.airedEpisodes ?: 0,
                            aired = true,
                            isFromSelectedList = isFromSelectedList,
                            isFavorite = isFavorite,
                        )
                    )
                }
                item.nextDateEpochSeconds?.let { nextDate ->
                    add(
                        ScheduleReleaseUi(
                            item = item,
                            epochSeconds = nextDate,
                            episode = (item.airedEpisodes ?: 0) + 1,
                            aired = false,
                            isFromSelectedList = isFromSelectedList,
                            isFavorite = isFavorite,
                        )
                    )
                }
            }
        }
        .filter { release ->
            !libraryOnly || release.item.animeId in libraryAnimeIds || release.isFromSelectedList || release.isFavorite
        }
        .filter { release ->
            Instant.ofEpochSecond(release.epochSeconds).atZone(zone).toLocalDate() >= today.minusDays(1)
        }
        // Разные серии могут делить один timestamp; dedup по тому же ключу, что и LazyColumn.
        .sortedBy { it.epochSeconds }
        .distinctBy { it.focusKey }
        .groupBy { release ->
            Instant.ofEpochSecond(release.epochSeconds).atZone(zone).toLocalDate()
        }
        .toSortedMap()
        .map { (date, items) ->
            ScheduleDayUi(
                date = date,
                weekdayLabel = date.dayOfWeek
                    .getDisplayName(TextStyle.SHORT_STANDALONE, Locale.getDefault())
                    .trimEnd('.')
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                items = items.sortedBy { it.epochSeconds },
                isToday = date == today,
            )
        }
