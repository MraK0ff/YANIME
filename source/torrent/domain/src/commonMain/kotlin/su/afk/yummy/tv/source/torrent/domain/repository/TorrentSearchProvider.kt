package su.afk.yummy.tv.source.torrent.domain.repository

import su.afk.yummy.tv.source.torrent.domain.model.TorrentResult

/** Additional torrent search source contributed by optional source modules. */
interface TorrentSearchProvider {
    val id: String
    suspend fun search(query: String, episode: String? = null): List<TorrentResult>
}
