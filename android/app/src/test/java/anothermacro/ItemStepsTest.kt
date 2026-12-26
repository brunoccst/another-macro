package anothermacro

import anothermacro.logic.ItemSteps
import macroforge.logic.Parts
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemStepsTest {
    @Test fun aPageHasOneStepPerListBetweenTheItemsPageAndClose() {
        val names = ItemSteps.names(listOf("Armor: Bracelet", "Armor: Ring"))
        assertEquals(5, names.size)
        assertEquals(ItemSteps.FIRST_LIST + 1, Parts.index("Ring", names))
        assertEquals(ItemSteps.ITEMS_PAGE, Parts.index("Items page", names))
        assertEquals(4, Parts.index("close", names))
    }

    @Test fun theScanRunsTheListStepsOnly() {
        val names = ItemSteps.names(listOf("Key Item"))
        val (from, to) = ItemSteps.listSteps(1)
        val range = Parts.parse(mapOf("from" to from, "to" to to), names).range!!
        assertEquals(ItemSteps.FIRST_LIST, range.from)
        assertEquals(ItemSteps.FIRST_LIST, range.to)
    }

    @Test fun switchesAreNamedAfterTheirMacro() {
        assertEquals("include_key_item", ItemSteps.switch("list-key-item"))
    }

    @Test fun talliesAddUpIntoOneOutcome() {
        val total = ItemSteps.Tally()
        total.add(ItemSteps.Tally(done = mutableListOf("Gold 6"), unsure = 1))
        total.add(ItemSteps.Tally(failed = mutableListOf("Badge")))
        assertEquals("lists saved: Gold 6; 1 unsure (see the list); not read, previous list kept: Badge", total.summary())
        assertEquals("failed: no list was read", ItemSteps.Tally().summary())
    }
}
