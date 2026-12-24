package anothermacro

import anothermacro.logic.ScrollMeter
import anothermacro.logic.WalkCalibration
import macroforge.Point
import macroforge.logic.ViewShift
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The scroll meter on synthetic frames, and the parts of the walk calibration that need no phone. */
class WalkCalibrationTest {
    private val w = 480
    private val h = 216
    /** A textured ground, wider than the screen; a frame is the part of it the camera at [camera] sees. */
    private val world = java.util.Random(7).let { r -> FloatArray((w * 4) * h) { r.nextInt(256).toFloat() } }

    private fun frame(camera: Int): ViewShift.Gray {
        val px = FloatArray(w * h)
        for (y in 0 until h) System.arraycopy(world, y * w * 4 + camera, px, y * w, w)
        return ViewShift.Gray(w, h, px)
    }

    private fun blank() = ViewShift.Gray(w, h, FloatArray(w * h) { 10f })

    /** A stand-in for phase correlation: the whole-pixel horizontal shift that matches best; none when nothing matches. */
    private val engine = ViewShift.Engine { a, b ->
        var best = 0
        var bestDiff = Double.MAX_VALUE
        for (s in -a.w / 4..a.w / 4) {
            var sum = 0.0
            var n = 0
            for (y in 0 until a.h step 7) for (x in 0 until a.w step 3) {
                if (x + s !in 0 until b.w) continue
                sum += abs(a.px[y * a.w + x] - b.px[y * b.w + x + s]); n++
            }
            if (sum / n < bestDiff) { bestDiff = sum / n; best = s }
        }
        val flat = a.px.all { it == a.px[0] }
        ViewShift.Hit(best.toDouble(), 0.0, if (!flat && bestDiff < 1.0) 0.9 else 0.01)
    }

    @Test fun walkingRightScrollsPositiveInScreenWidths() {
        val meter = ScrollMeter(engine)
        for (camera in 0..10) meter.add(frame(camera * 24))
        assertEquals(10 * 24.0 / w, meter.value()!!, 1e-9)
        assertEquals(1.0, meter.confidence, 1e-9)
        assertEquals(24.0 / w, meter.lastStep, 1e-9)
    }

    @Test fun walkingLeftScrollsNegativeAndAStillViewNothing() {
        val meter = ScrollMeter(engine)
        for (camera in listOf(500, 470, 440, 440, 440)) meter.add(frame(camera))
        assertEquals(-60.0 / w, meter.value()!!, 1e-9)
    }

    @Test fun noClearShiftGivesNoReading() {
        val meter = ScrollMeter(engine)
        assertNull(meter.value())
        repeat(5) { meter.add(blank()) }
        assertNull(meter.value())
        assertEquals(0.0, meter.confidence, 1e-9)
    }

    @Test fun oneUnclearPairAmongManyIsFilledWithTheStepBefore() {
        val meter = ScrollMeter(object : ViewShift.Engine {
            var calls = 0
            // two windows a pair: the sixth pair gives nothing
            override fun correlate(a: ViewShift.Gray, b: ViewShift.Gray) =
                if (calls++ / 2 == 5) null else ViewShift.Hit(-12.0, 0.0, 0.9)
        })
        repeat(11) { meter.add(blank()) }
        assertEquals(10 * 12.0 / w, meter.value()!!, 1e-9)
        assertEquals(0.9, meter.confidence, 1e-9)
    }

    @Test fun theFormulaUsesTheRealHeldTimeAndThePlannedSlide() {
        assertEquals(0.0292 * 2.3 - 0.0050 * 2.0 - 0.0023, WalkCalibration.walked(2300, 2000), 1e-9)
        // lifting early on a long planned slide walks less; a longer swipe loses less
        assertTrue(WalkCalibration.walked(1000, 4000) < WalkCalibration.walked(1000, 1000))
        assertTrue(WalkCalibration.walked(2000, 2000, 0.2) > WalkCalibration.walked(2000, 2000, 0.1))
        assertEquals(0.0, WalkCalibration.walked(50, 2000), 1e-9)
    }

    @Test fun theAskedTimeGivesTheDistanceBack() {
        val ask = WalkCalibration.askMs(0.05, 300, 1.04)
        assertEquals(0.05, WalkCalibration.walked(ask + 300, ask) * 1.04, 1e-4)
        assertEquals(100L, WalkCalibration.askMs(0.001, 300, 1.0))
    }

    private fun sample(dir: Int, scroll: Double?, moved: Double, raw: Double = 0.0) =
        WalkCalibration.Sample("hold", dir, 1000, 1200, scroll, 0.5, 0.5 + dir * moved, raw)

    @Test fun theScaleComesFromTheLongEnoughWalks() {
        val samples = listOf(sample(1, 0.5, 0.05), sample(-1, -0.3, 0.03), sample(1, 0.33, 0.03), sample(1, 0.9, 0.001), sample(1, null, 0.05))
        assertEquals(10.0, WalkCalibration.screensPerMap(samples)!!, 1e-6)
        assertNull(WalkCalibration.screensPerMap(listOf(sample(1, 0.9, 0.001))))
    }

    @Test fun theTownScaleIgnoresShortStopsAndNeedsThreeWalks() {
        val good = listOf(sample(1, null, 0.052, 0.05), sample(-1, null, 0.031, 0.03), sample(1, null, 0.0416, 0.04))
        assertEquals(1.0, WalkCalibration.townScale(good.take(2)), 1e-9)
        assertEquals(1.04, WalkCalibration.townScale(good + sample(1, null, 0.02, 0.05)), 1e-6)
    }

    @Test fun theMarkerNearestThePredictedSpotWins() {
        // a fixed icon near the start must not beat the party where it was predicted
        val marks = listOf(Point(0.548, 0.32), Point(0.47, 0.32))
        assertEquals(0.47, WalkCalibration.pick(marks, 0.465)!!.x, 1e-9)
        assertNull(WalkCalibration.pick(emptyList(), 0.5))
    }

    @Test fun thePartyIsTheMarkerThatMovedWithTheWalk() {
        val before = listOf(Point(0.584, 0.564), Point(0.449, 0.322))
        val after = listOf(Point(0.5845, 0.564), Point(0.465, 0.323))
        assertEquals(0.465, WalkCalibration.walker(before, after, 1)!!.x, 1e-9)
        assertNull(WalkCalibration.walker(before, after, -1))
        assertNull(WalkCalibration.walker(before, before, 1))
        assertEquals(listOf(after[0]), WalkCalibration.icons(before, after))
        // an icon nearer the prediction than the party loses, unless nothing else is close
        val marks = listOf(Point(0.548, 0.32), Point(0.56, 0.32))
        assertEquals(0.56, WalkCalibration.pick(marks, 0.55, listOf(marks[0]))!!.x, 1e-9)
        assertEquals(0.548, WalkCalibration.pick(marks.take(1), 0.55, listOf(marks[0]))!!.x, 1e-9)
    }

    @Test fun aWalkThatEndsAtTheStreetsEndIsAtTheWall() {
        assertTrue(WalkCalibration.atWall(0.3825, 0.381, 0.651, -1))
        assertFalse(WalkCalibration.atWall(0.3825, 0.381, 0.651, 1))
        assertTrue(WalkCalibration.atWall(0.648, 0.381, 0.651, 1))
        assertFalse(WalkCalibration.atWall(0.5, 0.381, 0.651, 1))
    }

    @Test fun aShortStopIsSuspectedFromTheScrollAndCorrectedOnlyWhenLarge() {
        assertTrue(WalkCalibration.suspectShort(0.02, 0.05))
        assertTrue(WalkCalibration.suspectShort(null, 0.05))
        assertFalse(WalkCalibration.suspectShort(0.046, 0.05))
        assertEquals(0.5, WalkCalibration.corrected(0.5, 0.494), 1e-9)
        assertEquals(0.48, WalkCalibration.corrected(0.5, 0.48), 1e-9)
        assertEquals(0.5, WalkCalibration.corrected(0.5, null), 1e-9)
    }

    @Test fun theScoreSetsShortStopsApart() {
        val goals = listOf(
            WalkCalibration.Goal(0.001, false, false, 0.001, false),
            WalkCalibration.Goal(0.004, false, true, 0.004, false),
            WalkCalibration.Goal(0.020, true, true, 0.003, false),
            WalkCalibration.Goal(0.030, true, false, 0.030, false),
            WalkCalibration.Goal(0.030, true, true, 0.001, true),
        )
        val line = WalkCalibration.score(goals)
        assertTrue(line, line.startsWith("normal walks 1/2 within 0.003"))
        assertTrue(line, "2/2 within 0.005" in line)
        assertTrue(line, "short stops 3, 1 noticed" in line)
        assertTrue(line, "1 false alarms, 1 area map fallbacks" in line)
    }

    @Test fun goalsFitTheRangeAndRepeatForTheSameSeed() {
        val goals = WalkCalibration.goals(100, 0.1)
        assertEquals(100, goals.size)
        assertTrue(goals.all { it in 0.01..0.12 })
        assertEquals(goals, WalkCalibration.goals(100, 0.1))
        assertTrue(WalkCalibration.goals(20, 0.03).all { it <= 0.054 + 1e-9 })
    }

    @Test fun thePartyBacksUpOnlyAsFarAsTheNextWalkNeeds() {
        assertEquals(0.0, WalkCalibration.backUp(0.5, 0.4, 0.6, 1, 0.08)!!, 1e-9)
        assertEquals(0.05, WalkCalibration.backUp(0.57, 0.4, 0.6, 1, 0.08)!!, 1e-9)
        assertEquals(0.05, WalkCalibration.backUp(0.43, 0.4, 0.6, -1, 0.08)!!, 1e-9)
        assertNull(WalkCalibration.backUp(0.5, 0.4, 0.6, 1, 0.25))
    }
}
