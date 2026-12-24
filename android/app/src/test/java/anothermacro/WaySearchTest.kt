package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import anothermacro.logic.WaySearch
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A map with several ways: which is tried next. */
class WaySearchTest {
    // two streets joined by one stair, and a third that nothing reaches
    private val layout = AreaNav.Layout(
        listOf(AreaNav.Seg(0.40, 0.30, 0.70), AreaNav.Seg(0.50, 0.30, 0.70), AreaNav.Seg(0.62, 0.30, 0.40)),
        listOf(AreaNav.Link(0.50, 0.40, 0.50)))
    private val ways = listOf(Point(0.31, 0.40), Point(0.69, 0.40), Point(0.69, 0.50), Point(0.31, 0.62))
    private val from = Point(0.33, 0.40)

    private fun order(arrival: Int = 0, tried: Set<Int> = emptySet(), learned: Int? = null, stops: List<Pair<String, Point>> = emptyList()) =
        WaySearch.order(layout, from, ways, arrival, tried, learned, stops)

    @Test fun nearestFirstWithoutTheArrivalOrAWayNothingReaches() {
        assertEquals(listOf(1, 2), order())
    }

    @Test fun theLearnedWayComesFirstAndTriedOnesAreLeftOut() {
        assertEquals(listOf(2, 1), order(learned = 2))
        assertEquals(listOf(2), order(tried = setOf(1)))
        assertEquals(emptyList<Int>(), order(tried = setOf(1, 2)))
    }

    @Test fun anArrivalNotSeenIsTriedLikeTheRest() {
        assertEquals(listOf(0, 1, 2), order(arrival = -1))
    }

    @Test fun theStopsAreOnTheWayThere() {
        // a stop at the lower street's west end: the way at its east end is then the longer walk
        assertEquals(listOf(1, 2), order(stops = listOf("chest 1" to Point(0.31, 0.40))))
        assertEquals(listOf(2, 1), order(stops = listOf("chest 1" to Point(0.55, 0.50))))
    }

    @Test fun twoWaysAreSearchedOnlyWhenOneAsks() {
        fun map(extra: Map<String, Any?>, n: Int) = AnotherDungeon.spec(mapOf("name" to "Made Up", "era" to "Present", "maps" to listOf(
            mapOf<String, Any?>("names" to listOf("One"), "unchecked" to true, "ways" to ways.take(n).map { listOf(it.x, it.y) }) + extra)), "made-up").maps[0]
        assertFalse(map(emptyMap(), 2).searches)
        assertTrue(map(mapOf("search_ways" to true), 2).searches)
        assertTrue(map(emptyMap(), 3).searches)
    }
}
