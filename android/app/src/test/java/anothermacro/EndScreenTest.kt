package anothermacro

import anothermacro.logic.AnotherDungeon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EndScreenTest {
    @Test fun `the screens after the last battle are told from the room behind them`() {
        assertEquals(true, AnotherDungeon.endScreen(listOf("<<Painting Trial - Graveyard of Tears>>", "Record this time: 05: 08")))
        assertEquals(true, AnotherDungeon.endScreen(listOf("Obtained Rust Color Stone x200.")))
        assertEquals(true, AnotherDungeon.endScreen(listOf("Obtaine", "Blacksmith Proof")))
        assertEquals(false, AnotherDungeon.endScreen(listOf("!")))
        // the macro's own status line, when the screen read holds it
        assertEquals(false, AnotherDungeon.endScreen(listOf("Painting Trial - Graveyard of Tears: walking to the exit")))
    }

    @Test fun badgesListedWithNoCountAreOneEach() {
        val screen = listOf("Congratulations", "393", "Stone Resistance Badge", "Confusion Res. Badge", "Obtained EXP+ Badge", "92")
        assertEquals(listOf("Stone Resistance Badge", "Confusion Res Badge", "Exp Badge"), AnotherDungeon.badgeRows(screen))
        assertEquals(emptyList<String>(), AnotherDungeon.badgeRows(listOf("Stone Resistance Badge")))
    }

    @Test fun aChestThatSaysWhatItHeldIsNotInDoubt() {
        for (words in listOf("Obtained Gold Lump x1.", "You got the map.", "Mimic Lv. 60")) assertTrue(AnotherDungeon.chestAnswered(words))
        assertFalse(AnotherDungeon.chestAnswered(""))
    }
}
