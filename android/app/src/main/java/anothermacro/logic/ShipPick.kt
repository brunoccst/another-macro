package anothermacro.logic

import macroforge.Ocr

/**
 * What to do on each screen where a dungeon and its level are picked (the dungeon data's `ship:`; AnotherDungeon.kt walks
 * it). Nothing but the chosen dungeon's and level's own lines is tapped, Yes is answered only to a question naming them,
 * and a screen that exchanges items is left.
 */
object ShipPick {
    enum class Kind { TAP, YES, NO, BACK, REFUSE, NONE }

    /** [line] is the index of the line to tap; [why] says why when the run stops. */
    data class Step(val kind: Kind, val line: Int = -1, val why: String = "")

    /** How often each pick has been tapped: a pick that does nothing is a locked one. */
    class Picked { var dungeon = 0; var level = 0 }

    private const val TRIES = 2
    private val LEVEL = Regex("(?<![a-z0-9])(?:level|lv) ?([1-4])(?![0-9])")

    /** The dungeon level [text] names (1 to 4), or null. */
    fun levelOf(text: String): Int? = LEVEL.find(Ocr.norm(text))?.groupValues?.get(1)?.toInt()

    private fun names(text: String, words: List<String>): Boolean {
        val all = " ${Ocr.norm(text)} "
        return words.any { Ocr.norm(it).isNotEmpty() && " ${Ocr.norm(it)} " in all }
    }

    private fun exchange(text: String) = Ocr.norm(text).split(' ').any { it.startsWith("exchang") || it == "shop" }

    fun next(lines: List<String>, words: List<String>, level: Int, picked: Picked, currency: List<String>): Step {
        fun index(test: (String) -> Boolean) = lines.indexOfFirst(test)
        val yes = index { Ocr.norm(it) == "yes" }
        val no = index { Ocr.norm(it) == "no" }
        if (yes >= 0 && no >= 0) {
            val question = lines.filterIndexed { i, _ -> i != yes && i != no }.joinToString(" ")
            val named = levelOf(question)
            // level 1 is the one open from the start: a question naming no level is taken for it
            val rightLevel = named == level || named == null && (level == 1 || picked.level > 0)
            val ok = names(question, words) && rightLevel && !exchange(question) && DoorChoice.mayAnswerYes(question, currency)
            return if (ok) Step(Kind.YES, yes) else Step(Kind.NO, no, "a question that is not about ${words.first()} level $level: '${question.take(120)}'")
        }
        val dungeon = index { names(it, words) && !exchange(it) }
        val own = index { levelOf(it) == level && !exchange(it) }
        if (own >= 0 && "lock" in Ocr.norm(lines[own])) return Step(Kind.REFUSE, why = "level $level is locked")
        if (dungeon >= 0 && picked.dungeon < TRIES) return Step(Kind.TAP, dungeon)
        if (own >= 0 && picked.level < TRIES) return Step(Kind.TAP, own)
        if (own >= 0 || dungeon >= 0) return Step(Kind.REFUSE, why = "${words.first()} level $level does not open (locked?)")
        if (lines.any { exchange(it) }) {
            val back = index { Ocr.norm(it).let { t -> t == "back" || t == "close" || t == "cancel" } }
            return Step(Kind.BACK, back, "an exchange screen opened")
        }
        if (lines.any { levelOf(it) != null }) return Step(Kind.REFUSE, why = "level $level is not offered")
        return Step(Kind.NONE)
    }
}
