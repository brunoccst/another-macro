package anothermacro.logic

import android.graphics.Bitmap
import android.graphics.Color
import macroforge.Context
import macroforge.FlowScenario
import macroforge.InputService
import macroforge.LiveLog
import macroforge.MacroLog
import macroforge.MacroStore
import macroforge.Ocr
import macroforge.Point
import macroforge.Region
import macroforge.RunTrail
import macroforge.SavedLists
import macroforge.logic.Game
import macroforge.logic.Parts
import macroforge.logic.ScrollRows
import kotlin.math.abs

/**
 * The step `list_items`, run by one item list macro per page of the Items menu and by the general
 * scan, `list-items`. A page macro opens the menu and Items, reads its lists and saves them
 * ([SavedLists]), then goes back to the field; its steps ([ItemSteps]) can be run from any one of
 * them. The scan opens Items once, runs each switched-on page macro from its list step, and closes.
 * A list is either amounts (reading rules: [ItemRows]) or, when the macro's `items:` block says so,
 * cards where every copy is counted ([ItemCards], [ScrollRows]), with one saved list per side tab.
 * A list that can't be read fully keeps what was saved before. It taps only the menu's Items button,
 * category names and side tabs, scrolls and presses Back.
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

    /** The whole list panel of a card list, names to tags. */
    private val CARDS = Region(0.48, 0.095, 0.39, 0.86)
    /** The middle of a card list's scroll bar, and where its track starts and ends. */
    private const val BAR_X = 0.8735
    private const val BAR_TOP = 0.088
    private const val BAR_BOTTOM = 0.962
    /** Long scrolls stop this much of the track short of anything drawn over its foot. */
    private const val BAR_MARGIN = 0.02

    /** How far the list moves for one drag, as a multiple of the finger's way. */
    private const val GAIN = 1.2
    private const val FINGER_X = 0.635
    private const val FINGER_Y = 0.85
    private const val SHORT_MS = 800L
    /** The level of a card, from its name's height. */
    private const val LEVEL_X = 0.61
    private const val LEVEL_DOWN = 0.05
    private const val LEVEL_W = 0.085
    private const val LEVEL_H = 0.06
    private const val DEFAULT_PITCH = 0.17

    /** The general scan: every list is saved in its store too, so its page searches them all. */
    private const val SCAN = "list-items"
    /** The scan stops after this many page macros in a row could not reach the Items page. */
    private const val MAX_LOST = 2

    private class Currency(val name: String, val y: Double)

    /** One category of the menu; [cards] null is a list of amounts. */
    private class Category(val name: String, val cards: Cards?)

    /** [pitch] null: measured on the first screen. [long] is a long scroll in rows, [tallest] the biggest row in pitches. */
    private class Cards(val detail: ItemCards.Detail, val pitch: Double?, val long: Double, val tallest: Double, val tabs: List<Pair<String, String>>)

    /** One saved list: a category, one side tab of it, or the totals. */
    private class Part(val title: String, val category: Category?, val tab: String?)

    /** What one page macro reads. */
    private class Page(val title: String, val lists: List<Part>, val currencies: List<Currency>)

    /** The height from which the app's own log line has been seen over the scroll bar, 1 when it has not. */
    private var covered = 1.0

    /** What the last page macro read, for the scan that ran it. */
    private var last: ItemSteps.Tally? = null

    private fun category(entry: Any?): Category {
        val map = entry as? Map<*, *> ?: return Category(entry.toString(), null)
        fun num(key: String) = (map[key] as? Number)?.toDouble()
        return Category(
            map["name"].toString(),
            Cards(
                ItemCards.Detail.valueOf(map["detail"].toString().uppercase()),
                num("pitch"), num("long") ?: 3.0, num("tallest") ?: 1.0,
                (map["tabs"] as? Map<*, *>).orEmpty().map { (title, template) -> title.toString() to template.toString() },
            ),
        )
    }

    private fun spec(ctx: Context, macro: String): Map<String, Any?> =
        (ctx.findMacro(macro) as? FlowScenario)?.spec ?: throw IllegalArgumentException("no macro '$macro' to read the lists from")

    private fun block(spec: Map<String, Any?>, macro: String): Map<*, *> =
        spec["items"] as? Map<*, *> ?: throw IllegalArgumentException("the macro '$macro' has no items: block")

    private fun page(data: Map<*, *>): Page {
        val currencies = (data["currencies"] as? List<*>).orEmpty().map { it as Map<*, *> }
            .map { Currency(it["name"].toString(), (it["y"] as Number).toDouble()) }
        if (currencies.isNotEmpty()) return Page("Currencies", listOf(Part("Currencies", null, null)), currencies)
        val c = category(data["category"])
        val tabs = c.cards?.tabs.orEmpty()
        val lists = if (tabs.isEmpty()) listOf(Part(c.name, c, null)) else tabs.map { (tab, template) -> Part("${c.name}: $tab", c, template) }
        return Page(c.name, lists, emptyList())
    }

    fun run(ctx: Context, macro: String): String {
        val spec = spec(ctx, macro)
        val menu = (spec["menu_categories"] as? List<*>)?.map { it.toString() }
            ?: throw IllegalArgumentException("the macro '$macro' has no menu_categories: list")
        val data = block(spec, macro)
        val pages = data["pages"] as? List<*>
        return if (pages != null) scan(ctx, pages.map { it.toString() }, menu) else readPage(ctx, page(data), menu)
    }

    // --- one page -------------------------------------------------------------------------

    private fun readPage(ctx: Context, page: Page, menu: List<String>): String {
        val tally = ItemSteps.Tally()
        last = tally
        val names = ItemSteps.names(page.lists.map { it.title })
        val parsed = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, names)
        val parts = parsed.range ?: return "failed: ${parsed.error}"
        val close = names.size - 1
        val lists = page.lists.filterIndexed { i, _ -> i + ItemSteps.FIRST_LIST in parts.from..parts.to }

        if (parts.from == ItemSteps.MENU) {
            MacroLog.status("Items: opening the menu")
            if (!onCategories(lines(ctx), menu)) {
                val opened = ctx.runBasic("open-menu")
                if (opened != "menu open") return if (opened.startsWith("failed")) opened else "failed: $opened"
            }
            if (parts.to == ItemSteps.MENU) return "stopped: the menu is open"
        }
        // from the menu or the Items page: open Items; from a list: it must be there already
        if (parts.from < close) {
            val there = if (parts.from <= ItemSteps.ITEMS_PAGE) openItems(ctx, menu) else atCategories(ctx, menu)
            if (!there && !goToItems(ctx, menu)) {
                tally.lost = true
                tally.failed += lists.map { it.title }
                Trail.missing(ctx, "Items: the menu's Items page did not open")
                return "failed: the Items page did not open" + if (lists.isEmpty()) "" else "; not read, previous list kept: ${tally.failed.joinToString()}"
            }
            if (parts.to == ItemSteps.ITEMS_PAGE) return "stopped: the Items page is open"
        }
        // whether the category's list is open, so that its next tab needs no trip through the category list
        var open = false
        for (part in lists) {
            MacroLog.status("Items: reading ${part.title}")
            val cards = part.category?.cards
            val items: List<SavedLists.Item>? = if (part.category == null) totals(ctx, page.currencies) else {
                if (!open) {
                    if (!openCategory(ctx, part.category.name, menu)) {
                        Trail.missing(ctx, "Items: the category ${part.category.name} was not found")
                        tally.failed += part.title
                        continue
                    }
                    open = true
                }
                if (cards == null) {
                    when (val read = readList(ctx, part.title)) {
                        Read.NoAmounts -> { tally.noAmounts += part.title; continue }
                        Read.Broken -> null
                        is Read.Rows -> read.rows.map { row ->
                            // what was there instead of a number: the log of a run shows why it was not read
                            if (row.amount == null) MacroLog.i("Items: ${part.title}: ${row.name}: no number in '${row.seen}'")
                            SavedLists.Item(row.name, row.amount, row.unsure || row.amount == null, row.orMore)
                        }
                    }
                } else {
                    val tapped = part.tab == null || openTab(ctx, part.tab)
                    if (!tapped) { Trail.missing(ctx, "Items: the side tab of ${part.title} was not found"); null }
                    else readCards(ctx, part.title, part, cards, menu)?.map { (name, copies) -> SavedLists.Item(name, copies.toLong()) }
                }
            }
            if (items == null) { tally.failed += part.title; continue }
            save(ctx, part.title, items)
            val bad = items.count { it.unsure }
            tally.unsure += bad
            val size = if (cards == null) items.size else items.sumOf { it.amount ?: 0L }.toInt()
            tally.done += "${part.title} $size"
            ctx.count("items_read", items.size)
            MacroLog.i("Items: ${part.title}: ${items.size} entries" + (if (cards != null) " ($size items)" else "") +
                if (bad > 0) ", $bad unsure: ${items.filter { it.unsure }.joinToString { it.name }}" else "")
        }
        if (open && !backToCategories(ctx, menu)) Trail.missing(ctx, "Items: Back did not return from ${page.title} to the category list")
        if (parts.to == close) close(ctx)
        if (lists.isEmpty()) return "stopped: closed"
        return tally.summary()
    }

    private fun save(ctx: Context, title: String, items: List<SavedLists.Item>) {
        SavedLists.put(ctx.store, title, items)
        SavedLists.put(MacroStore.of(SCAN), title, items)
    }

    // --- the general scan -----------------------------------------------------------------

    private fun scan(ctx: Context, macros: List<String>, menu: List<String>): String {
        val total = ItemSteps.Tally()
        // a broken page macro fails on its own: the others are still read
        val pages = macros.mapNotNull { name ->
            runCatching { name to page(block(spec(ctx, name), name)) }
                .onFailure { MacroLog.i("Items: $name can't be read: ${it.message}"); total.failed += name }
                .getOrNull()
        }
        if (pages.isEmpty()) return "failed: no item list macro could be read: update the macros"
        val parsed = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, pages.map { (name, page) -> listOf(page.title, name) })
        val parts = parsed.range ?: return "failed: ${parsed.error}"
        val chosen = pages.subList(parts.from, parts.to + 1).filter { (name, _) -> ItemSteps.switch(name).let { it !in ctx.params || ctx.bool(it) } }
        if (chosen.isEmpty()) return "failed: no list is switched on"

        MacroLog.status("Items: opening the Items page")
        if (!onCategories(lines(ctx), menu)) {
            val opened = ctx.runBasic("open-menu")
            if (opened != "menu open") return if (opened.startsWith("failed")) opened else "failed: $opened"
        }
        if (!openItems(ctx, menu) && !goToItems(ctx, menu)) {
            Trail.missing(ctx, "Items: the menu's Items page did not open")
            return "failed: the Items page did not open"
        }
        var lost = 0
        var stopped = ""
        for ((name, page) in chosen) {
            if (!gameInFront(ctx)) { stopped = "; stopped: the game is not in front"; break }
            val (from, to) = ItemSteps.listSteps(page.lists.size)
            last = null
            val reason = ctx.runBasic(name, mapOf("from" to from, "to" to to))
            val read = last
            if (read == null) {
                MacroLog.i("Items: $name read nothing: $reason")
                total.failed += page.lists.map { it.title }
                continue
            }
            total.add(read)
            lost = if (read.lost) lost + 1 else 0
            if (lost >= MAX_LOST) { stopped = "; stopped: the Items page was lost twice in a row"; break }
        }
        if (gameInFront(ctx)) close(ctx)
        return total.summary() + stopped
    }

    // --- card lists -----------------------------------------------------------------------

    private fun openTab(ctx: Context, template: String): Boolean {
        repeat(3) {
            ctx.refresh()
            ctx.find(template)?.let { ctx.tapExact(it.center); ctx.wait(1.5); return true }
            ctx.wait(1.0)
        }
        return false
    }

    private fun barOf(screen: Bitmap): Double? {
        // the app's own log line can lie over the bar's foot, and grows from one line to two
        LiveLog.area?.let { if (BAR_X >= it.x && BAR_X <= it.x + it.w) covered = minOf(covered, it.y) }
        val x = (BAR_X * screen.width).toInt()
        val top = (BAR_TOP * screen.height).toInt()
        val column = IntArray((BAR_BOTTOM * screen.height).toInt() - top) { i ->
            val c = screen.getPixel(x, top + i)
            (Color.red(c) + Color.green(c) + Color.blue(c)) / 3
        }
        return ItemCards.bar(column, (covered * screen.height).toInt() - top)
    }

    /** How far down the list the bar stays in sight. */
    private fun barReach(): Double =
        if (covered >= BAR_BOTTOM) 1.0 else (covered - BAR_TOP) / (BAR_BOTTOM - BAR_TOP) - BAR_MARGIN

    private fun cardsOnScreen(
        ctx: Context, title: String, detail: ItemCards.Detail, pitch: Double?, even: Boolean, bar: (Double?) -> Unit = {},
    ): List<ItemCards.Card> {
        ctx.refresh()
        val screen = ctx.colorBitmap() ?: return emptyList()
        val at = barOf(screen)
        bar(at)
        val texts = read(screen, CARDS).map { ItemCards.Text(it.text, it.center.x, it.center.y) }
        val cards = ItemCards.cards(texts, detail, pitch, even)
        // every read goes into the run's trail as it was, so a list that fails can be replayed without the phone
        RunTrail.event("cards", mapOf("list" to title, "cards" to cards.size, "bar" to at, "texts" to ItemCards.dump(texts)))
        return cards.map { card ->
            if (ItemCards.UNKNOWN_LEVEL !in card.detail) card else {
                // a lone "1" is often missed: look at the level again, enlarged
                val cell = read(screen, Region(LEVEL_X, card.y + LEVEL_DOWN, LEVEL_W, LEVEL_H), 3).sortedBy { it.center.x }.joinToString(" ") { it.text }
                ItemCards.level(cell)?.let { card.copy(detail = card.detail.replace(ItemCards.UNKNOWN_LEVEL, it)) } ?: card
            }
        }
    }

    /** The open card list, every copy counted; null when it could not be read whole. */
    private fun readCards(ctx: Context, title: String, part: Part, cards: Cards, categories: List<String>): List<Pair<String, Int>>? {
        val category = requireNotNull(part.category) { "$title has no category" }
        if (lines(ctx).any { PANEL.contains(it.center) && Ocr.norm(it.text) == "not held" }) return emptyList()
        covered = 1.0
        // a list with rows taller than one pitch has no rows of one height to guess a card from
        val even = cards.tallest <= 1.0
        val first = cardsOnScreen(ctx, title, cards.detail, cards.pitch, even)
        if (first.isEmpty()) {
            ctx.missing("Items: $title: no card could be read on the first screen", key = "items $title")
            return null
        }
        val pitch = cards.pitch ?: ItemCards.pitch(first) ?: DEFAULT_PITCH
        var lost = false
        var bar: Double? = null
        val view = object : ScrollRows.View<ItemCards.Card> {
            override fun position() = bar

            override fun reach() = barReach()

            override fun read(): List<ScrollRows.Seen<ItemCards.Card>> {
                if (lost) return emptyList()
                // a screen read as empty is looked at again before it counts
                var screen = cardsOnScreen(ctx, title, cards.detail, pitch, even) { bar = it }
                for (again in 1..3) {
                    if (screen.isNotEmpty()) break
                    ctx.wait(1.0)
                    screen = cardsOnScreen(ctx, title, cards.detail, pitch, even) { bar = it }
                }
                return screen.map { ScrollRows.Seen(it.name, it.y, it) }
                    .also { seen -> if (seen.isNotEmpty()) MacroLog.status("Items: reading $title (at ${seen.last().key})") }
            }

            override fun scroll(rows: Double) {
                val way = rows * pitch / GAIN
                ctx.drag(Point(FINGER_X, FINGER_Y), Point(FINGER_X, FINGER_Y - way), if (rows < 1) SHORT_MS else SCROLL_MS)
                ctx.wait(if (rows < 1) 0.6 else 0.8)
            }

            // a list opened anew starts at its top
            override fun top() {
                lost = !(backToCategories(ctx, categories) && openCategory(ctx, category.name, categories) &&
                    (part.tab == null || openTab(ctx, part.tab)))
            }
        }
        var problem = ""
        val log = { line: String ->
            // the screenshot is taken at the first failure, before the list is opened anew
            if (problem.isEmpty()) { problem = line; ctx.missing("Items: $title: a scroll was not followed", mapOf("why" to line), "items $title") }
            MacroLog.i("Items: $title: $line")
        }
        val read = ScrollRows.read(view, pitch, ItemCards::merge, same = ItemCards::same, log = log, long = cards.long, tallest = cards.tallest)
        return read?.let { seen -> ItemCards.copies(seen.map { it.value }) }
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

    /** Whether the category list shows, looked at a few times. */
    private fun atCategories(ctx: Context, categories: List<String>): Boolean {
        repeat(3) {
            if (onCategories(lines(ctx), categories)) return true
            ctx.wait(1.0)
        }
        return false
    }

    private fun gameInFront(ctx: Context): Boolean {
        ctx.refresh()
        return ctx.frame?.portraitAppInFront != true &&
            InputService.instance?.frontPackage().let { it == null || it == Game.of(ctx).packageName }
    }

    /**
     * The Items page was expected and is not there: go back to the field (never a blind Back, which
     * on the field asks to close the game) and open it from the start. Reported as a fallback.
     */
    private fun goToItems(ctx: Context, categories: List<String>): Boolean {
        if (!gameInFront(ctx)) return false
        Trail.fallback(ctx, "Items: the Items page was not on screen, opening it from the field")
        if (!close(ctx)) return false
        return ctx.runBasic("open-menu") == "menu open" && openItems(ctx, categories)
    }

    /** Back to the field, never with a tap: a list could be under it. */
    private fun close(ctx: Context): Boolean = ctx.runBasic("back-to-field", mapOf("centre_tap" to "false")).startsWith("on the field")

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
