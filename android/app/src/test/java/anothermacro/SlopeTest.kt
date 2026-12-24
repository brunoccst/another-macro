package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.Route
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Streets joined by a sloped street (`slopes:`) are walked by one hold; without a slope nothing changes. */
class SlopeTest {
    private val west = AreaNav.Seg(0.30, 0.30, 0.40)
    private val east = AreaNav.Seg(0.34, 0.44, 0.60)
    private val low = AreaNav.Seg(0.50, 0.44, 0.60)
    private val links = listOf(AreaNav.Link(0.55, 0.34, 0.50))
    private val sloped = AreaNav.Layout(listOf(west, east, low), links, listOf(AreaNav.Slope(0.40, 0.30, 0.44, 0.34)))

    @Test fun theJoinedStreetsAreOneRoad() {
        assertEquals(listOf(west, east), sloped.road(east))
        assertEquals(listOf(low), sloped.road(low))
        assertEquals(0.30, sloped.lo(east), 1e-9)
        assertEquals(0.60, sloped.hi(west), 1e-9)
        assertTrue(sloped.sameRoad(west, east))
        assertEquals(0.32, sloped.yAt(east, 0.42), 1e-9)
    }

    @Test fun aWalkCrossesTheSlopeAndEndsOnTheOtherRow() {
        val end = Route.walked(sloped, Point(0.55, 0.34), right = false, d = 1.0)
        assertEquals(0.30, end.x, 1e-9)
        assertEquals(0.30, end.y, 1e-9)
    }

    @Test fun theWayDownTheStairsIsPlannedOverTheSlope() {
        val moves = AreaNav.moves(sloped, Point(0.32, 0.30), Point(0.58, 0.50))!!
        assertEquals(listOf(null, false, null), moves.map { it.first })
        assertEquals(0.55, moves.first().second, 1e-9)
    }

    @Test fun withoutASlopeThereIsNoWay() {
        val flat = AreaNav.Layout(sloped.segs, links)
        assertNull(AreaNav.moves(flat, Point(0.32, 0.30), Point(0.58, 0.50)))
        assertEquals(listOf(west), flat.road(west))
    }
}
