package anothermacro

import macroforge.*

import anothermacro.logic.AreaNav
import anothermacro.logic.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Keeping the followed position right: the held time, a missed flick's spot and the first walk's start. */
class PositionTest {
    private val layout = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.2, 0.8), AreaNav.Seg(0.3, 0.2, 0.8)), emptyList())

    private fun holds(ask: Long, vararg late: Long) = late.map { ask to it }

    @Test fun theLatenessIsTheMedianOfTheLatestHoldsOfSimilarLength() {
        assertEquals(200L, Route.usualLate(holds(2000, 180, 200, 210, 220, 190), 2000))
        // long holds drift late, short ones much less: each goes by its own
        val mixed = holds(2000, 400, 450, 420) + holds(400, 40, 60, 50)
        assertEquals(420L, Route.usualLate(mixed, 2500))
        assertEquals(50L, Route.usualLate(mixed, 500))
        assertEquals(600L, Route.usualLate(holds(2000, 900, 900, 900), 2000))
        assertEquals(0L, Route.usualLate(holds(2000, -50, -50, -50), 2000))
    }

    @Test fun withoutHoldsOfSimilarLengthAShortOneTakesTheShortDelay() {
        assertEquals(50L, Route.usualLate(holds(3000, 400, 420, 450), 300))
        assertEquals(100L, Route.usualLate(holds(400, 400, 400), 3000))
        assertEquals(420L, Route.usualLate(holds(400, 400, 420, 450), 3000))
    }

    @Test fun aMissedFlickIsExplainedByAReadOffTheStairs() {
        val foot = Point(0.5, 0.5)
        assertEquals(0.522, Route.stairsMiss(layout, foot, 0.5, Point(0.522, 0.5), 0.006)!!.x, 1e-9)
        assertNull(Route.stairsMiss(layout, foot, 0.5, Point(0.503, 0.5), 0.006))
        assertNull(Route.stairsMiss(layout, foot, 0.5, Point(0.6, 0.5), 0.006))
        assertNull(Route.stairsMiss(layout, foot, 0.5, Point(0.522, 0.3), 0.006))
    }

    @Test fun theFirstWalkStartsFromAMarkerALittleOffTheWayIn() {
        val arrival = Point(0.635, 0.5)
        val at = Route.markerStart(layout, arrival, listOf(Point(0.3, 0.5), Point(0.619, 0.5)), emptyList())
        assertEquals(0.619, at!!.x, 1e-9)
    }

    @Test fun aSparkleIconIsSkippedForTheMarkerBesideIt() {
        // on a map with chests and sparkles the icons seen on arrival are given along with the chests
        val at = Route.markerStart(layout, Point(0.635, 0.5), listOf(Point(0.63, 0.5), Point(0.619, 0.5)), listOf(Point(0.63, 0.5)))
        assertEquals(0.619, at!!.x, 1e-9)
    }

    @Test fun aMarkerOnAChestFarOffOrOnAnotherStreetIsNotTheStart() {
        val arrival = Point(0.635, 0.5)
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.619, 0.5)), listOf(Point(0.62, 0.5))))
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.5, 0.5)), emptyList()))
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.619, 0.3)), emptyList()))
    }
}
