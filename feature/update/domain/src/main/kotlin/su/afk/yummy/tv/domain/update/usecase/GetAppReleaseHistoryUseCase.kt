package su.afk.yummy.tv.domain.update.usecase

import su.afk.yummy.tv.domain.update.model.AppReleaseNotes
import su.afk.yummy.tv.domain.update.model.AppReleaseHistoryPage
import su.afk.yummy.tv.domain.update.repository.UpdateRepository
import javax.inject.Inject

/**
 * Возвращает списки изменений релизов не новее установленной версии, от новых к старым.
 * Pre-release попадают в историю только при [includePrerelease] (включённый бета-канал).
 */
class GetAppReleaseHistoryUseCase @Inject constructor(
    private val updateRepository: UpdateRepository,
) {
    suspend operator fun invoke(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes> =
        updateRepository.releaseHistoryPage(currentVersion, includePrerelease, 1).items

    suspend fun page(currentVersion: String, includePrerelease: Boolean, page: Int): AppReleaseHistoryPage =
        updateRepository.releaseHistoryPage(currentVersion, includePrerelease, page)

    suspend fun originalHistory(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes> =
        updateRepository.originalReleaseHistory(currentVersion, includePrerelease)

    suspend fun yanimeHistory(currentVersion: String, includePrerelease: Boolean): List<AppReleaseNotes> =
        updateRepository.yanimeReleaseHistory(currentVersion, includePrerelease)
}
