package anothermacro.logic

import android.graphics.Bitmap
import macroforge.Context
import macroforge.FlowScenario
import macroforge.MacroLog
import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import macroforge.SavedLists
import macroforge.logic.Parts
import kotlin.math.abs

/**
 * The step `list_items`: with the game's menu open, open Items, read the totals beside the category
 * list and then each category of the macro file's `items:` block, row by row, and save them
 * ([SavedLists]). A list that can't be read fully keeps what was saved before. It taps only the
 * menu's Items button and category names, scrolls and presses Back. Reading rules: [ItemRows].
 */
object ListItems {
    private val NAMES = Region(0.512, 0.095, 0.220, 0.86)
    private val AMOUNTS = Region(0.778, 0.095, 0.072, 0.86)
    /** The list panel, label and number columns included. */
    private val PANEL = Region(0.48, 0.095, 0.37, 0.86)
    /** One row's "Held: n", for a second look at a number the column read missed. */
    private const val CELL_X = 0.728
    private const val CELL_W = 0.122
    private const val CELL_H = 0.085
    /** The menu's Items button: read on its own, so its word doesn't merge with the buttons beside it. */
    private val ITEMS_BUTTON = Region(0.398, 0.80, 0.064, 0.12)
    private val TOTALS = Region(0.21, 0.20, 0.17, 0.64)

    private val SCROLL_FROM = Point(0.635, 0.868)
    private val SCROLL_TO = Point(0.635, 0.26)
    private val SHORT_TO = Point(0.635, 0.55)
    private const val SCROLL_MS = 2500L
    private const val MAX_SCREENS = 80

    private class Currency(val name: String, val y: Double)

    fun run(ctx: Context, macro: String): String {
        val file = ctx.findMacro(macro) as? FlowScenario ?: throw IllegalArgumentException("no macro '$macro' to read the lists from")
        val data = file.spec["items"] as? Map<*, *> ?: throw IllegalArgumentException("the macro '$macro' has no items: block")
        val categories = (data["categories"] as List<*>).map { it.toString() }
        val currencies = (data["currencies"] as List<*>).map { it as Map<*, *> }
            .map { Currency(it["name"].toString(), (it["y"] as Number).toDouble()) }
        val names = listOf(listOf("Currencies")) + categories.map { listOf(it) }
        val parsed = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, names)
        val parts = parsed.range ?: return "failed: ${parsed.error}"

        if (!openItems(ctx, categories)) {
            ctx.missing("Items: the menu's Items page did not open")
            return "failed: the Items page did not open"
        }
        val done = ArrayList<String>()
        val noAmounts = ArrayList<String>()
        val failed = ArrayList<String>()
        var unsure = 0
        for (i in parts.from..parts.to) {
            val title = names[i][0]
            MacroLog.status("Items: reading $title")
            val items: List<SavedLists.Item>? = if (i == 0) totals(ctx, currencies) else {
                if (!openCategory(ctx, title, categories)) {
                    ctx.missing("Items: the category $title was not found")
                    failed += title
                    continue
                }
                val read = readList(ctx, title)
                if (!backToCategories(ctx, categories)) {
                    ctx.missing("Items: Back did not return from $title to the category list")
                    return summary(done, noAmounts, failed + title, unsure) + "; stopped: lost the category list"
                }
                when (read) {
                    Read.NoAmounts -> { noAmounts += title; continue }
                    Read.Broken -> null
                    is Read.Rows -> read.rows.map { row ->
                        // what was there instead of a number: the log of a run shows why it was not read
                        if (row.amount == null) MacroLog.i("Items: $title: ${row.name}: no number in '${row.seen}'")
                        SavedLists.Item(row.name, row.amount, row.unsure || row.amount == null, row.orMore)
                    }
                }
            }
            if (items == null) { failed += title; continue }
            SavedLists.put(ctx.store, title, items)
            val bad = items.count { it.unsure }
            unsure += bad
            done += "$title ${items.size}"
            ctx.count("items_read", items.size)
            MacroLog.i("Items: $title: ${items.size} entries" + if (bad > 0) ", $bad unsure: ${items.filter { it.unsure }.joinToString { it.name }}" else "")
        }
        return summary(done, noAmounts, failed, unsure)
    }

    private fun summary(done: List<String>, noAmounts: List<String>, failed: List<String>, unsure: Int): String =
        buildString {
            append(if (done.isEmpty()) "failed: no list was read" else "lists saved: ${done.joinToString()}")
            if (unsure > 0) append("; $unsure unsure (see the list)")
            if (noAmounts.isNotEmpty()) append("; no amounts shown, skipped: ${noAmounts.joinToString()}")
            if (failed.isNotEmpty()) append("; not read, previous list kept: ${failed.joinToString()}")
        }

    // --- moving through the menu ------------------------------------------------------------

    private fun lines(ctx: Context): List<Ocr.Line> { ctx.refresh(); return ctx.readText() }

    private fun onCategories(seen: List<Ocr.Line>, categories: List<String>): Boolean =
        seen.count { line -> PANEL.contains(line.center) && categories.any { Ocr.similarity(line.text, it) >= 0.85 } } >= 2

    private fun openItems(ctx: Context, categories: List<String>): Boolean {
        repeat(4) {
            val seen = lines(ctx)
            if (onCategories(seen, categories)) return true
            ctx.readText(ITEMS_BUTTON).firstOrNull { Ocr.norm(it.text) == "items" }?.let { ctx.tapExact(it.center) }
            ctx.wait(2.0)
        }
        return false
    }

    /** From the category list: scroll until [title]'s row shows, and tap it. */
    private fun openCategory(ctx: Context, title: String, categories: List<String>): Boolean {
        var before = ""
        var turned = false
        for (screen in 1..20) {
            val seen = lines(ctx).filter { PANEL.contains(it.center) && it.center.y in 0.12..0.93 }
            // the best read of the name, and only when no other category fits that text better
            val hit = seen.filter { line -> categories.maxByOrNull { Ocr.similarity(line.text, it) } == title }
                .maxByOrNull { Ocr.similarity(it.text, title) }?.takeIf { Ocr.similarity(it.text, title) >= 0.85 }
            if (hit != null) {
                ctx.tapExact(hit.center)
                ctx.wait(1.5)
                return true
            }
            val now = seen.joinToString("|") { Ocr.norm(it.text) }
            if (now == before) {
                // the end of the list: once, go back to the top and search again
                if (turned) return false
                turned = true
                repeat(8) { ctx.drag(SCROLL_TO, SCROLL_FROM, 600); ctx.wait(0.5) }
                before = ""
                continue
            }
            before = now
            ctx.drag(SCROLL_FROM, SCROLL_TO, SCROLL_MS)
            ctx.wait(0.8)
        }
        return false
    }

    private fun backToCategories(ctx: Context, categories: List<String>): Boolean {
        repeat(3) {
            ctx.back()
            ctx.wait(1.5)
            if (onCategories(lines(ctx), categories)) return true
        }
        return false
    }

    // --- reading ------------------------------------------------------------------------------

    /** The text of one part of [screen] (enlarged [scale] times), placed on the whole screen. */
    private fun read(screen: Bitmap, part: Region, scale: Int = 1): List<Ocr.Line> {
        val (l, t, r, b) = part.toPx(screen.width, screen.height).toList()
        var crop = Bitmap.createBitmap(screen, l, t, (r - l).coerceIn(1, screen.width - l), (b - t).coerceIn(1, screen.height - t))
        if (scale > 1) crop = Bitmap.createScaledBitmap(crop, crop.width * scale, crop.height * scale, true)
        return Ocr.read(crop).map { line ->
            Ocr.Line(line.text, Region(part.x + line.box.x * part.w, part.y + line.box.y * part.h, line.box.w * part.w, line.box.h * part.h))
        }
    }

    private fun texts(lines: List<Ocr.Line>) = lines.map { ItemRows.Text(it.text, it.center.y) }

    /** One read of the screen: its rows, and whether the "Held" label shows at all. */
    private fun look(ctx: Context): Pair<List<ItemRows.Row>, Boolean> {
        ctx.refresh()
        val screen = ctx.colorBitmap() ?: return emptyList<ItemRows.Row>() to false
        val panel = read(screen, PANEL)
        val held = panel.any { "held" in Ocr.norm(it.text) }
        val rows = ItemRows.rows(texts(read(screen, NAMES)), texts(read(screen, AMOUNTS))).map { row ->
            if (row.amount != null || !held) row else {
                val text = cell(screen, row.y)
                val read = ItemRows.count(text)
                row.copy(amount = read?.value, orMore = read?.orMore == true, seen = if (read == null) "${row.seen} / $text" else "")
            }
        }
        return rows to held
    }

    /** A second look at one row's number, enlarged and with its label beside it. */
    private fun cell(screen: Bitmap, y: Double): String {
        val text = read(screen, Region(CELL_X, y - CELL_H / 2, CELL_W, CELL_H), 3).sortedBy { it.center.x }.joinToString(" ") { it.text }
        return text.substringAfter(':', text.substringAfter("Held", "")).trim().trimStart('.', ';').trim()
    }

    /** The screen read twice (a third time when the two differ). */
    private fun settled(ctx: Context): Pair<List<ItemRows.Row>, Boolean> {
        val (a, heldA) = look(ctx)
        ctx.wait(0.4)
        val (b, heldB) = look(ctx)
        var rows = ItemRows.agree(a, b)
        if (rows.any { it.unsure }) {
            ctx.wait(0.6)
            val (c, _) = look(ctx)
            // the third read decides: agreeing with either of the first two settles a row
            val withA = ItemRows.agree(a, c)
            val withB = ItemRows.agree(b, c)
            rows = rows.map { row ->
                if (!row.unsure) row
                else (withA + withB).firstOrNull { !it.unsure && abs(it.y - row.y) < 0.035 } ?: row
            }
        }
        return rows to (heldA || heldB)
    }

    private sealed class Read {
        class Rows(val rows: List<ItemRows.Row>) : Read()
        object NoAmounts : Read()
        object Broken : Read()
    }

    private fun readList(ctx: Context, title: String): Read {
        // an empty category says so instead of showing rows: it holds nothing, which is saved
        if (lines(ctx).any { PANEL.contains(it.center) && Ocr.norm(it.text) == "not held" }) return Read.Rows(emptyList())
        val (first, held) = settled(ctx)
        if (!held) return Read.NoAmounts
        var rows = first
        var shown = first
        var retried = false
        for (screen in 1..MAX_SCREENS) {
            MacroLog.status("Items: reading $title (${rows.size} so far)")
            ctx.drag(SCROLL_FROM, if (retried) SHORT_TO else SCROLL_TO, SCROLL_MS)
            ctx.wait(0.8)
            val (next, _) = settled(ctx)
            if (ItemRows.same(shown, next)) return Read.Rows(rows)
            val overlap = ItemRows.overlap(rows, next)
            if (overlap == null) {
                // the rows on both sides of the gap: the log of a run shows what broke the join
                MacroLog.i("Items: $title: read so far ends '${rows.takeLast(7).joinToString("|") { it.name }}', the screen shows '${next.joinToString("|") { it.name }}'")
                if (retried) { MacroLog.i("Items: $title: a scroll passed rows over twice"); return Read.Broken }
                MacroLog.i("Items: $title: no row repeated after the scroll, going back to read again")
                retried = true
                ctx.drag(SCROLL_TO, SCROLL_FROM, SCROLL_MS)
                ctx.wait(0.8)
                shown = settled(ctx).first
                continue
            }
            // every row on screen was read before: the end, however the two reads of it differ
            if (overlap == next.size) return Read.Rows(ItemRows.join(rows, next, overlap))
            rows = ItemRows.join(rows, next, overlap)
            shown = next
            retried = false
        }
        return Read.Broken
    }

    /** The totals beside the category list, matched to their names by height. */
    private fun totals(ctx: Context, currencies: List<Currency>): List<SavedLists.Item>? {
        fun once(): List<Long?> {
            ctx.refresh()
            val screen = ctx.colorBitmap() ?: return currencies.map { null }
            val column = read(screen, TOTALS)
            return currencies.map { c ->
                val first = column.firstOrNull { abs(it.center.y - c.y) < 0.04 }?.text
                first?.let { ItemRows.number(it) } ?: run {
                    val again = read(screen, Region(TOTALS.x, c.y - 0.045, TOTALS.w, 0.09), 3).joinToString("") { it.text }
                    ItemRows.number(again).also { if (it == null) MacroLog.i("Items: ${c.name}: no number in '${first.orEmpty()} / $again'") }
                }
            }
        }
        val a = once()
        ctx.wait(0.4)
        val b = once()
        if (a.all { it == null } && b.all { it == null }) return null
        return currencies.mapIndexed { i, c -> SavedLists.Item(c.name, a[i].takeIf { it == b[i] }, a[i] == null || a[i] != b[i]) }
    }
}
