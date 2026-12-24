package anothermacro.logic

import macroforge.Point

/**
 * A map with three or more ways off it (the dungeon data's `ways:`), or two where one only asks (`search_ways:`):
 * which way to try next. Only working out here; AnotherDungeon.kt walks, reads, taps and keeps the learned way on
 * the phone. Docs: docs/dungeon-data.md, "Several ways".
 */
object WaySearch {
    /** Map changes in one run before it stops and says so. */
    const val MAX_CHANGES = 8

    /**
     * The numbers of the [ways] to try from [from], best first: the way the party came in at ([arrival], -1 when not
     * known) and the [tried] ones are left out, as is a way no stored street leads to; the one [learned] to lead on
     * comes first, the rest by the shortest walk through [stops] to it.
     */
    fun order(layout: AreaNav.Layout, from: Point, ways: List<Point>, arrival: Int, tried: Set<Int>, learned: Int?,
              stops: List<Pair<String, Point>>): List<Int> =
        ways.indices.filter { it != arrival && it !in tried && AreaNav.moves(layout, from, ways[it]) != null }
            .sortedWith(compareBy<Int> { if (it == learned) 0 else 1 }.thenBy { CarefulRun.walk(layout, from, stops, ways[it]) })
}
