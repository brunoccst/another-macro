package anothermacro

import anothermacro.logic.AreaNav
import anothermacro.logic.TrapRoom
import macroforge.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrapRoomTest {
    private val layout = AreaNav.Layout(listOf(AreaNav.Seg(0.4, 0.3, 0.7), AreaNav.Seg(0.6, 0.3, 0.7)), emptyList())
    private val room = TrapRoom.Room(sacks = listOf(Point(0.45, 0.4)), fixtures = listOf(Point(0.55, 0.6)), waysIn = listOf(Point(0.3, 0.6)))
    private val party = Point(0.5, 0.6)

    @Test
    fun onlyIconsThatDoNotStayPutAreEnemiesNearestFirst() {
        val icons = listOf(Point(0.45, 0.38), Point(0.55, 0.59), Point(0.5, 0.6), Point(0.31, 0.39), Point(0.65, 0.58), Point(0.5, 0.2), Point(0.9, 0.6))
        val got = TrapRoom.enemies(icons, party, layout, room, emptyList())
        assertEquals(listOf(Point(0.65, 0.6), Point(0.31, 0.4)), got)
    }

    @Test
    fun aSpotWhereNothingCameIsLeftOut() {
        val got = TrapRoom.enemies(listOf(Point(0.65, 0.58)), party, layout, room, listOf(Point(0.65, 0.6)))
        assertTrue(got.isEmpty())
    }

    @Test
    fun theStairsIconIsNoEnemyAndMovesWithItsMap() {
        val withStair = room.copy(stair = Point(0.5, 0.4))
        assertTrue(TrapRoom.enemies(listOf(Point(0.5, 0.39)), party, layout, withStair, emptyList()).isEmpty())
        assertEquals(Point(0.5, 0.5), withStair.map { Point(it.x, it.y + 0.1) }.stair)
    }

    @Test
    fun iconsAreTheSizeOfIconsNotOfStreets() {
        assertTrue(TrapRoom.iconSized(0.023, 0.05, 0.6))
        assertFalse(TrapRoom.iconSized(0.35, 0.03, 0.9))
        assertFalse(TrapRoom.iconSized(0.004, 0.01, 0.9))
    }

    @Test
    fun theRoomMovesWithItsMap() {
        assertEquals(Point(0.46, 0.4), room.map { Point(it.x + 0.01, it.y) }.sacks[0].let { Point(Math.round(it.x * 100) / 100.0, it.y) })
    }
}
