package anothermacro

import anothermacro.logic.MiniMap
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniMapFitTest {
    @Test fun goodFitWithNoCloseSecond() = assertTrue(MiniMap.clearFit(0.6, 0.47))

    @Test fun lowFitFarAheadOfTheSecond() {
        assertTrue(MiniMap.clearFit(0.37, 0.22))
        assertTrue(MiniMap.clearFit(0.46, -0.0))
    }

    @Test fun twoFitsAlikeAreRefused() {
        assertFalse(MiniMap.clearFit(0.61, 0.60))
        assertFalse(MiniMap.clearFit(0.43, 0.43))
        assertFalse(MiniMap.clearFit(-0.18, -0.18))
        assertFalse(MiniMap.clearFit(0.3, 0.0))
    }
}
