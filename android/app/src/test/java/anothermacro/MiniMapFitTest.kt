package anothermacro

import anothermacro.logic.MiniMap
import macroforge.Point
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

    // on a map that scrolls, a read is taken only where walking can have put the party (measured spots: the Sea of Ice notes)
    @Test fun aReadByTheFollowedSpotIsKept() = assertTrue(MiniMap.explained(0.537, listOf(Point(0.508, 0.697)), 0.04))

    @Test fun aClearReadFarFromTheFollowedSpotIsDropped() = assertFalse(MiniMap.explained(0.479, listOf(Point(0.559, 0.475)), 0.04))

    // no stairs walked: a read on the street below is wrong, however close it is in x
    @Test fun aReadOnAnotherFloorIsDropped() = assertFalse(MiniMap.onFloor(0.586, listOf(Point(0.428, 0.474), Point(0.430, 0.474))))

    @Test fun aReadOnEitherEndOfTheStairsIsKept() {
        val near = listOf(Point(0.416, 0.586), Point(0.416, 0.474))
        assertTrue(MiniMap.onFloor(0.586, near))
        assertTrue(MiniMap.onFloor(0.474, near))
    }
}
