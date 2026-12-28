package su.afk.yummy.tv.feature.player.common.yanime

import okhttp3.Request
import su.afk.yummy.tv.feature.player.navigator.PLAYER_ORIGIN_REFERER_POLICY_HEADER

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
