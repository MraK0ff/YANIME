package su.afk.yummy.tv.desktop

import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertNull

class WindowBoundsTest {
    private val primary = Rectangle(0, 0, 1920, 1080)
    private val secondary = Rectangle(-1920, 0, 1920, 1080)

    @Test
    fun restoresValidBoundsOnSecondaryMonitor() {
        val saved = Rectangle(-1500, 100, 1160, 780)
        val restored = restoreWindowBounds(saved, listOf(primary, secondary), true)
        assertEquals(saved, restored)
        assertNotSame(saved, restored)
    }

    @Test
    fun rejectsMissingOrDisconnectedPosition() {
        val saved = Rectangle(-1500, 100, 1160, 780)
        assertNull(restoreWindowBounds(saved, listOf(primary, secondary), false))
        assertNull(restoreWindowBounds(saved, listOf(primary), true))
    }

    @Test
    fun rejectsCorruptSizeAndNearlyInvisibleWindow() {
        assertNull(restoreWindowBounds(Rectangle(10, 10, 0, 780), listOf(primary), true))
        assertNull(restoreWindowBounds(Rectangle(10, 10, 1160, -1), listOf(primary), true))
        assertNull(restoreWindowBounds(Rectangle(1890, 10, 1160, 780), listOf(primary), true))
        assertNull(restoreWindowBounds(Rectangle(10, 1050, 1160, 780), listOf(primary), true))
    }

    @Test
    fun acceptsWindowWithUsableVisibleArea() {
        val saved = Rectangle(1850, 10, 1160, 780)
        assertEquals(saved, restoreWindowBounds(saved, listOf(primary), true))
    }
}
