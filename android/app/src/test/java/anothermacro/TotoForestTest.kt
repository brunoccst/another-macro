package anothermacro

import anothermacro.logic.AnotherDungeon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The Toto Theater World's option `world` picks the other movie world's maps; the default stays the Secret Factory. */
class TotoForestTest {
    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }
    private val text = File(FullMacros.root, "macros/dungeon/toto-theater-world.yaml").readText()

    @Test fun theWorldOptionPicksTheMaps() {
        assertEquals("magical_forest", AnotherDungeon.area(mapOf("world" to "Magical Forest")))
        val usual = AnotherDungeon.spec(text, "toto-theater-world", AnotherDungeon.area(mapOf("world" to "Secret Factory")))
        assertNull(usual.areaKey)
        assertTrue(usual.tested)
        assertEquals("Secret Factory", usual.maps[3].names.first())
        assertFalse(usual.maps.any { it.measureStart })

        val forest = AnotherDungeon.spec(text, "toto-theater-world", AnotherDungeon.area(mapOf("world" to "Magical Forest")))
        assertFalse(forest.tested)
        assertEquals(5, forest.maps.size)
        val map = forest.maps[3]
        assertEquals("Magical Forest", map.names.first())
        assertTrue(map.measureStart)
        assertNotNull(map.bagLook)
        for (tour in listOf(map.medalTour, map.chestTour, map.mimicTour, map.enemyTour, map.horrorTour, map.holoTour)) {
            assertEquals("Southwest", tour!!.entry)
        }
        assertNotNull(forest.maps[4].samTour)
    }
}
