package anothermacro.logic

/**
 * What a dungeon shop must show before the macro buys: the one item it wants, by name, at its exact price. Anything else is
 * not bought (which shops a macro buys in: AGENTS.md 5.3).
 */
object ShopOffer {
    /**
     * Why [screen] (the shop's text, normalised) is not an offer of [item] alone for [price] of [currency], or null when it is.
     * Every price read on the screen must be [price].
     */
    fun refusal(screen: String, item: String, price: Int, currency: String = "toto medal"): String? {
        val name = Regex("[^a-z0-9]+").replace(item.lowercase(), " ").trim()
        if (name !in screen) return "the shop does not show the $item"
        if (Regex("required materials").findAll(screen).count() > 1) return "the shop shows more than one item"
        if (currency !in screen) return "the shop's price is not in ${currency}s"
        val after = screen.substringAfter("required materials")
        val read = (Regex("\\bx ?(\\d+)\\b").findAll(after) + Regex("\\b${currency}s? (\\d+)\\b").findAll(after))
            .map { it.groupValues[1].toIntOrNull() }.toList()
        return when {
            read.isEmpty() -> "the shop's price could not be read"
            read.any { it != price } -> "the price read is not $price ${currency}s"
            else -> null
        }
    }
}
