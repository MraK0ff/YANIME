package su.afk.yummy.tv.source.anistar.data.utils

import android.util.Log
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import java.util.UUID

/**
 * Correlated, structured AniStar diagnostics. Logs contain catalog identifiers, titles,
 * request stages and failure details; response bodies and player URLs are never logged.
 */
internal class AnistarDiagnosticTrace private constructor(
    private val animeId: Long,
    private val title: String,
) {
    val id: String = UUID.randomUUID().toString().take(8)

    fun info(stage: String, message: String) {
        Log.i(TAG, prefix(stage) + message.take(MAX_MESSAGE_LENGTH))
    }

    fun warning(stage: String, message: String, error: Throwable? = null) {
        val details = buildString {
            append(message)
            error?.let {
                append(" | exception=")
                append(it::class.java.simpleName)
                it.message?.takeIf(String::isNotBlank)?.let { reason ->
                    append(": ")
                    append(reason.take(MAX_ERROR_LENGTH))
                }
            }
        }
        Log.w(TAG, prefix(stage) + details.take(MAX_MESSAGE_LENGTH), error)
    }

    private fun prefix(stage: String): String =
        "[$id] animeId=$animeId title=\"${title.take(MAX_TITLE_LENGTH)}\" stage=$stage: "

    companion object {
        private const val TAG = "YANIME-AniStar"
        private const val MAX_MESSAGE_LENGTH = 1_500
        private const val MAX_ERROR_LENGTH = 300
        private const val MAX_TITLE_LENGTH = 160

        fun start(details: AnimeDetails): AnistarDiagnosticTrace =
            AnistarDiagnosticTrace(details.id, details.title)
    }
}
