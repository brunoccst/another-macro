package anothermacro.logic

/**
 * The steps and the results of the item list macros ([ListItems]), apart from the phone so they are
 * unit tested. A page macro's steps: the menu, the Items page, one step per list, close. A page with
 * side tabs has one list per tab.
 */
object ItemSteps {
    /** The step numbers (0-based) of a page macro: the menu, the Items page, and the first list. */
    const val MENU = 0
    const val ITEMS_PAGE = 1
    const val FIRST_LIST = 2

    /** The names of a page's steps, for the options `from` and `to`. [lists]: the titles the page saves. */
    fun names(lists: List<String>): List<List<String>> =
        listOf(listOf("menu"), listOf("Items page", "page")) +
            lists.map { title -> listOf(title, title.substringAfter(": ", "list")) } +
            listOf(listOf("close", "back to field"))

    /** `from` and `to` (1-based, as typed) that run a page's lists and nothing else, leaving the category list open. */
    fun listSteps(lists: Int): Pair<String, String> = "${FIRST_LIST + 1}" to "${FIRST_LIST + lists}"

    /** The switch of the general scan for the page macro [macro]: list-key-item -> include_key_item. */
    fun switch(macro: String): String = "include_" + macro.removePrefix("list-").replace('-', '_')

    /** What a run read. [lost]: the Items page could not be reached. */
    class Tally(
        val done: MutableList<String> = ArrayList(),
        val noAmounts: MutableList<String> = ArrayList(),
        val failed: MutableList<String> = ArrayList(),
        var unsure: Int = 0,
        var lost: Boolean = false,
    ) {
        fun add(other: Tally) {
            done += other.done
            noAmounts += other.noAmounts
            failed += other.failed
            unsure += other.unsure
        }

        /** The run's outcome line. */
        fun summary(): String = buildString {
            append(if (done.isEmpty()) "failed: no list was read" else "lists saved: ${done.joinToString()}")
            if (unsure > 0) append("; $unsure unsure (see the list)")
            if (noAmounts.isNotEmpty()) append("; no amounts shown, skipped: ${noAmounts.joinToString()}")
            if (failed.isNotEmpty()) append("; not read, previous list kept: ${failed.joinToString()}")
        }
    }
}
