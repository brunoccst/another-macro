package anothermacro

import anothermacro.logic.Twinkle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The sparkle's stars found by their shape, and where they are tapped (no phone needed). */
class TwinkleTest {
    private val w = 64
    private val h = 48

    private fun water() = ByteArray(w * h * 3).also { b -> for (i in 0 until w * h) { b[i * 3] = 100; b[i * 3 + 1] = 50; b[i * 3 + 2] = 40 } }

    private fun ByteArray.put(x: Int, y: Int, b: Int, g: Int, r: Int) {
        val i = (y * w + x) * 3
        this[i] = b.toByte(); this[i + 1] = g.toByte(); this[i + 2] = r.toByte()
    }

    /** Four thin rays from ([x], [y]) along [dirs], in the given colour. */
    private fun ByteArray.rays(x: Int, y: Int, dirs: List<Pair<Int, Int>>, b: Int, g: Int, r: Int) {
        put(x, y, b, g, r)
        for ((dx, dy) in dirs) for (k in 1..6) put(x + dx * k, y + dy * k, b, g, r)
    }

    private val diagonal = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)

    @Test fun aStarOfAnyColdColourIsFound() {
        for ((b, g, r) in listOf(Triple(230, 255, 240), Triple(232, 210, 169))) {
            val picture = water().also { it.rays(30, 20, diagonal, b, g, r) }
            val stars = Twinkle.find(picture, w, h)
            assertEquals(1, stars.size)
            assertTrue(abs(stars[0].x - 30) <= 1 && abs(stars[0].y - 20) <= 1)
        }
    }

    @Test fun otherLightsAreNotStars() {
        assertTrue(Twinkle.find(water(), w, h).isEmpty())
        // a warm light (skin, hair), an upright cross and a plain bright patch
        assertTrue(Twinkle.find(water().also { it.rays(30, 20, diagonal, 170, 200, 250) }, w, h).isEmpty())
        assertTrue(Twinkle.find(water().also { it.rays(30, 20, listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1), 230, 255, 240) }, w, h).isEmpty())
        val patch = water().also { for (y in 12..28) for (x in 22..38) it.put(x, y, 230, 255, 240) }
        assertTrue(Twinkle.find(patch, w, h).isEmpty())
    }

    @Test fun theTapsGoToTheMiddleOfTheStarsFirst() {
        assertEquals(emptyList<Double>(), Twinkle.tapXs(emptyList()))
        // stars close together: the middle and a little to each side of it reach both
        val near = Twinkle.tapXs(listOf(0.439, 0.469))
        assertEquals(3, near.size)
        assertEquals(0.454, near[0], 1e-9)
        assertEquals(0.445, near[1], 1e-9)
        assertEquals(0.463, near[2], 1e-9)
        // stars far apart: each one's own x is tapped too
        val far = Twinkle.tapXs(listOf(0.43, 0.49))
        assertEquals(listOf(0.43, 0.49), far.drop(3).sorted())
    }

    @Test fun aLightAWalkDidNotMoveIsLeftForTheNextOne() {
        assertEquals(0.277, Twinkle.nextLight(listOf(0.075, 0.277), emptyList())!!, 1e-9)
        assertTrue(Twinkle.unmoved(0.277, listOf(0.28, 0.075)))
        assertEquals(0.075, Twinkle.nextLight(listOf(0.075, 0.28), listOf(0.277))!!, 1e-9)
        assertEquals(null, Twinkle.nextLight(listOf(0.28), listOf(0.277)))
    }

    @Test fun aShortWalkStepsBackFirstSoNoHoldIsTooShortToMove() {
        assertEquals(emptyList<Double>(), Twinkle.walkHolds(0.002, 0.024, 0.003))
        assertEquals(listOf(-0.03), Twinkle.walkHolds(-0.03, 0.024, 0.003))
        val short = Twinkle.walkHolds(-0.007, 0.024, 0.003)
        assertEquals(0.024, short[0], 1e-9)
        assertEquals(-0.031, short[1], 1e-9)
        // at a street's end there is no room to step back
        val atWall = Twinkle.walkHolds(0.007, 0.024, 0.003, blocked = true)
        assertEquals(0.031, atWall[0], 1e-9)
        assertEquals(-0.024, atWall[1], 1e-9)
    }

    @Test fun atAStreetsEndTheWindowReachesToThatEnd() {
        assertEquals(0.39..0.63, Twinkle.window(0.500, 0.394, 0.607))
        assertEquals(0.39..0.63, Twinkle.window(0.500, null, null))
        assertEquals(0.10..0.63, Twinkle.window(0.394, 0.394, 0.607))
        assertEquals(0.39..0.88, Twinkle.window(0.590, 0.394, 0.607))
    }

    @Test fun aStarBesideAPartyAtTheLeftEndIsTappedFirstAndAtItsOwnHeight() {
        val window = Twinkle.window(0.394, 0.394, 0.463)
        val taps = Twinkle.taps(listOf(Twinkle.Star(0.45, 0.53), Twinkle.Star(0.17, 0.586), Twinkle.Star(0.18, 0.59)), window, 0.527)
        assertTrue(abs(taps[0].x - 0.175) < 1e-9 && taps[0].y == 0.59)
        assertTrue(taps.any { abs(it.x - 0.45) < 1e-9 && it.y == 0.527 })
    }

    @Test fun midStreetStarsAreTappedAtTheUsualHeight() {
        val taps = Twinkle.taps(listOf(Twinkle.Star(0.439, 0.51), Twinkle.Star(0.469, 0.54)), Twinkle.window(0.5, 0.3, 0.7), 0.527)
        assertEquals(listOf(0.454, 0.445, 0.463), taps.map { Math.round(it.x * 1000) / 1000.0 })
        assertTrue(taps.all { it.y == 0.527 })
    }
}
