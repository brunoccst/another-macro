package anothermacro

import anothermacro.logic.Route
import anothermacro.logic.WalkModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The hold-time formula as dungeon walks use it (no phone needed). */
class WalkModelTest {
    @Test fun aCutHoldWalksWhatItsSlowerSlideAllows() {
        // planned 4000 ms, cut at 2000 ms: the slide was still long, so less than a 2000 ms hold's table distance (0.048)
        assertTrue(WalkModel.cut(2000, 4000) in 0.0355..0.0385)
    }

    @Test fun anUncutHoldIsTheSameAsTheWholeWalk() {
        assertEquals(WalkModel.walked(2300, 2000), WalkModel.cut(2300, 2000), 1e-9)
    }

    @Test fun theAskedHoldAllowsForTheLatenessAndTheMapsScale() {
        val ask = WalkModel.askMs(0.05, 100, 1.2)
        assertEquals(0.05, WalkModel.walked(ask + 100, ask) * 1.2, 1e-4)
    }

    // the closing walks of the retest of 2026-12-25 (two towns): asked ms to held ms, in order
    private val closing = listOf(
        listOf(224L to 291L, 1310L to 1474L, 631L to 658L, 1200L to 1358L, 3108L to 3216L, 618L to 635L, 2892L to 3018L,
            1842L to 1925L, 1509L to 1593L, 2175L to 2226L, 2096L to 2156L, 1822L to 1902L, 1860L to 1907L, 1985L to 2062L),
        listOf(100L to 132L, 973L to 1143L, 1213L to 1267L, 2183L to 2442L, 1821L to 1868L, 2333L to 2398L, 1984L to 2052L,
            746L to 774L, 1704L to 1773L, 2796L to 2902L, 2346L to 2627L, 1958L to 2024L, 1708L to 1751L),
    )

    @Test fun theLatenessOfSimilarHoldsPutsRecordedWalksOnTheirGoal() {
        var near = 0
        var walks = 0
        var runWide = 0
        for (run in closing) {
            val before = ArrayList<Pair<Long, Long>>()
            for ((asked, held) in run) {
                // a hold for this distance, with the lateness this one really had
                val d = WalkModel.walked(asked + 60, asked)
                fun off(late: Long): Double {
                    val ask = WalkModel.askMs(d, late, 1.0)
                    return kotlin.math.abs(WalkModel.walked(ask + held - asked, ask) - d)
                }
                if (off(Route.usualLate(before, asked)) <= 0.003) near++
                // the run-wide median those runs went by (241 and 287 ms)
                if (off(260) <= 0.003) runWide++
                walks++
                before += asked to held - asked
            }
        }
        assertTrue("$near of $walks within 0.003", near >= walks * 0.75)
        assertTrue("$near of $walks within 0.003, $runWide by the run-wide median", near >= 2 * runWide)
    }

    @Test fun aStillViewThatDriftsSlowlyIsStillPaused() {
        // the view creeps 0.001 a frame for 2 s, then the party walks
        val track = (0L..2000L step 60).map { it to 0.001 * (it / 60) } +
            (2060L..3000L step 60).map { it to 0.033 + 0.29 * (it - 2000) / 1000.0 }
        val still = WalkModel.pauses(track, 1, 3000)
        assertEquals(1, still.size)
        assertEquals(0L, still[0].fromMs)
        assertTrue("${still[0]}", still[0].toMs in 1750..1950)
    }
}
