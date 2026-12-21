package su.afk.yummy.tv.core.model.anime.utils

import java.security.MessageDigest

/**
 * Конфигурация дополнительных фолбэков для кадров серий TMDB (`img/still/<hash>.avif`).
 */
object StillMirrorConfig {
    @Volatile
    var extraFallbackProvider: ((stillHash: String) -> List<String>)? = null

    @Volatile
    var preferExtraFirst: Boolean = false
}

private val STILL_MIRROR_URL =
    Regex("""^https?://[^/?#]+/img/still/([0-9a-f]{20})\.avif(?:\?.*)?$""", RegexOption.IGNORE_CASE)

private val STATIC_MIRROR_STILL_URL =
    Regex("""^https?://[^/?#]+(?:/[^?#]*)?/still/[0-9a-f]{2}/([0-9a-f]{20})\.avif(?:\?.*)?$""", RegexOption.IGNORE_CASE)

private val TMDB_STILL_PATH =
    Regex("""(/[A-Za-z0-9_-]{1,64}\.(?:jpg|jpeg|png|webp))(?:\?.*)?$""", RegexOption.IGNORE_CASE)

private const val STILL_HASH_LENGTH = 20

/** Извлекает 20-символьный hex-хэш кадра серии из ссылки вида `.../img/still/<hash>.avif`. */
fun extractStillHash(mirrorUrl: String): String? =
    STILL_MIRROR_URL.find(mirrorUrl)?.groupValues?.get(1)?.lowercase()

private val STILL_HASH_HEX = "0123456789abcdef".toCharArray()

// MessageDigest не thread-safe, а getInstance на каждый вызов ходит в provider lookup.
private val STILL_HASH_DIGEST = ThreadLocal.withInitial { MessageDigest.getInstance("SHA-1") }

/**
 * Вычисляет 20-символьный SHA-1 hex-хэш из пути кадра TMDB (`/abc.jpg` или `https://image.tmdb.org/t/p/w300/abc.jpg`),
 * совпадающий с `ImageKeys.stillHash` на сервере.
 */
fun stillHashFromTmdbUrl(tmdbUrlOrPath: String): String? {
    val path = TMDB_STILL_PATH.find(tmdbUrlOrPath.trim())?.groupValues?.get(1) ?: return null
    // Нужны только первые 20 hex-символов — это ровно 10 байт дайджеста.
    val digest = STILL_HASH_DIGEST.get().digest(path.toByteArray(Charsets.UTF_8))
    return buildString(STILL_HASH_LENGTH) {
        for (i in 0 until STILL_HASH_LENGTH / 2) {
            val v = digest[i].toInt() and 0xFF
            append(STILL_HASH_HEX[v shr 4]).append(STILL_HASH_HEX[v and 0xF])
        }
    }
}

/** Это ссылка на кадр серии через S3/CDN-зеркало (`.../still/<shard>/<hash>.avif`). */
fun isStaticMirrorStillUrl(url: String): Boolean = STATIC_MIRROR_STILL_URL.matches(url)

/**
 * Дополнительные запасные URL (например, S3/CDN-зеркало) по хэшу кадра из [mirrorUrl] или [tmdbUrl].
 */
fun stillExtraFallbackUrls(mirrorUrl: String?, tmdbUrl: String? = null): List<String> {
    val hash = mirrorUrl?.let(::extractStillHash)
        ?: tmdbUrl?.let(::stillHashFromTmdbUrl)
        ?: return emptyList()
    return StillMirrorConfig.extraFallbackProvider?.invoke(hash).orEmpty()
}

/**
 * Объединяет [mirrorUrl] с дополнительными фолбэками (S3/CDN-зеркало), учитывая [StillMirrorConfig.preferExtraFirst].
 */
fun stillMirrorCandidates(mirrorUrl: String?, tmdbUrl: String? = null): List<String> {
    val primary = mirrorUrl?.takeIf { it.isNotBlank() }
    val extra = stillExtraFallbackUrls(primary, tmdbUrl)
    if (primary == null) return extra
    if (extra.isEmpty()) return listOf(primary)
    return if (StillMirrorConfig.preferExtraFirst) {
        (extra + primary).distinct()
    } else {
        (listOf(primary) + extra).distinct()
    }
}
