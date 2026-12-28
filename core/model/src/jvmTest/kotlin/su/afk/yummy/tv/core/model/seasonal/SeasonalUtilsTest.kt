package su.afk.yummy.tv.core.model.seasonal

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class SeasonalUtilsTest {

    @Test
    fun `Christmas and New Year windows are separate`() {
        assertEquals(SeasonalTheme.NONE, theme(Calendar.DECEMBER, 14))
        assertEquals(SeasonalTheme.CHRISTMAS, theme(Calendar.DECEMBER, 15))
        assertEquals(SeasonalTheme.CHRISTMAS, theme(Calendar.DECEMBER, 30))
        assertEquals(SeasonalTheme.NEW_YEAR, theme(Calendar.DECEMBER, 31))
        assertEquals(SeasonalTheme.NEW_YEAR, theme(Calendar.JANUARY, 1))
        assertEquals(SeasonalTheme.CHRISTMAS, theme(Calendar.JANUARY, 2))
        assertEquals(SeasonalTheme.CHRISTMAS, theme(Calendar.JANUARY, 7))
        assertEquals(SeasonalTheme.NONE, theme(Calendar.JANUARY, 8))
    }

    @Test
    fun `Halloween window remains unchanged`() {
        assertEquals(SeasonalTheme.NONE, theme(Calendar.OCTOBER, 19))
        assertEquals(SeasonalTheme.HALLOWEEN, theme(Calendar.OCTOBER, 20))
        assertEquals(SeasonalTheme.HALLOWEEN, theme(Calendar.NOVEMBER, 2))
        assertEquals(SeasonalTheme.NONE, theme(Calendar.NOVEMBER, 3))
    }

    private fun theme(month: Int, day: Int): SeasonalTheme {
        val calendar = Calendar.getInstance().apply {
            set(2026, month, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return seasonalThemeAt(calendar.timeInMillis)
    }
}
