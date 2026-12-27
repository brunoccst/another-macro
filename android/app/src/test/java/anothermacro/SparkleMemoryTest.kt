package anothermacro

import anothermacro.logic.AnotherDungeon
import macroforge.Point
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** When a run may remember that a dungeon's stored sparkle stops show nothing. */
class SparkleMemoryTest {
    @Test fun everyStopDarkWithThePartyOnIt() = assertTrue(AnotherDungeon.sparklesAllDark(false, 6, 0, 0))

    @Test fun notAfterALightAPartRunAFewStopsOrAStopThePartyWasNotSeenOn() {
        assertFalse(AnotherDungeon.sparklesAllDark(false, 6, 1, 0))
        assertFalse(AnotherDungeon.sparklesAllDark(true, 6, 0, 0))
        assertFalse(AnotherDungeon.sparklesAllDark(false, 4, 0, 0))
        assertFalse(AnotherDungeon.sparklesAllDark(false, 6, 0, 1))
    }

    @Test fun onTheSpot() {
        val at = Point(0.500, 0.390)
        assertTrue(AnotherDungeon.onSparkleSpot(Point(0.510, 0.390), at))
        assertFalse(AnotherDungeon.onSparkleSpot(Point(0.520, 0.390), at))
        assertFalse(AnotherDungeon.onSparkleSpot(Point(0.500, 0.480), at))
        assertFalse(AnotherDungeon.onSparkleSpot(null, at))
    }
}
