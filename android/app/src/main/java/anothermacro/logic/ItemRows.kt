package anothermacro.logic

import macroforge.Ocr
import kotlin.math.abs

/**
 * The reading rules of [ListItems], apart from the phone so they are unit tested: which text makes a
 * row, what two reads of one screen agree on, and how a scrolled screen joins the rows read before.
 */
object ItemRows {
    /** One text of a column: what was read and its centre's height (fraction of the screen). */
    data class Text(val text: String, val y: Double)

    /**
     * One row on screen. [amount] null: no number could be read, and [seen] is the text found there
     * instead. [orMore]: the game shows the number with a "+" ("999+"), so [amount] is the least it is.
     */
    data class Row(
        val name: String, val amount: Long?, val y: Double,
        val unsure: Boolean = false, val seen: String = "", val orMore: Boolean = false,
    )

    /** An amount as read. */
    data class Count(val value: Long, val orMore: Boolean)

    /** Two texts this close in height belong to one row (rows are 0.12 apart). */
    private const val SAME_ROW = 0.035

    /** A row's centre inside this band is fully on screen; one outside is cut off (the next screen has it). */
    private val WHOLE = 0.11..0.91

    private val LABEL = Regex("""\s*\bHe[l1i]d\s*[:;.]?.*$""", RegexOption.IGNORE_CASE)

    /** Digits, alone or in groups of three: text recognition reads the separator as "," or ".", with or without a space. */
    private val NUMBER = Regex("""\d+|\d{1,3}(?: ?[,.] ?\d{3})+""")

    /** A number with or without the "+" after it, or null when the text is anything else. */
    fun count(text: String): Count? {
        val t = text.trim()
        val orMore = t.endsWith("+")
        return number(t.removeSuffix("+"))?.let { Count(it, orMore) }
    }

    /** A number ("1125", "1,125"), or null when the text is anything else. */
    fun number(text: String): Long? {
        val t = text.trim()
        if (!NUMBER.matches(t)) return null
        val digits = t.filter { it.isDigit() }
        return if (digits.length <= 12) digits.toLong() else null
    }

    /** The rows of one screen from its name column and its amount column, top to bottom. */
    fun rows(names: List<Text>, amounts: List<Text>): List<Row> {
        val rows = ArrayList<Row>()
        for (n in names.sortedBy { it.y }) {
            val name = n.text.replace(LABEL, "").trim()
            if (n.y !in WHOLE || Ocr.norm(name).length < 2) continue
            val amount = amounts.filter { abs(it.y - n.y) <= SAME_ROW }.minByOrNull { abs(it.y - n.y) }
            val read = amount?.let { count(it.text) }
            rows += Row(name, read?.value, n.y, seen = if (read == null) amount?.text.orEmpty() else "", orMore = read?.orMore == true)
        }
        return rows
    }

    /**
     * Two reads of the same screen: a row is kept as read when both agree. Where they don't (or one
     * misses it), the row is marked unsure, with no amount unless both gave the same one.
     */
    fun agree(a: List<Row>, b: List<Row>): List<Row> {
        val left = b.toMutableList()
        val out = a.map { row ->
            val other = left.firstOrNull { abs(it.y - row.y) <= SAME_ROW }
            if (other != null) left.remove(other)
            when {
                other == null -> row.copy(unsure = true)
                else -> {
                    val sameAmount = row.amount == other.amount && row.orMore == other.orMore
                    row.copy(
                        amount = row.amount.takeIf { sameAmount },
                        orMore = row.orMore && sameAmount,
                        unsure = !sameAmount || Ocr.norm(row.name) != Ocr.norm(other.name),
                    )
                }
            }
        }
        return (out + left.map { it.copy(unsure = true) }).sortedBy { it.y }
    }

    /**
     * The screen did not move: the same names at the same heights. On a screen of four rows or more,
     * one row may differ (read wrong, missed or read twice): taken as moved it would be added again.
     */
    fun same(a: List<Row>, b: List<Row>): Boolean {
        val found = a.count { x -> b.any { y -> abs(x.y - y.y) <= SAME_ROW && Ocr.similarity(x.name, y.name) >= 0.9 } }
        val size = maxOf(a.size, b.size)
        return found >= if (size >= 4) size - 1 else size
    }

    /**
     * How many rows at the top of [screen] repeat the end of [read] (the overlap of a scroll), or
     * null when none does: rows may have been passed over, so the scroll must be taken back.
     */
    fun overlap(read: List<Row>, screen: List<Row>): Int? {
        var best: Int? = null
        var bestScore = 0.85
        for (k in 1..minOf(read.size, screen.size)) {
            val score = (0 until k).sumOf { Ocr.similarity(read[read.size - k + it].name, screen[it].name) } / k
            if (score >= bestScore) { best = k; bestScore = score }
        }
        return best
    }

    /** [read] with the new rows of [screen] after it; a repeated row fills in a number missed before. */
    fun join(read: List<Row>, screen: List<Row>, overlap: Int): List<Row> {
        val out = read.toMutableList()
        for (i in 0 until overlap) {
            val at = out.size - overlap + i
            val again = screen[i]
            if (out[at].amount == null && again.amount != null) out[at] = out[at].copy(amount = again.amount, unsure = again.unsure, orMore = again.orMore)
        }
        out += screen.drop(overlap)
        return out
    }
}
