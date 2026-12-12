package su.afk.yummy.tv.feature.player.common

import androidx.media3.datasource.DataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import okhttp3.OkHttpClient
import okhttp3.Request
import su.afk.yummy.tv.core.common.player.AllohaEdgeHash
import su.afk.yummy.tv.core.network.di.StreamingOkHttp
import su.afk.yummy.tv.core.utils.network.HttpHeaderNames
import su.afk.yummy.tv.core.utils.network.userAgentOrNull
import su.afk.yummy.tv.feature.player.navigator.PLAYER_ORIGIN_REFERER_POLICY_HEADER
import javax.inject.Inject
import javax.inject.Singleton

/**
 * HTTP-источник плеера на OkHttp: в отличие от HttpURLConnection даёт HTTP/2 и переиспользует
 * TLS-соединения к CDN между сегментами и сериями. Клиент производный от общего — пул соединений
 * общий с остальным приложением. Таймауты и отдельный диспетчер задаёт [StreamingOkHttp]: OkHttpDataSource ходит
 * через enqueue, и общий лимит в 64 запроса не должен делиться с пачками загрузок картинок.
 */
@Singleton
class PlayerDataSourceFactory @Inject constructor(
    @StreamingOkHttp okHttpClient: OkHttpClient,
) {
    private val playerClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .addInterceptor(OkCdnFailoverInterceptor())
            .addInterceptor { chain ->
                // Alloha's edge hash rotates during playback; only requests marked as Alloha are touched.
                // Checking REQUEST_MARKER in addition to HEADER ensures we still inject a fresh edge_hash
                // and count loaded bytes even if the initial WebSocket hash missed the startup timeout.
                val fresh = AllohaEdgeHash.current
                val request = chain.request()
                val hasMarker = request.header(AllohaEdgeHash.REQUEST_MARKER) != null
                val alloha = hasMarker || request.header(AllohaEdgeHash.HEADER) != null
                val outgoing = if (alloha) {
                    request.newBuilder().apply {
                        if (hasMarker) removeHeader(AllohaEdgeHash.REQUEST_MARKER)
                        if (fresh != null) header(AllohaEdgeHash.HEADER, fresh)
                    }.build()
                } else {
                    request
                }
                val response = chain.proceed(outgoing)
                if (alloha && response.isSuccessful) {
                    response.body.contentLength().takeIf { it > 0 }?.let(AllohaEdgeHash.bytesLoaded::addAndGet)
                }
                response
            }
            // Recompute Referer for every HTTP exchange, including redirects and HLS child resources.
            .addNetworkInterceptor { chain ->
                chain.proceed(chain.request().withOriginRefererWhenRequested())
            }
            .build()
    }

    fun create(headers: Map<String, String>): DataSource.Factory = okHttpFactory(headers)

    private fun okHttpFactory(headers: Map<String, String>): DataSource.Factory =
        OkHttpDataSource.Factory(playerClient).apply {
            headers.userAgentOrNull()?.let(::setUserAgent)
            val requestHeaders =
                headers.filterKeys { !it.equals(HttpHeaderNames.USER_AGENT, ignoreCase = true) }
            if (requestHeaders.isNotEmpty()) setDefaultRequestProperties(requestHeaders)
        }
}


/**
 * Applies the origin-based Referer policy only to externally opened streams.
 *
 * The private marker is stripped before the request reaches the network. Since this is a network
 * interceptor, it runs again after redirects and for each HLS child playlist/segment.
 */
internal fun Request.withOriginRefererWhenRequested(): Request {
    val shouldApply = header(PLAYER_ORIGIN_REFERER_POLICY_HEADER) == "1"
    val builder = newBuilder().removeHeader(PLAYER_ORIGIN_REFERER_POLICY_HEADER)
    if (shouldApply) {
        val origin = url.newBuilder()
            .encodedPath("/")
            .query(null)
            .fragment(null)
            .build()
            .toString()
        builder.header("Referer", origin)
    }
    return builder.build()
}
