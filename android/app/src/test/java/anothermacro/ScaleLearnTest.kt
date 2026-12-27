package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.CarefulRun
import anothermacro.logic.Route
import anothermacro.logic.ScaleLearn
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A map's walk scale learned from reads in the run (no phone needed). */
class ScaleLearnTest {
    @Test fun walksThatEndAtThreeQuartersGiveTheRealScale() {
        // 2026-12-26: a map walked at 0.48 with 0.64 in use
        val s = ScaleLearn(0.64)
        assertNull(s.add(0.100, 0.075))
        assertNull(s.add(-0.060, -0.0455))
        assertEquals(0.48, s.add(0.040, 0.0298)!!, 0.01)
        assertFalse(s.open)
    }

    @Test fun anAssumedScaleOfOneFarTooBigIsReplaced() {
        val s = ScaleLearn(1.0)
        s.add(0.12, 0.058); s.add(0.08, 0.038); s.add(-0.05, -0.024)
        assertEquals(0.48, s.scale!!, 0.01)
    }

    @Test fun readsNearTheScaleInUseKeepIt() {
        val s = ScaleLearn(1.0)
        s.add(0.20, 0.217); s.add(0.10, 0.093); s.add(0.15, 0.150)
        assertNull(s.scale)
        assertTrue(s.settled)
    }

    @Test fun oneMisreadAmongGoodReadsChangesNothing() {
        val s = ScaleLearn(1.0)
        s.add(0.10, 0.100); s.add(0.10, 0.060); s.add(0.10, 0.101); s.add(0.10, 0.099)
        assertNull(s.scale)
        assertTrue(s.settled)
    }

    @Test fun readsThatDisagreeDecideNothing() {
        val s = ScaleLearn(1.0)
        s.add(0.10, 0.05); s.add(0.10, 0.075); s.add(0.10, 0.10); s.add(0.10, 0.13)
        assertNull(s.scale)
        assertTrue(s.open)
    }

    @Test fun shortHoldsAndImpossibleReadsAreLeftOut() {
        val s = ScaleLearn(1.0)
        repeat(3) { s.add(0.01, 0.005) }
        repeat(3) { s.add(0.10, 0.02) }
        repeat(3) { s.add(0.10, -0.05) }
        assertNull(s.scale)
        assertTrue(s.open)
    }

    @Test fun aLegPlannedInTheRunKeepsTheScaleItWasPlannedWith() {
        val layout = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.1, 0.9)), emptyList())
        val table = Route.Table(doubleArrayOf(0.0, 1000.0), doubleArrayOf(0.0, 0.1), 0.1, 0.003, 0.008, 0, 8.0, scale = 0.64)
        val from = Point(0.2, 0.5); val to = Point(0.3, 0.5)
        assertEquals(0.64, Route.plan(layout, table, from, to, "exit")!!.planScale!!, 0.0)
        assertEquals(0.64, CarefulRun.path(layout, table, from, emptyList(), to)!!.single().planScale!!, 0.0)
        assertNull(Route.parseLeg(listOf("exit", "R 1000")).planScale)
    }
}
