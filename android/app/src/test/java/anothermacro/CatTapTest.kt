package anothermacro

import anothermacro.logic.CatDaily
import anothermacro.logic.FeatherFinder
import org.junit.Assert.assertEquals
import org.junit.Test

/** After a bubble tap the hunt stays put until the book shows or the tap plainly missed (CatDaily.afterTap). */
class CatTapTest {
    private fun next(book: Boolean = false, field: Boolean = false, fieldMs: Long = 0, talked: Boolean = true) =
        CatDaily.afterTap(book, field, fieldMs, talked)

    @Test fun theBookEndsTheWaitWhateverElseShows() {
        assertEquals(CatDaily.AfterTap.FOUND, next(book = true))
        assertEquals(CatDaily.AfterTap.FOUND, next(book = true, field = true, fieldMs = 60_000))
    }

    @Test fun noFieldMeansTheCatIsTalking() = assertEquals(CatDaily.AfterTap.TALK, next())

    @Test fun aShortGlimpseOfTheFieldIsNotAMiss() =
        assertEquals(CatDaily.AfterTap.WAIT, next(field = true, fieldMs = CatDaily.FIELD_BACK_MS - 1))

    @Test fun theFieldStayingMeansTheTapMissed() =
        assertEquals(CatDaily.AfterTap.MISSED, next(field = true, fieldMs = CatDaily.FIELD_BACK_MS))

    @Test fun aFieldThatNeverLeftIsGivenUpSooner() {
        assertEquals(CatDaily.AfterTap.WAIT, next(field = true, fieldMs = CatDaily.NO_TALK_MS - 1, talked = false))
        assertEquals(CatDaily.AfterTap.MISSED, next(field = true, fieldMs = CatDaily.NO_TALK_MS, talked = false))
        assertEquals(CatDaily.AfterTap.WAIT, next(field = true, fieldMs = CatDaily.NO_TALK_MS))
    }

    @Test fun aStandingBubbleIsTappedWhereItIs() = assertEquals(0.0, FeatherFinder.lead(0.4, 0, 0.4, 800, 900), 1e-9)

    @Test fun aWalkingBubbleIsLedByTheTimeSinceItsLastLook() =
        // 0.1 screen widths a second; 50 ms since the second look and 150 ms for the tap
        assertEquals(0.02, FeatherFinder.lead(0.4, 0, 0.48, 800, 850), 1e-9)

    @Test fun aWildSecondLookIsNotFollowedFar() = assertEquals(-0.08, FeatherFinder.lead(0.9, 0, 0.1, 100, 400), 1e-9)
}
