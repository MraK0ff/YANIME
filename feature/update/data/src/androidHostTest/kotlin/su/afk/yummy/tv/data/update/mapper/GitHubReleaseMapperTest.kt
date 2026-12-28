package su.afk.yummy.tv.data.update.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import su.afk.yummy.tv.core.testing.BaseUnitTest
import su.afk.yummy.tv.data.update.dto.GitHubReleaseDto

class GitHubReleaseMapperTest : BaseUnitTest() {

    @Test
    fun `stable v-tag maps without beta suffix`() {
        val dto = releaseDto(tagName = "v1.32", prerelease = false)

        val release = dto.toDomain()

        assertNotNull(release)
        assertEquals("1.32", release!!.version)
        assertFalse(release.isPrerelease)
    }

    @Test
    fun `prerelease v-tag maps as beta with suffix`() {
        val dto = releaseDto(tagName = "v1.32", prerelease = true)

        val release = dto.toDomain()

        assertNotNull(release)
        assertEquals("1.32-beta", release!!.version)
        assertTrue(release.isPrerelease)
    }

    @Test
    fun `prerelease tag that already contains hyphen suffix does not duplicate beta`() {
        val dto = releaseDto(tagName = "v1.32-rc1", prerelease = true)

        val release = dto.toDomain()

        assertNotNull(release)
        assertEquals("1.32-rc1", release!!.version)
        assertTrue(release.isPrerelease)
    }

    @Test
    fun `draft release maps to null`() {
        val dto = releaseDto(tagName = "v1.32", draft = true)

        assertNull(dto.toDomain())
        assertNull(dto.toReleaseNotes())
    }

    @Test
    fun `release notes map prerelease flag from github prerelease field`() {
        val dto = releaseDto(tagName = "v1.32", prerelease = true, assets = emptyList())

        val notes = dto.toReleaseNotes()

        assertNotNull(notes)
        assertEquals("1.32-beta", notes!!.version)
        assertTrue(notes.isPrerelease)
    }

    @Test
    fun `internal bullet and its continuation are hidden from release notes`() {
        val body = """
            ## Изменения
            - [FEATURE] Добавлена настройка разделов главной
            - [INTERNAL] Перенесена внутренняя конфигурация
              Подробности технической реализации
              - Вложенная техническая запись
            - [BUGFIX] Исправлено воспроизведение после паузы
        """.trimIndent()

        val notes = GitHubReleaseDto(tagName = "v1.2.3", body = body).toReleaseNotes()

        assertEquals(
            """
            ## Изменения
            - [FEATURE] Добавлена настройка разделов главной
            - [BUGFIX] Исправлено воспроизведение после паузы
            """.trimIndent(),
            notes?.changelog,
        )
    }

    @Test
    fun `internal entries are also hidden from update dialog changelog`() {
        val dto = GitHubReleaseDto(
            tagName = "v1.2.3",
            body = "- [INTERNAL] Внутреннее изменение\n- [FEATURE] Новая функция",
            assets = listOf(GitHubReleaseDto.Asset("https://example.invalid/YANIME.apk")),
        )

        assertEquals("- [FEATURE] Новая функция", dto.toDomain()?.changelog)
    }

    @Test
    fun `plain release text is preserved`() {
        val body = "В этом релизе улучшена стабильность приложения."

        assertEquals(
            body,
            GitHubReleaseDto(tagName = "v1.2.3", body = body).toReleaseNotes()?.changelog,
        )
    }

    private fun releaseDto(
        tagName: String,
        prerelease: Boolean = false,
        draft: Boolean = false,
        assets: List<GitHubReleaseDto.Asset> = listOf(
            GitHubReleaseDto.Asset("https://example.com/YummyTV.apk"),
        ),
    ) = GitHubReleaseDto(
        tagName = tagName,
        body = "notes",
        prerelease = prerelease,
        draft = draft,
        publishedAt = "2026-12-02T12:00:00Z",
        assets = assets,
    )
}
