package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.DoorChoice
import anothermacro.logic.Price
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceTest {
    private val fee = AnotherDungeon.Fee("Rust-colored Magic Stone", 200, listOf("Rust Color Stone"))
    private val asked = "It will cost 200 Rust Color Stone. Is that okay? Yes No"

    @Test
    fun theExpectedPriceOnly() {
        assertTrue(Price.named(asked))
        assertFalse(Price.refuses(asked, fee))
        assertTrue("no price expected", Price.refuses(asked))
        assertTrue("another amount", Price.refuses("It will cost 2000 Rust Color Stone. Is that okay?", fee))
        assertTrue("another currency", Price.refuses("It will cost 200 Pale Scarlet Stone. Is that okay?", fee))
        assertFalse(DoorChoice.mayAnswerYes(asked, emptyList()))
    }

    @Test
    fun chronosStonesNeverAre() {
        val chronos = AnotherDungeon.Fee("Chronos Stone", 200)
        assertTrue(Price.refuses("It will cost 200 Chronos Stones. Is that okay?", chronos))
        assertTrue(Price.refuses("Use Chronos\nStones to continue?", fee))
        assertTrue(Price.refuses("It will cost 200 Rust Color Stone and 10 Chronos Stones.", fee))
    }

    @Test
    fun anyCostIsNamed() {
        listOf(
            "It costs 500 Git. Proceed?", "Pay the toll?", "Spend 3 medals?", "Use 1 Green Key?",
            "Stone x200. OK?", "Exchange Avowed Memory for this?", "Hand over the coin?", "The fee is one gem. Go?",
        ).forEach { assertTrue(it, Price.refuses(it)) }
    }

    @Test
    fun ordinaryQuestionsAreNot() {
        listOf(
            "Go to the Stone Hall?", "Head to Holy Meadow (Level 3)?", "Leave the dungeon?",
            "Proceed? You won't be able to return.", "Use the Scythe to cut the weeds?",
            "Moving to Gem Exchange. Do you wish to proceed?", "Take on the major trial?",
        ).forEach { assertFalse(it, Price.refuses(it)) }
    }
}
