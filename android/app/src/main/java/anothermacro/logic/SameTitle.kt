package anothermacro.logic

import macroforge.Point
import kotlin.math.abs

/**
 * Maps of one dungeon that carry the same title, so the title alone can't tell which one the party is on
 * (docs/dungeon-data.md, "Maps with the same title"). Only working out here; AnotherDungeon.kt looks and walks.
 */
object SameTitle {
    /** Titles this close in likeness to the best one count as the same. */
    private const val TIE = 0.02
    /** The marker this close (map x) to a map's way out counts as still standing there. */
    private const val AT_EXIT = 0.03
    private const val ON_X = 0.015
    private const val ON_Y = 0.02
    private const val SEG_SLACK = 0.03

    /** The maps whose title is as like the screen's as the best one's ([likeness] by map number). */
    fun tied(likeness: List<Double>): List<Int> {
        val best = likeness.maxOrNull() ?: return emptyList()
        return likeness.indices.filter { likeness[it] >= best - TIE }
    }

    /**
     * The map an arrival title names: [expect] (the one the way just taken leads to) when it is one of the tied ones,
     * else the best one when it is not [from], else null. Only likeness above [min] counts.
     */
    fun arrival(likeness: List<Double>, from: Int, expect: Int?, min: Double): Int? {
        if (expect != null && expect in tied(likeness) && likeness[expect] > min) return expect
        return likeness.indices.maxByOrNull { likeness[it] }?.takeIf { it != from && likeness[it] > min }
    }

    /** The party is still at the way out of the map it left ([exit]) and not where the next one is entered ([arrival]). */
    fun stillAtExit(parties: List<Point>, exit: Point, arrival: Point?): Boolean {
        val marker = parties.firstOrNull() ?: return false
        fun near(p: Point) = abs(marker.x - p.x) <= AT_EXIT && abs(marker.y - p.y) < AreaNav.ROW_TOL
        return near(exit) && (arrival == null || !near(arrival))
    }

    /**
     * The one map of [maps] (number and stored streets) that the area map shows: the party's marker stands on one of its
     * streets and every street read lies on one. Null when none or several fit, or nothing was read.
     */
    fun byStreets(maps: List<Pair<Int, AreaNav.Layout>>, parties: List<Point>, live: AreaNav.Layout?): Int? {
        val marker = parties.firstOrNull() ?: return null
        val seen = live?.segs.orEmpty()
        if (seen.isEmpty()) return null
        return maps.filter { (_, l) ->
            l.segs.any { abs(it.y - marker.y) < ON_Y && marker.x >= it.x1 - ON_X && marker.x <= it.x2 + ON_X } &&
                seen.all { s -> l.segs.any { abs(it.y - s.y) < ON_Y && s.x1 >= it.x1 - SEG_SLACK && s.x2 <= it.x2 + SEG_SLACK } }
        }.singleOrNull()?.first
    }
}
