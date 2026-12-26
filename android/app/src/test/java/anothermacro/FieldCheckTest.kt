package anothermacro

import macroforge.*

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.FieldCheck
import org.junit.Assert.assertEquals
import org.junit.Test

/** The part of the field check that needs no phone: what the words on screen show, and which stair offset comes next. */
class FieldCheckTest {
    private val mid = Point(0.5, 0.64)
    private val top = Point(0.5, 0.2)

    private fun kind(vararg lines: Pair<String, Point>, menu: Boolean = false, purchase: Boolean = false) =
        FieldCheck.kind(lines.toList(), menu, purchase)

    @Test fun aNoticeWithItsOwnOkIsClosedEvenWithTheMenuInView() {
        assertEquals(FieldCheck.Kind.NOTICE, kind("Premium Pass" to top, "OK" to mid))
        assertEquals(FieldCheck.Kind.NOTICE, kind("Premium Pass" to top, "OK" to mid, menu = true))
    }

    @Test fun aButtonAtTheEdgeIsTheAppsOwnNotABoxs() {
        assertEquals(FieldCheck.Kind.FREE, kind("Close" to Point(0.93, 0.5)))
    }

    @Test fun aQuestionIsNeverAnswered() {
        assertEquals(FieldCheck.Kind.QUESTION, kind("Leave the dungeon?" to top, "OK" to mid, "Cancel" to Point(0.6, 0.64)))
        assertEquals(FieldCheck.Kind.PURCHASE, kind("Not enough stones" to top, "Cancel" to mid, purchase = true))
    }

    @Test fun theBossQuestionIsLeftToItsOwnHandling() {
        assertEquals(FieldCheck.Kind.FREE, kind("A major trial awaits you" to top, "Yes" to mid, "No" to Point(0.6, 0.64)))
    }

    @Test fun aMessageWithNothingToChooseIsTappedAway() {
        val panel = Point(0.5, 0.11)
        assertEquals(FieldCheck.Kind.MESSAGE, kind("You heard a door open in the direction of the exit." to panel))
        // with the field's Menu button in view it is no box
        assertEquals(FieldCheck.Kind.FREE, kind("You heard a door open in the direction of the exit." to panel, menu = true))
    }

    @Test fun aMessageThatAsksOrCostsIsLeftAlone() {
        val panel = Point(0.5, 0.11)
        assertEquals(FieldCheck.Kind.QUESTION, kind("Do you want to open the door." to panel, "Yes" to mid, "No" to Point(0.6, 0.64)))
        assertEquals(FieldCheck.Kind.FREE, kind("Would you like to go on?" to panel))
        assertEquals(FieldCheck.Kind.FREE, kind("Opening it will cost 200 Rust Color Stone." to panel))
        assertEquals(FieldCheck.Kind.FREE, kind("You picked up a sword fragment." to panel))
        // an area map's title is no sentence, and a line of talk at the bottom is not the panel
        assertEquals(FieldCheck.Kind.FREE, kind("Painting Trial - Graveyard of Tears" to panel))
        assertEquals(FieldCheck.Kind.FREE, kind("I have been waiting here for you." to Point(0.5, 0.8)))
    }

    @Test fun theLoginAdIsWatchedNotClosed() {
        assertEquals(FieldCheck.Kind.LOGIN_AD, kind("Watch Video" to mid, "Don't Watch" to Point(0.5, 0.75)))
    }

    @Test fun theGamesBoxesWithNoButtonAreTappedAwayOnlyWithTheMenuHidden() {
        assertEquals(FieldCheck.Kind.BOX_WORDS, kind("Obtained Iron" to top))
        assertEquals(FieldCheck.Kind.FREE, kind("Total" to top, menu = true))
    }

    @Test fun aStairOffsetIsKeptAfterABattle() {
        assertEquals(0, AnotherDungeon.nextOffset(0, 5, used = false))
        assertEquals(1, AnotherDungeon.nextOffset(0, 5, used = true))
        assertEquals(4, AnotherDungeon.nextOffset(4, 5, used = true))
    }
}
