package anothermacro

import anothermacro.logic.AnotherDungeon
import org.junit.Assert.assertEquals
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
}
