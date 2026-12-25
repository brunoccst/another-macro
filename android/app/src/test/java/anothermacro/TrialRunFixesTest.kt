package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.Battle
import macroforge.Ocr
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrialRunFixesTest {
    private fun lines(vararg text: String) = text.map { Ocr.Line(it, Region(0.4, 0.4, 0.1, 0.05)) }

    @Test
    fun aLostBattleIsQuitNeverContinued() {
        assertEquals("Quit", Battle.quitButton(lines("Do you wish to continue?", "Continue", "Quit"))?.text)
        assertNull(Battle.quitButton(lines("Continue")))
        assertNull(Battle.quitButton(lines("Do you wish to proceed?", "Quit")))
    }

    @Test
    fun bothPickupBannersCount() {
        assertTrue(AnotherDungeon.pickupBanner("Obtained Murmur Script"))
        assertTrue(AnotherDungeon.pickupBanner("You picked up a sword fragment."))
        assertFalse(AnotherDungeon.pickupBanner("You can return to the Spacetime Rift through here."))
    }
}
