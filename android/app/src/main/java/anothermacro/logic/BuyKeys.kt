package anothermacro.logic

import macroforge.*
import macroforge.logic.Parts
import kotlin.math.abs

/**
 * The step `buy_keys` (macro buy-weekly-keys): World Map to the Nopaew Emporium, down to the lower
 * floor's left merchant, then the week's green and red keys for Tsubura's Gems ([KeyShop] reads the
 * screen). This is the only spend of a premium currency by any macro (AGENTS.md 5.3). Parts (options
 * from, to): travel, walk, buy. It does not open the game. Way and screens:
 * docs/knowledge-base/another-dungeon.md.
 */
object BuyKeys {
    private val PARTS = listOf(listOf("travel"), listOf("walk"), listOf("buy"))
    private const val TRAVEL = 0
    private const val WALK = 1
    private const val BUY = 2

    /** Where the floor arrow sits when the party stands on the way down (share of the screen's width). */
    private const val ARROW_X = 0.577
    private const val ARROW_SLACK = 0.03
    private val FLICK_FROM = Point(0.5, 0.565)
    private val FLICK_TO = Point(0.5, 0.87)
    private val DIALOG = Point(0.49, 0.83)
    private val CLOSE_X = Point(0.879, 0.028)
    private val NO = Point(0.412, 0.568)
    private val SCROLL_LOW = Point(0.664, 0.85)
    private val SCROLL_HIGH = Point(0.664, 0.45)
    private const val SCROLLS = 14
    /** The quantity's up arrow, right of the number. */
    private const val UP_DX = 0.093

    fun run(ctx: Context): String {
        val parsed = Parts.parse(ctx.params.filterKeys { it == "from" || it == "to" }, PARTS)
        val parts = parsed.range ?: return "failed: ${parsed.error}"
        val keys = KeyShop.Key.entries.filter { wanted(ctx.params, it) }
        if (keys.isEmpty()) return "weekly keys: no colour to buy"

        if (parts.from <= TRAVEL) {
            step("travelling to the Nopaew Emporium")
            if (!Teleport.via(ctx, Teleport.Trip("???", "Nopaew Emporium", "Illusion World"))) return "failed: the Nopaew Emporium was not reached"
        }
        if (parts.to == TRAVEL) return "stopped: at the Nopaew Emporium"
        if (parts.from <= WALK) walk(ctx)?.let { return "failed: $it" }
        if (parts.to == WALK) return "stopped: at the key merchant"

        openShop(ctx)?.let { return "failed: $it" }
        val told = buy(ctx, keys)
        if (!close(ctx)) {
            Trail.missing(ctx, "key exchange: the field did not come back after closing")
            return "failed: the shop did not close; $told"
        }
        return told
    }

    /** A colour is bought when its switch is on and, run by the daily routine, a dungeon spends that colour. */
    internal fun wanted(params: Map<String, String>, key: KeyShop.Key): Boolean =
        params[key.colour]?.trim()?.lowercase() !in setOf("0", "false", "no", "off", "n") &&
            params["${key.colour}_dungeon"]?.trim()?.lowercase() != "none"

    private fun step(text: String) = MacroLog.status("weekly keys: $text")

    // --- the way ------------------------------------------------------------------------------

    /** From the arrival by the stairs: onto the floor arrow, a flick down, left to the merchant. Null, or why not. */
    private fun walk(ctx: Context): String? {
        for (flick in 0 until 3) {
            if (!onArrow(ctx)) return missing(ctx, "the arrow down to the lower floor was not found on the street")
            step("flicking down to the lower floor")
            ctx.drag(FLICK_FROM, FLICK_TO, 150); ctx.wait(2.5)
            ctx.refresh()
            if (ctx.find("floor_arrow_down") == null) return toMerchant(ctx)
            MacroLog.i("weekly keys: the flick did not go down (try ${flick + 1})")
        }
        return missing(ctx, "the flick down did not take the party to the lower floor")
    }

    /** Walk until the floor arrow stands where the party does. */
    private fun onArrow(ctx: Context): Boolean {
        step("walking left to the way down")
        var unseen = 0
        repeat(40) {
            ctx.refresh()
            val x = ctx.find("floor_arrow_down")?.center?.x
            if (x == null) {
                if (++unseen > 20) return false
                Stick.walk(ctx, -1.0, 350)
            } else {
                unseen = 0
                if (abs(x - ARROW_X) <= ARROW_SLACK) return true
                // an arrow left of the party is reached by walking left
                Stick.walk(ctx, if (x < ARROW_X) -1.0 else 1.0, (abs(x - ARROW_X) * 1200).toLong().coerceIn(80L, 300L))
            }
            ctx.wait(0.6)
        }
        return false
    }

    private fun toMerchant(ctx: Context): String? {
        step("walking left to the key merchant")
        repeat(10) {
            ctx.refresh()
            if (bubble(ctx) != null) return null
            Stick.walk(ctx, -1.0, 300); ctx.wait(0.7)
        }
        return missing(ctx, "the key merchant's speech bubble was not found on the lower floor")
    }

    private fun bubble(ctx: Context): Match? = ctx.find("talk_bubble")?.takeIf { it.center.x < 0.5 }

    private fun missing(ctx: Context, what: String): String {
        Trail.missing(ctx, "weekly keys: $what")
        return what
    }

    // --- the exchange -------------------------------------------------------------------------

    private fun openShop(ctx: Context): String? {
        if (KeyShop.open(ctx.readText())) return null
        ctx.refresh()
        val talk = bubble(ctx) ?: return missing(ctx, "no speech bubble of the key merchant")
        step("talking to the key merchant")
        ctx.tap(talk)
        repeat(6) {
            ctx.wait(1.5)
            val lines = ctx.readText()
            if (KeyShop.open(lines)) return null
            val text = Ocr.norm(lines.joinToString(" ") { it.text })
            when {
                KeyShop.titled(lines) || "paew" in text -> ctx.tap(DIALOG)
                KeyShop.cancel(lines) != null -> {
                    ctx.tap(KeyShop.cancel(lines)!!.center); ctx.wait(1.0)
                    return missing(ctx, "that speech bubble was not the key merchant (cancelled)")
                }
            }
        }
        val why = missing(ctx, "the key exchange did not open")
        close(ctx)
        return why
    }

    /** Buy each of [keys]; what happened, for the run outcome. */
    private fun buy(ctx: Context, keys: List<KeyShop.Key>): String {
        val told = ArrayList<String>()
        var failed = false
        for (key in keys) {
            val (text, broken) = buyOne(ctx, key)
            MacroLog.i("weekly keys: ${key.title}: $text")
            told += "${key.title}: $text"
            // a screen that did not read as expected: nothing more is bought
            if (broken) { failed = true; break }
        }
        return (if (failed) "failed: " else "") + "weekly keys: " + told.joinToString("; ")
    }

    /** One colour: what happened, and whether a screen was not as expected. */
    private fun buyOne(ctx: Context, key: KeyShop.Key): Pair<String, Boolean> {
        step("looking for the ${key.title}")
        val row = find(ctx, key)
            ?: return "not in the list (sold out?), nothing bought".also { Trail.missing(ctx, "weekly keys: no ${key.title} in the list") } to false
        ctx.tap(row.center); ctx.wait(1.2)
        var lines = ctx.readText()
        var item = KeyShop.item(lines)
        fun broken(why: String): Pair<String, Boolean> {
            Trail.missing(ctx, "weekly keys: ${key.title}: $why")
            return "$why, nothing bought" to true
        }
        if (item.names.none { KeyShop.isName(it, key) }) return broken("the picked item does not read as ${key.title}")
        KeyShop.nothingToBuy(item, key)?.let { return it to false }
        val amount = KeyShop.amount(item, key) ?: return broken("the held or left count could not be read")
        if (amount < 1) return "nothing to buy" to false

        val at = item.quantityAt ?: return broken("the quantity could not be read")
        for (i in 1 until amount) { ctx.tap(Point(at.center.x + UP_DX, at.center.y)); ctx.wait(0.4) }
        ctx.wait(0.6)
        lines = ctx.readText()
        item = KeyShop.item(lines)
        // the game may stop the arrow lower than what was worked out: then that many
        val quantity = item.quantity?.takeIf { it in 1..amount } ?: return broken("the quantity reads ${item.quantity}")
        KeyShop.refusal(item, key, quantity)?.let { return broken(it) }
        val held = item.held!!
        val stock = item.left!!
        val total = quantity * KeyShop.PRICE

        val exchange = lines.firstOrNull { Ocr.norm(it.text) == "exchange" && it.center.x < 0.5 && it.center.y > 0.75 }
            ?: return broken("no Exchange button")
        step("exchanging $quantity ${key.title} for $total Tsubura's Gems")
        ctx.tap(exchange.center); ctx.wait(1.8)
        val box = KeyShop.newLines(lines, ctx.readText())
        MacroLog.i("weekly keys: confirm box: ${box.joinToString { it.text }.take(200)}")
        KeyShop.confirmRefusal(box, key, total)?.let { why ->
            val told = broken(why)
            KeyShop.cancel(box)?.let { ctx.tap(it.center) } ?: ctx.back()
            ctx.wait(1.5)
            return told
        }
        ctx.tap(KeyShop.confirmButton(box)!!.center); ctx.wait(2.0)
        ctx.readText().firstOrNull { Ocr.norm(it.text) == "ok" }?.let { ctx.tap(it.center); ctx.wait(1.5) }

        val after = find(ctx, key)?.let { ctx.tap(it.center); ctx.wait(1.2); KeyShop.item(ctx.readText()) }
        val done = after != null && after.names.any { KeyShop.isName(it, key) } && (after.held == held + quantity || after.left == stock - quantity)
        // a sold out row may leave the list
        val gone = after == null && quantity == stock
        if (!done && !gone) {
            Trail.missing(ctx, "weekly keys: ${key.title}: the exchange was confirmed but the counts did not change")
            return "$quantity confirmed for $total gems, but the counts did not show it: check by hand" to true
        }
        ctx.got(key.title, quantity)
        val rest = stock - quantity
        return "bought $quantity for $total Tsubura's Gems" + (if (rest > 0) " ($rest left this week)" else " (none left this week)") to false
    }

    /** [key]'s row: the view as it is, then from the list's top downward. */
    private fun find(ctx: Context, key: KeyShop.Key): Ocr.Line? {
        var lines = ctx.readText()
        KeyShop.row(lines, key)?.let { return it }
        for ((from, to) in listOf(SCROLL_HIGH to SCROLL_LOW, SCROLL_LOW to SCROLL_HIGH)) {
            for (i in 0 until SCROLLS) {
                val before = KeyShop.listed(lines)
                ctx.drag(from, to, 700); ctx.wait(1.0)
                lines = ctx.readText()
                // on the way to the top the row is taken too
                KeyShop.row(lines, key)?.let { return it }
                if (KeyShop.listed(lines) == before) break
            }
        }
        return null
    }

    /** Back out of the exchange (the X only when Back did not), until the field shows. */
    private fun close(ctx: Context): Boolean {
        for (attempt in 0 until 5) {
            ctx.refresh()
            if (ctx.find("close_app_dialog") != null) { ctx.tap(NO); ctx.wait(1.5); continue }
            if (ctx.find("field_menu_button") != null) return true
            if (attempt >= 2 && KeyShop.titled(ctx.readText())) ctx.tap(CLOSE_X) else ctx.back()
            ctx.wait(1.8)
        }
        ctx.refresh()
        return ctx.find("field_menu_button") != null
    }
}
