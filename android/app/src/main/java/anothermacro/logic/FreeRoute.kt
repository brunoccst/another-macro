package anothermacro.logic

import macroforge.Ocr
import macroforge.Point
import kotlin.math.abs

/**
 * Maps that can be walked back and forth (the dungeon data's `free: true`) and the search for the way out of them:
 * which door to walk to next, what a door's question is answered, and the caps. Only working out here;
 * AnotherDungeon.kt walks, reads, taps and keeps the learned ways on the phone. Docs: docs/dungeon-data.md, "Free maps".
 */
object FreeRoute {
    /** Where a door's spot came from; tried in this order. */
    const val STORED = 0
    const val ICON = 1
    const val END = 2

    /** A door at [at]; [to] is the name of the map behind it, null while not known. */
    data class Way(val at: Point, val to: String? = null, val source: Int = STORED) {
        fun encode() = "${at.x}|${at.y}|${to ?: ""}"
        companion object {
            fun decode(s: String?): Way? {
                val p = s?.split('|') ?: return null
                if (p.size != 3) return null
                return Way(Point(p[0].toDoubleOrNull() ?: return null, p[1].toDoubleOrNull() ?: return null), p[2].ifEmpty { null }, ICON)
            }
        }
    }

    /** Two spots this close are the same door. */
    private const val SAME_X = 0.03

    private fun same(a: Point, b: Point) = abs(a.x - b.x) < SAME_X && abs(a.y - b.y) < AreaNav.ROW_TOL

    /**
     * The doors of a map: the stored ones, with what an earlier run learned ([saved], by door number): a learned
     * name fills a stored door that has none, a door the data does not list is added.
     */
    fun merge(stored: List<Way>, saved: List<Way>): List<Way> {
        val out = stored.toMutableList()
        for (w in saved) {
            val i = out.indexOfFirst { same(it.at, w.at) }
            if (i < 0) out += w else if (out[i].to == null) out[i] = out[i].copy(to = w.to)
        }
        return out
    }

    /** [found] added to [ways] unless a door is there already. */
    fun add(ways: List<Way>, found: List<Way>): List<Way> =
        found.fold(ways) { all, w -> if (all.any { same(it.at, w.at) }) all else all + w }

    fun name(m: AnotherDungeon.MapSpec): String = m.names.first()

    /** A boss room: a boss map with no stored streets. A boss map with streets is a chest map its boss stands on. */
    fun room(m: AnotherDungeon.MapSpec): Boolean = m.boss && m.layout == null

    private fun index(maps: List<AnotherDungeon.MapSpec>, to: String): Int =
        maps.indexOfFirst { m -> !room(m) && m.names.any { Ocr.norm(it) == Ocr.norm(to) } }

    /**
     * The map the party is headed for from a free map: a free map whose sparkles are not taken yet (when they are
     * [sparkles] wanted: a chest map closes behind the party), else the area's first chest map.
     */
    fun goal(maps: List<AnotherDungeon.MapSpec>, done: Set<String>, sparkles: Boolean): Int? {
        val bags = if (!sparkles) -1 else maps.indexOfFirst { it.free && it.sparkles.isNotEmpty() && name(it) !in done }
        if (bags >= 0) return bags
        return maps.indexOfFirst { !it.free && !room(it) }.takeIf { it >= 0 }
    }

    /** One door of one map. */
    data class Key(val map: String, val n: Int)

    /** KNOWN: a door whose way is known. TRY: a door not tried. BLIND: a tried door whose question named no map, now answered Yes. LOOK: read the map for more doors. */
    enum class Kind { KNOWN, TRY, BLIND, LOOK }
    data class Step(val kind: Kind, val n: Int = -1)

    /** What one run has tried so far. */
    class Search(private val startMs: Long, private val startBattleMs: Long) {
        /** The doors of each map seen so far. */
        val ways = HashMap<String, List<Way>>()
        val tried = HashSet<Key>()
        /** Doors that did not take the party on (closed, no "!", answered No): not used again this run. */
        val failed = HashSet<Key>()
        /** Doors answered No only because their question named no map. */
        val unnamed = HashSet<Key>()
        /** Maps already read for more doors. */
        val looked = HashSet<String>()
        var changes = 0

        /** Why the search must stop; null = go on. [battleMs] is left out of the time. */
        fun capped(now: Long, battleMs: Long): String? = when {
            changes >= MAX_CHANGES -> "$MAX_CHANGES map changes"
            now - startMs - (battleMs - startBattleMs) > CarefulRun.Caps.MAP_MS -> "${CarefulRun.Caps.MAP_MS / 60_000} minutes without battles"
            else -> null
        }
    }

    const val MAX_CHANGES = 8

    /**
     * What to do on map [current] to get to map [goal]: the known way, else a door not tried (stored ones first,
     * nearest first), else a look for more doors, else on to the nearest free map that still has some, and last
     * the doors whose question named no map. Null: nothing is left to try.
     */
    fun next(maps: List<AnotherDungeon.MapSpec>, s: Search, current: Int, goal: Int, party: Point?): Step? {
        fun ways(i: Int) = s.ways[name(maps[i])].orEmpty()
        fun far(w: Way) = party?.let { abs(w.at.x - it.x) + 3 * abs(w.at.y - it.y) } ?: 0.0
        fun open(i: Int) = ways(i).indices.filter { n -> ways(i)[n].to == null && Key(name(maps[i]), n).let { it !in s.tried && it !in s.failed } }
        fun blind(i: Int) = ways(i).indices.filter { Key(name(maps[i]), it) in s.unnamed }
        /** The door of [current] that starts the shortest known walk over free maps to a map [wanted] takes. */
        fun toward(wanted: (Int) -> Boolean): Int? {
            val seen = hashSetOf(current)
            val queue = ArrayDeque<Pair<Int, Int>>()
            fun expand(from: Int, first: Int?) {
                for ((n, w) in ways(from).withIndex()) {
                    val to = w.to?.let { index(maps, it) } ?: continue
                    if (to < 0 || Key(name(maps[from]), n) in s.failed || !seen.add(to)) continue
                    queue.add(to to (first ?: n))
                }
            }
            expand(current, null)
            while (queue.isNotEmpty()) {
                val (at, first) = queue.removeFirst()
                if (wanted(at)) return first
                if (maps[at].free) expand(at, first)
            }
            return null
        }
        toward { it == goal }?.let { return Step(Kind.KNOWN, it) }
        open(current).minByOrNull { ways(current)[it].source * 100 + far(ways(current)[it]) }?.let { return Step(Kind.TRY, it) }
        if (name(maps[current]) !in s.looked) return Step(Kind.LOOK)
        toward { maps[it].free && (open(it).isNotEmpty() || name(maps[it]) !in s.looked) }?.let { return Step(Kind.KNOWN, it) }
        blind(current).firstOrNull()?.let { return Step(Kind.BLIND, it) }
        toward { maps[it].free && blind(it).isNotEmpty() }?.let { return Step(Kind.KNOWN, it) }
        return null
    }

    /**
     * Whether Yes is answered to a door's question ([text]) on the way to [goal]. [to] is the map of this area it
     * names, [elsewhere] whether it names another area's chest map (never entered), [blind] the last pass over the
     * doors that name no map.
     */
    fun yes(text: String, maps: List<AnotherDungeon.MapSpec>, currency: List<String>, to: Int?, elsewhere: Boolean, goal: Int, blind: Boolean): Boolean = when {
        !DoorChoice.mayAnswerYes(text, currency) -> false
        to != null -> maps[to].free || to == goal
        elsewhere -> false
        else -> blind
    }

    /**
     * The area (its key, null = the default one) and the map of [others] that [text] names and that is not one of
     * this area's [maps]; null when it names none.
     */
    fun elsewhere(text: String, maps: List<AnotherDungeon.MapSpec>, others: Map<String?, List<AnotherDungeon.MapSpec>>): Pair<String?, Int>? {
        val here = maps.flatMap { m -> m.names.map { Ocr.norm(it) } }.toSet()
        val all = " ${Ocr.norm(text)} "
        for ((area, theirs) in others) {
            val i = theirs.indexOfFirst { m -> !room(m) && !m.free && m.names.any { Ocr.norm(it).let { n -> n !in here && " $n " in all } } }
            if (i >= 0) return area to i
        }
        return null
    }
}
