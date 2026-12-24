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

    @Test fun onlyAnUnusualLatenessIsCounted() {
        val usual = listOf(180L, 200L, 210L, 220L, 190L)
        assertEquals(0L, Route.extraMs(1000, 1230, usual))
        assertEquals(400L, Route.extraMs(1000, 1600, usual))
        assertEquals(-200L, Route.extraMs(1000, 1000, usual))
        assertEquals(1000L, Route.extraMs(1000, 5000, usual))
    }

    @Test fun nothingIsCountedBeforeEnoughHolds() {
        assertEquals(0L, Route.extraMs(1000, 2000, listOf(200L, 200L)))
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

    @Test fun aMarkerOnAChestFarOffOrOnAnotherStreetIsNotTheStart() {
        val arrival = Point(0.635, 0.5)
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.619, 0.5)), listOf(Point(0.62, 0.5))))
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.5, 0.5)), emptyList()))
        assertNull(Route.markerStart(layout, arrival, listOf(Point(0.619, 0.3)), emptyList()))
    }
}
