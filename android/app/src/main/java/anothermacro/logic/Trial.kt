package anothermacro.logic

import macroforge.Ocr

/**
 * A dungeon whose maps are timed and that ends at a trader (the dungeon data's `clock:` and `trader:`; why:
 * docs/knowledge-base/dungeons/homes-lost-atelier.md). Only reading here; AnotherDungeon.kt taps.
 */
object Trial {
    private val CLOCK = Regex("""(?<!\d)(\d{1,2})\s*(?:[:：]|m(?=\s*[0-5]\d\s*s))\s*([0-5]\d)(?!\d)""")
    /** Where the clock stands: left of this, between these heights. */
    private const val LEFT = 0.17
    private val HEIGHT = 0.1..0.3
    private val TRADE_WORDS = listOf("exchange", "trade", "required materials")

    /** The clock on screen ("13:23", also drawn "13m 23s"), or null. */
    fun clock(lines: List<Ocr.Line>): String? = lines.asSequence()
        .filter { it.center.x < LEFT && it.center.y in HEIGHT }
        .mapNotNull { CLOCK.find(it.text) }
        .firstOrNull()?.let { "${it.groupValues[1]}:${it.groupValues[2]}" }

    /** [text] asks for [amount] of [currency] (an entry's price). */
    fun asksFee(text: String, currency: String, amount: Int): Boolean =
        Ocr.norm(currency) in Ocr.norm(text) && Regex("(?<![\\d,.])$amount(?![\\d,.]\\d|\\d)").containsMatchIn(text)

    /** The screen's text (normalised) is a trader's: an offer or an exchange list. */
    fun trader(all: String): Boolean = TRADE_WORDS.any { Regex("\\b$it").containsMatchIn(all) }
}
