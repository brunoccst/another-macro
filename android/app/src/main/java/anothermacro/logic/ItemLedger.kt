package anothermacro.logic

import macroforge.Point
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import kotlin.math.abs

/**
 * The stored chests (and fish) of the maps a run walked: which were taken and, for each other one, why.
 * The run's outcome names the missed ones from it. A map's items are numbered in the order it stores them.
 */
class ItemLedger {
    private class Item(val n: Int, val at: Point?) {
        var taken = false
        var why: String? = null
        var doubt: String? = null
    }

    private class Entry(val map: Int, val kind: String, val names: List<String>, val items: List<Item>)

    private val entries = LinkedHashMap<Pair<Int, String>, Entry>()

    /** Map [map]'s items of [kind]: at [spots], or [count] of them with no stored spot. The first call for a map counts. */
    fun expect(map: Int, kind: String, names: List<String>, spots: List<Point>, count: Int = spots.size) {
        val items = if (spots.isNotEmpty()) spots.mapIndexed { i, p -> Item(i + 1, p) } else (1..count).map { Item(it, null) }
        if (items.isNotEmpty()) entries.getOrPut(map to kind) { Entry(map, kind, names, items) }
    }

    /** The item at [at]; with no [at], or a map whose items have no spots, the first one not taken. */
    private fun item(map: Int, kind: String, at: Point?): Item? {
        val items = entries[map to kind]?.items ?: return null
        if (at == null || items.all { it.at == null }) return items.firstOrNull { !it.taken }
        return items.filter { it.at != null && abs(it.at.x - at.x) < NEAR && abs(it.at.y - at.y) < NEAR }
            .minByOrNull { abs(it.at!!.x - at.x) + abs(it.at.y - at.y) }
    }

    /** The item at [at] was taken; [doubt] says what makes that uncertain. */
    fun take(map: Int, kind: String, at: Point?, doubt: String? = null) {
        item(map, kind, at)?.let { it.taken = true; it.doubt = doubt }
    }

    /** Why the item at [at] is not taken (yet): the last reason told is the one reported. */
    fun why(map: Int, kind: String, at: Point?, reason: String) {
        item(map, kind, at)?.takeIf { !it.taken }?.why = reason
    }

    /**
     * One line per item of [kind] not taken: map, number, spot, reason and, where [reward] knows it, what it held.
     * [reward] is asked with the map's index, its names and the item's number.
     */
    fun missed(kind: String, reward: (Int, List<String>, Int) -> String? = { _, _, _ -> null }): List<String> =
        entries.values.filter { it.kind == kind }.sortedBy { it.map }.flatMap { e ->
            e.items.filter { !it.taken }.map { i ->
                "map ${e.map + 1} (${e.names.firstOrNull() ?: "?"}) $kind ${i.n} of ${e.items.size}" +
                    (i.at?.let { " at ${fmt(it)}" } ?: "") + ": " + (i.why ?: "not reached (the run did not walk to it)") +
                    (reward(e.map, e.names, i.n)?.let { "; it holds $it (wiki)" } ?: "")
            }
        }

    /** The items counted as taken on doubtful grounds, one line each. */
    fun doubtful(kind: String): List<String> = entries.values.filter { it.kind == kind }.sortedBy { it.map }.flatMap { e ->
        e.items.filter { it.taken && it.doubt != null }.map { "map ${e.map + 1} $kind ${it.n}: ${it.doubt}" }
    }

    companion object {
        /** How far a stop's spot can be from the stored one it was made from (the arrival's offset). */
        private const val NEAR = 0.03

        private fun fmt(p: Point) = "(%.3f, %.3f)".format(java.util.Locale.US, p.x, p.y)

        /**
         * A dungeon's part of chest_loot.yaml: map name (lower case) to each chest's rewards per difficulty
         * (`hard`, `very_hard`).
         */
        fun parseLoot(text: String, dungeon: String): Map<String, List<Map<String, String>>> {
            val all = Load(LoadSettings.builder().build()).loadFromString(text) as? Map<*, *> ?: return emptyMap()
            val own = all[dungeon] as? Map<*, *> ?: return emptyMap()
            return own.entries.associate { (name, chests) ->
                name.toString().lowercase() to (chests as? List<*>).orEmpty().map { c ->
                    (c as? Map<*, *>).orEmpty().entries.associate { it.key.toString() to it.value.toString() }
                }
            }
        }

        /**
         * The reward of chest [n] of the map whose title read [title] and stored [names] are these: the entry of the
         * name the title holds, the longest first (a rare map's name can hold the regular one). Null when the title
         * holds none of the names or the reward isn't listed for this [difficulty].
         */
        fun rewardOf(loot: Map<String, List<Map<String, String>>>, title: String?, names: List<String>, n: Int,
                     difficulty: String, norm: (String) -> String): String? {
            val t = norm(title.orEmpty())
            val name = names.sortedByDescending { it.length }.firstOrNull { norm(it).let { w -> w.isNotEmpty() && w in t } }
                ?: return null
            return loot[name.lowercase()]?.getOrNull(n - 1)?.get(difficulty)
        }
    }
}
