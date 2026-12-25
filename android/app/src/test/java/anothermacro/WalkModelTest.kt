package anothermacro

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
}
