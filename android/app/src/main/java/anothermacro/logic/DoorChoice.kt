package anothermacro.logic

import macroforge.Ocr
import macroforge.Point
import kotlin.math.abs

/**
 * A dungeon whose maps are picked at random (the dungeon data's `pick:`): which door to take, when Yes may be
 * answered, and where in the run a map stands. Only working out here; AnotherDungeon.kt walks, reads and taps.
 * A "place" is a map's number in the run: 1 the start, then `pick.maps` picked maps, then the boss.
 * Docs: docs/dungeon-data.md, "Maps picked at random".
 */
object DoorChoice {
    private const val START = "start"
    private val RANKS = mapOf("chest" to 4, "sparkle" to 3, "safe" to 2)
    /** A way whose name is not known: below every known map. */
    private const val UNKNOWN = 1
    private const val BOSS = 1000
    /** Words of a question that would spend something the party holds: never answered Yes. */
    private val SPENDS = listOf("use", "give", "trade", "exchange", "pay", "hand over", "ticket")

    /** The maps a door of map [current] can lead to: the boss maps once every picked map was walked, else the others. */
    fun candidates(maps: List<AnotherDungeon.MapSpec>, boss: Boolean, current: Int): List<Int> =
        maps.indices.filter { it != current && maps[it].boss == boss && (boss || maps[it].group != START) }

    private fun names(m: AnotherDungeon.MapSpec) = (m.names + listOfNotNull(m.bossName)).map { Ocr.norm(it) }.filter { it.isNotEmpty() }

    /** The one map of [candidates] that [text] names as whole words; null when it names none or several. */
    fun destination(text: String, maps: List<AnotherDungeon.MapSpec>, candidates: List<Int>): Int? {
        val all = " ${Ocr.norm(text)} "
        return candidates.filter { i -> names(maps[i]).any { " $it " in all } }.singleOrNull()
    }

    /** How much a way to map [index] is wanted: chest before sparkle before safe before unknown; bosses in their listed order. */
    fun rank(maps: List<AnotherDungeon.MapSpec>, index: Int?): Int {
        val m = index?.let { maps.getOrNull(it) } ?: return UNKNOWN
        if (m.boss) return BOSS - maps.indices.filter { maps[it].boss }.indexOf(index)
        return RANKS[m.group] ?: UNKNOWN
    }

    fun best(maps: List<AnotherDungeon.MapSpec>, candidates: List<Int>): Int = candidates.maxOfOrNull { rank(maps, it) } ?: UNKNOWN

    /**
     * Whether the door just read is taken. [now] is its rank (null: it may not be taken), [earlier] the best rank of a
     * door read before and turned down (null: none, or none that may be taken), [press] the number of the read (from 1),
     * [best] the highest rank there is. The first door is taken only when nothing can beat it; after that a tie takes
     * the door the party stands at.
     */
    fun take(now: Int?, earlier: Int?, press: Int, best: Int): Boolean =
        now != null && (now >= best || press > 1 && (earlier == null || now >= earlier))

    /** Whether Yes may be answered to a door's question: nothing in [text] spends one of [currency] or anything else held. */
    fun mayAnswerYes(text: String, currency: List<String>): Boolean {
        if (Price.named(text)) return false
        val all = " ${Ocr.norm(text)} "
        return (SPENDS + currency).map { Ocr.norm(it) }.none { it.isNotEmpty() && " $it" in all && (it.length > 4 || " $it " in all) }
    }

    /** The names of a run's parts, for `from` and `to`: its places. */
    fun partNames(pick: Int): List<List<String>> =
        listOf(listOf(START)) + (1..pick).map { listOf("pick $it") } + listOf(listOf("boss"))

    /** The last place of a run: the boss. */
    fun bossPlace(pick: Int) = pick + 2

    /** A place remembered on the phone: the number and the map (index) seen there. */
    data class Saved(val place: Int, val map: Int) {
        override fun toString() = "$place:$map"
        companion object {
            fun parse(s: String?): Saved? {
                val p = s?.split(':')?.mapNotNull { it.toIntOrNull() } ?: return null
                return if (p.size == 2) Saved(p[0], p[1]) else null
            }
        }
    }

    /**
     * The place of the first map a run reads ([map]): the one asked for with `from` ([fromPart], 0-based), the start
     * right after entering, the remembered one when it was this map, else what the map's own kind tells. Null when
     * nothing tells (a picked map, not remembered).
     */
    fun startPlace(pick: Int, fromPart: Int?, entered: Boolean, saved: Saved?, maps: List<AnotherDungeon.MapSpec>, map: Int): Int? = when {
        fromPart != null -> fromPart + 1
        entered -> 1
        saved != null && saved.map == map -> saved.place
        maps[map].boss -> bossPlace(pick)
        maps[map].group == START -> 1
        else -> null
    }

    /** A stored sparkle spot this close (x) to a seen icon's spot on the same street has that icon. */
    private const val ICON_X = 0.03

    /** The [stored] spots that [seen] shows an icon for; all of them when none does (second value false). */
    fun shownSpots(stored: List<Point>, seen: List<Point>): Pair<List<Point>, Boolean> {
        val shown = stored.filter { s -> seen.any { abs(it.x - s.x) < ICON_X && abs(it.y - s.y) < AreaNav.ROW_TOL } }
        return if (shown.isEmpty()) stored to false else shown to true
    }
}
