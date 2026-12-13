package pub.yusuke.interscheckin.ui.main

import androidx.window.core.layout.WindowSizeClass
import org.junit.Assert.assertEquals
import org.junit.Test

class MainScreenTypeTest {
    @Test
    fun compactWidthSwitchesLayoutAtMediumHeight() {
        assertEquals(MainScreenType.Compact, screenType(WindowSizeClass(599, 479)))
        assertEquals(MainScreenType.PortraitMedium, screenType(WindowSizeClass(599, 480)))
    }

    @Test
    fun mediumOrWiderWindowsUseExtraLayoutRegardlessOfHeight() {
        assertEquals(MainScreenType.Extra, screenType(WindowSizeClass(600, 479)))
        assertEquals(MainScreenType.Extra, screenType(WindowSizeClass(600, 480)))
        assertEquals(MainScreenType.Extra, screenType(WindowSizeClass(1600, 900)))
    }
}
