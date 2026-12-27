package anothermacro.logic

/**
 * Whether a question names a cost, asked before every Yes. A cost is answered Yes only when it is exactly the one the
 * macro expects ([AnotherDungeon.Fee]); Chronos Stones and paid stones never are.
 */
object Price {
    private val PREMIUM = Regex("""chrono\s*s?\s*stone|paid stone|tsubura""")
    private val WORDS = Regex("""\b(costs?|price|fee|pay(s|ing)?|spend(s|ing)?|consumed?|consumes|hand over|in exchange|will be used)\b""")
    /** "trade 3 ... for ...", "exchange ... for ..." */
    private val SWAP = Regex("""\b(trade|exchange)\b.*\bfor\b""")
    /** A number of something held: "200 rust color stone", "1 green key", "stone x 200". */
    private val AMOUNT = Regex("""\b\d[\d ]*( x)?( [a-z]+){0,3} (stones?|medals?|tickets?|keys?|git|coins?|gems?)\b|\b(stones?|medals?|git|coins?|gems?) x ?\d""")

    private fun plain(text: String) = text.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

    fun premium(text: String): Boolean = PREMIUM.containsMatchIn(plain(text))

    /** [text] names a cost of any kind. */
    fun named(text: String): Boolean {
        val all = plain(text)
        return listOf(PREMIUM, WORDS, SWAP, AMOUNT).any { it.containsMatchIn(all) }
    }

    /** [text] asks for [fee] and for nothing that is never spent. */
    fun expected(text: String, fee: AnotherDungeon.Fee?): Boolean =
        fee != null && !premium(text) && "ticket" !in plain(text) &&
            (listOf(fee.currency) + fee.askedAs).any { Trial.asksFee(text, it, fee.amount) }

    /**
     * The key exchange's confirm box (the one place Tsubura's Gems are spent, [BuyKeys]): [text] shows [total] and
     * names no other premium currency.
     */
    fun gemsOnly(text: String, total: Int): Boolean =
        !Regex("""chrono\s*s?\s*stone|paid stone""").containsMatchIn(plain(text)) && Regex("""\b$total\b""").containsMatchIn(plain(text))

    /** Yes must not be answered: [text] names a cost that is not [fee]. */
    fun refuses(text: String, fee: AnotherDungeon.Fee? = null): Boolean = named(text) && !expected(text, fee)
}
