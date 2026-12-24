package anothermacro.logic

import macroforge.Ocr
import macroforge.Point
import kotlin.math.abs

/**
 * The plain parts of the Ruins of Rucyana run (the steps "rucyana_entrance" and "rucyana", driven by [AnotherDungeon]):
 * the data of the one map's layouts, what a box or a spot means, which layout and corner a spot is, and what blocks a
 * walk. Why: docs/knowledge-base/dungeons/ruins-of-rucyana.md.
 */
object Rucyana {
    /** The parts `from` / `to` name. */
    val PARTS = listOf(listOf("entrance"), listOf("teleporter"), listOf("chests"), listOf("back"), listOf("inscription"))

    /**
     * One layout of the map (`layouts:`): its streets and outer chests as [map] holds them, in area-map screen fractions
     * (`arrival` is the middle teleporter, `exit` the exit door, `ways` the four corner teleporters); per corner the
     * stored order of the chests (numbers from 1); and the spots where an enemy stands in a street until fought.
     */
    data class Variant(val id: Int, val map: AnotherDungeon.MapSpec, val tours: List<List<Int>>, val blockers: List<Point> = emptyList())

    /** A corner of a layout: [layout] is its place in the list, [corner] its place in the layout's `gears:`. */
    data class Corner(val layout: Int, val corner: Int)

    /** An enemy to fight on a walk: where it stands and the way the walk comes to it (+1 east, -1 west). */
    data class Blocker(val at: Point, val dir: Double)

    /** What a box that opened after a "!" is. */
    enum class Box { ENTRANCE, DESTINATION, CONDITION, OTHER }

    private val CONDITION_WORDS = listOf("switch", "chest", "treasure", "mimic", "roller", "darkness", "open the", "defeat", "activate",
        "eliminate", "unlock the exit", "undead")
    private val CORNER_NAMES = setOf("northwest", "northeast", "southwest", "southeast")
    private val CENTRE_NAMES = setOf("center", "centre")

    /** Area-map screen fractions walked in a second on this map (measured; docs/knowledge-base/dungeons/ruins-of-rucyana.md). */
    const val SPEED = 0.015
    /** The stair from the central room up to the middle teleporter, by screen x. */
    const val STAIR_X = 0.492

    /** How far off a stored teleporter the party's marker can be and still stand at it: exact, then with a margin. */
    private const val GEAR_DX = 0.022
    private const val GEAR_DX_WIDE = 0.045
    private const val GEAR_DY = 0.02
    /** A seen street's two ends fit a stored street within this much in all, and the next best fits worse by this much. */
    private const val WALLS_FIT = 0.025
    private const val WALLS_GAP = 0.012

    /** [text] read from a box; [currency] = the box names the dungeon's own currency (a trader). */
    fun box(text: String, currency: Boolean): Box {
        val t = Ocr.norm(text)
        return when {
            currency || t.isBlank() -> Box.OTHER
            "destination" in t -> Box.DESTINATION
            "to return" in t && "proceed" in t -> Box.ENTRANCE
            CONDITION_WORDS.any { it in t } -> Box.CONDITION
            else -> Box.OTHER
        }
    }

    /**
     * The button of the destination list to press, of the screen's [lines]: from the centre the one that names a corner,
     * from a corner the centre's. Never "Current Location", "Unknown Location" or "Cancel". Null when none shows.
     */
    fun destination(lines: List<String>, fromCentre: Boolean): String? {
        val wanted = if (fromCentre) CORNER_NAMES else CENTRE_NAMES
        return lines.firstOrNull { Ocr.norm(it) in wanted }
    }

    /** Whether [p] stands at one of [spots]. */
    fun at(spots: List<Point>, p: Point): Boolean = spots.any { abs(it.x - p.x) <= GEAR_DX_WIDE && abs(it.y - p.y) <= GEAR_DY }

    /** The corners of any layout whose teleporter the party at [p] stands by: the close ones, else those within a margin. */
    fun corners(layouts: List<Variant>, p: Point): List<Corner> {
        fun within(dx: Double) = layouts.indices.flatMap { l ->
            layouts[l].map.ways.indices.filter { c -> val g = layouts[l].map.ways[c]; abs(g.x - p.x) <= dx && abs(g.y - p.y) <= GEAR_DY }
                .map { Corner(l, it) }
        }
        return within(GEAR_DX).ifEmpty { within(GEAR_DX_WIDE) }
    }

    /** The layouts with a street under the party at [p]. */
    fun onStreet(layouts: List<Variant>, p: Point): List<Int> = layouts.indices.filter { l ->
        layouts[l].map.layout!!.segs.any { abs(it.y - p.y) <= GEAR_DY && p.x >= it.x1 - 0.01 && p.x <= it.x2 + 0.01 }
    }

    /**
     * The one of [candidates] whose teleporter's street ends where the walk found the walls ([left] and [right], screen
     * x). Null when none fits or two fit about as well.
     */
    fun byWalls(layouts: List<Variant>, candidates: List<Corner>, left: Double, right: Double): Corner? {
        val scored = candidates.mapNotNull { c ->
            val map = layouts[c.layout].map
            val gear = map.ways[c.corner]
            val seg = Route.segOf(map.layout!!, gear) ?: return@mapNotNull null
            c to abs(seg.x1 - left) + abs(seg.x2 - right)
        }.sortedBy { it.second }
        val best = scored.firstOrNull() ?: return null
        if (best.second > WALLS_FIT) return null
        val second = scored.getOrNull(1)
        return best.first.takeIf { second == null || second.second - best.second >= WALLS_GAP }
    }

    /**
     * The enemies of [alive] the shortest walk from [from] to [to] over [layout] runs into, in walking order: those on a
     * street the walk goes along, between where it comes onto it and where it leaves it (the goal included).
     */
    fun blocking(layout: AreaNav.Layout, from: Point, to: Point, alive: List<Point>): List<Blocker> {
        val moves = AreaNav.moves(layout, from, to) ?: return emptyList()
        val found = ArrayList<Blocker>()
        var pos = from
        for ((up, x) in moves) {
            if (up != null) {
                pos = Route.climbed(layout, Point(x, pos.y), up) ?: return found
                continue
            }
            val lo = minOf(pos.x, x)
            val hi = maxOf(pos.x, x)
            val dir = if (x >= pos.x) 1.0 else -1.0
            alive.filter { abs(it.y - pos.y) < 0.02 && it.x > lo + 0.004 && it.x < hi + 0.004 && found.none { f -> f.at == it } }
                .sortedBy { it.x * dir }.forEach { found += Blocker(it, dir) }
            pos = Point(x, pos.y)
        }
        return found
    }
}
