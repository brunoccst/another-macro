package anothermacro.logic

import kotlin.math.abs
import macroforge.Point

/**
 * The walk over a map whose chest spots are not known (`chests_unknown`): every street from one end to the
 * other in short hops, the screen looked at after each. It never walks to or past a way off the map.
 */
object ChestSearch {
    /** The longest hop between two looks, as a share of the screen's width on the area map. */
    const val HOP = 0.05
    /** How far short of a way off the map the walk stays. */
    const val DOOR_GAP = 0.035

    /** The map units one screen width shows at walk scale 1. */
    const val SCREEN_MAP = 0.04
    /** Where the party shows (screen x) against a street's left end, where the view stops; mirrored at the right end. */
    private const val END_X = 0.22
    /** The shortest and longest walk toward a chest in view, map units at walk scale 1. */
    private const val CHEST_MIN = 0.006
    private const val CHEST_MAX = 0.04

    /**
     * About where on the screen the party shows at map x [at] on a street from [lo] to [hi], on a map of [scale]: in the
     * middle, but toward an end the view stops and the party walks on (docs/knowledge-base/dungeons/underworld.md).
     */
    fun partyX(at: Double, lo: Double, hi: Double, scale: Double): Double {
        val screen = SCREEN_MAP * scale
        return if (at - lo <= hi - at) minOf(0.5, END_X + (at - lo).coerceAtLeast(0.0) / screen)
            else maxOf(0.5, 1 - END_X - (hi - at).coerceAtLeast(0.0) / screen)
    }

    /** The walk (map units, right positive) from the party at screen x [party] to a chest seen at screen x [chest]. */
    fun toChest(chest: Double, party: Double, scale: Double): Double =
        (abs(chest - party) * SCREEN_MAP).coerceIn(CHEST_MIN, CHEST_MAX) * scale * (if (chest < party) -1 else 1)

    /** True if [p] is within the gap kept around one of the [doors]. */
    fun nearDoor(p: Point, doors: List<Point>): Boolean = doors.any { abs(it.y - p.y) < AreaNav.ROW_TOL && abs(it.x - p.x) < DOOR_GAP - 1e-9 }

    /** A street cut back so that none of the [doors] on it is reached: the part on the door's side of the middle goes. */
    private fun cut(s: AreaNav.Seg, doors: List<Point>): Pair<Double, Double>? {
        var lo = s.x1
        var hi = s.x2
        for (d in doors.filter { abs(it.y - s.y) < AreaNav.ROW_TOL && it.x > s.x1 - DOOR_GAP && it.x < s.x2 + DOOR_GAP }) {
            if (d.x - s.x1 < s.x2 - d.x) lo = maxOf(lo, d.x + DOOR_GAP) else hi = minOf(hi, d.x - DOOR_GAP)
        }
        return if (lo <= hi) lo to hi else null
    }

    /** The spots to look from, in walking order: the nearest street end first, then that street to its other end. */
    fun tour(l: AreaNav.Layout, from: Point, doors: List<Point>): List<Point> {
        val left = l.segs.mapNotNull { s -> cut(s, doors)?.let { Triple(s.y, it.first, it.second) } }.toMutableList()
        val out = mutableListOf<Point>()
        var at = from
        while (left.isNotEmpty()) {
            val (y, lo, hi) = left.minByOrNull { minOf(AreaNav.pathCost(l, at, Point(it.second, it.first)), AreaNav.pathCost(l, at, Point(it.third, it.first))) }!!
            left.remove(Triple(y, lo, hi))
            val west = AreaNav.pathCost(l, at, Point(lo, y)) <= AreaNav.pathCost(l, at, Point(hi, y))
            val (a, b) = if (west) lo to hi else hi to lo
            val hops = maxOf(1, kotlin.math.ceil(abs(b - a) / HOP).toInt())
            for (i in 0..hops) out += Point(a + (b - a) * i / hops, y)
            at = out.last()
        }
        return out
    }
}
