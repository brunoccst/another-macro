package anothermacro.logic

import macroforge.Point
import kotlin.math.abs

/** Which of a map's stored starts (`starts:`, docs/dungeon-data.md) the party stands at. AnotherDungeon.kt looks and walks. */
object StartPick {
    private const val NEAR_X = 0.08
    private const val NEAR_Y = 0.1

    /** The one of [arrivals] that a party marker ([parties]) stands near; null when none or several are. */
    fun byMarker(arrivals: List<Point?>, parties: List<Point>): Int? =
        arrivals.indices.filter { i -> arrivals[i]?.let { a -> parties.any { abs(it.x - a.x) < NEAR_X && abs(it.y - a.y) < NEAR_Y } } == true }
            .singleOrNull()
}
