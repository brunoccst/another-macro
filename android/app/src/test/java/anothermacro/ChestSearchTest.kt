package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.ChestSearch
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The walk over a map with unknown chests: every street, in short hops, never to a way off the map. */
class ChestSearchTest {
    private val layout = AreaNav.Layout(
        listOf(AreaNav.Seg(0.38, 0.40, 0.60), AreaNav.Seg(0.50, 0.34, 0.66)),
        listOf(AreaNav.Link(0.50, 0.38, 0.50)),
    )

    @Test fun everyStreetIsWalkedFromEndToEndInShortHops() {
        val tour = ChestSearch.tour(layout, Point(0.62, 0.50), emptyList())
        for (s in layout.segs) {
            val xs = tour.filter { it.y == s.y }.map { it.x }
            assertEquals(s.x1, xs.min(), 1e-9)
            assertEquals(s.x2, xs.max(), 1e-9)
            assertTrue(xs.sorted().zipWithNext().all { (a, b) -> b - a <= ChestSearch.HOP + 1e-9 })
        }
        // it starts on the street the party stands on, at its nearer end
        assertEquals(0.66, tour.first().x, 1e-9)
    }

    @Test fun aWayOffTheMapIsNeverReached() {
        val doors = listOf(Point(0.34, 0.50), Point(0.58, 0.38))
        val tour = ChestSearch.tour(layout, Point(0.62, 0.50), doors)
        assertTrue(tour.none { ChestSearch.nearDoor(it, doors) })
        assertTrue(tour.filter { it.y == 0.38 }.all { it.x < 0.58 })
        assertTrue(tour.filter { it.y == 0.50 }.all { it.x > 0.34 })
    }
}
