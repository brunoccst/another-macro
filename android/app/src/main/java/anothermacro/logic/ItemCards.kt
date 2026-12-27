package anothermacro.logic

import macroforge.Ocr
import macroforge.logic.ScrollRows
import java.util.Locale
import kotlin.math.abs

/**
 * The reading rules of the lists [ListItems] reads as cards (gear, badges, fish: rows with a name and
 * no "Held" amount), apart from the phone so they are unit tested: which text on screen makes a card
 * and what of it is kept. Each copy of an item is a card of its own.
 */
object ItemCards {
    /** One text on screen: what was read and its centre (fractions of the screen). */
    data class Text(val text: String, val x: Double, val y: Double)

    /** One whole card: the name, what the lines under it say and who has it, with the name's height. */
    data class Card(val name: String, val detail: String, val wearer: String, val y: Double)

    /** What of the line under a name is kept: a level and "+n", the whole line or nothing; NAME is a card with no such line. */
    enum class Detail { GEAR, TEXT, NONE, NAME }

    /** A name and the line under it are this far apart; two cards' texts are farther, a long text's lines closer. */
    private val UNDER = 0.047..0.090
    private val WHOLE = 0.11..0.93
    /** A name lower than this can have the app's own log line run into it; the next scroll shows it higher. */
    private const val NAME_END = 0.905
    private const val SAME_LINE = 0.015
    /** Names and details start left of this; the holder's tag and the right half of a detail are beyond. */
    private const val RIGHT = 0.76

    /** A level whose number could not be read. */
    const val UNKNOWN_LEVEL = "Lv ?"
    private val LV = Regex("""\bL[vV]\b""")
    private val LEVEL = Regex("""\bL[vV]\.?\s*(\d{1,3})""")
    private val PLUS = Regex("""\+\s?(\d{1,2})\b""")
    private val SIZE = Regex("""^\s*Size\s*""", RegexOption.IGNORE_CASE)
    /** The icon before a name, read as a digit ("9", "P9"), a sign or a capital ("O", "J"), at times stuck to it. */
    private val ICON = Regex("""^(?:\p{L}?[^\p{L}\s]+\s*|[A-Z]\s*(?=\p{Lu}\p{Ll})|[a-z]\s+(?=\p{Lu})|O\s+(?=\p{Lu})|O(?=\p{Lu}{2}(?!\p{L}))|O(?=(?:PWR|INT|END|SPR|SPD|LCK|HP|MP)(?![a-z])))+(?=\p{Lu})""")
    /** Where the level is written ends here; the numbers beyond are the stats. */
    private const val LEVEL_END = 0.70
    /** The style marks under a holder's tag. */
    /** The app's own log line, drawn over the foot of the list. */
    private val OVERLAY = "tems: reading"
    private const val STAT = "(HP|MP|PWR|INT|ONT|TNT|NT|END|SPR|SPD|LCK|LOK)"
    /** A name that opens with two stats, with what stands between them read in any way. */
    private val PAIR = Regex("""^$STAT(\+?)\s*[/|]?\s*$STAT(\+?)(?=\s)""")
    private val STATS_READ_WRONG = mapOf("ONT" to "INT", "TNT" to "INT", "NT" to "INT", "LOK" to "LCK")
    /** An "O" among digits is a zero. */
    private val LETTER_ZERO = Regex("""(?<=\d)O|O(?=\d)""")
    /** A holder's tag read as one line with a name that ends in brackets: the name, then the tag. */
    private val TAGGED = Regex("""^(.*\([^()]*\))\s*(\p{Lu}.*)$""")
    /** A name cut off this far in is still told apart from the others. */
    private const val CUT = 14
    /** A zero inside a word is an "o" read wrong, and two reads of a row must have the very same digits. */
    private val ZERO = Regex("""(?<=\p{Ll})0(?=\p{Ll})""")
    private val STYLES = Regex("""^[\sNAES|.]*$""")

    private class Line(val y: Double, val left: String, val level: String, val all: String)

    /**
     * The whole cards among [texts]. A card is known by the line under its name; with a [pitch] and
     * rows of one height ([even]), a
     * name whose line under it was missed is still a card when it stands a whole number of rows from
     * one that was found. A screen where no name has a line under it is read as cards when three or
     * more names stand whole rows apart.
     */
    fun cards(texts: List<Text>, detail: Detail, pitch: Double? = null, even: Boolean = true): List<Card> {
        val grouped = ArrayList<MutableList<Text>>()
        for (t in texts.filter { it.x < RIGHT && OVERLAY !in it.text }.sortedBy { it.y }) {
            val last = grouped.lastOrNull()
            if (last != null && t.y - last.first().y <= SAME_LINE) last += t else grouped += mutableListOf(t)
        }
        val lines = grouped.map { line ->
            val y = line.map { it.y }.average()
            Line(
                y,
                line.sortedBy { it.x }.joinToString(" ") { it.text },
                line.filter { it.x < LEVEL_END }.sortedBy { it.x }.joinToString(" ") { it.text },
                texts.filter { abs(it.y - y) <= SAME_LINE }.sortedBy { it.x }.joinToString(" ") { it.text },
            )
        }
        fun named(line: Line): String? =
            line.left.replace(ICON, "").replace(ZERO, "o").trim().let { if (detail == Detail.TEXT) tidy(it) else it }.takeIf { line.y in WHOLE && line.y <= NAME_END && Ocr.norm(it).length >= 2 && !SIZE.containsMatchIn(it) }

        fun card(top: Line, name: String, under: Line?): Card {
            val wearer = texts.filter { it.x >= RIGHT && abs(it.y - top.y) <= SAME_LINE * 1.5 && !STYLES.matches(it.text) && it.text.count(Char::isLetter) >= 2 }
                .sortedBy { it.x }.joinToString(" ") { it.text.trim() }
            val tagged = TAGGED.find(name)
            return Card(
                tagged?.groupValues?.get(1) ?: name, under?.let { detailOf(detail, it) }.orEmpty(),
                wearer.ifEmpty { tagged?.groupValues?.get(2)?.trimEnd(')', ' ').orEmpty() }, top.y,
            )
        }

        if (detail == Detail.NAME) return lines.mapNotNull { line -> named(line)?.let { card(line, it, null) } }

        val found = lines.zipWithNext().mapNotNull { (top, under) ->
            val name = named(top)
            if (name == null || under.y - top.y !in UNDER) null else card(top, name, under)
        }
        if (pitch == null || !even) return found
        if (found.isEmpty()) return bare(lines.filter { named(it) != null }, pitch).map { card(it, named(it)!!, null) }
        val missed = lines.mapNotNull { line ->
            val name = named(line) ?: return@mapNotNull null
            val onRow = found.any { c ->
                val rows = Math.round((line.y - c.y) / pitch)
                rows != 0L && abs(line.y - c.y - rows * pitch) <= SAME_LINE
            }
            if (!onRow || found.any { abs(it.y - line.y) < pitch / 2 }) null else card(line, name, null)
        }
        return (found + missed).sortedBy { it.y }
    }

    /** The most of [lines] that stand whole rows apart, when at least three do; other text on screen is left out. */
    private fun bare(lines: List<Line>, pitch: Double): List<Line> = lines.map { anchor ->
        lines.filter {
            val rows = Math.round((it.y - anchor.y) / pitch)
            abs(it.y - anchor.y - rows * pitch) <= SAME_LINE
        }
    }.maxByOrNull { it.size }?.takeIf { it.size >= 3 }.orEmpty()

    /** Two reads of one name must come out alike, or each counts as an item of its own. */
    private fun tidy(name: String): String = name.replace(PAIR) { m ->
        val (first, plus, second, other) = m.destructured
        val a = STATS_READ_WRONG[first] ?: first
        val b = STATS_READ_WRONG[second] ?: second
        if (plus.isEmpty()) "$a/$b$other" else "$a$plus / $b$other"
    }.replace("Halyed", "Halved")

    private fun detailOf(kind: Detail, line: Line): String = when (kind) {
        Detail.NONE, Detail.NAME -> ""
        Detail.TEXT -> line.all.replace(SIZE, "").replace(LETTER_ZERO, "0").replace("LOK ", "LCK ").trim()
        // an upgraded weapon's ribbon reads as a level too: the card's own level is the last one
        Detail.GEAR -> listOfNotNull(
            LEVEL.findAll(line.level).lastOrNull()?.let { "Lv ${it.groupValues[1]}" } ?: UNKNOWN_LEVEL.takeIf { LV.containsMatchIn(line.level) },
            PLUS.find(line.level)?.let { "+${it.groupValues[1]}" },
        ).joinToString(", ")
    }

    /** What was read on a screen, one "x y text" per text, for the run's trail. */
    fun dump(texts: List<Text>): List<String> = texts.map { String.format(Locale.ROOT, "%.3f %.3f %s", it.x, it.y, it.text) }

    /** The number [LEVEL] reads in [text], for a second look at a level that was not read. */
    fun level(text: String): String? = LEVEL.findAll(text).lastOrNull()?.let { "Lv ${it.groupValues[1]}" }

    /** A second read of a card fills in what the first one missed. */
    fun merge(a: Card, b: Card): Card = a.copy(
        name = fuller(a.name, b.name),
        detail = if (rank(b.detail) > rank(a.detail)) b.detail else a.detail,
        wearer = a.wearer.ifEmpty { b.wearer },
    )

    /** Two reads of a name: alike, or one is the other cut short or run into the holder's tag. */
    fun same(a: String, b: String): Boolean {
        val (short, long) = if (a.length <= b.length) a to b else b to a
        return ScrollRows.alike(a, b) || short.length >= CUT && long.startsWith(short)
    }

    /** Of two such reads, the one that ends in its bracket; else the shorter, which carries no tag. */
    private fun fuller(a: String, b: String): String {
        val (short, long) = if (a.length <= b.length) a to b else b to a
        return if (!long.startsWith(short)) a else if (long.endsWith(")") && !short.endsWith(")")) long else short
    }

    private fun rank(detail: String) = detail.length + if (detail.isNotEmpty() && UNKNOWN_LEVEL !in detail) 100 else 0

    /** How an entry is called in the saved list: the name, with what tells its copies apart. */
    fun label(card: Card): String {
        val details = listOf(card.detail, card.wearer).filter { it.isNotEmpty() }
        return if (details.isEmpty()) card.name else "${card.name} (${details.joinToString(", ")})"
    }

    /** The entries of a list and how many copies of each it holds, in the list's order. */
    fun copies(cards: List<Card>): List<Pair<String, Int>> {
        // a tag that stands alone on one card and ran into the name on another is taken off that name
        val holders = cards.map { it.wearer }.filter { it.length >= 3 }.toSet()
        return cards.map { card ->
            val tag = holders.firstOrNull { card.name.length > it.length && card.name.endsWith(it) }
            if (tag == null) card else card.copy(name = card.name.removeSuffix(tag).trim(), wearer = card.wearer.ifEmpty { tag })
        }.groupingBy { label(it) }.eachCount().toList()
    }

    /** The scroll bar's thumb is brighter than this, its track darker but not dark. */
    private const val THUMB = 232
    private const val TRACK = 170

    /**
     * Where the list's scroll bar stands, from the brightness of the pixels down the middle of its
     * track, top to bottom: 0 with the thumb at the top, 1 at the bottom; null when no thumb on a
     * track is seen there. Pixels from [seen] on have something drawn over them and are not looked at.
     */
    fun bar(column: IntArray, seen: Int = column.size): Double? {
        var start = 0
        var length = 0
        var run = 0
        for (i in 0 until seen.coerceIn(0, column.size)) {
            run = if (column[i] > THUMB) run + 1 else 0
            if (run > length) { length = run; start = i - run + 1 }
        }
        if (length < column.size / 100 || length > column.size * 3 / 4) return null
        val rest = column.take(seen.coerceAtLeast(0)).filterIndexed { i, _ -> i < start || i >= start + length }
        if (rest.count { it in TRACK..THUMB } < rest.size * 9 / 10) return null
        return start.toDouble() / (column.size - length)
    }

    /** The height of one row, from the names on the first screen; null when it shows fewer than two. */
    fun pitch(cards: List<Card>): Double? = cards.zipWithNext { a, b -> b.y - a.y }.sorted().let { if (it.isEmpty()) null else it[it.size / 2] }
}
