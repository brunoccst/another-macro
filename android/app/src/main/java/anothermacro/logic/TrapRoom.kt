package anothermacro.logic

import macroforge.Point
import kotlin.math.abs

/**
 * A room where the enemies come in waves (the dungeon data's `trap_room:`; why:
 * docs/knowledge-base/dungeons/homes-lost-atelier.md). Only reading here; AnotherDungeon.kt walks and taps.
 */
object TrapRoom {
    /** [sacks] in the order they are opened, [fixtures] (other icons that stay where they are), [waysIn] (where enemies
     *  come from) and [stair] (the way on, shown when the waves are over). */
    data class Room(val sacks: List<Point>, val fixtures: List<Point>, val waysIn: List<Point>, val stair: Point? = null) {
        fun map(f: (Point) -> Point) = Room(sacks.map(f), fixtures.map(f), waysIn.map(f), stair?.let(f))
    }

    /** How near a stored icon an icon on screen counts as that one. */
    private const val SAME_X = 0.025
    private const val SAME_Y = 0.045
    /** How far above and below its street an icon can be drawn, and past the street's ends. */
    private const val ABOVE = 0.05
    private const val BELOW = 0.025
    private const val PAST_END = 0.02

    fun same(a: Point, b: Point) = abs(a.x - b.x) < SAME_X && abs(a.y - b.y) < SAME_Y

    /**
     * The area map's [icons] that can be enemies: on a street, not one of the room's stored icons, not the [party]'s
     * marker and not in [ruledOut] (spots walked to where nothing came). Each on its street, nearest the party first.
     */
    fun enemies(icons: List<Point>, party: Point?, layout: AreaNav.Layout, room: Room, ruledOut: List<Point>): List<Point> {
        val still = room.sacks + room.fixtures + ruledOut + listOfNotNull(party, room.stair)
        val found = icons.filter { i -> still.none { same(i, it) } }.mapNotNull { i ->
            layout.segs.filter { i.x >= it.x1 - PAST_END && i.x <= it.x2 + PAST_END && i.y - it.y in -ABOVE..BELOW }
                .minByOrNull { abs(i.y - it.y) }?.let { s -> Point(i.x.coerceIn(s.x1, s.x2), s.y) }
        }.filter { p -> ruledOut.none { same(p, it) } }
        return if (party == null) found else found.sortedBy { abs(it.x - party.x) + 3 * abs(it.y - party.y) }
    }

    /** An icon's size on the area map, as shares of the screen's width and height. */
    fun iconSized(w: Double, h: Double, fill: Double) = w in 0.011..0.06 && h in 0.025..0.13 && fill >= 0.3
}
