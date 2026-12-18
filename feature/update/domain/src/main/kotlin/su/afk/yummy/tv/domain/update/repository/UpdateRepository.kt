package su.afk.yummy.tv.domain.update.repository

import su.afk.yummy.tv.domain.update.model.AppRelease
import su.afk.yummy.tv.domain.update.model.AppReleaseNotes
import su.afk.yummy.tv.domain.update.model.AppReleaseHistoryPage

interface UpdateRepository {

    /**
     * Самый новый опубликованный релиз или null, если релизов нет либо у него нет APK.
     * Pre-release учитываются только при [includePrerelease].
     */
    suspend fun latestRelease(currentVersion: String, includePrerelease: Boolean): AppRelease?

    /**
     * Релизы не новее [currentVersion], отсортированные от новых к старым. Бросает исключение,
     * если релизы получить не удалось, — чтобы экран отличил ошибку от пустой истории. Pre-release учитываются только при [includePrerelease].
     */
    suspend fun releaseHistory(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes>

    /** Пагинированная история релизов YANIME; старый метод остаётся совместимым для экранов. */
    suspend fun releaseHistoryPage(currentVersion: String, includePrerelease: Boolean, page: Int): AppReleaseHistoryPage {
        require(page > 0)
        return AppReleaseHistoryPage(if (page == 1) releaseHistory(currentVersion, includePrerelease) else emptyList(), false)
    }

    /** История оригинального YummyTV, загружаемая напрямую из репозитория Helandy. */
    suspend fun originalReleaseHistory(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes>

    /** Curated YANIME history maintained in docs/changelog/yanime.json. */
    suspend fun yanimeReleaseHistory(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes>
}
