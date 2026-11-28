package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.CatSurvey
import macroforge.Point
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A saved cat measurement is kept only while it can become a fixed route. */
class CatSurveyRoutableTest {
    private val segs = listOf(AreaNav.Seg(0.4, 0.2, 0.8), AreaNav.Seg(0.7, 0.2, 0.6))

    @Test fun arrivalAndCatOnStreetsIsRoutable() =
        assertTrue(CatSurvey.routable(segs, Point(0.3, 0.4), Point(0.5, 0.7)))

    @Test fun catOnNoStreetIsNotRoutable() =
        assertFalse(CatSurvey.routable(segs, Point(0.3, 0.4), Point(0.5, 0.55)))

    @Test fun arrivalOnNoStreetIsNotRoutable() =
        assertFalse(CatSurvey.routable(segs, Point(0.05, 0.05), Point(0.5, 0.7)))

    @Test fun missingPointsAreNotRoutable() {
        assertFalse(CatSurvey.routable(segs, null, Point(0.5, 0.7)))
        assertFalse(CatSurvey.routable(segs, Point(0.3, 0.4), null))
    }
}
