package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.PortalEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A dungeon behind a selection map: what names it, and what its data holds. */
class PortalEntryTest {
    @Test fun onlyWholeWordsNameADungeon() {
        assertTrue(PortalEntry.names("Go to the Stone Tower?", listOf("Stone Tower")))
        assertFalse(PortalEntry.names("Go to the Stone Towers?", listOf("Stone Tower")))
        assertFalse(PortalEntry.names("Buy a key?", listOf("Stone Tower")))
    }

    @Test fun theDoorBoxMustNameTheVortexOrTheDungeon() {
        assertTrue(PortalEntry.doorBox("Using Red Key x1 to move to Mysterious Vortex (Very Hard).", listOf("Stone Tower")))
        assertTrue(PortalEntry.doorBox("Using Red Key x1 to move to Stone Tower.", listOf("Stone Tower")))
        assertFalse(PortalEntry.doorBox("Using Red Key x1 to move to Sea Cave.", listOf("Stone Tower")))
    }

    @Test fun theDataNamesThePortalAndUnknownChests() {
        val data = mapOf(
            "name" to "Made Up", "era" to "Antiquity", "tested" to false, "portal" to mapOf("words" to listOf("Stone Tower")),
            "maps" to listOf(mapOf("names" to listOf("Hall"), "chests_count" to 2, "chests_unknown" to true)),
        )
        val spec = AnotherDungeon.spec(data, "made-up")
        assertEquals(listOf("Stone Tower"), spec.portal)
        assertTrue(spec.maps.single().chestsUnknown)
    }
}
