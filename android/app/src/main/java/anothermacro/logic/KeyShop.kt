package anothermacro.logic

import macroforge.Ocr

/**
 * What the key exchange's screen says, read from its text: the rows of the list, the picked item and
 * the confirm box. No phone here (unit tested); [BuyKeys] taps. Why these screens read as they do:
 * docs/knowledge-base/another-dungeon.md.
 */
object KeyShop {
    /** What one key costs in Tsubura's Gems. Another price is never paid. */
    const val PRICE = 5
    const val TITLE = "Royal Nopaew Emporium"

    /** A key's name on screen and the most of it that can be held when the screen shows no maximum. */
    enum class Key(val title: String, val colour: String, val limit: Int) {
        GREEN("Green Key", "green", 10), RED("Red Key", "red", 5)
    }

    data class Item(
        val held: Int?, val max: Int?, val left: Int?, val price: Int?,
        val quantity: Int?, val quantityAt: Ocr.Line?, val full: Boolean, val gems: Int?, val names: List<String>,
    )

    /** Whether the exchange's list is open (not only its title over the merchant's greeting). */
    fun open(lines: List<Ocr.Line>): Boolean =
        titled(lines) && lines.any { "number purchased" in Ocr.norm(it.text) }

    fun titled(lines: List<Ocr.Line>): Boolean =
        lines.any { it.center.y < 0.12 && Ocr.similarity(it.text, TITLE) >= 0.85 }

    /** Whether [text] is [key]'s name alone, an icon read as a letter or two before it allowed. */
    fun isName(text: String, key: Key): Boolean {
        val t = Ocr.norm(text)
        val name = Ocr.norm(key.title)
        return t == name || (t.endsWith(" $name") && t.length - name.length <= 3)
    }

    /** [key]'s row in the list on the right, or null. */
    fun row(lines: List<Ocr.Line>, key: Key): Ocr.Line? = lines.firstOrNull { it.center.x > 0.5 && it.center.y > 0.1 && isName(it.text, key) }

    /** The list's text, to tell whether a scroll moved it. */
    fun listed(lines: List<Ocr.Line>): String =
        lines.filter { it.center.x > 0.5 && it.center.y > 0.1 }.sortedBy { it.center.y }.joinToString("|") { Ocr.norm(it.text) }

    /** The picked item's panel (left half) and the gems held (top right). */
    fun item(lines: List<Ocr.Line>): Item {
        val left = lines.filter { it.center.x < 0.5 }
        fun near(label: String): String? {
            val at = left.firstOrNull { Ocr.norm(it.text).startsWith(label) } ?: return null
            return left.filter { kotlin.math.abs(it.center.y - at.center.y) < 0.03 }.sortedBy { it.center.x }
                .joinToString(" ") { it.text }.lowercase().substringAfter(label).trim(' ', ':')
        }
        val held = near("held")
        val count = held?.let { Regex("""(\d+)\s*/\s*(\d+)""").find(it) }
        val quantity = left.firstOrNull { it.center.y in 0.6..0.73 && it.center.x in 0.18..0.34 && it.text.trim().toIntOrNull() != null }
        val price = left.firstOrNull { it.center.y in 0.85..0.95 && it.center.x in 0.2..0.4 && it.text.trim().toIntOrNull() != null }
        val gems = lines.firstOrNull { it.center.y < 0.07 && it.center.x in 0.7..0.86 && it.text.any(Char::isDigit) }
        return Item(
            held = count?.groupValues?.get(1)?.toIntOrNull() ?: held?.trim()?.toIntOrNull(),
            max = count?.groupValues?.get(2)?.toIntOrNull(),
            left = near("left")?.trim()?.toIntOrNull(),
            price = price?.text?.trim()?.toIntOrNull(),
            quantity = quantity?.text?.trim()?.toIntOrNull(), quantityAt = quantity,
            full = left.any { "cannot hold any more" in Ocr.norm(it.text) },
            gems = gems?.text?.filter(Char::isDigit)?.toIntOrNull(),
            names = left.filter { it.center.y < 0.2 }.map { it.text },
        )
    }

    /** How many of [key] to buy at once: what can be held, the stock and the gems. Null when a count could not be read. */
    fun amount(item: Item, key: Key): Int? {
        val held = item.held ?: return null
        val stock = item.left ?: return null
        val room = (item.max ?: key.limit) - held
        return minOf(room, stock, item.gems?.div(PRICE) ?: room).coerceAtLeast(0)
    }

    /** Why nothing of [key] is bought now, a clean stop (full, sold out, short of gems), or null. */
    fun nothingToBuy(item: Item, key: Key): String? {
        val held = item.held
        return when {
            item.left == 0 -> "sold out until the weekly reset"
            item.full || (held != null && held >= (item.max ?: key.limit)) -> "full (${held ?: "?"} held), nothing bought"
            item.gems != null && item.gems < PRICE -> "short of gems (${item.gems} held, one costs $PRICE)"
            else -> null
        }
    }

    /** Why the picked item is not [key] at [PRICE] each for [quantity] of it, or null. */
    fun refusal(item: Item, key: Key, quantity: Int): String? = when {
        item.names.none { isName(it, key) } -> "the picked item is not ${key.title}"
        item.quantity != quantity -> "the quantity reads ${item.quantity}, not $quantity"
        item.price != PRICE * quantity -> "the price reads ${item.price}, not ${PRICE * quantity}"
        else -> null
    }

    /** The lines of [after] that were not on screen [before]: the box that came up. */
    fun newLines(before: List<Ocr.Line>, after: List<Ocr.Line>): List<Ocr.Line> = after.filter { a ->
        before.none { b -> Ocr.norm(a.text) == Ocr.norm(b.text) && Math.hypot(a.center.x - b.center.x, a.center.y - b.center.y) < 0.02 }
    }

    /** The confirm box's own yes button: right of its Cancel, or null. */
    fun confirmButton(box: List<Ocr.Line>): Ocr.Line? {
        val cancel = cancel(box) ?: return null
        return box.filter { Ocr.norm(it.text) in setOf("exchange", "yes", "ok") && it.center.x > cancel.center.x }
            .minByOrNull { kotlin.math.abs(it.center.y - cancel.center.y) }
    }

    fun cancel(box: List<Ocr.Line>): Ocr.Line? = box.firstOrNull { Ocr.norm(it.text) in setOf("cancel", "no") }

    /** Why the confirm box is not one for [key] at [total] Tsubura's Gems, or null. */
    fun confirmRefusal(box: List<Ocr.Line>, key: Key, total: Int): String? {
        val text = box.joinToString(" ") { it.text }
        return when {
            confirmButton(box) == null -> "no confirm box with Cancel and a yes button was read"
            Ocr.norm(key.title) !in Ocr.norm(text) -> "the confirm box does not name ${key.title}"
            !Price.gemsOnly(text, total) -> "the confirm box does not show $total gems, or names another currency"
            else -> null
        }
    }
}
