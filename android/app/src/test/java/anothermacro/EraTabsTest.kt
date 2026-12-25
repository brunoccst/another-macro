package anothermacro

import anothermacro.logic.EraTabs
import anothermacro.logic.markedTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The era tab that ignores taps until another continent is in view. */
class EraTabsTest {
    /** A screen whose tab only works once [opensFrom] is the continent in view. */
    private class Fake(val list: List<String>, val opensFrom: Set<String>, var view: String = "Zerberiya Continent") : EraTabs.Port {
        val picks = ArrayList<String>()
        var tabTaps = 0
        var open = false
        override fun tapTab(): Boolean { tabTaps++; return view in opensFrom }
        override fun alreadyOnEra() = false
        override fun continents(): List<String> { open = true; return list }
        override fun pickContinent(name: String) { picks += name; view = name; open = false }
        override fun closeList() { open = false }
        var otherEras = 0
        override fun openOtherEra(): Boolean { otherEras++; return true }
        override fun say(text: String) {}
    }

    /** A "???"-like view: its Expand list has no other continent until another era's tab is opened. */
    private class Lone(val after: List<String>, val opensFrom: Set<String>) : EraTabs.Port {
        var view = "Illusion World"; val picks = ArrayList<String>(); var otherOpened = false
        override fun tapTab() = view in opensFrom
        override fun alreadyOnEra() = false
        override fun continents() = if (otherOpened) after else emptyList()
        override fun pickContinent(name: String) { picks += name; view = name }
        override fun openOtherEra() = true.also { otherOpened = true }
        override fun closeList() {}
        override fun say(text: String) {}
    }

    @Test fun aViewWithNoOtherContinentOpensAnotherEraFirst() {
        val f = Lone(listOf("Zerberiya Continent", "Migleina Continent"), setOf("Migleina Continent"))
        assertTrue(EraTabs.switch(f, "Future"))
        assertEquals(listOf("Migleina Continent"), f.picks)
    }

    private val all = listOf("Zerberiya Continent", "Garulea Continent", "Migleina Continent")

    @Test fun aTabThatWorksNeedsNoHop() {
        val f = Fake(all, setOf("Zerberiya Continent"))
        assertTrue(EraTabs.switch(f, "Future"))
        assertEquals(emptyList<String>(), f.picks)
    }

    @Test fun aBlockedTabGoesViaMigleinaFirst() {
        val f = Fake(all, setOf("Migleina Continent"))
        assertTrue(EraTabs.switch(f, "Future"))
        assertEquals(listOf("Migleina Continent"), f.picks)
    }

    @Test fun whenMigleinaFailsTheNextContinentIsTried() {
        val f = Fake(all, setOf("Garulea Continent"))
        assertTrue(EraTabs.switch(f, "Future"))
        assertEquals(listOf("Migleina Continent", "Zerberiya Continent"), f.picks.take(2))
        assertEquals("Garulea Continent", f.picks.last())
    }

    @Test fun givesUpAfterThreeContinents() {
        val f = Fake(all + "Extra Continent", emptySet())
        assertFalse(EraTabs.switch(f, "Future"))
        assertEquals(3, f.picks.size)
        assertEquals("Migleina Continent", f.picks.first())
    }

    @Test fun anEmptyListGivesUpAtOnce() {
        val f = Fake(emptyList(), emptySet())
        assertFalse(EraTabs.switch(f, "Future"))
        assertEquals(0, f.picks.size)
    }

    private val tabs = listOf(0.1525, 0.2283, 0.3029, 0.378, 0.46)

    @Test fun theOneBrightTabIsTheSelectedOne() {
        assertEquals(true, markedTab(0.2283, tabs) { it == 0.2283 })
        assertEquals(false, markedTab(0.1525, tabs) { it == 0.2283 })
    }

    @Test fun brightMapBehindAnotherTabMakesTheMarkerUnsure() {
        // the map behind the Antiquity tab is bright while Present is selected
        val bright = setOf(0.1525, 0.2283)
        assertEquals(null, markedTab(0.1525, tabs) { it in bright })
    }
}
