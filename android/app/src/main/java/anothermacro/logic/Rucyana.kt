package anothermacro.logic

import macroforge.Ocr
import macroforge.Point
import kotlin.math.abs

/**
 * The plain parts of the Ruins of Rucyana run (the step "rucyana", driven by [AnotherDungeon]): the data of the one
 * map's layouts and what a box or a spot means. Why: docs/knowledge-base/dungeons/ruins-of-rucyana.md.
 */
object Rucyana {
    /** The parts `from` / `to` name. */
    val PARTS = listOf(listOf("teleporter"), listOf("chests"), listOf("back"), listOf("inscription"))

    /**
     * One layout of the map (`layouts:`): its streets and outer chests as [map] holds them (a drawing; `arrival` is the
     * middle teleporter, `exit` the exit door, `ways` the four corner teleporters) and, per corner, the stored order of
     * the chests (numbers from 1).
     */
    data class Variant(val id: Int, val map: AnotherDungeon.MapSpec, val tours: List<List<Int>>)

    /** The rows of this map's area map are closer than other maps' (screen heights times the width/height ratio). */
    const val MIN_ROW_GAP = 0.05
    const val MAX_ROW_GAP = 0.14

    /** What a box that opened after a "!" is. */
    enum class Box { TELEPORT, CONDITION, OTHER }

    private val TELEPORT_WORDS = listOf("teleport", "warp", "transport")
    private val CONDITION_WORDS = listOf("switch", "chest", "treasure", "mimic", "roller", "darkness", "open the", "defeat", "activate")

    /** [text] read from a box; [currency] = the box names the dungeon's own currency (a trader). */
    fun box(text: String, currency: Boolean): Box {
        val t = Ocr.norm(text)
        return when {
            currency || t.isBlank() -> Box.OTHER
            TELEPORT_WORDS.any { it in t } -> Box.TELEPORT
            CONDITION_WORDS.any { it in t } -> Box.CONDITION
            else -> Box.OTHER
        }
    }

    /** A walk can't move the party this far (map widths, or to another row): a teleporter did. */
    fun jumped(from: Point, to: Point): Boolean = abs(to.y - from.y) > 0.04 || abs(to.x - from.x) > 0.13

    /** The index of the spot of [spots] nearest [p] (a row apart counts for more than the same distance along a street). */
    fun nearest(spots: List<Point>, p: Point): Int = spots.indices.minByOrNull { abs(spots[it].x - p.x) + 3 * abs(spots[it].y - p.y) } ?: 0
}
