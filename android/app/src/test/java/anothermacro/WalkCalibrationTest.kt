package anothermacro

import anothermacro.logic.ScrollMeter
import anothermacro.logic.WalkCalibration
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

    @Test fun onTargetIsOnePercentOrTwoThousandthsOfTheMap() {
        assertTrue(WalkCalibration.onTarget(0.3015, 0.3, 0.25))
        assertFalse(WalkCalibration.onTarget(0.3025, 0.3, 0.25))
        // a long walk: 1% of 0.5
        assertTrue(WalkCalibration.onTarget(0.805, 0.8, 0.3))
    }

    @Test fun theScaleComesFromTheLongEnoughWalks() {
        fun sample(dir: Int, scroll: Double?, moved: Double) =
            WalkCalibration.Sample("hold", dir, 1000, 1200, scroll, 0.0, 0.5, 0.5 + dir * moved)
        val samples = listOf(sample(1, 0.5, 0.05), sample(-1, -0.3, 0.03), sample(1, 0.33, 0.03), sample(1, 0.9, 0.001), sample(1, null, 0.05))
        assertEquals(10.0, WalkCalibration.screensPerMap(samples)!!, 1e-6)
        assertNull(WalkCalibration.screensPerMap(listOf(sample(1, 0.9, 0.001))))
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
