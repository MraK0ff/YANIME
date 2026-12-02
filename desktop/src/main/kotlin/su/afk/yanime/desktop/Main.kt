package su.afk.yanime.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.launch
import su.afk.yanime.desktop.catalog.DesktopAnime
import su.afk.yanime.desktop.catalog.DesktopCatalogApi
import su.afk.yanime.desktop.catalog.DesktopPoster
import su.afk.yanime.desktop.catalog.DesktopAnimeDetails
import su.afk.yanime.desktop.catalog.DesktopVideo
import su.afk.yanime.desktop.catalog.DesktopSearchFilters
import su.afk.yanime.desktop.catalog.DesktopFilterOptions
import su.afk.yanime.desktop.catalog.DesktopScheduleItem
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.awt.Desktop
import java.io.File
import java.net.URI
import java.nio.file.Path
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private enum class DesktopPage(val title: String) {
    CATALOG("Каталог"),
    LIBRARY("Моя библиотека"),
    HISTORY("История"),
    SCHEDULE("Расписание"),
    SETTINGS("Настройки"),
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "YANIME",
        state = rememberWindowState(size = DpSize(1240.dp, 820.dp)),
    ) {
        var settings by remember { mutableStateOf(DesktopSettingsStore.load()) }
        var page by remember { mutableStateOf(DesktopPage.CATALOG) }
        var library by remember { mutableStateOf(DesktopLibraryStore.load()) }
        val density = LocalDensity.current
        MaterialTheme(colorScheme = if (settings.darkTheme) darkColorScheme() else lightColorScheme()) {
            CompositionLocalProvider(LocalDensity provides Density(density = density.density * settings.uiScale, fontScale = density.fontScale)) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("YANIME", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(16.dp))
                        DesktopPage.entries.forEach { item ->
                            TextButton(onClick = { page = item }) {
                                if (page == item) Text(item.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                else Text(item.title)
                            }
                        }
                    }
                    HorizontalDivider()
                    when (page) {
                        DesktopPage.CATALOG -> CatalogScreen(
                            library = library,
                            updateLibrary = { next -> library = next; DesktopLibraryStore.save(next) },
                        )
                        DesktopPage.LIBRARY -> LibraryScreen(
                            library = library,
                            updateLibrary = { next -> library = next; DesktopLibraryStore.save(next) },
                        )
                        DesktopPage.SCHEDULE -> ScheduleScreen()
                        DesktopPage.HISTORY -> HistoryScreen(
                            history = library.history,
                            remove = { entry ->
                                val next = library.copy(history = library.history.filterNot { it.animeId == entry.animeId && it.sourceUrl == entry.sourceUrl })
                                library = next
                                DesktopLibraryStore.save(next)
                            },
                            clear = {
                                val next = library.copy(history = emptyList())
                                library = next
                                DesktopLibraryStore.save(next)
                            },
                            open = { entry -> openExternal(entry.sourceUrl) },
                        )
                        DesktopPage.SETTINGS -> SettingsScreen(
                            settings = settings,
                            updateSettings = { settings = it; DesktopSettingsStore.save(it) },
                            library = library,
                            updateLibrary = { next -> library = next; DesktopLibraryStore.save(next) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogScreen(
    library: DesktopLibrarySnapshot,
    updateLibrary: (DesktopLibrarySnapshot) -> Unit,
) {
    val api = remember { DesktopCatalogApi() }
    DisposableEffect(api) { onDispose { api.close() } }
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<DesktopAnime>()) }
    var selected by remember { mutableStateOf<DesktopAnime?>(null) }
    var details by remember { mutableStateOf<DesktopAnimeDetails?>(null) }
    var videos by remember { mutableStateOf(emptyList<DesktopVideo>()) }
    var detailsLoading by remember { mutableStateOf(false) }
    var detailsError by remember { mutableStateOf<String?>(null) }
    var filters by remember { mutableStateOf(DesktopSearchFilters()) }
    var filterOptions by remember { mutableStateOf(DesktopFilterOptions()) }
    var showFilters by remember { mutableStateOf(false) }
    var filterError by remember { mutableStateOf<String?>(null) }
    var offset by remember { mutableIntStateOf(0) }
    var canLoadMore by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun search(reset: Boolean, usingFilters: DesktopSearchFilters = filters) {
        if (loading) return
        loading = true
        error = null
        scope.launch {
            runCatching { api.search(query, if (reset) 0 else offset, filters = usingFilters) }
                .onSuccess { page ->
                    results = if (reset) page.items else (results + page.items).distinctBy { it.id }
                    offset = page.nextOffset
                    canLoadMore = page.canLoadMore
                    if (reset) selected = null
                }
                .onFailure { error = it.message ?: "Не удалось загрузить каталог" }
            loading = false
        }
    }

    fun selectAnime(anime: DesktopAnime) {
        selected = anime
        details = null
        videos = emptyList()
        detailsError = null
        detailsLoading = true
        scope.launch {
            runCatching { api.getDetails(anime.id) }
                .onSuccess { details = it }
                .onFailure { detailsError = it.message ?: "Не удалось загрузить подробности" }
            runCatching { api.getVideos(anime.id) }
                .onSuccess { videos = it }
                .onFailure { if (detailsError == null) detailsError = it.message ?: "Не удалось загрузить серии" }
            detailsLoading = false
        }
    }

    fun toggleSaved(anime: DesktopAnime) {
        val existing = library.saved.any { it.id == anime.id }
        val saved = if (existing) library.saved.filterNot { it.id == anime.id }
        else listOf(DesktopSavedAnime(anime.id, anime.title, anime.description, anime.posterUrl, anime.rating, anime.year)) + library.saved
        updateLibrary(library.copy(saved = saved))
    }

    LaunchedEffect(Unit) {
        search(true)
        runCatching { api.getFilterOptions() }.onSuccess { filterOptions = it }.onFailure { filterError = it.message ?: "Не удалось загрузить жанры" }
    }

    Row(Modifier.fillMaxSize().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Text("Каталог аниме", style = MaterialTheme.typography.headlineMedium)
            Text("Каталог Yani.tv. Избранное и история хранятся локально на этом устройстве.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Название аниме") },
                )
                Button(onClick = { search(true) }, enabled = !loading) { Text("Найти") }
                OutlinedButton(onClick = { showFilters = true }) { Text(if (filters.activeCount() == 0) "Фильтры" else "Фильтры · ${filters.activeCount()}") }
                OutlinedButton(
                    onClick = {
                        if (!loading) scope.launch {
                            loading = true
                            error = null
                            runCatching { api.randomAnime() }
                                .onSuccess { anime -> if (anime != null) selectAnime(anime) else error = "Аниме не найдено" }
                                .onFailure { error = it.message ?: "Ошибка запроса" }
                            loading = false
                        }
                    },
                    enabled = !loading,
                ) { Text("Случайное") }
            }
            Spacer(Modifier.height(14.dp))
            if (loading && results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (error != null && results.isEmpty()) {
                EmptyState(error ?: "Ошибка") { search(true) }
            } else if (results.isEmpty()) {
                EmptyState("По запросу ничего не найдено") { search(true) }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(155.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(results, key = { it.id }) { anime ->
                        Card(
                            onClick = { selectAnime(anime) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected?.id == anime.id) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        ) {
                            Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                DesktopPoster(anime.posterUrl, anime.title, Modifier.fillMaxWidth().aspectRatio(.70f))
                                Text(anime.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOfNotNull(anime.year?.toString(), anime.rating?.let { "★ %.1f".format(it) }).joinToString(" · "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${results.size} результатов", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (canLoadMore) OutlinedButton(onClick = { search(false) }, enabled = !loading) {
                        if (loading) CircularProgressIndicator(Modifier.size(18.dp)) else Text("Загрузить ещё")
                    }
                }
            }
            if (error != null && results.isNotEmpty()) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }

        selected?.let { anime ->
            Card(Modifier.width(310.dp).fillMaxHeight()) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DesktopPoster(anime.posterUrl, anime.title, Modifier.fillMaxWidth().aspectRatio(.72f))
                    Text(anime.title, style = MaterialTheme.typography.titleLarge)
                    Text(listOfNotNull(anime.year?.toString(), anime.rating?.let { "★ %.1f".format(it) }).joinToString(" · "))
                    OutlinedButton(
                        onClick = { toggleSaved(anime) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (library.saved.any { it.id == anime.id }) "Убрать из библиотеки" else "Добавить в библиотеку")
                    }
                    if (detailsLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(Modifier.size(18.dp))
                            Text("Загрузка подробностей…")
                        }
                    }
                    detailsError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    details?.let { info ->
                        Text(listOfNotNull(info.type, info.status, info.ageRating).joinToString(" · "), style = MaterialTheme.typography.labelMedium)
                        info.episodeCount?.let { Text("Эпизодов: $it") }
                        if (info.genres.isNotEmpty()) Text("Жанры: ${info.genres.joinToString(", ")}")
                        Text(info.description.ifBlank { "Описание отсутствует." })
                    } ?: Text(anime.description.ifBlank { "Описание отсутствует." })
                    if (videos.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Серии и источники", style = MaterialTheme.typography.titleMedium)
                        videos.forEach { video ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    listOfNotNull(
                                        video.number.takeIf(String::isNotBlank)?.let { "Серия $it" },
                                        video.dubbing.takeIf(String::isNotBlank),
                                        video.player.takeIf(String::isNotBlank),
                                    ).joinToString(" · ").ifBlank { "Видео ${video.id}" },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (openExternal(video.iframeUrl)) {
                                            val entry = DesktopWatchEntry(
                                                animeId = anime.id,
                                                title = anime.title,
                                                posterUrl = anime.posterUrl,
                                                episode = video.number,
                                                dubbing = video.dubbing,
                                                player = video.player,
                                                sourceUrl = video.iframeUrl,
                                            )
                                            updateLibrary(
                                                library.copy(
                                                    history = listOf(entry) + library.history.filterNot {
                                                        it.animeId == entry.animeId && it.sourceUrl == entry.sourceUrl
                                                    },
                                                ),
                                            )
                                        }
                                    },
                                    enabled = isHttpUrl(video.iframeUrl) && Desktop.isDesktopSupported(),
                                ) { Text("Открыть источник") }
                            }
                        }
                    } else if (!detailsLoading) {
                        Text(
                            "Список видео для этой записи не предоставлен API.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { selected = null; details = null; videos = emptyList() }) { Text("Закрыть") }
                }
            }
        }
    }

    if (showFilters) {
        DesktopFilterDialog(
            initial = filters,
            options = filterOptions,
            loadingError = filterError,
            onDismiss = { showFilters = false },
            onApply = { filters = it; showFilters = false; search(true, it) },
            onReset = { val cleared = DesktopSearchFilters(); filters = cleared; showFilters = false; search(true, cleared) },
        )
    }
}

@Composable
private fun DesktopFilterDialog(
    initial: DesktopSearchFilters,
    options: DesktopFilterOptions,
    loadingError: String?,
    onDismiss: () -> Unit,
    onApply: (DesktopSearchFilters) -> Unit,
    onReset: () -> Unit,
) {
    var filters by remember(initial) { mutableStateOf(initial) }
    var fromYear by remember(initial) { mutableStateOf(initial.fromYear?.toString().orEmpty()) }
    var toYear by remember(initial) { mutableStateOf(initial.toYear?.toString().orEmpty()) }
    var sortExpanded by remember { mutableStateOf(false) }
    val sorts = listOf("top" to "Популярность", "rating" to "Рейтинг", "rating_counters" to "Количество оценок", "views" to "Просмотры", "title" to "Название", "year" to "Год", "id" to "ID")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фильтры каталога") },
        text = {
            Column(
                Modifier.widthIn(min = 360.dp, max = 560.dp).heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Сортировка", style = MaterialTheme.typography.titleSmall)
                Box {
                    OutlinedButton(onClick = { sortExpanded = true }) { Text(sorts.firstOrNull { it.first == filters.sort }?.second ?: "Популярность") }
                    DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                        sorts.forEach { (key, title) -> DropdownMenuItem(text = { Text(title) }, onClick = { filters = filters.copy(sort = key); sortExpanded = false }) }
                    }
                }
                FilterCheck("По возрастанию", filters.sortForward) { filters = filters.copy(sortForward = it) }
                HorizontalDivider()
                Text("Год выпуска", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(fromYear, { fromYear = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), label = { Text("От") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(toYear, { toYear = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), label = { Text("До") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                HorizontalDivider()
                Text("Тип", style = MaterialTheme.typography.titleSmall)
                listOf("tv" to "Сериал", "ona" to "ONA", "ova" to "OVA", "movie" to "Фильм", "special" to "Спешл").forEach { (key, label) ->
                    FilterCheck(label, key in filters.types) { checked -> filters = filters.copy(types = if (checked) filters.types + key else filters.types - key) }
                }
                Text("Статус", style = MaterialTheme.typography.titleSmall)
                listOf("released" to "Вышло", "ongoing" to "Выходит", "announcement" to "Анонс").forEach { (key, label) ->
                    FilterCheck(label, key in filters.statuses) { checked -> filters = filters.copy(statuses = if (checked) filters.statuses + key else filters.statuses - key) }
                }
                Text("Сезон", style = MaterialTheme.typography.titleSmall)
                listOf("winter" to "Зима", "spring" to "Весна", "summer" to "Лето", "fall" to "Осень").forEach { (key, label) ->
                    FilterCheck(label, key in filters.seasons) { checked -> filters = filters.copy(seasons = if (checked) filters.seasons + key else filters.seasons - key) }
                }
                Text("Возрастной рейтинг", style = MaterialTheme.typography.titleSmall)
                listOf(1 to "G", 2 to "PG", 3 to "PG-13", 4 to "R-17", 5 to "R").forEach { (key, label) ->
                    FilterCheck(label, key in filters.ageRatings) { checked -> filters = filters.copy(ageRatings = if (checked) filters.ageRatings + key else filters.ageRatings - key) }
                }
                HorizontalDivider()
                Text("Жанры", style = MaterialTheme.typography.titleSmall)
                if (options.genres.isEmpty()) Text(loadingError ?: "Загрузка жанров…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                options.groups.forEach { group ->
                    val genres = options.genres.filter { it.groupId == group.id }
                    if (genres.isNotEmpty()) {
                        Text(group.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        genres.forEach { genre ->
                            FilterCheck(genre.title, genre.id in filters.genres) { checked -> filters = filters.copy(genres = if (checked) filters.genres + genre.id else filters.genres - genre.id) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val from = fromYear.toIntOrNull()
                val to = toYear.toIntOrNull()
                if (from != null && to != null && from > to) return@Button
                onApply(filters.copy(fromYear = from, toYear = to))
            }) { Text("Применить") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onReset) { Text("Сбросить") }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        },
    )
}

@Composable
private fun FilterCheck(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange)
        Text(label)
    }
}

private fun DesktopSearchFilters.activeCount(): Int =
    genres.size + excludedGenres.size + types.size + statuses.size + seasons.size + ageRatings.size +
        listOfNotNull(fromYear, toYear).size + if (sort != "top" || !sortForward) 1 else 0

@Composable
private fun LibraryScreen(
    library: DesktopLibrarySnapshot,
    updateLibrary: (DesktopLibrarySnapshot) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val visibleSaved = remember(library.saved, query) {
        library.saved.filter { it.title.contains(query.trim(), ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Моя библиотека", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${visibleSaved.size} из ${library.saved.size} сохранённых тайтлов", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            OutlinedTextField(query, { query = it }, label = { Text("Найти в библиотеке") }, singleLine = true, modifier = Modifier.widthIn(min = 220.dp, max = 360.dp))
        }
        if (library.saved.isEmpty()) {
            EmptyState("Библиотека пока пуста. Добавляйте аниме из каталога.", showRetry = false) {}
        } else {
            if (visibleSaved.isEmpty()) {
                EmptyState("По этому запросу ничего не найдено.", showRetry = false) {}
            } else LazyVerticalGrid(
                columns = GridCells.Adaptive(170.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(visibleSaved, key = { it.id }) { anime ->
                    Card {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopPoster(anime.posterUrl, anime.title, Modifier.fillMaxWidth().aspectRatio(.70f))
                            Text(anime.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOfNotNull(anime.year?.toString(), anime.rating?.let { "★ %.1f".format(it) }).joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            TextButton(
                                onClick = { updateLibrary(library.copy(saved = library.saved.filterNot { it.id == anime.id })) },
                            ) { Text("Удалить") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleScreen() {
    val api = remember { DesktopCatalogApi() }
    DisposableEffect(api) { onDispose { api.close() } }
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<DesktopScheduleItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    fun refresh() {
        loading = true
        error = null
        scope.launch {
            runCatching { api.getSchedule() }
                .onSuccess { items = it.sortedBy { item -> item.nextDateEpochSeconds ?: Long.MAX_VALUE } }
                .onFailure { error = it.message ?: "Не удалось загрузить расписание" }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Расписание выхода", style = MaterialTheme.typography.headlineMedium)
                Text("Даты выхода из расписания Yani.tv", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = ::refresh, enabled = !loading) { Text("Обновить") }
        }
        when {
            loading && items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            error != null && items.isEmpty() -> EmptyState(error.orEmpty()) { refresh() }
            items.isEmpty() -> EmptyState("Расписание пока пустое.", showRetry = false) {}
            else -> {
                val grouped = items.groupBy { item ->
                    item.nextDateEpochSeconds?.let(::formatScheduleDay) ?: "Дата не указана"
                }
                androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    grouped.forEach { (day, dayItems) ->
                        item(key = "day:$day") {
                            Text(day, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
                        }
                        items(dayItems, key = { it.id }) { item ->
                            Card {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    DesktopPoster(item.posterUrl, item.title, Modifier.width(68.dp).aspectRatio(.70f))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            listOfNotNull(
                                                item.nextDateEpochSeconds?.let(::formatScheduleDate),
                                                item.airedCount?.let { "Вышло: $it" },
                                                item.episodeCount?.let { "Всего: $it" },
                                            ).joinToString(" · ").ifBlank { "Дата выхода не указана" },
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatHistoryDate(epochMillis: Long): String = runCatching {
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault()))
}.getOrDefault("")

private fun formatScheduleDay(epochSeconds: Long): String = runCatching {
    Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
}.getOrDefault("Дата не определена")

private fun formatScheduleDate(epochSeconds: Long): String = runCatching {
    Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
}.getOrDefault("Дата не определена")

@Composable
private fun HistoryScreen(
    history: List<DesktopWatchEntry>,
    remove: (DesktopWatchEntry) -> Unit,
    clear: () -> Unit,
    open: (DesktopWatchEntry) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("История просмотров", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.weight(1f))
            Text("${history.size} записей", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (history.isNotEmpty()) TextButton(onClick = clear) { Text("Очистить") }
        }
        if (history.isEmpty()) {
            EmptyState("История появится после открытия источника серии.", showRetry = false) {}
        } else {
            androidx.compose.foundation.lazy.LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(history, key = { "${it.animeId}:${it.sourceUrl}" }) { entry ->
                    Card {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DesktopPoster(entry.posterUrl, entry.title, Modifier.width(58.dp).aspectRatio(.70f))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    listOfNotNull(
                                        entry.episode.takeIf(String::isNotBlank)?.let { "Серия $it" },
                                        entry.dubbing.takeIf(String::isNotBlank),
                                        entry.player.takeIf(String::isNotBlank),
                                        formatHistoryDate(entry.watchedAt),
                                    ).joinToString(" · ").ifBlank { "Источник видео" },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            OutlinedButton(onClick = { open(entry) }, enabled = isHttpUrl(entry.sourceUrl) && Desktop.isDesktopSupported()) {
                                Text("Открыть")
                            }
                            TextButton(onClick = { remove(entry) }) { Text("Удалить") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(message: String, showRetry: Boolean = true, retry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (showRetry) OutlinedButton(onClick = retry) { Text("Повторить") }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: DesktopSettings,
    updateSettings: (DesktopSettings) -> Unit,
    library: DesktopLibrarySnapshot,
    updateLibrary: (DesktopLibrarySnapshot) -> Unit,
) {
    var message by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text("Настройки", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                        Text("Цветовая схема интерфейса", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(settings.darkTheme, { updateSettings(settings.copy(darkTheme = it)); message = null })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Масштаб", Modifier.weight(1f))
                    Text("${(settings.uiScale * 100).toInt()}%")
                }
                Slider(settings.uiScale, { updateSettings(settings.copy(uiScale = it)); message = null }, valueRange = .8f..1.4f)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Резервная копия YANIME", style = MaterialTheme.typography.titleMedium)
                Text("Экспорт включает настройки, библиотеку и историю. Файл остаётся под вашим контролем.")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {
                        val chooser = JFileChooser().apply {
                            selectedFile = File("yanime-desktop-backup.json")
                            fileFilter = FileNameExtensionFilter("YANIME backup (*.json)", "json")
                        }
                        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                            runCatching { DesktopLibraryStore.exportTo(chooser.selectedFile.toPath(), settings) }.onSuccess { message = "Резервная копия экспортирована" }
                                .onFailure { message = it.message ?: "Ошибка экспорта" }
                        }
                    }) { Text("Экспорт библиотеки") }
                    OutlinedButton(onClick = {
                        val chooser = JFileChooser().apply {
                            fileFilter = FileNameExtensionFilter("YANIME backup (*.json)", "json")
                        }
                        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                            runCatching { DesktopLibraryStore.importFrom(chooser.selectedFile.toPath()) }
                                .onSuccess {
                                    updateLibrary(it.library)
                                    updateSettings(it.settings)
                                    message = "Настройки, библиотека и история импортированы"
                                }
                                .onFailure { message = it.message ?: "Ошибка импорта" }
                        }
                    }) { Text("Импорт библиотеки") }
                }
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
        }
    }
}

private fun isHttpUrl(value: String): Boolean = runCatching {
    val uri = URI(value)
    uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank()
}.getOrDefault(false)

private fun openExternal(value: String): Boolean = runCatching {
    if (!isHttpUrl(value) || !Desktop.isDesktopSupported()) return false
    Desktop.getDesktop().browse(URI(value))
    true
}.getOrDefault(false)
