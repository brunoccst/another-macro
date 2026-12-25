package anothermacro

import anothermacro.logic.AnotherDungeon
import anothermacro.logic.AreaNav
import anothermacro.logic.Rucyana
import macroforge.Match
import macroforge.Point
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Ruins of Rucyana: the layouts are read from the macro file, and what a box or a spot means. */
class RucyanaTest {
    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }
    private val spec = AnotherDungeon.spec(File(FullMacros.root, "macros/dungeon/ruins-of-rucyana.yaml").readText(), "ruins-of-rucyana")

    @Test fun threeLayoutsWithAStoredTourPerCorner() {
        assertEquals(listOf(1, 2, 3), spec.layouts.map { it.id })
        assertEquals(listOf("Entrance", "Ruins of Rucyana"), spec.maps.map { it.names.first() })
        for (v in spec.layouts) {
            assertEquals(4, v.map.ways.size)
            assertFalse(v.map.picture)
            assertEquals(9, v.blockers.size)
            assertEquals(3, v.switches.size)
            assertEquals(3, v.rollers.size)
            assertEquals(4, v.tours.size)
            for (t in v.tours) assertEquals((1..v.map.chests.size).toList(), t.sorted())
            assertEquals(4, v.statues.size)
            assertEquals(4, v.pictureTours.size)
            for (c in 0 until 4) {
                val stops = v.tour(c, withStatues = true)!!
                assertEquals(v.statues.toSet(), stops.filter { it.statue }.map { it.at }.toSet())
                assertEquals(v.map.chests.toSet(), stops.filter { !it.statue }.map { it.at }.toSet())
                assertTrue(v.tour(c, withStatues = false)!!.none { it.statue })
            }
        }
    }

    @Test fun aPartRunFromAnyOfTheEightPartsNeedsNoMapOfItsNumber() {
        for (from in Rucyana.PARTS.indices) assertFalse(AnotherDungeon.sectorStart(spec.maps, from))
    }

    @Test fun aLongAreaMapWalkGetsMoreLooksThanItsMoves() {
        assertEquals(24, AreaNav.walkLooks(3))
        assertTrue(AreaNav.walkLooks(20) >= 30)
    }

    @Test fun theOwnedHammerAddsItsStairsAndOrders() {
        assertTrue(spec.layouts.all { it.map.itemLinks.isEmpty() && it.shortcutTours.keys == setOf("smashy_hammer") })
        assertEquals(spec, AnotherDungeon.owning(spec, emptySet()))
        val owned = AnotherDungeon.owning(spec, AnotherDungeon.ownedItems(mapOf("own_smashy_hammer" to "true", "own_other" to "false")))
        for ((plain, v) in spec.layouts.zip(owned.layouts)) {
            assertEquals(6, v.map.itemLinks.size)
            assertEquals(plain.map.layout!!.links.size + 6, v.map.layout!!.links.size)
            assertEquals(plain.tours, v.ordinaryTours)
            assertEquals(plain.shortcutTours.getValue("smashy_hammer"), v.tours)
            assertEquals(plain.pictureTours, v.ordinaryPictureTours)
            assertEquals(plain.shortcutPictureTours.getValue("smashy_hammer"), v.pictureTours)
        }
    }

    @Test fun onlyAFreeQuestionAboutOpeningIsAnsweredYes() {
        assertTrue(AnotherDungeon.opensShortcut("The wall is cracked. Break it with the Smashy Hammer? No Yes"))
        assertFalse(AnotherDungeon.opensShortcut("Break the wall for 30 Git? No Yes"))
        assertFalse(AnotherDungeon.opensShortcut("Use a Firework to break the rubble? No Yes"))
        assertFalse(AnotherDungeon.opensShortcut("Do you wish to proceed? No Yes"))
    }

    @Test fun everyCornerIsToldApart() {
        // the marker a little to either side of the teleporter it came out of; where two layouts share a spot, the walls tell
        for ((l, v) in spec.layouts.withIndex()) for ((c, gear) in v.map.ways.withIndex()) for (off in listOf(-0.012, 0.0, 0.012)) {
            val found = Rucyana.corners(spec.layouts, Point(gear.x + off, gear.y))
            val own = Rucyana.Corner(l, c)
            assertTrue("layout ${v.id} corner ${c + 1} at $off: $found", own in found)
            if (found.size == 1) continue
            val street = v.map.layout!!.segs.first { kotlin.math.abs(it.y - gear.y) < 0.01 && gear.x in it.x1..it.x2 }
            assertEquals(own, Rucyana.byWalls(spec.layouts, found, street.x1 + 0.004, street.x2 - 0.004))
        }
    }

    @Test fun wallsThatFitNothingTellNothing() {
        val both = Rucyana.corners(spec.layouts, Point(0.403, 0.793))
        assertEquals(2, both.size)
        assertNull(Rucyana.byWalls(spec.layouts, both, 0.2, 0.7))
    }

    @Test fun aStreetIsAskedForEveryLayout() {
        assertEquals(listOf(1), Rucyana.onStreet(spec.layouts, Point(0.32, 0.156)))
        assertTrue(Rucyana.onStreet(spec.layouts, Point(0.024, 0.330)).isEmpty())
    }

    @Test fun theEnemyOnTheWayIsFought() {
        val layout = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.2, 0.8), AreaNav.Seg(0.3, 0.2, 0.8)), listOf(AreaNav.Link(0.7, 0.3, 0.5)))
        val alive = listOf(Point(0.5, 0.5), Point(0.4, 0.3), Point(0.25, 0.5))
        val ahead = Rucyana.blocking(layout, Point(0.3, 0.5), Point(0.6, 0.5), alive)
        assertEquals(listOf(Rucyana.Blocker(Point(0.5, 0.5), 1.0)), ahead)
        // up the stair and west along the upper street: the lower enemies behind the start are not on the way
        val up = Rucyana.blocking(layout, Point(0.6, 0.5), Point(0.3, 0.3), alive)
        assertEquals(listOf(Rucyana.Blocker(Point(0.4, 0.3), -1.0)), up)
    }

    @Test fun theWayBackIsByTheNearestCorner() {
        val layout = AreaNav.Layout(listOf(AreaNav.Seg(0.5, 0.1, 0.9)), emptyList())
        val gears = listOf(Point(0.1, 0.5), Point(0.8, 0.5))
        assertEquals(1, Rucyana.nearestGear(layout, Point(0.5, 0.5), gears, emptyList()))
        // an enemy in the way of the near one costs more than the longer walk
        assertEquals(0, Rucyana.nearestGear(layout, Point(0.5, 0.5), gears, listOf(Point(0.6, 0.5))))
    }

    @Test fun boxes() {
        assertEquals(Rucyana.Box.ENTRANCE, Rucyana.box("If you go through the door, you won't be able to return. Do you wish to proceed? No Yes", false))
        assertEquals(Rucyana.Box.DESTINATION, Rucyana.box("Choose a destination. Unknown Location Southeast Current Location Cancel", false))
        assertEquals(Rucyana.Box.CONDITION, Rucyana.box("To unlock the exit: Eliminate 3 Ruins Undead standing in the way.", false))
        assertEquals(Rucyana.Box.OTHER, Rucyana.box("It seems like the door won't open.", false))
        assertEquals(Rucyana.Box.OTHER, Rucyana.box("Smashy Hammer: 5 Rucyanan Ingots", true))
        assertEquals(Rucyana.Box.OTHER, Rucyana.box("Nothing happens.", false))
    }

    @Test fun theExitsCondition() {
        fun c(t: String) = Rucyana.condition(t)
        assertEquals(Rucyana.Condition.UNDEAD, c("To unlock the exit: Eliminate 3 Ruins Undead standing in the way."))
        assertEquals(Rucyana.Condition.OPEN, c("To unlock the exit: --Unlocked--"))
        assertEquals(Rucyana.Condition.DARKNESS, c("To unlock the exit: defeat the Darkness of Treasure"))
        assertEquals(Rucyana.Condition.ROLLERS, c("Defeat 3 Armored Rollers"))
        assertEquals(Rucyana.Condition.MIMICS, c("Defeat the Mimics"))
        assertEquals(Rucyana.Condition.SWITCHES, c("Flip the switches"))
        assertEquals(Rucyana.Condition.CHESTS, c("Open 10 treasure chests"))
        assertEquals(Rucyana.Condition.UNKNOWN, c("To unlock the exit: sing."))
        assertEquals(Rucyana.Box.CONDITION, Rucyana.box("--Unlocked--", false))
    }

    @Test fun whereAConditionTakesTheParty() {
        val v = spec.layouts[1]
        assertEquals(v.switches, Rucyana.stops(v, Rucyana.Condition.SWITCHES))
        assertEquals(v.rollers, Rucyana.stops(v, Rucyana.Condition.ROLLERS))
        assertEquals(v.map.ways, Rucyana.stops(v, Rucyana.Condition.MIMICS))
        assertTrue(Rucyana.stops(v, Rucyana.Condition.CHESTS).isEmpty())
    }

    @Test fun theDestinationPicked() {
        val centre = listOf("Choose a destination.", "Unknown Location", "Southeast", "Unknown Location", "Current Location", "Cancel")
        assertEquals("Southeast", Rucyana.destination(centre, fromCentre = true))
        val corner = listOf("Unknown Location", "Unknown Location", "Current Location", "Center", "Cancel")
        assertEquals("Center", Rucyana.destination(corner, fromCentre = false))
        assertNull(Rucyana.destination(listOf("Unknown Location", "Current Location", "Cancel"), fromCentre = true))
    }

    @Test fun whenTheRunGoesToThePictureRoom() {
        assertTrue(Rucyana.wantsPicture("exit", Rucyana.Condition.DARKNESS))
        assertFalse(Rucyana.wantsPicture("exit", Rucyana.Condition.UNDEAD))
        assertFalse(Rucyana.wantsPicture("exit", null))
        assertTrue(Rucyana.wantsPicture("exit", null, startsThere = true))
        assertTrue(Rucyana.wantsPicture("always", null))
        assertFalse(Rucyana.wantsPicture("off", Rucyana.Condition.DARKNESS, startsThere = true))
    }

    /** The middle teleporter's street and the room as the Picture Room step sees them; [starred] portraits show a star. */
    private class Room(var starred: Int = 4, var opensByItself: Boolean = false, var bossComes: Boolean = true) : Rucyana.Host {
        var portraitsShown = 2
        var set = 0
        var opened = 0
        var inside = false
        var fought = false
        var potTaken = false
        var out = false
        val missed = ArrayList<String>()
        private var box = ""
        private var next: Boolean = false
        private fun mark(x: Double, y: Double) = Match("m", 1.0, Region(x - 0.01, y - 0.01, 0.02, 0.02))
        override fun task(text: String) {}
        override fun note(text: String) {}
        override fun missing(what: String) { missed += what }
        override fun stuck(what: String): Nothing = throw IllegalStateException(what)
        override fun walk(dir: Double, ms: Long) {}
        override fun flick(up: Boolean) = true
        override fun press(): String? = if (inside && fought && !potTaken) { potTaken = true; "Obtained 1 Ingot" } else null
        override fun close() { box = "" }
        override fun sign(below: Boolean, seconds: Double): Match? =
            if (below) mark(0.5, 0.9).takeIf { inside && !out } else mark(0.5, 0.3)
        override fun waitForField(seconds: Int) {}
        override fun confirmLeave() = false
        override fun bubbles() = if (portraitsShown == 0) emptyList() else listOf(mark(0.36, 0.22), mark(0.47, 0.22))
        override fun open(mark: Match): String {
            if (mark.center.y > 0.25) {
                opened++
                if (!opensByItself && set < 4) return "The door is locked."
                inside = true
                return ""
            }
            box = "The protruding part can be adjusted. What do you want to set it to?"
            next = starred > 0
            return box
        }
        override fun read() = box
        override fun tap(p: Point) {
            if (next && box.isNotEmpty() && p.y < 0.4) { set++; starred--; box = ""; next = false }
            if (inside && p.y > 0.85) out = true
        }
        override fun pause(seconds: Double) {}
        override fun cancel(): Boolean { box = ""; return true }
        override fun knowsStar() = true
        override fun star(): Match? = mark(0.35, 0.3).takeIf { next }
        override fun bossNext() {}
        override fun fight(): Boolean = (inside && bossComes && !fought).also { if (it) fought = true }
        override fun confirmBoss(words: String) = false
    }

    @Test fun fourStarredPortraitsOpenTheRoom() {
        val room = Room()
        Rucyana.picture(room)
        assertEquals(4, room.set)
        assertTrue(room.fought && room.potTaken && room.out)
        assertTrue(room.missed.toString(), room.missed.isEmpty())
    }

    @Test fun aPortraitWithoutAStarLeavesTheRoomOut() {
        val room = Room(starred = 1)
        Rucyana.picture(room)
        assertEquals(1, room.set)
        assertFalse(room.inside)
        assertEquals(1, room.missed.size)
    }

    @Test fun aDoorThatOpensByItselfSkipsThePortraits() {
        val room = Room(opensByItself = true)
        Rucyana.picture(room)
        assertEquals(0, room.set)
        assertTrue(room.fought && room.out)
    }

    @Test(expected = IllegalStateException::class) fun noBossInTheRoomStopsTheRun() {
        Rucyana.picture(Room(bossComes = false))
    }

    @Test fun theScreensEdgeIsNeverTheParty() {
        assertFalse(AreaNav.markerCanBe(0.024))
        assertTrue(AreaNav.markerCanBe(0.457))
    }
}
