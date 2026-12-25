package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import anothermacro.logic.Route
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A "!" pair (`warps:`) joins two streets no stairs join. */
class WarpRouteTest {
    private val segs = listOf(AreaNav.Seg(0.3, 0.3, 0.7), AreaNav.Seg(0.7, 0.3, 0.7))
    private val warps = listOf(AreaNav.Warp(0.5, 0.3, 0.5, 0.7))

    @Test fun theWayGoesThroughThePair() {
        assertNull(AreaNav.moves(AreaNav.Layout(segs, emptyList()), Point(0.3, 0.3), Point(0.7, 0.7)))
        val layout = AreaNav.Layout(segs, emptyList(), warps = warps)
        assertNotNull(AreaNav.moves(layout, Point(0.3, 0.3), Point(0.7, 0.7)))
        // and back, from the other end
        assertNotNull(AreaNav.moves(layout, Point(0.7, 0.7), Point(0.3, 0.3)))
        assertTrue(layout.with(segs = segs).warps == warps)
    }

    @Test fun theLegPressesThePairBetweenItsHolds() {
        val layout = AreaNav.Layout(segs, emptyList(), warps = warps)
        val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.03), 0.03, 0.003, 0.008, 0L, 3.0)
        val leg = Route.plan(layout, table, Point(0.3, 0.3), Point(0.7, 0.7), "chest 1")!!
        assertEquals(listOf("R", "!", "R"), leg.steps.map { it.toString().substringBefore(' ') })
    }

    @Test fun aMapsDataKeepsThePairs() {
        val data = mapOf("name" to "Test", "era" to "Present", "maps" to listOf(mapOf(
            "names" to listOf("Road"), "segs" to listOf(listOf(0.3, 0.3, 0.7), listOf(0.7, 0.3, 0.7)),
            "warps" to listOf(listOf(0.5, 0.3, 0.5, 0.7)))))
        assertEquals(warps, AnotherDungeon.spec(data, "test").maps[0].layout!!.warps)
    }
}
