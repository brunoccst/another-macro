package anothermacro.logic

import macroforge.Ocr

/** Which of a dungeon's routes (`routes:` in its data) a text on screen names (AnotherDungeon.kt picks one at the choice). */
object RouteChoice {
    enum class Answer { CHOSEN, OTHER, UNKNOWN }

    /** The routes [text] names: one of the route's words stands in it as whole words. */
    fun named(text: String, routes: Map<String, List<String>>): Set<String> {
        val all = " ${Ocr.norm(text)} "
        return routes.filterValues { words -> words.any { Ocr.norm(it).isNotEmpty() && " ${Ocr.norm(it)} " in all } }.keys
    }

    /** What a question naming [text] offers: the route [chosen], another one, or nothing that can be told (none, or several). */
    fun answer(text: String, routes: Map<String, List<String>>, chosen: String): Answer {
        val found = named(text, routes)
        return when {
            found == setOf(chosen) -> Answer.CHOSEN
            found.isEmpty() || chosen in found -> Answer.UNKNOWN
            else -> Answer.OTHER
        }
    }

    /**
     * Where the choice is looked for, in order: the stored spots (the one that was right before first), then, when more
     * choices are drawn than spots are stored, a little to both sides of the first stored spot.
     */
    fun targets(spots: List<Pair<Double, Double>>, count: Int, known: Int?): List<Pair<Double, Double>> {
        val first = known?.takeIf { it in spots.indices }
        val order = if (first == null) spots else listOf(spots[first]) + spots.filterIndexed { i, _ -> i != first }
        val beside = if (count <= spots.size || spots.isEmpty()) emptyList()
        else BESIDE.map { spots[0].first + it to spots[0].second }
        return order + beside
    }

    private val BESIDE = listOf(-0.02, 0.02, -0.04, 0.04)
}
