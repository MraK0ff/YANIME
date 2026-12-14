package su.afk.yummy.tv.data.update.repository.yanime

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class YanimeChangelogDto(
    val releases: List<Release> = emptyList(),
) {
    @Serializable
    data class Release(
        val version: String,
        @SerialName("published_at") val publishedAt: String? = null,
        val prerelease: Boolean = false,
        val notes: List<String> = emptyList(),
        @SerialName("commit_overrides") val commitOverrides: List<CommitOverride> = emptyList(),
    )

    @Serializable
    data class CommitOverride(
        val sha: String,
        val tag: String? = null,
        val title: String,
        val description: String? = null,
    )
}
