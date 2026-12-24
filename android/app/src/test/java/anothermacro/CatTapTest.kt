package anothermacro

import anothermacro.logic.CatDaily
import org.junit.Assert.assertEquals
import org.junit.Test

/** After a bubble tap the hunt stays put until the book shows or the tap plainly missed (CatDaily.afterTap). */
class CatTapTest {
    private fun next(book: Boolean = false, field: Boolean = false, fieldMs: Long = 0) = CatDaily.afterTap(book, field, fieldMs)

    @Test fun theBookEndsTheWaitWhateverElseShows() {
        assertEquals(CatDaily.AfterTap.FOUND, next(book = true))
        assertEquals(CatDaily.AfterTap.FOUND, next(book = true, field = true, fieldMs = 60_000))
    }

    @Test fun noFieldMeansTheCatIsTalking() = assertEquals(CatDaily.AfterTap.TALK, next())

    @Test fun aShortGlimpseOfTheFieldIsNotAMiss() =
        assertEquals(CatDaily.AfterTap.WAIT, next(field = true, fieldMs = CatDaily.FIELD_BACK_MS - 1))

    @Test fun theFieldStayingMeansTheTapMissed() =
        assertEquals(CatDaily.AfterTap.MISSED, next(field = true, fieldMs = CatDaily.FIELD_BACK_MS))
}
